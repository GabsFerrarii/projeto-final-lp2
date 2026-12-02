import type { ReactNode } from 'react'
import ApiStatus from './ApiStatus'
import AppLink from '../routing/AppLink'

const navigation = [
  { to: '/espacos', label: 'Espaços' },
  { to: '/reservas/nova', label: 'Nova reserva' },
  { to: '/reservas', label: 'Minhas reservas' },
  { to: '/admin', label: 'Administração' },
  { to: '/login', label: 'Login' },
]

type AppLayoutProps = {
  title: string
  children: ReactNode
}

function AppLayout({ title, children }: AppLayoutProps) {
  const pathname = window.location.pathname

  return (
    <div className="site-shell">
      <a className="skip-link" href="#main-content">Ir para o conteúdo</a>
      <header className="site-header">
        <div className="header-inner">
          <AppLink className="site-brand" to="/espacos">
            <span>Sistema de Reserva de Espaços Universitários</span>
          </AppLink>
          <nav className="site-nav" aria-label="Navegação principal">
            {navigation.map(({ to, label }) => (
              <AppLink
                key={to}
                className="nav-link"
                to={to}
                aria-current={pathname === to || (pathname === '/' && to === '/espacos') ? 'page' : undefined}
              >
                {label}
              </AppLink>
            ))}
          </nav>
        </div>
      </header>
      <main className="main-content" id="main-content">
        <h1 className="page-title" id="page-title">{title}</h1>
        {children}
      </main>
      <footer className="site-footer">
        <div className="footer-inner">
          <span>UFRN - Projeto em desenvolvimento</span>
          <ApiStatus />
        </div>
      </footer>
    </div>
  )
}

export default AppLayout
