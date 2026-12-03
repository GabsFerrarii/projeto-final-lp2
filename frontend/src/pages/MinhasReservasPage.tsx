import { useState } from 'react'
import EmptyState from '../components/EmptyState'
import LoadingSkeleton from '../components/LoadingSkeleton'
import Modal from '../components/Modal'
import AppLink from '../routing/AppLink'
import { reservasApi, type Reserva } from '../services/api'
import { errorMessage, notify } from '../services/notifications'
import { useAuth } from '../services/AuthContext'
import { useApiData } from '../services/useApiData'

function MinhasReservasPage() {
  const { usuario } = useAuth()
  const { data, loading, error, reload } = useApiData(
    () => reservasApi.minhas(usuario!.id),
    usuario?.id,
  )
  const [filtro, setFiltro] = useState('')
  const [periodo, setPeriodo] = useState('')
  const [reservaSelecionada, setReservaSelecionada] = useState<Reserva | null>(null)
  async function cancelar(reserva: Reserva) {
    const prazoMinimoCancelamento =
      new Date(reserva.inicioReserva).getTime() - 24 * 60 * 60 * 1000
    const geraPenalidade =
      reserva.situacao === 'ATIVA' && Date.now() > prazoMinimoCancelamento
    try {
      await reservasApi.cancelar(reserva.id)
      if (geraPenalidade) {
        notify.warning(
          'Reserva cancelada com penalidade.',
          'O cancelamento com menos de 24 horas de antecedência gera um bloqueio de 30 dias.',
        )
      } else {
        notify.success('Reserva cancelada.')
      }
      reload()
    } catch (e) {
      notify.error(errorMessage(e, 'Falha ao cancelar a reserva'))
    }
  }
  const reservas = (data ?? []).filter(
    (r) =>
      (!filtro || r.situacao === filtro) &&
      (!periodo ||
        (periodo === 'atuais'
          ? new Date(r.fimReserva) >= new Date()
          : new Date(r.fimReserva) < new Date())),
  )
  return (
    <section>
      <div className="toolbar">
        <select
          aria-label="Filtrar situação"
          value={filtro}
          onChange={(e) => setFiltro(e.target.value)}
        >
          <option value="">Todas</option>
          {[...new Set((data ?? []).map((r) => r.situacao))].map((s) => (
            <option key={s}>{s}</option>
          ))}
        </select>
        <select
          aria-label="Filtrar período"
          value={periodo}
          onChange={(e) => setPeriodo(e.target.value)}
        >
          <option value="">Todos os períodos</option>
          <option value="atuais">Atuais</option>
          <option value="anteriores">Anteriores</option>
        </select>
      </div>
      {loading ? (
        <LoadingSkeleton />
      ) : error ? (
        <p className="error">{error}</p>
      ) : reservas.length === 0 ? (
        data?.length ? (
          <EmptyState
            title="Nenhuma reserva corresponde aos filtros."
            description="Altere a situação ou o período para ver outras reservas."
            action={
              <button
                className="button-secondary"
                type="button"
                onClick={() => {
                  setFiltro('')
                  setPeriodo('')
                }}
              >
                Limpar filtros
              </button>
            }
          />
        ) : (
          <EmptyState
            title="Você ainda não tem reservas."
            description="Suas solicitações e reservas aparecerão aqui depois que você pedir um espaço."
            action={
              <AppLink className="button-link" to="/espacos">
                Explorar espaços
              </AppLink>
            }
          />
        )
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Espaço</th>
                <th>Início</th>
                <th>Fim</th>
                <th>Situação</th>
                <th>Ações</th>
              </tr>
            </thead>
            <tbody>
              {reservas.map((r) => (
                <tr key={r.id}>
                  <td>
                    <AppLink to={`/espacos/${r.espacoId}`}>{r.espacoNome}</AppLink>
                  </td>
                  <td>{new Date(r.inicioReserva).toLocaleString('pt-BR')}</td>
                  <td>{new Date(r.fimReserva).toLocaleString('pt-BR')}</td>
                  <td>
                    <span className={r.situacao === 'RECUSADA' ? 'reservation-status-refused' : ''}>
                      {r.situacao === 'RECUSADA' ? 'RECUSADA' : r.situacao}
                    </span>
                  </td>
                  <td>
                    {r.situacao === 'RECUSADA' ? (
                      <button
                        className="button-secondary"
                        type="button"
                        onClick={() => setReservaSelecionada(r)}
                      >
                        Ver motivo
                      </button>
                    ) : ['EM_ANALISE', 'ATIVA'].includes(r.situacao) ? (
                      <button onClick={() => cancelar(r)}>Cancelar</button>
                    ) : (
                      '—'
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {reservaSelecionada && (
        <Modal title="Motivo da recusa" onClose={() => setReservaSelecionada(null)}>
          <p className="refusal-dialog-context">
            Reserva de <strong>{reservaSelecionada.espacoNome}</strong> ·{' '}
            {new Date(reservaSelecionada.inicioReserva).toLocaleString('pt-BR')} –{' '}
            {new Date(reservaSelecionada.fimReserva).toLocaleString('pt-BR')}
          </p>
          <div className="refusal-dialog-reason">
            <strong>Motivo informado</strong>
            <p>{reservaSelecionada.motivoRecusa?.trim() || 'Nenhum motivo foi informado.'}</p>
          </div>
          <button
            className="button-secondary"
            type="button"
            onClick={() => setReservaSelecionada(null)}
          >
            Fechar
          </button>
        </Modal>
      )}
    </section>
  )
}

export default MinhasReservasPage
