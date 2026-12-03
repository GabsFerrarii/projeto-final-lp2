import MinhasReservasPage from './MinhasReservasPage'
import NovaReservaPage from './NovaReservaPage'
import AppLink from '../routing/AppLink'

function ReservasPage() {
  const pathname = window.location.pathname
  const minhasReservas = pathname === '/reservas/minhas'
  const espacoSelecionado = new URLSearchParams(window.location.search).get('espaco')
  const solicitarTo = espacoSelecionado
    ? `/reservas/nova?espaco=${encodeURIComponent(espacoSelecionado)}`
    : '/reservas/nova'

  return (
    <div className="reservations-page">
      <nav className="reservation-tabs" aria-label="Seções de reservas">
        <AppLink to={solicitarTo} aria-current={!minhasReservas ? 'page' : undefined}>
          Solicitar reserva
        </AppLink>
        <AppLink to="/reservas/minhas" aria-current={minhasReservas ? 'page' : undefined}>
          Minhas reservas
        </AppLink>
      </nav>
      <section className="reservation-section" aria-labelledby="reservas-section-title">
        <h2 id="reservas-section-title">
          {minhasReservas ? 'Minhas reservas' : 'Solicitar reserva'}
        </h2>
        {minhasReservas ? <MinhasReservasPage /> : <NovaReservaPage />}
      </section>
    </div>
  )
}

export default ReservasPage
