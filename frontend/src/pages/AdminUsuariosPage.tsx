import { useState, type FormEvent } from 'react'
import { adminApi, espacosApi } from '../services/api'
import { useApiData } from '../services/useApiData'

function AdminUsuariosPage() {
  const { data, loading, error, reload } = useApiData(adminApi.usuarios)
  const [selecionado, setSelecionado] = useState('')
  const [mensagem, setMensagem] = useState('')
  const [nome, setNome] = useState('')
  const [senha, setSenha] = useState('')
  const [loginCriado, setLoginCriado] = useState('')
  const [enviando, setEnviando] = useState(false)
  async function cadastrar(event: FormEvent) {
    event.preventDefault()
    setMensagem('')
    setLoginCriado('')
    setEnviando(true)
    try {
      const usuario = await adminApi.cadastrarUsuario(nome, senha)
      setLoginCriado(usuario.login ?? '')
      setNome('')
      setSenha('')
      reload()
    } catch (e) {
      setMensagem(e instanceof Error ? e.message : 'Falha ao cadastrar usuário')
    } finally {
      setEnviando(false)
    }
  }
  async function nomear(id: string) {
    if (!window.confirm('Nomear este usuário como administrador?')) return
    try {
      await adminApi.nomearAdministrador(id)
      setMensagem('Administrador nomeado.')
      reload()
    } catch (e) {
      setMensagem(e instanceof Error ? e.message : 'Falha na nomeação')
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
      {loginCriado && (
        <p role="status">
          Login gerado: <strong>{loginCriado}</strong>
        </p>
      )}
      {mensagem && (
        <p className="error" role="alert">
          {mensagem}
        </p>
      )}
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
                      <button onClick={() => nomear(u.id)}>Nomear admin</button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {selecionado && <VinculosAdmin id={selecionado} />}
    </>
  )
}

function VinculosAdmin({ id }: { id: string }) {
  const { data, loading, error } = useApiData(() => adminApi.vinculos(id), id)
  const { data: espacos } = useApiData(espacosApi.listar)
  const [mensagem, setMensagem] = useState('')
  async function associar(laboratorioId: string) {
    try {
      await adminApi.associarLaboratorio(id, laboratorioId)
      setMensagem('Laboratório associado.')
    } catch (e) {
      setMensagem(e instanceof Error ? e.message : 'Falha na associação')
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
      {mensagem && <p role="status">{mensagem}</p>}
    </div>
  )
}

export default AdminUsuariosPage
