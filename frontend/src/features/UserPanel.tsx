import { useEffect } from 'react'
import { FolderOpen, Smile, X } from 'lucide-react'
import type { UserPage } from '../app/App'
import type { Photo } from '../types/api'
import { PhotoPreview } from './PhotoLibrary'
export function UserPanel({ page, setPage, profileImage, displayName, close }: {
  page: UserPage | null
  setPage: (value: UserPage) => void
  profileImage?: Photo | null
  displayName?: string
  close: () => void
}) {
  useEffect(() => {
    function onKeyDown(event: KeyboardEvent) {
      if (event.key === 'Escape') close()
    }
    window.addEventListener('keydown', onKeyDown)
    return () => window.removeEventListener('keydown', onKeyDown)
  }, [close])

  return <>
    <button className="panel-scrim" aria-label="Закрыть меню пользователя" onClick={close} />
    <aside id="user-panel" className="side-panel user-panel" aria-label="Меню пользователя">
      <div className="user-panel-head">
        <span className="user-mark"><UserPanelAvatar photo={profileImage} /><span>{displayName || 'Профиль'}</span></span>
        <button className="icon-button" aria-label="Закрыть меню пользователя" onClick={close}><X /></button>
      </div>
      <nav className="user-navigation" aria-label="Профиль пользователя">
        <button className="user-nav-row" aria-current={page === 'profile' ? 'page' : undefined}
          onClick={() => setPage('profile')}><UserPanelAvatar photo={profileImage} />Профиль</button>
        <button className="user-nav-row" aria-current={page === 'collections' ? 'page' : undefined}
          onClick={() => setPage('collections')}><FolderOpen />Коллекции</button>
      </nav>
    </aside>
  </>
}

function UserPanelAvatar({ photo }: { photo?: Photo | null }) {
  return photo
    ? <PhotoPreview photo={photo} alt="Аватар пользователя" />
    : <Smile aria-hidden="true" />
}
