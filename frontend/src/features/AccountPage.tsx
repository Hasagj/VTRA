import { useState } from 'react'
import { Eye, EyeOff } from 'lucide-react'
import { ActionDialog, ErrorMessage, formData, text } from '../components/Common'
import { api } from '../lib/api'
import { setSession } from '../lib/session'
import { useActions, useLoad } from '../lib/state'
import type { UserProfile } from '../types/api'
import { photoName, PhotoPreview, PhotoUpload } from './PhotoLibrary'

const usernamePattern = '[a-zA-Z0-9](?!.*__)[a-zA-Z0-9_]*[a-zA-Z0-9]'
const passwordPattern = '^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)\\S+$'
const passwordHint = 'От 8 до 72 символов, без пробелов. Нужны строчная и заглавная латинские буквы и цифра.'

export function AuthPage({ initialRegistering = false, onBack, onRegistered }: { initialRegistering?: boolean; onBack?: () => void; onRegistered: (email: string) => void }) {
  const [registering, setRegistering] = useState(initialRegistering)
  return <main className="account-page auth-page">
    <div className="auth-layout">
      <aside className="auth-identity" aria-label="О VTRA">
        <div className="brand-lockup auth-brand" aria-label="VTRA">
          <span className="brand-mark"><img src="/vtra-icon.png" alt="" /></span>
          <span>VTRA</span>
        </div>
        <h2>Ваша коллекция<br /><em>становится выставкой</em></h2>
        <p>Собирайте предметы, связывайте истории и создавайте собственное цифровое пространство.</p>
        <div className="auth-art" aria-hidden="true"><span className="auth-art-card auth-art-card-one" /><span className="auth-art-card auth-art-card-two" /><span className="auth-art-object" /></div>
      </aside>
      <section className="account-card" aria-labelledby="auth-title">
        {onBack && <button type="button" className="account-back" onClick={onBack}>← На главную</button>}
        <h1 id="auth-title" className="account-title">{registering ? 'Регистрация' : 'Вход'}</h1>
        <AuthForm key={String(registering)} registering={registering} onRegistered={onRegistered}
          switchMode={() => setRegistering((value) => !value)} />
      </section>
    </div>
  </main>
}

function AuthForm({ registering, switchMode, onRegistered }: {
  registering: boolean; switchMode: () => void; onRegistered: (email: string) => void
}) {
  const actions = useActions()
  const [passwordVisible, setPasswordVisible] = useState(false)
  const passwordToggleLabel = passwordVisible ? 'Скрыть пароль' : 'Показать пароль'
  return <div className="account-body stack">
    <form className="stack" onSubmit={(event) => {
      const fields = formData(event)
      void actions.run(async () => {
        const displayName = text(fields, 'displayName').trim()
        if (registering && !displayName) throw new Error('Укажите отображаемое имя')
        if (registering) {
          await api.register({
            username: text(fields, 'username').trim(),
            displayName,
            email: text(fields, 'email').trim(),
            rawPassword: text(fields, 'password'),
          })
          onRegistered(text(fields, 'email').trim())
          return
        }
        const tokens = await api.login(text(fields, 'login').trim(), text(fields, 'password'))
        setSession(tokens)
      })
    }}>
      {registering ? <ProfileFields /> : <label>Имя пользователя или email
        <input name="login" autoComplete="username" required />
      </label>}
      <div className="password-field">
        <label htmlFor="auth-password">Пароль</label>
        <div className="password-input">
          <input id="auth-password" name="password" type={passwordVisible ? 'text' : 'password'} required
            autoComplete={registering ? 'new-password' : 'current-password'}
            minLength={registering ? 8 : undefined} maxLength={registering ? 72 : undefined}
            pattern={registering ? passwordPattern : undefined} aria-describedby={registering ? 'auth-password-hint' : undefined} />
          <button className="password-toggle" type="button" aria-label={passwordToggleLabel}
            title={passwordToggleLabel} aria-controls="auth-password"
            onClick={() => setPasswordVisible((visible) => !visible)}>
            {passwordVisible ? <EyeOff aria-hidden="true" /> : <Eye aria-hidden="true" />}
          </button>
        </div>
      </div>
      {registering && <p className="muted" id="auth-password-hint">{passwordHint}</p>}
      <ErrorMessage message={actions.error} />
      <button className="primary" disabled={actions.busy}>{actions.busy ? 'Отправляем…' : registering ? 'Создать аккаунт' : 'Войти'}</button>
    </form>
    <button type="button" disabled={actions.busy} onClick={switchMode}>
      {registering ? 'Уже есть аккаунт? Войти' : 'Зарегистрироваться'}
    </button>
  </div>
}

export function VerifyRegistrationPage({ email, onBack, onVerified }: {
  email: string; onBack: () => void; onVerified: (tokens: { accessToken: string; refreshToken: string }) => void
}) {
  const actions = useActions()
  const [resent, setResent] = useState('')
  const [resending, setResending] = useState(false)
  return <main className="account-page auth-page verification-page">
    <div className="auth-layout">
      <aside className="auth-identity" aria-label="Подтверждение регистрации">
        <div className="brand-lockup auth-brand" aria-label="VTRA"><span className="brand-mark"><img src="/vtra-icon.png" alt="" /></span><span>VTRA</span></div>
        <h2>Почти готово<br /><em>остался один код</em></h2>
        <p>Подтвердите адрес электронной почты, чтобы открыть своё пространство коллекционера.</p>
        <div className="auth-art verification-art" aria-hidden="true"><span>06</span><small>VTRA / VERIFY</small></div>
      </aside>
      <section className="account-card" aria-labelledby="verification-title">
        <button type="button" className="account-back" onClick={onBack}>← Вернуться к регистрации</button>
        <h1 id="verification-title" className="account-title">Подтверждение почты</h1>
        <div className="account-body stack">
          <p className="verification-copy">Код отправлен на <strong>{email}</strong>. Он действует 15 минут.</p>
          <form className="stack" onSubmit={(event) => {
            const fields = formData(event)
            if (actions.busy) return
            setResending(false)
            setResent('')
            void actions.run(async () => {
              const tokens = await api.confirmRegistration(email, text(fields, 'code').trim())
              onVerified(tokens)
            })
          }}>
            <label>Код подтверждения<input name="code" inputMode="numeric" pattern="[0-9]{6}" maxLength={6} autoComplete="one-time-code" required /></label>
            {!resending && <ErrorMessage message={actions.error} />}
            <button className="primary" disabled={actions.busy}>{actions.busy && !resending ? 'Проверяем…' : 'Подтвердить регистрацию'}</button>
          </form>
          {resent && <p className="muted" role="status">{resent}</p>}
          <button type="button" disabled={actions.busy} onClick={() => {
            setResending(true)
            setResent('')
            void actions.run(async () => { await api.resendRegistrationCode(email); setResent('Новый код отправлен') })
          }}>{actions.busy && resending ? 'Отправляем…' : 'Отправить код повторно'}</button>
          {resending && <ErrorMessage message={actions.error} />}
        </div>
      </section>
    </div>
  </main>
}

function ProfileFields({ profile }: { profile?: UserProfile }) {
  return <>
    <label>Имя пользователя<input name="username" autoComplete="username" required minLength={3} maxLength={30}
      pattern={usernamePattern} defaultValue={profile?.username} aria-describedby="username-hint" /></label>
    <p className="muted" id="username-hint">От 3 до 30 латинских букв, цифр и одиночных подчёркиваний между ними.</p>
    <label>Отображаемое имя<input name="displayName" autoComplete="nickname" required maxLength={30}
      defaultValue={profile?.displayName} /></label>
    <label>Email<input name="email" type="email" autoComplete="email" required defaultValue={profile?.email} /></label>
  </>
}

export function ProfilePage({ signOut, onPhotosChange }: { signOut: () => void; onPhotosChange: () => void }) {
  const actions = useActions()
  const profile = useLoad(api.profile, actions.version)
  const photos = useLoad(api.photos, actions.version)
  const [status, setStatus] = useState('')
  const [confirmAccountDeletion, setConfirmAccountDeletion] = useState(false)
  const [uploadVersion, setUploadVersion] = useState(0)
  const user = profile.data
  const avatar = user?.profileImage
  const choices = photos.data?.filter((photo) => photo.id !== avatar?.id) ?? []

  return <section className="account-page" aria-label="Профиль">
    <div className="profile-page">
      <div className="profile-heading">
        <div className="profile-avatar">
          {avatar ? <PhotoPreview photo={avatar} alt="Аватар" /> : <span aria-hidden="true">{user?.displayName.slice(0, 1).toUpperCase() || '—'}</span>}
        </div>
        <div>
          <h2>{user?.displayName ?? 'Профиль'}</h2>
          {user && <p>@{user.username}</p>}
        </div>
        <button type="button" onClick={signOut} disabled={actions.busy}>Выйти</button>
      </div>
      <ErrorMessage message={actions.error || profile.error} />
      {status && !actions.error && <p role="status">{status}</p>}
      {profile.loading && !user && <p role="status">Загружаем профиль…</p>}
      {profile.error && <button type="button" onClick={actions.refresh}>Повторить загрузку</button>}
      {user && <div className="profile-grid">
        <section className="account-card">
          <h3 className="account-title">Данные аккаунта</h3>
          <form className="account-body stack" key={JSON.stringify([user.username, user.displayName, user.email])} onSubmit={(event) => {
            const fields = formData(event)
            const displayName = text(fields, 'displayName').trim()
            setStatus('')
            void actions.run(async () => {
              if (!displayName) throw new Error('Укажите отображаемое имя')
              await api.updateProfile({
                username: text(fields, 'username').trim(),
                displayName,
                email: text(fields, 'email').trim(),
              })
              setStatus('Данные профиля сохранены')
            })
          }}>
            <ProfileFields profile={user} />
            <button className="primary" disabled={actions.busy}>Сохранить</button>
          </form>
        </section>
        <section className="account-card">
          <h3 className="account-title">Аватар</h3>
          <div className="account-body stack">
            <ErrorMessage message={photos.error} />
            {choices.length > 0 && <form className="stack" onSubmit={(event) => {
              const photoId = Number(formData(event).get('photo'))
              if (!choices.some((photo) => photo.id === photoId)) return
              setStatus('')
              void actions.run(async () => {
                await api.avatar(photoId, 'POST')
                onPhotosChange()
                setStatus('Аватар обновлён')
              })
            }}>
              <label>Фото из библиотеки<select name="photo" defaultValue="" required>
                <option value="" disabled>Выберите фото</option>
                {choices.map((photo) => <option key={photo.id} value={photo.id}>{photoName(photo)}</option>)}
              </select></label>
              <button disabled={actions.busy}>Использовать как аватар</button>
            </form>}
            <PhotoUpload key={uploadVersion} busy={actions.busy} label="Загрузить аватар" upload={(file) => {
              setStatus('')
              return actions.run(async () => {
                const photo = await api.uploadPhoto(file)
                setUploadVersion((value) => value + 1)
                try {
                  await api.avatar(photo.id, 'POST')
                } catch (error) {
                  actions.refresh()
                  throw new Error(`Фото сохранено в библиотеке. Не удалось установить аватар. ${String(error)}`)
                }
                onPhotosChange()
                setStatus('Аватар обновлён')
              })
            }} />
            {avatar && <button type="button" disabled={actions.busy} onClick={() => {
              setStatus('')
              void actions.run(async () => {
                await api.avatar(avatar.id, 'DELETE')
                onPhotosChange()
                setStatus('Аватар снят')
              })
            }}>Снять аватар</button>}
          </div>
        </section>
        <section className="account-card">
          <h3 className="account-title">Пароль</h3>
          <form className="account-body stack" onSubmit={(event) => {
            const form = event.currentTarget
            const rawPassword = text(formData(event), 'password')
            setStatus('')
            void actions.run(async () => {
              await api.updateProfile({ rawPassword })
              form.reset()
              setStatus('Пароль обновлён')
            })
          }}>
            <label>Новый пароль<input name="password" type="password" autoComplete="new-password" required
              minLength={8} maxLength={72} pattern={passwordPattern} aria-describedby="profile-password-hint" /></label>
            <p className="muted" id="profile-password-hint">{passwordHint}</p>
            <button disabled={actions.busy}>Изменить пароль</button>
          </form>
        </section>
        <section className="account-card">
          <h3 className="account-title">Удаление аккаунта</h3>
          <div className="account-body">
            <button className="danger" type="button" disabled={actions.busy}
              onClick={() => setConfirmAccountDeletion(true)}>Удалить аккаунт</button>
          </div>
        </section>
      </div>}
      {confirmAccountDeletion && <ActionDialog title="Удалить аккаунт?"
        onDismiss={() => setConfirmAccountDeletion(false)} onConfirm={() => {
          setConfirmAccountDeletion(false)
          setStatus('')
          void actions.run(async () => { await api.deleteProfile(); signOut() })
        }}>
        Коллекции и фотографии будут удалены вместе с аккаунтом. Это действие нельзя отменить.
      </ActionDialog>}
    </div>
  </section>
}
