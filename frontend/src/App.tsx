import AppLayout from './components/AppLayout'
import { useEffect } from 'react'
import usePathname from './routing/usePathname'
import { navigate } from './routing/navigate'
import { useAuth } from './services/AuthContext'
import AdminNavigation from './components/AdminNavigation'
import AdminReservasPage from './pages/AdminReservasPage'
import AdminEspacosPage from './pages/AdminEspacosPage'
import AdminUsuariosPage from './pages/AdminUsuariosPage'
import AdminBolsasPage from './pages/AdminBolsasPage'
import AdminBloqueiosPage from './pages/AdminBloqueiosPage'
import EspacoDetalhePage from './pages/EspacoDetalhePage'
import EspacosPage from './pages/EspacosPage'
import LoginPage from './pages/LoginPage'
import MinhasReservasPage from './pages/MinhasReservasPage'
import NovaReservaPage from './pages/NovaReservaPage'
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
  if (carregando) return <div className="loading-page">Carregando sessão...</div>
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
        ? { title: 'Espaços', content: <EspacosPage /> }
        : pathname.startsWith('/espacos/')
          ? {
              title: 'Detalhes do espaço',
              content: <EspacoDetalhePage id={pathname.slice('/espacos/'.length)} />,
            }
          : pathname === '/reservas/nova'
            ? { title: 'Nova reserva', content: <NovaReservaPage /> }
            : pathname === '/reservas/minhas' || pathname === '/reservas'
              ? { title: 'Minhas reservas', content: <MinhasReservasPage /> }
              : pathname === '/perfil'
                ? { title: 'Meu perfil', content: <PerfilPage /> }
                : pathname === '/admin/reservas'
                  ? { title: 'Reservas', content: <AdminReservasPage /> }
                  : pathname === '/admin/espacos'
                    ? { title: 'Espaços', content: <AdminEspacosPage /> }
                    : pathname === '/admin/usuarios'
                      ? { title: 'Usuários', content: <AdminUsuariosPage /> }
                      : pathname === '/admin/bolsas'
                        ? { title: 'Bolsas', content: <AdminBolsasPage /> }
                        : pathname === '/admin/bloqueios'
                          ? { title: 'Bloqueios', content: <AdminBloqueiosPage /> }
                          : { title: 'Página não encontrada', content: <NotFoundPage /> }
  return (
    <AppLayout title={page.title}>
      {pathname.startsWith('/admin/') && usuario?.permissao === 'ADMINISTRADOR' ? (
        <AdminNavigation path={pathname}>{page.content}</AdminNavigation>
      ) : (
        page.content
      )}
    </AppLayout>
  )
}

export default App
