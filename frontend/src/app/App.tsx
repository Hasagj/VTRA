import { useState } from 'react'
import { Menu, PanelRight } from 'lucide-react'
import { UserPanel } from '../features/UserPanel'
import { CollectionsPage } from '../features/CollectionsPage'
import { Workspace } from '../features/Workspace'
import { AuthPage, ProfilePage, VerifyRegistrationPage } from '../features/AccountPage'
import { LandingPage } from '../features/LandingPage'
import { setSession, useSession } from '../lib/session'
import { AuthErrorDialog } from '../components/Common'
import { useLoad } from '../lib/state'
import { api } from '../lib/api'
import type { Collection } from '../types/api'

export type UserPage = 'profile' | 'collections'
type AppPage = UserPage | 'workspace'
export type Theme = 'chrome' | 'vectorheart' | 'dorfic' | 'aero'

export function App() {
  const session = useSession()
  return session ? <SignedInApp /> : <SignedOutApp />
}

function SignedOutApp() {
  const [publicPage, setPublicPage] = useState<'landing' | 'login' | 'register' | 'verify'>('landing')
  const [pendingEmail, setPendingEmail] = useState('')
  return <div className="app-shell" data-theme="vectorheart" data-theme-ready>
    {publicPage === 'landing' && <LandingPage onLogin={() => setPublicPage('login')} onRegister={() => setPublicPage('register')} />}
    {publicPage === 'verify' ? <VerifyRegistrationPage email={pendingEmail}
      onBack={() => setPublicPage('register')} onVerified={setSession} />
      : publicPage !== 'landing' && <AuthPage initialRegistering={publicPage === 'register'}
        onBack={() => setPublicPage('landing')}
        onRegistered={(email) => { setPendingEmail(email); setPublicPage('verify') }} />}
    <AuthErrorDialog />
  </div>
}
function SignedInApp() {
  const [collection, setCollection] = useState<Collection>()
  const [userOpen, setUserOpen] = useState(false)
  const [managementOpen, setManagementOpen] = useState(false)
  const [clearSelectionSignal, setClearSelectionSignal] = useState(0)
  const [page, setPage] = useState<AppPage>('profile')
  const [photoRevision, setPhotoRevision] = useState(0)
  const profile = useLoad(api.profile, photoRevision)

  function navigate(value: UserPage) {
    setPage(value)
    setUserOpen(false)
    setManagementOpen(false)
  }

  return <div className="app-shell" data-theme="vectorheart" data-theme-ready>
    <header className="topbar">
      <button className="icon-button user-menu-toggle" aria-label="Меню пользователя"
        aria-expanded={userOpen} aria-controls={userOpen ? 'user-panel' : undefined}
        onClick={() => {
          const opening = !userOpen
          setUserOpen(opening)
          if (opening) {
            setManagementOpen(false)
            setClearSelectionSignal((value) => value + 1)
          }
        }}><Menu aria-hidden="true" /></button>
      <h1>{page === 'workspace' ? collection?.name : page === 'collections' ? 'Коллекции' : 'Профиль'}</h1>
      {collection && page === 'workspace' && <button className="icon-button management-toggle"
        aria-label="Управление коллекцией" aria-expanded={managementOpen}
        aria-controls={managementOpen ? 'collection-panel' : undefined}
        onClick={() => {
          setUserOpen(false)
          setManagementOpen(!managementOpen)
        }}><PanelRight aria-hidden="true" /></button>}
    </header>
    <main className="app-main">
      {page === 'profile' && <ProfilePage signOut={() => setSession(null)} onPhotosChange={() => setPhotoRevision((value) => value + 1)} />}
      {page === 'collections' && <CollectionsPage current={collection}
        choose={(value) => {
          setCollection(value)
          setManagementOpen(false)
          setPage('workspace')
        }}
        onDeleted={(id) => setCollection((value) => value?.id === id ? undefined : value)} />}
      {collection && <div className="collection-screen" hidden={page !== 'workspace'}>
        <Workspace key={collection.id} collectionId={collection.id} managementOpen={managementOpen}
          setManagementOpen={setManagementOpen} clearSelectionSignal={clearSelectionSignal}
          shortcutsEnabled={page === 'workspace' && !userOpen} waterEffects={false} photoRevision={photoRevision} />
      </div>}
      {userOpen && <UserPanel page={page === 'workspace' ? null : page} setPage={navigate}
        profileImage={profile.data?.profileImage} displayName={profile.data?.displayName}
        close={() => setUserOpen(false)} />}
    </main>
    <AuthErrorDialog />
  </div>
}
