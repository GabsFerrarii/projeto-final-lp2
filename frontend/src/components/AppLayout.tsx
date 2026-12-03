import type { ReactNode } from 'react'
import AppLink from '../routing/AppLink'
import { useAuth } from '../services/AuthContext'
import { navigate } from '../routing/navigate'
import { errorMessage, notify } from '../services/notifications'

const navigation = [
  { to: '/espacos', label: 'Espaços' },
  { to: '/reservas', label: 'Reservas' },
  { to: '/perfil', label: 'Perfil' },
]

type AppLayoutProps = {
  title: string
  children: ReactNode
}

function AppLayout({ title, children }: AppLayoutProps) {
  const pathname = window.location.pathname
  const { usuario, sair } = useAuth()
  const login = pathname === '/login'
  const admin = pathname.startsWith('/admin/') && usuario?.permissao === 'ADMINISTRADOR'
  const adminArea =
    pathname.includes('/admin/reservas') || pathname.includes('/admin/bloqueios')
      ? 'revisoes'
      : pathname.includes('/admin/usuarios') || pathname.includes('/admin/bolsas')
        ? 'pessoas'
        : 'espacos'
  const current = pathname.startsWith('/reservas')
    ? '/reservas'
    : pathname.startsWith('/perfil')
      ? '/perfil'
      : pathname === '/' || pathname.startsWith('/espacos/')
        ? '/espacos'
        : pathname
  const context = admin
    ? 'Administração'
    : pathname.startsWith('/perfil')
      ? 'Conta'
      : pathname.startsWith('/reservas')
        ? 'Reservas'
        : 'Espaços'

  async function encerrarSessao() {
    try {
      await sair()
      notify.info('Sessão encerrada.')
      navigate('/login')
    } catch (error) {
      notify.error(errorMessage(error, 'Não foi possível encerrar a sessão.'))
    }
  }

  if (login) {
    return (
      <div className="login-shell">
        <a className="skip-link" href="#main-content">
          Ir para o conteúdo
        </a>
        <header className="login-masthead">
          <AppLink
            className="brand-lockup"
            to="/login"
            aria-label="Sistema de reserva de espaços universitários"
          >
            <span className="brand-mark" aria-hidden="true">
              <i />
              <i />
              <i />
              <i />
            </span>
            <span>
              <strong>Reserva UFRN</strong>
              <small>Espaços universitários</small>
            </span>
          </AppLink>
        </header>
        <main className="login-main" id="main-content">
          {children}
        </main>
        <footer className="login-footer">Universidade Federal do Rio Grande do Norte</footer>
      </div>
    )
  }

  return (
    <div className="app-shell">
      <a className="skip-link" href="#main-content">
        Ir para o conteúdo
      </a>
      <header className="side-rail">
        <AppLink className="brand-lockup" to="/espacos" aria-label="Início: Reserva UFRN">
          <span className="brand-mark" aria-hidden="true">
            <i />
            <i />
            <i />
            <i />
          </span>
          <span>
            <strong>Reserva UFRN</strong>
            <small>Espaços universitários</small>
          </span>
        </AppLink>
        <div className="rail-divider" />
        <nav className="primary-nav" aria-label="Navegação principal">
          <span className="nav-caption">Espaços e reservas</span>
          {navigation.map(({ to, label }, index) => (
            <AppLink
              className="nav-link"
              key={to}
              to={to}
              aria-current={current === to ? 'page' : undefined}
            >
              <span className={`nav-symbol nav-symbol-${index + 1}`} aria-hidden="true" />
              {label}
            </AppLink>
          ))}
          {usuario?.permissao === 'ADMINISTRADOR' && (
            <>
              <span className="nav-caption nav-caption-spaced">Gestão</span>
              <AppLink
                className="nav-link"
                to="/admin/reservas"
                aria-current={admin ? 'page' : undefined}
              >
                <span className="nav-symbol nav-symbol-admin" aria-hidden="true" />
                Administração
              </AppLink>
            </>
          )}
          {usuario && (
            <button className="nav-link nav-logout-mobile" onClick={() => void encerrarSessao()}>
              Sair
            </button>
          )}
        </nav>
        <div className="rail-bottom">
          {usuario && (
            <div className="rail-user">
              <span className="user-monogram">{usuario.nome.slice(0, 1)}</span>
              <span>
                <strong>{usuario.nome}</strong>
                <small>
                  {usuario.permissao === 'ADMINISTRADOR' ? 'Administrador' : 'Usuário padrão'}
                </small>
              </span>
            </div>
          )}
          <button className="rail-logout" onClick={() => void encerrarSessao()}>
            Encerrar sessão
          </button>
        </div>
      </header>
      <div className="app-workspace">
        <header className="workspace-topbar">
          <span className="topbar-context">
            Reserva UFRN <span>/</span> {context}
          </span>
        </header>
        <main className="main-content" id="main-content">
          <div className="page-heading">
            <div>
              <h1 className="page-title" id="page-title">
                {title}
              </h1>
            </div>
            {admin && <span className="admin-indicator">Área administrativa</span>}
          </div>
          {admin && (
            <>
              <nav className="admin-tabs" aria-label="Áreas administrativas">
                {[
                  ['/admin/reservas', 'Revisões'],
                  ['/admin/espacos', 'Espaços'],
                  ['/admin/usuarios', 'Pessoas'],
                ].map(([to, label], index) => {
                  const active = ['revisoes', 'espacos', 'pessoas'][index] === adminArea
                  return (
                    <AppLink key={to} to={to} aria-current={active ? 'page' : undefined}>
                      {label}
                    </AppLink>
                  )
                })}
              </nav>
              {adminArea !== 'espacos' && (
                <nav
                  className="admin-subtabs"
                  aria-label={adminArea === 'revisoes' ? 'Tipos de revisão' : 'Gestão de pessoas'}
                >
                  {(adminArea === 'revisoes'
                    ? [
                        ['/admin/reservas', 'Reservas pendentes'],
                        ['/admin/bloqueios', 'Pedidos de desbloqueio'],
                      ]
                    : [
                        ['/admin/usuarios', 'Contas e vínculos'],
                        ['/admin/bolsas', 'Bolsas'],
                      ]
                  ).map(([to, label]) => (
                    <AppLink key={to} to={to} aria-current={pathname === to ? 'page' : undefined}>
                      {label}
                    </AppLink>
                  ))}
                </nav>
              )}
            </>
          )}
          <div className="page-content">{children}</div>
        </main>
        <footer className="workspace-footer">
          <span>UFRN · Sistema de Reserva de Espaços</span>
          <span>Projeto em desenvolvimento</span>
        </footer>
      </div>
    </div>
  )
}

export default AppLayout
