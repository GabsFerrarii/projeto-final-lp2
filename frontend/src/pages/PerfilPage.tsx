import { useState, type SubmitEvent } from 'react'
import AppLink from '../routing/AppLink'
import EmptyState from '../components/EmptyState'
import LoadingSkeleton from '../components/LoadingSkeleton'
import { perfilApi } from '../services/api'
import { errorMessage, notify } from '../services/notifications'
import { useAuth } from '../services/AuthContext'
import { useApiData } from '../services/useApiData'

function hojeLocal() {
  const agora = new Date()
  return `${agora.getFullYear()}-${String(agora.getMonth() + 1).padStart(2, '0')}-${String(agora.getDate()).padStart(2, '0')}`
}

const secoes = [
  ['/perfil', 'Conta'],
  ['/perfil/vinculos', 'Vínculos'],
  ['/perfil/bloqueios', 'Bloqueios e pedidos'],
] as const

function PerfilPage() {
  const { usuario } = useAuth()
  const id = usuario!.id
  const pagina = window.location.pathname
  const secao =
    pagina === '/perfil/vinculos'
      ? 'vinculos'
      : pagina === '/perfil/bloqueios'
        ? 'bloqueios'
        : 'conta'
  const vinculos = useApiData(() => perfilApi.vinculos(id), id, secao === 'vinculos')
  const bloqueios = useApiData(() => perfilApi.bloqueios(id), id, secao === 'bloqueios')
  const solicitacoes = useApiData(() => perfilApi.solicitacoes(id), id, secao === 'bloqueios')
  const [matricula, setMatricula] = useState('')
  const [dataFimVinculo, setDataFimVinculo] = useState('')
  const [bloqueioSelecionado, setBloqueioSelecionado] = useState('')
  const [justificativa, setJustificativa] = useState('')

  async function cadastrarVinculo(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const dataInicio = hojeLocal()
    if (dataFimVinculo && dataFimVinculo < dataInicio) {
      notify.warning('Confira a data final', 'Ela deve ser igual ou posterior à data de início.')
      return
    }
    try {
      await perfilApi.cadastrarVinculoAluno(
        id,
        matricula.trim(),
        dataInicio,
        dataFimVinculo || null,
      )
      setMatricula('')
      setDataFimVinculo('')
      notify.success('Vínculo de aluno cadastrado.')
      vinculos.reload()
    } catch (e) {
      notify.error(errorMessage(e, 'Falha ao cadastrar vínculo'))
    }
  }

  async function solicitarDesbloqueio(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    try {
      await perfilApi.solicitarDesbloqueio(bloqueioSelecionado, justificativa.trim())
      setBloqueioSelecionado('')
      setJustificativa('')
      notify.success('Pedido de desbloqueio enviado para análise.')
      solicitacoes.reload()
      bloqueios.reload()
    } catch (e) {
      notify.error(errorMessage(e, 'Falha ao enviar o pedido'))
    }
  }

  return (
    <div className="profile-page">
      <nav className="profile-tabs" aria-label="Seções do perfil">
        {secoes.map(([to, label]) => (
          <AppLink key={to} to={to} aria-current={pagina === to ? 'page' : undefined}>
            {label}
          </AppLink>
        ))}
      </nav>

      {secao === 'conta' && (
        <section className="profile-section profile-account">
          <h2>Dados da conta</h2>
          <p className="section-description">
            A conta identifica seu acesso ao sistema. Ela é diferente dos vínculos acadêmicos
            associados a você.
          </p>
          <dl>
            <dt>Nome</dt>
            <dd>{usuario?.nome}</dd>
            <dt>Login</dt>
            <dd>{usuario?.login ?? 'Pendente de migração'}</dd>
            <dt>Permissão no sistema</dt>
            <dd>{usuario?.permissao === 'ADMINISTRADOR' ? 'Administrador' : 'Usuário padrão'}</dd>
            <dt>Vínculos acadêmicos</dt>
            <dd>
              Consulte e gerencie na seção <AppLink to="/perfil/vinculos">Vínculos</AppLink>.
            </dd>
          </dl>
          {usuario?.permissao === 'ADMINISTRADOR' && (
            <p className="role-note">
              A permissão de administrador libera tarefas de gestão. Ela não substitui um vínculo de
              aluno ou professor.
            </p>
          )}
        </section>
      )}

      {secao === 'vinculos' && (
        <section className="profile-section">
          <h2>Vínculos acadêmicos</h2>
          <p className="section-description">
            Os vínculos determinam sua condição acadêmica e podem liberar operações específicas,
            como solicitar reservas.
          </p>
          {vinculos.loading ? (
            <LoadingSkeleton />
          ) : vinculos.error ? (
            <p className="error">{vinculos.error}</p>
          ) : !vinculos.data?.length ? (
            <EmptyState
              title="Esta conta ainda não tem vínculo acadêmico."
              description="Cadastre um vínculo para liberar operações compatíveis com seu perfil."
            />
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Tipo</th>
                    <th>Matrícula</th>
                    <th>Período</th>
                    <th>Situação</th>
                  </tr>
                </thead>
                <tbody>
                  {vinculos.data.map((v) => (
                    <tr key={v.id}>
                      <td>
                        {v.tipo === 'ALUNO'
                          ? 'Aluno'
                          : v.tipo === 'PROFESSOR'
                            ? 'Professor'
                            : v.tipo}
                      </td>
                      <td>{v.matricula}</td>
                      <td>
                        {v.dataInicio}
                        {v.dataFim ? ` a ${v.dataFim}` : ' até o momento'}
                      </td>
                      <td>{v.ativo ? 'Ativo' : 'Inativo'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
          <div className="profile-action-block">
            <h3>Vincular matrícula de aluno</h3>
            <p>
              Você pode adicionar seu próprio vínculo de aluno. Vínculos de professor são
              cadastrados pela Administração.
            </p>
            <form className="inline-form" onSubmit={cadastrarVinculo}>
              <label>
                Matrícula
                <input
                  required
                  value={matricula}
                  onChange={(e) => setMatricula(e.target.value)}
                  autoComplete="off"
                />
              </label>
              <label>
                Fim do vínculo (opcional)
                <input
                  type="date"
                  min={hojeLocal()}
                  value={dataFimVinculo}
                  onChange={(e) => setDataFimVinculo(e.target.value)}
                />
              </label>
              <button disabled={!matricula.trim()}>Cadastrar vínculo de aluno</button>
            </form>
          </div>
        </section>
      )}

      {secao === 'bloqueios' && (
        <div className="profile-sections">
          <section className="profile-section">
            <h2>Bloqueios da conta</h2>
            <p className="section-description">
              Consulte as restrições registradas e, quando disponível, envie um pedido para análise
              administrativa.
            </p>
            {bloqueios.loading ? (
              <LoadingSkeleton />
            ) : bloqueios.error ? (
              <p className="error">{bloqueios.error}</p>
            ) : !bloqueios.data?.length ? (
              <EmptyState
                title="Não há bloqueios registrados na sua conta."
                description="Se um bloqueio for aplicado, os detalhes e as opções disponíveis aparecerão aqui."
              />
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
                        <td>
                          {b.status}
                          {b.vigente ? ' · Vigente' : ' · Encerrado'}
                        </td>
                        <td>{new Date(b.dataCriacao).toLocaleString('pt-BR')}</td>
                        <td>
                          {b.vigente && !b.solicitacaoDesbloqueioId ? (
                            <button
                              className="button-secondary"
                              onClick={() => setBloqueioSelecionado(b.id)}
                            >
                              Pedir desbloqueio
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
              <form className="unlock-request-form" onSubmit={solicitarDesbloqueio}>
                <div className="unlock-request-heading">
                  <h3>Solicitar desbloqueio</h3>
                  <p>Explique o motivo do pedido. A administração vai analisar a solicitação.</p>
                </div>
                <label htmlFor="unlock-request-justification">
                  <span className="unlock-request-label-line">
                    <span>Justificativa</span>
                    <span className="unlock-request-required">Obrigatória</span>
                  </span>
                  <textarea
                    id="unlock-request-justification"
                    required
                    rows={4}
                    value={justificativa}
                    onChange={(e) => setJustificativa(e.target.value)}
                    placeholder="Descreva o que aconteceu e por que deseja retirar o bloqueio."
                  />
                </label>
                <div className="unlock-request-actions">
                  <button
                    className="button-secondary"
                    type="button"
                    onClick={() => setBloqueioSelecionado('')}
                  >
                    Cancelar
                  </button>
                  <button
                    className="unlock-request-submit"
                    disabled={!justificativa.trim()}
                  >
                    Enviar pedido
                  </button>
                </div>
              </form>
            )}
          </section>

          <section className="profile-section">
            <h2>Pedidos de desbloqueio</h2>
            {solicitacoes.loading ? (
              <LoadingSkeleton />
            ) : solicitacoes.error ? (
              <p className="error">{solicitacoes.error}</p>
            ) : !solicitacoes.data?.length ? (
              <EmptyState
                title="Você ainda não enviou pedidos de desbloqueio."
                description="Depois do envio, o andamento e o parecer da administração ficarão disponíveis aqui."
              />
            ) : (
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Situação</th>
                      <th>Justificativa</th>
                      <th>Parecer</th>
                    </tr>
                  </thead>
                  <tbody>
                    {solicitacoes.data.map((s) => (
                      <tr key={s.id}>
                        <td>{s.situacao}</td>
                        <td>{s.justificativa}</td>
                        <td>{s.parecerAdmin ?? 'Aguardando análise'}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        </div>
      )}
    </div>
  )
}

export default PerfilPage
