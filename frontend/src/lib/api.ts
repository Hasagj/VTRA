import type {
  Collection, CollectionDetail, ElementDetails, ElementInput, Kind, NamedElement,
  Note, Photo, PhotoDetail, AuthTokens, ProfileFields, Registration, UserProfile,
} from '../types/api'
import { clearAuthIssue, getSession, reportAuthIssue, setSession } from './session'
import type { Session } from './session'

class ApiError extends Error {
  constructor(readonly status: number, message: string) { super(message) }
}

const authErrorPrefix = 'AUTH_ERROR:'
const registrationConfirmationPath = '/auth/register/confirm'
const registrationResendPath = '/auth/register/resend'

async function send(
  path: string,
  method: string,
  body: object | undefined,
  accept: string,
  token?: string,
  signal?: AbortSignal,
) {
  const multipart = body instanceof FormData
  const headers = new Headers({ Accept: accept })
  if (token) headers.set('Authorization', `Bearer ${token}`)
  if (body && !multipart) headers.set('Content-Type', 'application/json')
  try {
    return await fetch('/api' + path, {
      method, headers, signal, cache: signal ? 'no-store' : undefined,
      body: multipart ? body : body ? JSON.stringify(body) : undefined,
    })
  } catch (error) {
    if (signal?.aborted) throw error
    throw new Error(`Не удалось отправить запрос. ${method} ${path}`)
  }
}

async function checkResponse(response: Response, method: string, path: string) {
  if (!response.ok) {
    const error = await response.json().catch(() => null)
    const message = typeof error?.message === 'string' ? error.message : response.statusText
    if (path === registrationConfirmationPath && response.status === 400 && message === 'Invalid verification code') {
      throw new ApiError(response.status, 'Неверный код подтверждения. Проверьте код из письма и попробуйте снова.')
    }
    if (path === registrationResendPath && response.status === 422
      && message === 'Please wait 60 seconds before requesting a new code') {
      throw new ApiError(response.status, 'Новый код можно запросить через 60 секунд после предыдущей отправки.')
    }
    if (response.status === 401) {
      const authMessage = path.startsWith('/auth/')
        ? 'Неверный логин или пароль.'
        : 'Сессия истекла. Войдите в аккаунт снова.'
      reportAuthIssue(authMessage)
      throw new ApiError(response.status, authErrorPrefix + authMessage)
    }
    throw new ApiError(response.status, `HTTP ${response.status} · ${method} ${path}${message ? '\n' + message : ''}`)
  }
  return response
}

async function readJson<T>(response: Response, method: string, path: string): Promise<T> {
  await checkResponse(response, method, path)
  if (response.status === 204) return undefined as T
  try {
    return await response.json() as T
  } catch {
    throw new Error(`Сервер вернул ответ в неожиданном формате. ${method} ${path}`)
  }
}

let pendingRefresh: { session: Session; result: Promise<void> } | undefined

function refreshSession(session: Session) {
  if (pendingRefresh?.session === session) return pendingRefresh.result
  const result = send('/auth/refresh', 'POST', { refreshToken: session.refreshToken }, 'application/json')
    .then((response) => readJson<AuthTokens>(response, 'POST', '/auth/refresh'))
    .then((tokens) => {
      if (getSession() === session) {
        clearAuthIssue()
        setSession(tokens, session.identity)
      }
    })
    .catch((error: unknown) => {
      if (getSession() === session && error instanceof ApiError && [400, 401, 403, 404].includes(error.status)) {
        setSession(null)
      }
      throw error
    })
    .finally(() => {
      if (pendingRefresh?.session === session) pendingRefresh = undefined
    })
  pendingRefresh = { session, result }
  return result
}

async function authorized(path: string, method: string, body?: object, accept = 'application/json', signal?: AbortSignal) {
  const session = getSession()
  if (!session) throw new Error('Войдите в аккаунт')
  const response = await send(path, method, body, accept, session.accessToken, signal)
  if (response.status !== 401 || getSession()?.identity !== session.identity) return response
  if (getSession() === session) await refreshSession(session)
  const renewed = getSession()
  if (renewed?.identity !== session.identity) return response
  const retry = await send(path, method, body, accept, renewed.accessToken, signal)
  if (retry.status === 401 && getSession() === renewed) setSession(null)
  return retry
}

async function request<T>(path: string, method = 'GET', body?: object, query?: Record<string, string | number>) {
  const params = new URLSearchParams()
  for (const [key, value] of Object.entries(query ?? {})) params.set(key, String(value))
  const url = path + (params.size ? '?' + params.toString() : '')
  return readJson<T>(await authorized(url, method, body), method, path)
}

async function authenticate(path: string, body: object) {
  return readJson<AuthTokens>(await send(path, 'POST', body, 'application/json'), 'POST', path)
}

async function unauthenticated<T>(path: string, body: object) {
  const response = await send(path, 'POST', body, 'application/json')
  if (response.status === 202) {
    await checkResponse(response, 'POST', path)
    return undefined as T
  }
  return readJson<T>(response, 'POST', path)
}

async function listAll<T>(path: string): Promise<T[]> {
  const items: T[] = []
  for (let page = 0; ; page += 1) {
    const result = await request<T[] | { content: T[]; totalPages?: number; page?: { totalPages: number } }>(
      path, 'GET', undefined, { page, size: 100 },
    )
    if (Array.isArray(result)) return result
    items.push(...result.content)
    if (page + 1 >= (result.page?.totalPages ?? result.totalPages ?? 1) || result.content.length === 0) return items
  }
}

const collections = '/collections'
const within = (id: number) => `${collections}/${id}`
const photos = '/user/photos'
const profile = '/users/me'

async function releaseCollectionRelations(collectionId: number) {
  const [cards, groups, shelves, notes, photoList] = await Promise.all([
    listAll<NamedElement>(`${within(collectionId)}/cards`),
    listAll<NamedElement>(`${within(collectionId)}/groups`),
    listAll<NamedElement>(`${within(collectionId)}/shelves`),
    listAll<Note>(`${within(collectionId)}/notes`),
    listAll<Photo>(photos),
  ])
  const cardIds = new Set(cards.map((card) => card.id))
  const groupIds = new Set(groups.map((group) => group.id))
  const elementIds = new Set([...cardIds, ...groupIds, ...shelves.map((shelf) => shelf.id)])

  for (let start = 0; start < photoList.length; start += 8) {
    const batch = await Promise.all(photoList.slice(start, start + 8)
      .map((photo) => request<PhotoDetail>(`${photos}/${photo.id}`)))
    for (const photo of batch) {
      if (photo.cardId != null && cardIds.has(photo.cardId)) {
        await request<unknown>(`${within(collectionId)}/cards/${photo.cardId}/photos/${photo.id}`, 'DELETE')
      }
      if (photo.groupId != null && groupIds.has(photo.groupId)) {
        await request<unknown>(`${within(collectionId)}/groups/${photo.groupId}/photos`, 'DELETE')
      }
    }
  }

  for (const note of notes) {
    const detail = await request<Note>(`${within(collectionId)}/notes/${note.id}`)
    for (const element of detail.elements ?? []) {
      if (elementIds.has(element.id)) {
        await request<unknown>(`${within(collectionId)}/notes/${note.id}/elements/${element.id}`, 'DELETE')
      }
    }
  }
}

export const api = {
  login: (login: string, password: string) => authenticate('/auth/login', { login, password }),
  register: (body: Registration) => unauthenticated<void>('/auth/register', body),
  confirmRegistration: (email: string, code: string) =>
    unauthenticated<AuthTokens>(registrationConfirmationPath, { email, code }),
  resendRegistrationCode: (email: string) =>
    unauthenticated<void>(registrationResendPath, { email }),
  profile: () => request<UserProfile>(profile),
  updateProfile: (body: Partial<Registration>) => request<ProfileFields & { id: number }>(profile, 'PATCH', body),
  deleteProfile: async () => {
    const ownedCollections = await listAll<Collection>(collections)
    for (const collection of ownedCollections) {
      await api.deleteCollection(collection.id)
    }

    const userPhotos = await listAll<Photo>(photos)
    const currentProfile = await api.profile()
    if (currentProfile.profileImage) {
      await api.avatar(currentProfile.profileImage.id, 'DELETE')
    }
    for (const photo of userPhotos) {
      await api.deletePhoto(photo.id)
    }

    return request<unknown>(profile, 'DELETE')
  },
  avatar: (photoId: number, method: 'POST' | 'DELETE') => request<Photo>(`${profile}/avatar/${photoId}`, method),
  collections: () => listAll<Collection>(collections),
  collection: (id: number) => request<CollectionDetail>(within(id)),
  saveCollection: (body: { name: string; description: string }, id?: number) =>
    request<CollectionDetail>(id == null ? collections : within(id), id == null ? 'POST' : 'PATCH', body),
  deleteCollection: async (id: number) => {
    await releaseCollectionRelations(id)
    return request<Collection>(within(id), 'DELETE')
  },
  cards: (id: number) => listAll<NamedElement>(`${within(id)}/cards`),
  groups: (id: number) => listAll<NamedElement>(`${within(id)}/groups`),
  shelves: (id: number) => listAll<NamedElement>(`${within(id)}/shelves`),
  notes: (id: number) => listAll<Note>(`${within(id)}/notes`),
  note: (id: number, noteId: number) => request<Note>(`${within(id)}/notes/${noteId}`),
  detail: <K extends Kind>(id: number, kind: K, element: number) =>
    request<ElementDetails[K]>(`${within(id)}/${kind}/${element}`),
  save: (id: number, kind: Kind, body: ElementInput, element?: number) =>
    request<{ id: number }>(
      `${within(id)}/${kind}${element == null ? '' : '/' + element}`,
      element == null ? 'POST' : 'PATCH',
      body,
    ),
  delete: (id: number, kind: Kind, element: number) =>
    request<unknown>(`${within(id)}/${kind}/${element}`, 'DELETE'),
  photos: () => listAll<Photo>(photos),
  photo: (photoId: number) => request<PhotoDetail>(`${photos}/${photoId}`),
  photoContent: async (photoId: number, signal: AbortSignal) => {
    const path = `${photos}/${photoId}/content`
    const response = await authorized(path, 'GET', undefined, 'image/*', signal)
    return (await checkResponse(response, 'GET', path)).blob()
  },
  uploadPhoto: (file: File) => {
    const form = new FormData()
    form.set('file', file)
    return request<Photo>(`${photos}/upload`, 'POST', form)
  },
  deletePhoto: (photoId: number) => request<Photo>(`${photos}/${photoId}`, 'DELETE'),
  cardPhoto: (id: number, card: number, method: 'POST' | 'PUT' | 'DELETE', photoId: number, position?: number) =>
    request<Photo>(`${within(id)}/cards/${card}/photos/${photoId}`, method, undefined,
      position == null ? undefined : { position }),
  groupPhoto: (id: number, group: number, photoId?: number) =>
    request<Photo>(`${within(id)}/groups/${group}/photos${photoId == null ? '' : '/' + photoId}`, photoId == null ? 'DELETE' : 'POST'),
  groupCard: (id: number, group: number, method: 'POST' | 'PUT' | 'DELETE', card: number, position?: number) =>
    request<NamedElement>(`${within(id)}/groups/${group}/cards/${card}`, method, undefined,
      position == null ? undefined : { position }),
  noteElement: (id: number, note: number, method: 'POST' | 'DELETE', element: number) =>
    request<unknown>(`${within(id)}/notes/${note}/elements/${element}`, method),
}
