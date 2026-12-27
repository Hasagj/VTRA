import type { FormEvent, ReactNode } from 'react'
import { ArrowLeft } from 'lucide-react'
import { clearAuthIssue, useAuthIssue } from '../lib/session'

export function ErrorMessage({ message }: { message: string }) {
  return message && !message.startsWith('AUTH_ERROR:') ? <p className="error" role="alert">{message}</p> : null
}

export function AuthErrorDialog() {
  const message = useAuthIssue()
  if (!message) return null
  return <div className="auth-error-backdrop" role="presentation">
    <section className="auth-error-dialog" role="alertdialog" aria-modal="true" aria-labelledby="auth-error-title">
      <h2 id="auth-error-title">Не удалось выполнить вход</h2>
      <p>{message}</p>
      <button className="primary" type="button" onClick={clearAuthIssue}>Понятно</button>
    </section>
  </div>
}

export function Panel({ title, children, close }: { title: string; children: ReactNode; close: () => void }) {
  return <section className="panel" aria-label={title}>
    <div className="panel-head">
      <button className="icon-button" type="button" onClick={close} aria-label="Назад к управлению коллекцией"><ArrowLeft /></button>
      <h3>{title}</h3>
    </div>
    {children}
  </section>
}

export function formData(event: FormEvent<HTMLFormElement>) {
  event.preventDefault()
  return new FormData(event.currentTarget)
}

export function text(data: FormData, key: string) {
  return String(data.get(key) ?? '')
}
