import { useState, type SubmitEvent } from 'react'
import EmptyState from '../components/EmptyState'
import LoadingSkeleton from '../components/LoadingSkeleton'
import FeedbackMessage from '../components/FeedbackMessage'
import Modal from '../components/Modal'
import { adminApi, espacosApi } from '../services/api'
import { errorMessage, notify } from '../services/notifications'
import { useApiData } from '../services/useApiData'

function hojeLocal() {
  const agora = new Date()
  return `${agora.getFullYear()}-${String(agora.getMonth() + 1).padStart(2, '0')}-${String(agora.getDate()).padStart(2, '0')}`
}

function AdminUsuariosPage() {
  const { data, loading, error, reload } = useApiData(adminApi.usuarios)
  const [selecionado, setSelecionado] = useState('')
  const [nome, setNome] = useState('')
  const [senha, setSenha] = useState('')
  const [loginCriado, setLoginCriado] = useState('')
  const [enviando, setEnviando] = useState(false)
  const [promovendoId, setPromovendoId] = useState<string | null>(null)

  async function cadastrar(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setLoginCriado('')
    setEnviando(true)
    try {
      const usuario = await adminApi.cadastrarUsuario(nome.trim(), senha)
      setLoginCriado(usuario.login ?? '')
      notify.success(
        'Conta criada.',
        usuario.login ? `Login gerado: ${usuario.login}` : 'O login ainda não foi atribuído.',
      )
      setNome('')
      setSenha('')
      reload()
    } catch (e) {
      notify.error(errorMessage(e, 'Falha ao cadastrar a conta'))
    } finally {
      setEnviando(false)
    }
  }

  async function nomear(id: string) {
    setEnviando(true)
    try {
      await adminApi.nomearAdministrador(id)
      notify.success('Permissão de administrador concedida.')
      setPromovendoId(null)
      reload()
    } catch (e) {
      notify.error(errorMessage(e, 'Falha ao alterar a permissão'))
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="admin-page-stack">
      <p className="section-description">
        Cadastre contas de acesso e gerencie as permissões e os vínculos acadêmicos. Conta,
        permissão administrativa e vínculo acadêmico são informações distintas.
      </p>

      <section className="admin-section">
        <h2>Criar conta de acesso</h2>
        <p className="section-description">
          A conta começa como usuário padrão. O sistema gera o login a partir do nome; os vínculos
          de aluno ou professor são adicionados separadamente.
        </p>
        <form className="form-panel" onSubmit={cadastrar}>
          <label>
            Nome completo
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
          <button disabled={enviando || !nome.trim() || senha.length < 8}>
            {enviando ? 'Criando conta…' : 'Criar conta'}
          </button>
        </form>
        {loginCriado && (
          <FeedbackMessage message={`Conta criada. Login para entregar à pessoa: ${loginCriado}`} />
        )}
      </section>

      <section className="admin-section">
        <h2>Contas cadastradas</h2>
        {loading ? (
          <LoadingSkeleton />
        ) : error ? (
          <p className="error">{error}</p>
        ) : !data?.length ? (
          <EmptyState
            title="Nenhuma conta cadastrada ainda."
            description="As contas criadas pela administração aparecerão nesta lista."
          />
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Nome</th>
                  <th>Login</th>
                  <th>Permissão no sistema</th>
                  <th>Ações</th>
                </tr>
              </thead>
              <tbody>
                {data.map((u) => (
                  <tr key={u.id}>
                    <td>{u.nome}</td>
                    <td>{u.login ?? 'Pendente de migração'}</td>
                    <td>{u.administradorAtivo ? 'Administrador' : 'Usuário padrão'}</td>
                    <td>
                      <button
                        className="button-secondary"
                        onClick={() => setSelecionado(selecionado === u.id ? '' : u.id)}
                      >
                        {selecionado === u.id ? 'Fechar detalhes' : 'Gerenciar vínculos'}
                      </button>{' '}
                      {!u.administradorAtivo && (
                        <button className="button-secondary" onClick={() => setPromovendoId(u.id)}>
                          Conceder permissão de administrador
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        {selecionado && <VinculosAdmin key={selecionado} id={selecionado} />}
      </section>

      {promovendoId && (
        <Modal title="Conceder permissão de administrador" onClose={() => setPromovendoId(null)}>
          <p>
            Essa permissão libera as tarefas da área de Administração. Ela não cria vínculo de aluno
            nem de professor.
          </p>
          <div className="toolbar">
            <button disabled={enviando} onClick={() => void nomear(promovendoId)}>
              {enviando ? 'Salvando…' : 'Confirmar permissão'}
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
    </div>
  )
}

function VinculosAdmin({ id }: { id: string }) {
  const vinculos = useApiData(() => adminApi.vinculos(id), id)
  const { data: espacos } = useApiData(espacosApi.listar)
  const [matricula, setMatricula] = useState('')
  const [dataInicio, setDataInicio] = useState(hojeLocal)
  const [laboratorioId, setLaboratorioId] = useState('')
  const [enviando, setEnviando] = useState(false)
  const professorAtivo = vinculos.data?.some((v) => v.tipo === 'PROFESSOR' && v.ativo) ?? false

  async function cadastrarProfessor(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setEnviando(true)
    try {
      await adminApi.cadastrarVinculoProfessor(id, matricula.trim(), dataInicio)
      setMatricula('')
      notify.success('Vínculo de professor cadastrado.')
      vinculos.reload()
    } catch (e) {
      notify.error(errorMessage(e, 'Falha ao cadastrar vínculo'))
    } finally {
      setEnviando(false)
    }
  }

  async function associarLaboratorio(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setEnviando(true)
    try {
      await adminApi.associarLaboratorio(id, laboratorioId)
      notify.success('Laboratório associado ao vínculo de professor.')
      setLaboratorioId('')
      vinculos.reload()
    } catch (e) {
      notify.error(errorMessage(e, 'Falha ao associar laboratório'))
    } finally {
      setEnviando(false)
    }
  }

  return (
    <section className="detail-panel people-detail">
      <h3>Vínculos de {vinculos.loading ? 'usuário' : 'esta conta'}</h3>
      {vinculos.loading ? (
        <LoadingSkeleton />
      ) : vinculos.error ? (
        <p className="error">{vinculos.error}</p>
      ) : !vinculos.data?.length ? (
        <EmptyState
          title="Esta conta ainda não tem vínculo acadêmico."
          description="Os vínculos de aluno ou professor serão listados aqui quando forem cadastrados."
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
                    {v.tipo === 'ALUNO' ? 'Aluno' : v.tipo === 'PROFESSOR' ? 'Professor' : v.tipo}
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
        <h4>Adicionar vínculo de professor</h4>
        <p>
          Use para cadastrar um professor na conta selecionada. Alunos podem cadastrar o próprio
          vínculo em Perfil → Vínculos.
        </p>
        <form className="inline-form" onSubmit={cadastrarProfessor}>
          <label>
            Matrícula
            <input required value={matricula} onChange={(e) => setMatricula(e.target.value)} />
          </label>
          <label>
            Início do vínculo
            <input
              required
              type="date"
              value={dataInicio}
              onChange={(e) => setDataInicio(e.target.value)}
            />
          </label>
          <button disabled={enviando || !matricula.trim() || !dataInicio}>
            {enviando ? 'Salvando…' : 'Cadastrar vínculo docente'}
          </button>
        </form>
      </div>

      {professorAtivo && (
        <div className="profile-action-block">
          <h4>Associar laboratório</h4>
          <p>
            Laboratórios associados ao vínculo de professor ficam disponíveis conforme as regras do
            sistema.
          </p>
          <form className="inline-form" onSubmit={associarLaboratorio}>
            <label>
              Laboratório
              <select
                required
                value={laboratorioId}
                onChange={(e) => setLaboratorioId(e.target.value)}
              >
                <option value="">Selecione um laboratório</option>
                {espacos
                  ?.filter((e) => e.tipo === 'LABORATORIO')
                  .map((e) => (
                    <option key={e.id} value={e.id}>
                      {e.nome}
                    </option>
                  ))}
              </select>
            </label>
            <button disabled={enviando || !laboratorioId}>
              {enviando ? 'Salvando…' : 'Associar laboratório'}
            </button>
          </form>
        </div>
      )}
    </section>
  )
}

export default AdminUsuariosPage
