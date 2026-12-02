import { useState } from 'react'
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
  const [mensagem, setMensagem] = useState('')
  async function decidir(id: string, acatar: boolean) {
    const parecer = window.prompt('Parecer:')
    if (!parecer) return
    try {
      await adminApi.avaliarDesbloqueio(id, acatar, parecer)
      setMensagem('Solicitação avaliada.')
      reload()
      bloqueios.reload()
    } catch (e) {
      setMensagem(e instanceof Error ? e.message : 'Falha na avaliação')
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
      {mensagem && <p role="status">{mensagem}</p>}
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
                    <button onClick={() => decidir(s.id, true)}>Acatar</button>{' '}
                    <button onClick={() => decidir(s.id, false)}>Rejeitar</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  )
}

export default AdminBloqueiosPage
