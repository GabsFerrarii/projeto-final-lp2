import { useState, type SubmitEvent } from 'react'
import EmptyState from '../components/EmptyState'
import LoadingSkeleton from '../components/LoadingSkeleton'
import Modal from '../components/Modal'
import { reservasApi } from '../services/api'
import { errorMessage, notify } from '../services/notifications'
import { useApiData } from '../services/useApiData'

function AdminReservasPage() {
  const { data, loading, error, reload } = useApiData(reservasApi.pendentes)
  const [rejeitandoId, setRejeitandoId] = useState<string | null>(null)
  const [motivo, setMotivo] = useState('')
  const [enviando, setEnviando] = useState(false)
  async function aprovar(id: string) {
    try {
      await reservasApi.aprovar(id)
      notify.success('Reserva aprovada.')
      reload()
    } catch (e) {
      notify.error(errorMessage(e, 'Falha ao aprovar reserva'))
    }
  }
  async function rejeitar(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!rejeitandoId || !motivo.trim()) return
    setEnviando(true)
    try {
      await reservasApi.rejeitar(rejeitandoId, motivo.trim())
      notify.success('Reserva rejeitada.')
      setRejeitandoId(null)
      setMotivo('')
      reload()
    } catch (e) {
      notify.error(errorMessage(e, 'Falha ao rejeitar reserva'))
    } finally {
      setEnviando(false)
    }
  }
  return (
    <>
      <p className="section-description">
        Revise as solicitações de uso de espaços e registre uma aprovação ou motivo de rejeição.
        Pedidos de desbloqueio ficam na outra aba de Revisões.
      </p>
      <h2>Solicitações de reserva</h2>
      {loading ? (
        <LoadingSkeleton />
      ) : error ? (
        <p className="error">{error}</p>
      ) : !data?.length ? (
        <EmptyState
          title="Não há reservas aguardando revisão."
          description="As novas solicitações de reserva aparecerão aqui para aprovação ou recusa."
        />
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Usuário</th>
                <th>Espaço</th>
                <th>Início</th>
                <th>Ações</th>
              </tr>
            </thead>
            <tbody>
              {data.map((r) => (
                <tr key={r.id}>
                  <td>{r.solicitanteNome}</td>
                  <td>{r.espacoNome}</td>
                  <td>{new Date(r.inicioReserva).toLocaleString('pt-BR')}</td>
                  <td>
                    <button onClick={() => void aprovar(r.id)}>Aprovar</button>{' '}
                    <button
                      className="button-secondary"
                      onClick={() => {
                        setRejeitandoId(r.id)
                        setMotivo('')
                      }}
                    >
                      Rejeitar
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {rejeitandoId && (
        <Modal title="Rejeitar solicitação" onClose={() => setRejeitandoId(null)}>
          <form className="dialog-form" onSubmit={rejeitar}>
            <label>
              Motivo da rejeição
              <textarea
                required
                autoFocus
                value={motivo}
                onChange={(event) => setMotivo(event.target.value)}
              />
            </label>
            <div className="toolbar">
              <button disabled={enviando || !motivo.trim()}>
                {enviando ? 'Enviando…' : 'Confirmar rejeição'}
              </button>
              <button
                className="button-secondary"
                type="button"
                onClick={() => setRejeitandoId(null)}
              >
                Cancelar
              </button>
            </div>
          </form>
        </Modal>
      )}
    </>
  )
}

export default AdminReservasPage
