import { useSyncExternalStore } from 'react'
import type { AuthTokens } from '../types/api'

const storageKey = 'collection-session'

function restore(): AuthTokens | null {
  try {
    const value = JSON.parse(sessionStorage.getItem(storageKey) ?? 'null')
    return typeof value?.accessToken === 'string' && typeof value.refreshToken === 'string' ? value : null
  } catch {
    return null
  }
}

export type Session = AuthTokens & { identity: object }
const restored = restore()
let current: Session | null = restored ? { ...restored, identity: {} } : null
const listeners = new Set<() => void>()
let authIssue = ''
const authListeners = new Set<() => void>()

export const getSession = () => current
export const getAuthIssue = () => authIssue

export function reportAuthIssue(message: string) {
  authIssue = message
  authListeners.forEach((listener) => listener())
}

export function clearAuthIssue() {
  if (!authIssue) return
  authIssue = ''
  authListeners.forEach((listener) => listener())
}

export function setSession(tokens: AuthTokens | null, identity: object = {}) {
  if (tokens) authIssue = ''
  current = tokens ? { ...tokens, identity } : null
  try {
    if (tokens) sessionStorage.setItem(storageKey, JSON.stringify(tokens))
    else sessionStorage.removeItem(storageKey)
  } catch {
    // The in-memory session still works if browser storage is unavailable.
  }
  listeners.forEach((listener) => listener())
}

function subscribe(listener: () => void) {
  listeners.add(listener)
  return () => { listeners.delete(listener) }
}

export const useSession = () => useSyncExternalStore(subscribe, getSession)

export const useAuthIssue = () => useSyncExternalStore((listener) => {
  authListeners.add(listener)
  return () => { authListeners.delete(listener) }
}, getAuthIssue)
