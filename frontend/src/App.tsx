import AppLayout from './components/AppLayout'
import { useEffect } from 'react'
import usePathname from './routing/usePathname'
import { navigate } from './routing/navigate'
import { useAuth } from './services/AuthContext'
import AdminReservasPage from './pages/AdminReservasPage'
import AdminEspacosPage from './pages/AdminEspacosPage'
import AdminUsuariosPage from './pages/AdminUsuariosPage'
import AdminBolsasPage from './pages/AdminBolsasPage'
import AdminBloqueiosPage from './pages/AdminBloqueiosPage'
import EspacoDetalhePage from './pages/EspacoDetalhePage'
import EspacosPage from './pages/EspacosPage'
import LoginPage from './pages/LoginPage'
import ReservasPage from './pages/ReservasPage'
import PerfilPage from './pages/PerfilPage'
import NotFoundPage from './pages/NotFoundPage'
import './App.css'

function Redirect({ to }: { to: string }) {
  useEffect(() => {
    navigate(to)
  }, [to])
  return null
}

function App() {
  const pathname = usePathname()
  const { usuario, carregando } = useAuth()
  if (carregando)
    return (
      <div className="loading-page" role="status" aria-label="Carregando sessão">
        <div className="session-skeleton">
          <span />
          <span />
          <span />
        </div>
      </div>
    )
  if (pathname === '/admin') return <Redirect to="/admin/reservas" />
  const publica = pathname === '/login'
  if (!usuario && !publica) return <Redirect to="/login" />
  if (usuario && publica) return <Redirect to="/espacos" />
  if (pathname.startsWith('/admin/') && usuario?.permissao !== 'ADMINISTRADOR') {
    return <Redirect to="/espacos" />
  }
  const page =
    pathname === '/login'
      ? { title: 'Login', content: <LoginPage /> }
      : pathname === '/' || pathname === '/espacos'
        ? { title: 'Espaços para aprender.', content: <EspacosPage /> }
        : pathname.startsWith('/espacos/')
          ? {
              title: 'Detalhes do espaço',
              content: <EspacoDetalhePage id={pathname.slice('/espacos/'.length)} />,
            }
          : ['/reservas', '/reservas/nova', '/reservas/minhas'].includes(pathname)
            ? { title: 'Reservas', content: <ReservasPage /> }
            : ['/perfil', '/perfil/vinculos', '/perfil/bloqueios'].includes(pathname)
              ? {
                  title:
                    pathname === '/perfil/vinculos'
                      ? 'Vínculos acadêmicos'
                      : pathname === '/perfil/bloqueios'
                        ? 'Bloqueios e pedidos'
                        : 'Minha conta',
                  content: <PerfilPage />,
                }
              : pathname === '/admin/reservas'
                ? { title: 'Revisar reservas', content: <AdminReservasPage /> }
                : pathname === '/admin/espacos'
                  ? { title: 'Gestão de espaços', content: <AdminEspacosPage /> }
                  : pathname === '/admin/usuarios'
                    ? { title: 'Pessoas e vínculos', content: <AdminUsuariosPage /> }
                    : pathname === '/admin/bolsas'
                      ? { title: 'Bolsas de laboratório', content: <AdminBolsasPage /> }
                      : pathname === '/admin/bloqueios'
                        ? { title: 'Pedidos de desbloqueio', content: <AdminBloqueiosPage /> }
                        : { title: 'Página não encontrada', content: <NotFoundPage /> }
  return <AppLayout title={page.title}>{page.content}</AppLayout>
}

export default App
