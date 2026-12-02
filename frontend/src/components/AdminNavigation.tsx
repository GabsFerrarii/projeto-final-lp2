import type { ReactNode } from 'react'
import AppLink from '../routing/AppLink'

const modulos = [
  ['/admin/reservas', 'Reservas'],
  ['/admin/espacos', 'Espaços'],
  ['/admin/usuarios', 'Usuários'],
  ['/admin/bolsas', 'Bolsas'],
  ['/admin/bloqueios', 'Bloqueios'],
] as const

export default function AdminNavigation({ path, children }: { path: string; children: ReactNode }) {
  return (
    <div className="admin-layout">
      <nav className="admin-menu" aria-label="Módulos administrativos">
        {modulos.map(([to, label]) => (
          <AppLink key={to} to={to} aria-current={path === to ? 'page' : undefined}>
            {label}
          </AppLink>
        ))}
      </nav>
      <div className="admin-content">{children}</div>
    </div>
  )
}
