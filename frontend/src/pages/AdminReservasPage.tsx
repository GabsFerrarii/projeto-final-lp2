import { useState, type SubmitEvent } from 'react'
import FeedbackMessage from '../components/FeedbackMessage'
import Modal from '../components/Modal'
import { reservasApi } from '../services/api'
import { useApiData } from '../services/useApiData'

function AdminReservasPage() {
  const { data, loading, error, reload } = useApiData(reservasApi.pendentes)
  const [feedback, setFeedback] = useState<{ message: string; tone: 'success' | 'error' } | null>(
    null,
  )
  const [rejeitandoId, setRejeitandoId] = useState<string | null>(null)
  const [motivo, setMotivo] = useState('')
  const [enviando, setEnviando] = useState(false)
  async function aprovar(id: string) {
    try {
      await reservasApi.aprovar(id)
      setFeedback({ message: 'Reserva aprovada.', tone: 'success' })
      reload()
    } catch (e) {
      setFeedback({
        message: e instanceof Error ? e.message : 'Falha ao aprovar reserva',
        tone: 'error',
      })
    }
  }
  async function rejeitar(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!rejeitandoId || !motivo.trim()) return
    setEnviando(true)
    try {
      await reservasApi.rejeitar(rejeitandoId, motivo.trim())
      setFeedback({ message: 'Reserva rejeitada.', tone: 'success' })
      setRejeitandoId(null)
      setMotivo('')
      reload()
    } catch (e) {
      setFeedback({
        message: e instanceof Error ? e.message : 'Falha ao rejeitar reserva',
        tone: 'error',
      })
    } finally {
      setEnviando(false)
    }
  }
  return (
    <>
      <h2>Solicitações de reserva</h2>
      {feedback && <FeedbackMessage message={feedback.message} tone={feedback.tone} />}
      {loading ? (
        <p>Carregando...</p>
      ) : error ? (
        <p className="error">{error}</p>
      ) : !data?.length ? (
        <p>Nenhuma solicitação pendente.</p>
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
