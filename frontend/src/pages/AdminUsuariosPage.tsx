import { useState, type SubmitEvent } from 'react'
import FeedbackMessage from '../components/FeedbackMessage'
import Modal from '../components/Modal'
import { adminApi, espacosApi } from '../services/api'
import { useApiData } from '../services/useApiData'

function AdminUsuariosPage() {
  const { data, loading, error, reload } = useApiData(adminApi.usuarios)
  const [selecionado, setSelecionado] = useState('')
  const [feedback, setFeedback] = useState<{ message: string; tone: 'success' | 'error' } | null>(
    null,
  )
  const [nome, setNome] = useState('')
  const [senha, setSenha] = useState('')
  const [loginCriado, setLoginCriado] = useState('')
  const [enviando, setEnviando] = useState(false)
  const [promovendoId, setPromovendoId] = useState<string | null>(null)
  async function cadastrar(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setFeedback(null)
    setLoginCriado('')
    setEnviando(true)
    try {
      const usuario = await adminApi.cadastrarUsuario(nome, senha)
      setLoginCriado(usuario.login ?? '')
      setNome('')
      setSenha('')
      reload()
    } catch (e) {
      setFeedback({
        message: e instanceof Error ? e.message : 'Falha ao cadastrar usuário',
        tone: 'error',
      })
    } finally {
      setEnviando(false)
    }
  }
  async function nomear(id: string) {
    setEnviando(true)
    try {
      await adminApi.nomearAdministrador(id)
      setFeedback({ message: 'Administrador nomeado.', tone: 'success' })
      setPromovendoId(null)
      reload()
    } catch (e) {
      setFeedback({ message: e instanceof Error ? e.message : 'Falha na nomeação', tone: 'error' })
    } finally {
      setEnviando(false)
    }
  }
  return (
    <>
      <form className="form-panel" onSubmit={cadastrar}>
        <h3>Cadastrar usuário</h3>
        <label>
          Nome
          <input
            required
            value={nome}
            onChange={(e) => setNome(e.target.value)}
            autoComplete="name"
          />
        </label>
        <label>
          Senha inicial
          <input
            required
            minLength={8}
            type="password"
            value={senha}
            onChange={(e) => setSenha(e.target.value)}
            autoComplete="new-password"
          />
        </label>
        <button disabled={enviando}>{enviando ? 'Cadastrando...' : 'Cadastrar'}</button>
      </form>
      {loginCriado && <FeedbackMessage message={`Login gerado: ${loginCriado}`} />}
      {feedback && <FeedbackMessage message={feedback.message} tone={feedback.tone} />}
      {loading ? (
        <p>Carregando...</p>
      ) : error ? (
        <p className="error">{error}</p>
      ) : !data?.length ? (
        <p>Nenhum usuário.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Nome</th>
                <th>Login</th>
                <th>Perfil</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {data.map((u) => (
                <tr key={u.id}>
                  <td>{u.nome}</td>
                  <td>{u.login ?? 'Pendente de migração'}</td>
                  <td>{u.administradorAtivo ? 'Administrador' : 'Usuário'}</td>
                  <td>
                    <button onClick={() => setSelecionado(u.id)}>Vínculos</button>{' '}
                    {!u.administradorAtivo && (
                      <button onClick={() => setPromovendoId(u.id)}>Nomear admin</button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {selecionado && <VinculosAdmin id={selecionado} />}
      {promovendoId && (
        <Modal title="Nomear administrador" onClose={() => setPromovendoId(null)}>
          <p>Confirma a nomeação deste usuário como administrador?</p>
          <div className="toolbar">
            <button disabled={enviando} onClick={() => void nomear(promovendoId)}>
              {enviando ? 'Salvando…' : 'Confirmar nomeação'}
            </button>
            <button
              className="button-secondary"
              disabled={enviando}
              onClick={() => setPromovendoId(null)}
            >
              Cancelar
            </button>
          </div>
        </Modal>
      )}
    </>
  )
}

function VinculosAdmin({ id }: { id: string }) {
  const { data, loading, error } = useApiData(() => adminApi.vinculos(id), id)
  const { data: espacos } = useApiData(espacosApi.listar)
  const [feedback, setFeedback] = useState<{ message: string; tone: 'success' | 'error' } | null>(
    null,
  )
  async function associar(laboratorioId: string) {
    try {
      await adminApi.associarLaboratorio(id, laboratorioId)
      setFeedback({ message: 'Laboratório associado.', tone: 'success' })
    } catch (e) {
      setFeedback({
        message: e instanceof Error ? e.message : 'Falha na associação',
        tone: 'error',
      })
    }
  }
  return (
    <div className="detail-panel">
      <h3>Vínculos</h3>
      {loading ? (
        <p>Carregando...</p>
      ) : error ? (
        <p className="error">{error}</p>
      ) : !data?.length ? (
        <p>Nenhum vínculo.</p>
      ) : (
        <ul>
          {data.map((v) => (
            <li key={v.id}>
              {v.tipo} · {v.matricula} · {v.ativo ? 'Ativo' : 'Inativo'}
            </li>
          ))}
        </ul>
      )}
      {data?.some((v) => v.tipo === 'PROFESSOR' && v.ativo) && (
        <div className="toolbar">
          {espacos
            ?.filter((e) => e.tipo === 'LABORATORIO')
            .map((e) => (
              <button key={e.id} onClick={() => associar(e.id)}>
                Associar {e.nome}
              </button>
            ))}
        </div>
      )}
      {feedback && <FeedbackMessage message={feedback.message} tone={feedback.tone} />}
    </div>
  )
}

export default AdminUsuariosPage
