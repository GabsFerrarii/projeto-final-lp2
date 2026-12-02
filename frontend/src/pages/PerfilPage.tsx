import { useState, type SubmitEvent } from 'react'
import { perfilApi } from '../services/api'
import { useAuth } from '../services/AuthContext'
import { useApiData } from '../services/useApiData'

function PerfilPage() {
  const { usuario } = useAuth()
  const id = usuario!.id
  const vinculos = useApiData(() => perfilApi.vinculos(id), id)
  const bloqueios = useApiData(() => perfilApi.bloqueios(id), id)
  const solicitacoes = useApiData(() => perfilApi.solicitacoes(id), id)
  const [matricula, setMatricula] = useState('')
  const [bloqueioSelecionado, setBloqueioSelecionado] = useState('')
  const [justificativa, setJustificativa] = useState('')
  const [mensagem, setMensagem] = useState('')
  const [erroAcao, setErroAcao] = useState(false)

  async function cadastrarVinculo(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    try {
      await perfilApi.cadastrarVinculoAluno(
        id,
        matricula.trim(),
        new Date().toISOString().slice(0, 10),
      )
      setMatricula('')
      setMensagem('Vínculo cadastrado.')
      setErroAcao(false)
      vinculos.reload()
    } catch (e) {
      setMensagem(e instanceof Error ? e.message : 'Falha ao cadastrar vínculo')
      setErroAcao(true)
    }
  }

  async function solicitarDesbloqueio(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    try {
      await perfilApi.solicitarDesbloqueio(bloqueioSelecionado, justificativa.trim())
      setBloqueioSelecionado('')
      setJustificativa('')
      setMensagem('Solicitação enviada.')
      setErroAcao(false)
      solicitacoes.reload()
      bloqueios.reload()
    } catch (e) {
      setMensagem(e instanceof Error ? e.message : 'Falha na solicitação')
      setErroAcao(true)
    }
  }

  return (
    <div className="profile-layout">
      <aside className="profile-summary">
        <h2>{usuario?.nome}</h2>
        <dl>
          <dt>Login</dt>
          <dd>{usuario?.login ?? 'Pendente'}</dd>
          <dt>Perfil</dt>
          <dd>{usuario?.permissao === 'ADMINISTRADOR' ? 'Administrador' : 'Usuário'}</dd>
        </dl>
      </aside>
      <div className="profile-sections">
        {mensagem && (
          <p className={erroAcao ? 'error' : ''} role={erroAcao ? 'alert' : 'status'}>
            {mensagem}
          </p>
        )}

        <section className="profile-section">
          <h2>Vínculos acadêmicos</h2>
          {vinculos.loading ? (
            <p>Carregando...</p>
          ) : vinculos.error ? (
            <p className="error">{vinculos.error}</p>
          ) : !vinculos.data?.length ? (
            <p>Nenhum vínculo cadastrado.</p>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Tipo</th>
                    <th>Matrícula</th>
                    <th>Situação</th>
                  </tr>
                </thead>
                <tbody>
                  {vinculos.data.map((v) => (
                    <tr key={v.id}>
                      <td>{v.tipo}</td>
                      <td>{v.matricula}</td>
                      <td>{v.ativo ? 'Ativo' : 'Inativo'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
          <form className="inline-form" onSubmit={cadastrarVinculo}>
            <label>
              Matrícula de aluno
              <input required value={matricula} onChange={(e) => setMatricula(e.target.value)} />
            </label>
            <button>Cadastrar vínculo</button>
          </form>
        </section>

        <section className="profile-section">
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
                    <th>Situação</th>
                    <th>Criado em</th>
                    <th>Ação</th>
                  </tr>
                </thead>
                <tbody>
                  {bloqueios.data.map((b) => (
                    <tr key={b.id}>
                      <td>{b.status}</td>
                      <td>{new Date(b.dataCriacao).toLocaleString('pt-BR')}</td>
                      <td>
                        {b.vigente && !b.solicitacaoDesbloqueioId ? (
                          <button
                            className="button-secondary"
                            onClick={() => setBloqueioSelecionado(b.id)}
                          >
                            Solicitar desbloqueio
                          </button>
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
          {bloqueioSelecionado && (
            <form className="inline-form" onSubmit={solicitarDesbloqueio}>
              <label>
                Justificativa
                <input
                  required
                  value={justificativa}
                  onChange={(e) => setJustificativa(e.target.value)}
                />
              </label>
              <button>Enviar solicitação</button>
              <button
                className="button-secondary"
                type="button"
                onClick={() => setBloqueioSelecionado('')}
              >
                Cancelar
              </button>
            </form>
          )}
        </section>

        <section className="profile-section">
          <h2>Solicitações de desbloqueio</h2>
          {solicitacoes.loading ? (
            <p>Carregando...</p>
          ) : solicitacoes.error ? (
            <p className="error">{solicitacoes.error}</p>
          ) : !solicitacoes.data?.length ? (
            <p>Nenhuma solicitação.</p>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Situação</th>
                    <th>Justificativa</th>
                  </tr>
                </thead>
                <tbody>
                  {solicitacoes.data.map((s) => (
                    <tr key={s.id}>
                      <td>{s.situacao}</td>
                      <td>{s.justificativa}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </div>
    </div>
  )
}

export default PerfilPage
