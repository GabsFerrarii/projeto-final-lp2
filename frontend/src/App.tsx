import type { ReactNode } from 'react'
import AppLayout from './components/AppLayout'
import usePathname from './routing/usePathname'
import AdministracaoPage from './pages/AdministracaoPage'
import EspacosPage from './pages/EspacosPage'
import LoginPage from './pages/LoginPage'
import MinhasReservasPage from './pages/MinhasReservasPage'
import NovaReservaPage from './pages/NovaReservaPage'
import NotFoundPage from './pages/NotFoundPage'
import './App.css'

function App() {
  const pathname = usePathname()

  const pages: Record<string, { title: string; content: ReactNode }> = {
    '/': { title: 'Espaços', content: <EspacosPage /> },
    '/espacos': { title: 'Espaços', content: <EspacosPage /> },
    '/login': { title: 'Login', content: <LoginPage /> },
    '/reservas/nova': { title: 'Nova reserva', content: <NovaReservaPage /> },
    '/reservas': { title: 'Minhas reservas', content: <MinhasReservasPage /> },
    '/admin': { title: 'Administração', content: <AdministracaoPage /> },
  }
  const page = pages[pathname] ?? {
    title: 'Página não encontrada',
    content: <NotFoundPage />,
  }

  return <AppLayout title={page.title}>{page.content}</AppLayout>
}

export default App
