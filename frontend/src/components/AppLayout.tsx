import type { ReactNode } from 'react'
import ApiStatus from './ApiStatus'
import AppLink from '../routing/AppLink'
import { useAuth } from '../services/AuthContext'
import { navigate } from '../routing/navigate'

const navigation = [
  { to: '/espacos', label: 'Espaços' },
  { to: '/reservas/nova', label: 'Nova reserva' },
  { to: '/reservas/minhas', label: 'Minhas reservas' },
  { to: '/perfil', label: 'Meu perfil' },
]

type AppLayoutProps = {
  title: string
  children: ReactNode
}

function AppLayout({ title, children }: AppLayoutProps) {
  const pathname = window.location.pathname
  const { usuario, sair } = useAuth()

  return (
    <div className="site-shell">
      <a className="skip-link" href="#main-content">
        Ir para o conteúdo
      </a>
      <header className="site-header">
        <div className="header-inner">
          <AppLink className="site-brand" to="/espacos">
            <span>Sistema de Reserva de Espaços Universitários</span>
          </AppLink>
          <nav className="site-nav" aria-label="Navegação principal">
            {usuario &&
              navigation.map(({ to, label }) => (
                <AppLink
                  key={to}
                  className="nav-link"
                  to={to}
                  aria-current={
                    pathname === to || (pathname === '/' && to === '/espacos') ? 'page' : undefined
                  }
                >
                  {label}
                </AppLink>
              ))}
            {usuario?.permissao === 'ADMINISTRADOR' && (
              <AppLink className="nav-link" to="/admin/reservas">
                Administração
              </AppLink>
            )}
            {usuario && (
              <button
                className="nav-link nav-button"
                onClick={() => sair().then(() => navigate('/login'))}
              >
                Sair
              </button>
            )}
          </nav>
        </div>
      </header>
      <main className="main-content" id="main-content">
        <h1 className="page-title" id="page-title">
          {title}
        </h1>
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
