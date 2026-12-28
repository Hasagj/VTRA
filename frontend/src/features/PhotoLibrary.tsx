import { useEffect, useRef, useState } from 'react'
import { ChevronLeft, ChevronRight } from 'lucide-react'
import { ActionDialog, ErrorMessage, formData } from '../components/Common'
import { api } from '../lib/api'
import { useLoad } from '../lib/state'
import type { Run } from '../lib/state'
import type { Photo } from '../types/api'

export const photoName = (photo: Photo) => photo.path.split(/[\\/]/).pop() || `Фото №${photo.id}`

export function PhotoPreview({ photo, alt = 'Фотография' }: {
  photo: Photo; alt?: string
}) {
  return <PhotoImage key={photo.id} id={photo.id} alt={alt} />
}

function PhotoImage({ id, alt }: { id: number; alt: string }) {
  const placeholder = useRef<HTMLSpanElement>(null)
  const [url, setUrl] = useState<string>()
  const [failed, setFailed] = useState(false)
  useEffect(() => {
    const controller = new AbortController()
    let objectUrl: string | undefined
    function load() {
      void api.photoContent(id, controller.signal).then((blob) => {
        if (controller.signal.aborted) return
        objectUrl = URL.createObjectURL(blob)
        setUrl(objectUrl)
      }).catch(() => {
        if (!controller.signal.aborted) setFailed(true)
      })
    }
    const node = placeholder.current
    const observer = node && typeof IntersectionObserver !== 'undefined' ? new IntersectionObserver(([entry]) => {
      if (entry.isIntersecting) {
        observer?.disconnect()
        load()
      }
    }, { rootMargin: '160px' }) : undefined
    if (observer && node) observer.observe(node)
    else load()
    return () => {
      observer?.disconnect()
      controller.abort()
      if (objectUrl) URL.revokeObjectURL(objectUrl)
    }
  }, [id])

  return failed
    ? <span className="muted photo-unavailable">Фото недоступно</span>
    : url ? <img className="photo-preview" src={url} alt={alt} draggable={false} onError={() => setFailed(true)} />
      : <span ref={placeholder} className="muted photo-unavailable">Загрузка фото…</span>
}

export function ElementPhotos({ photos, name, select }: {
  photos: Photo[]; name: string; select?: () => void
}) {
  const [photoId, setPhotoId] = useState(photos[0].id)
  const index = Math.max(0, photos.findIndex((photo) => photo.id === photoId))
  const photo = photos[index]
  const multiple = photos.length > 1
  function step(direction: number) {
    setPhotoId(photos[(index + direction + photos.length) % photos.length].id)
  }
  const image = <PhotoPreview photo={photo} alt={name} />
  return <div className="element-photo-frame">
    {select ? <button className="element-photo-select" type="button" aria-label={`Выбрать «${name}»`} onClick={select}>
      {image}
    </button> : <div className="element-photo-select">{image}</div>}
    {multiple && <div className="photo-pages">
      <button type="button" aria-label="Предыдущее фото" onClick={() => step(-1)}><ChevronLeft /></button>
      <span aria-live="polite">{index + 1} / {photos.length}</span>
      <button type="button" aria-label="Следующее фото" onClick={() => step(1)}><ChevronRight /></button>
    </div>}
  </div>
}

export function PhotoUpload({ busy, upload, label = 'Загрузить фото' }: {
  busy: boolean; upload: (file: File) => Promise<void>; label?: string
}) {
  const [error, setError] = useState('')
  return <form className="stack" onSubmit={(event) => {
    const file = formData(event).get('file')
    if (!(file instanceof File) || !file.size) {
      setError('Выберите непустой файл')
      return
    }
    if (file.size > 10 * 1024 * 1024) {
      setError('Максимальный размер файла — 10 МБ')
      return
    }
    setError('')
    void upload(file)
  }}>
    <label>Файл фотографии
      <input name="file" type="file" accept="image/jpeg,image/png,image/webp,.jpg,.jpeg,.png,.webp" required disabled={busy} />
    </label>
    <ErrorMessage message={error} />
    <button disabled={busy}>{label}</button>
  </form>
}

function PhotoInfo({ photo, version }: { photo: Photo; version: number }) {
  const result = useLoad(() => api.photo(photo.id), version, photo.id)
  return <div>
    <PhotoPreview photo={photo} />
    <ErrorMessage message={result.error} />
    {result.data && <p className="muted">Карточка: {result.data.cardId ?? '—'} · Группа: {result.data.groupId ?? '—'}</p>}
  </div>
}

export function PhotoLibrary({ run, busy, version }: {
  run: Run; busy: boolean; version: number
}) {
  const result = useLoad(api.photos, version)
  const profile = useLoad(api.profile, version)
  const [selected, setSelected] = useState<number>()
  const [deleting, setDeleting] = useState<Photo>()
  const [uploadVersion, setUploadVersion] = useState(0)
  return <>
    <PhotoUpload key={uploadVersion} busy={busy} upload={(file) => run(async () => {
      const photo = await api.uploadPhoto(file)
      setSelected(photo.id)
      setUploadVersion((value) => value + 1)
    })} />
    <ErrorMessage message={result.error} />
    {result.loading && <p className="muted" role="status">Загрузка списка фото…</p>}
    {result.data?.length === 0 && <p className="muted">Фотографий пока нет</p>}
    <ul className="item-list">
      {result.data?.map((photo) => <li key={photo.id}>
        <button className="path" type="button" aria-expanded={photo.id === selected}
          onClick={() => setSelected(photo.id === selected ? undefined : photo.id)}>{photoName(photo)}</button>
        {photo.id === selected && <div className="stack">
          <PhotoInfo photo={photo} version={version} />
          <button className="danger" disabled={busy} onClick={() => setDeleting(photo)}>Удалить фото</button>
        </div>}
      </li>)}
    </ul>
    {deleting && <ActionDialog title="Удалить фото?" onDismiss={() => setDeleting(undefined)}
      onConfirm={() => {
        const { id } = deleting
        setDeleting(undefined)
        void run(async () => {
          if (profile.data?.profileImage?.id === id) {
            await api.avatar(id, 'DELETE')
          }
          await api.deletePhoto(id)
          setSelected(undefined)
        })
      }}>
      «{photoName(deleting)}» будет удалено из библиотеки.
    </ActionDialog>}
  </>
}
