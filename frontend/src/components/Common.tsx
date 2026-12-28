import { useEffect, useId, useRef } from 'react'
import type { FormEvent, ReactNode } from 'react'
import { ArrowLeft } from 'lucide-react'
import { clearAuthIssue, useAuthIssue } from '../lib/session'

export function ErrorMessage({ message }: { message: string }) {
  return message && !message.startsWith('AUTH_ERROR:') ? <p className="error" role="alert">{message}</p> : null
}

export function AuthErrorDialog() {
  const message = useAuthIssue()
  if (!message) return null
  return <ActionDialog title="Ошибка авторизации" dismissLabel="Понятно" onDismiss={clearAuthIssue}>
    {message}
  </ActionDialog>
}

export function ActionDialog({ title, children, onDismiss, onConfirm, confirmLabel = 'Удалить', dismissLabel = 'Отмена' }: {
  title: string
  children: ReactNode
  onDismiss: () => void
  onConfirm?: () => void
  confirmLabel?: string
  dismissLabel?: string
}) {
  const dialog = useRef<HTMLDialogElement>(null)
  const dismiss = useRef<HTMLButtonElement>(null)
  const titleId = useId()
  const descriptionId = useId()

  useEffect(() => {
    const node = dialog.current
    if (!node) return
    node.showModal()
    dismiss.current?.focus()
    return () => node.close()
  }, [])

  return <dialog ref={dialog} className="confirm-dialog" role="alertdialog"
    aria-labelledby={titleId} aria-describedby={descriptionId}
    onCancel={(event) => { event.preventDefault(); onDismiss() }}>
    <h2 id={titleId}>{title}</h2>
    <p id={descriptionId}>{children}</p>
    <div className="row">
      <button ref={dismiss} type="button" className={onConfirm ? undefined : 'primary'} onClick={onDismiss}>
        {dismissLabel}
      </button>
      {onConfirm && <button type="button" className="danger" onClick={onConfirm}>{confirmLabel}</button>}
    </div>
  </dialog>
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
