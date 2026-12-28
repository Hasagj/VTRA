import { ArrowRight, Expand, Images, Layers3, Link2, Move3d, NotebookPen } from 'lucide-react'

export function LandingPage({ onLogin, onRegister }: { onLogin: () => void; onRegister: () => void }) {
  return <main className="landing-page">
    <nav className="landing-nav" aria-label="Основная навигация">
      <a className="brand-lockup" href="#top" aria-label="VTRA">
        <span className="brand-mark"><img src="/vtra-icon.png" alt="" /></span>
        <span>VTRA</span>
      </a>
      <div className="landing-links">
        <a href="#capabilities">Возможности</a>
        <a href="#elements">Элементы</a>
        <a href="#concept">Концепция</a>
      </div>
      <div className="landing-actions">
        <button type="button" className="landing-login" onClick={onLogin}>Войти</button>
        <button type="button" className="landing-primary" onClick={onRegister}>Создать аккаунт <ArrowRight /></button>
      </div>
    </nav>

    <section className="landing-hero" id="top">
      <div className="hero-copy">
        <p className="eyebrow"><span /> Личное пространство коллекционера</p>
        <h1>Превратите свою коллекцию в <em>цифровую выставку</em></h1>
        <p className="hero-lede">Собирайте предметы, выстраивайте собственные маршруты и создавайте экспозиции, которые рассказывают вашу историю.</p>
        <div className="hero-actions">
          <button type="button" className="landing-primary large" onClick={onRegister}>Начать создавать <ArrowRight /></button>
          <button type="button" className="landing-quiet" onClick={onLogin}>У меня уже есть аккаунт</button>
        </div>
      </div>
      <ExhibitionPreview />
    </section>

    <section className="landing-capabilities" id="capabilities">
      <div className="section-intro"><p className="eyebrow"><span /> Возможности</p><h2>Собирайте выставку<br /><em>своими правилами</em></h2></div>
      <div className="capability-grid">
        <article className="capability capability-lavender"><span className="capability-icon"><Layers3 /></span><h3>Стройте коллекции</h3><p>Создавайте отдельные пространства для разных историй и интересов.</p></article>
        <article className="capability capability-peach"><span className="capability-icon"><Images /></span><h3>Показывайте предметы</h3><p>Карточки с фотографиями, описаниями и выразительной композицией.</p></article>
        <article className="capability capability-mint"><span className="capability-icon"><Move3d /></span><h3>Организуйте свободно</h3><p>Группы, полки и заметки помогают собрать свой маршрут по экспозиции.</p></article>
        <article className="capability capability-blue"><span className="capability-icon"><NotebookPen /></span><h3>Добавляйте контекст</h3><p>Связывайте заметки с элементами и оставляйте пояснения для будущего просмотра.</p></article>
        <article className="capability capability-paper"><span className="capability-icon"><Images /></span><h3>Храните фотографии</h3><p>Одна библиотека для изображений предметов, групп и профиля пользователя.</p></article>
        <article className="capability capability-lilac"><span className="capability-icon"><Expand /></span><h3>Открывайте выставку</h3><p>Переходите в полноэкранный режим и рассматривайте коллекцию как презентацию.</p></article>
        <article className="capability capability-sky"><span className="capability-icon"><Link2 /></span><h3>Создавайте связи</h3><p>Связывайте заметки с предметами, чтобы сохранять важный контекст рядом.</p></article>
      </div>
    </section>

    <section className="landing-elements" id="elements">
      <div className="section-intro">
        <p className="eyebrow"><span /> Элементы коллекции</p>
        <h2>Каждый объект<br /><em>на своём месте</em></h2>
      </div>
      <div className="elements-grid">
        <article className="element-info element-info-card"><span className="capability-icon"><Images /></span><h3>Карточка</h3><p>Основной элемент коллекции, представляющий отдельный экземпляр. Содержит несколько фотографий, описание и информацию об объекте.</p></article>
        <article className="element-info element-info-group"><span className="capability-icon"><Layers3 /></span><h3>Группа</h3><p>Объединяет карточки по общему признаку. Имеет описание и может содержать одну фотографию, отражающую общий вид экземпляров или их характерную особенность.</p></article>
        <article className="element-info element-info-shelf"><span className="capability-icon"><Move3d /></span><h3>Полка</h3><p>Объединяет карточки, группы и другие полки в более крупные тематические разделы. Имеет собственное описание и позволяет выстраивать многоуровневую структуру коллекции.</p></article>
        <article className="element-info element-info-note"><span className="capability-icon"><NotebookPen /></span><h3>Заметка</h3><p>Связывает несколько элементов коллекции по определённому признаку или контексту. Позволяет фиксировать общую информацию, не изменяя содержимое самих элементов.</p></article>
      </div>
      <div className="free-layout">
        <span className="free-layout-mark"><Move3d /></span>
        <div><p className="eyebrow"><span /> Свободная композиция</p><h3>Перемещайте элементы так, как удобно вам</h3><p>На основном полотне и внутри полок каждый элемент можно свободно расположить, чтобы собрать собственную композицию. Выстраивайте объекты рядом, создавайте дистанцию между ними и меняйте структуру выставки одним движением.</p></div>
      </div>
    </section>

    <section className="landing-concept" id="concept">
      <div className="concept-stage" aria-hidden="true"><div className="concept-board"><span className="concept-stage-label">YOUR EXHIBITION</span><span className="concept-stage-card concept-stage-card-one">01 / OBJECT</span><span className="concept-stage-card concept-stage-card-two">02 / NOTE</span><span className="concept-stage-line" /></div></div>
      <div className="concept-copy"><p className="eyebrow"><span /> Ваше пространство</p><h2>Ни одной коллекции,<br /><em>похожей на другую</em></h2><p>VTRA не предлагает единственного правильного порядка. Вы выбираете, что показать, как связать предметы и куда направить взгляд.</p><button type="button" className="landing-primary" onClick={onRegister}>Создать свою экспозицию <ArrowRight /></button></div>
    </section>

    <section className="landing-cta">
      <p className="eyebrow"><span /> Готовы начать</p><h2>Соберите место,<br /><em>к которому захочется вернуться</em></h2><button type="button" className="landing-primary large" onClick={onRegister}>Создать аккаунт <ArrowRight /></button>
    </section>

    <footer className="landing-footer"><span className="brand-lockup small"><span className="brand-mark"><img src="/vtra-icon.png" alt="" /></span><span>VTRA</span></span><span>Персональные цифровые выставки</span><span>© 2026</span></footer>
  </main>
}

function ExhibitionPreview() {
  return <div className="exhibition-preview" aria-label="Пример цифровой выставки">
    <div className="preview-note">My small<br /><strong>archive</strong><br /><span>12 objects</span></div>
    <div className="preview-shelf"><span className="shelf-label">01 / OBJECTS</span><div className="preview-card card-one"><span>01</span><strong>Metal<br />forms</strong></div><div className="preview-card card-two"><span>02</span><strong>Found<br />fragments</strong></div></div>
    <div className="preview-object" /><div className="preview-caption">A COLLECTION<br /><em>IN MOTION</em></div>
  </div>
}
