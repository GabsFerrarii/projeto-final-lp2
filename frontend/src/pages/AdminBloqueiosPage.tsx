import { useState, type SubmitEvent } from 'react'
import FeedbackMessage from '../components/FeedbackMessage'
import Modal from '../components/Modal'
import { adminApi } from '../services/api'
import { useApiData } from '../services/useApiData'

function AdminBloqueiosPage() {
  const { data, loading, error, reload } = useApiData(adminApi.solicitacoesPendentes)
  const bloqueios = useApiData(async () => {
    const usuarios = await adminApi.usuarios()
    return (
      await Promise.all(usuarios.map((usuario) => adminApi.bloqueiosUsuario(usuario.id)))
    ).flat()
  })
  const [feedback, setFeedback] = useState<{ message: string; tone: 'success' | 'error' } | null>(
    null,
  )
  const [avaliacao, setAvaliacao] = useState<{ id: string; acatar: boolean } | null>(null)
  const [parecer, setParecer] = useState('')
  const [enviando, setEnviando] = useState(false)
  async function decidir(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!avaliacao || !parecer.trim()) return
    setEnviando(true)
    try {
      await adminApi.avaliarDesbloqueio(avaliacao.id, avaliacao.acatar, parecer.trim())
      setFeedback({ message: 'Solicitação avaliada.', tone: 'success' })
      setAvaliacao(null)
      setParecer('')
      reload()
      bloqueios.reload()
    } catch (e) {
      setFeedback({ message: e instanceof Error ? e.message : 'Falha na avaliação', tone: 'error' })
    } finally {
      setEnviando(false)
    }
  }
  return (
    <>
      <h2>Bloqueios</h2>
      {bloqueios.loading ? (
        <p>Carregando...</p>
      ) : bloqueios.error ? (
        <p className="error">{bloqueios.error}</p>
      ) : !bloqueios.data?.length ? (
        <p>Nenhum bloqueio.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Usuário</th>
                <th>Situação</th>
                <th>Criado em</th>
              </tr>
            </thead>
            <tbody>
              {bloqueios.data.map((b) => (
                <tr key={b.id}>
                  <td>{b.usuarioNome}</td>
                  <td>{b.status}</td>
                  <td>{new Date(b.dataCriacao).toLocaleString('pt-BR')}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <h2>Solicitações de desbloqueio</h2>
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
                <th>Justificativa</th>
                <th>Ações</th>
              </tr>
            </thead>
            <tbody>
              {data.map((s) => (
                <tr key={s.id}>
                  <td>{s.justificativa}</td>
                  <td>
                    <button
                      onClick={() => {
                        setAvaliacao({ id: s.id, acatar: true })
                        setParecer('')
                      }}
                    >
                      Acatar
                    </button>{' '}
                    <button
                      className="button-secondary"
                      onClick={() => {
                        setAvaliacao({ id: s.id, acatar: false })
                        setParecer('')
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
      {avaliacao && (
        <Modal
          title={avaliacao.acatar ? 'Acatar solicitação' : 'Rejeitar solicitação'}
          onClose={() => setAvaliacao(null)}
        >
          <form className="dialog-form" onSubmit={decidir}>
            <label>
              Parecer
              <textarea
                required
                autoFocus
                value={parecer}
                onChange={(event) => setParecer(event.target.value)}
              />
            </label>
            <div className="toolbar">
              <button disabled={enviando || !parecer.trim()}>
                {enviando ? 'Enviando…' : 'Confirmar avaliação'}
              </button>
              <button className="button-secondary" type="button" onClick={() => setAvaliacao(null)}>
                Cancelar
              </button>
            </div>
          </form>
        </Modal>
      )}
    </>
  )
}

export default AdminBloqueiosPage
