import { useState, type SubmitEvent } from 'react'
import { adminApi, espacosApi } from '../services/api'
import { useApiData } from '../services/useApiData'

function AdminBolsasPage() {
  const { data, loading, error, reload } = useApiData(adminApi.bolsas)
  const {
    data: usuarios,
    loading: carregandoUsuarios,
    error: erroUsuarios,
  } = useApiData(adminApi.usuarios)
  const { data: espacos } = useApiData(espacosApi.listar)
  const {
    data: alunos,
    loading: carregandoAlunos,
    error: erroAlunos,
  } = useApiData(
    async () => {
      if (!usuarios) return []
      const vinculos = await Promise.all(
        usuarios.map(async (u) =>
          (await adminApi.vinculos(u.id))
            .filter((v) => v.tipo === 'ALUNO' && v.ativo)
            .map((v) => ({ id: v.id, nome: u.nome, matricula: v.matricula })),
        ),
      )
      return vinculos.flat()
    },
    usuarios?.map((u) => u.id).join(',') ?? '',
  )
  const [alunoId, setAlunoId] = useState('')
  const [laboratorioId, setLaboratorioId] = useState('')
  const [mensagem, setMensagem] = useState('')
  async function vincular(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    try {
      await adminApi.vincularBolsa(alunoId, laboratorioId, new Date().toISOString().slice(0, 10))
      setMensagem('Bolsa vinculada.')
      reload()
    } catch (e) {
      setMensagem(e instanceof Error ? e.message : 'Falha ao vincular bolsa')
    }
  }
  async function inativar(id: string) {
    try {
      await adminApi.inativarBolsa(id)
      setMensagem('Bolsa inativada.')
      reload()
    } catch (e) {
      setMensagem(e instanceof Error ? e.message : 'Falha ao inativar bolsa')
    }
  }
  return (
    <>
      <h2>Bolsas ativas</h2>
      {loading ? (
        <p>Carregando...</p>
      ) : error ? (
        <p className="error">{error}</p>
      ) : !data?.length ? (
        <p>Nenhuma bolsa ativa.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Matrícula</th>
                <th>Laboratório</th>
                <th>Início</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {data.map((b) => (
                <tr key={b.id}>
                  <td>{b.matriculaAluno}</td>
                  <td>{b.laboratorioNome}</td>
                  <td>{b.dataInicio}</td>
                  <td>
                    <button onClick={() => inativar(b.id)}>Inativar</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <h3>Vincular bolsa</h3>
      <form className="form-panel" onSubmit={vincular}>
        <label>
          Aluno
          <select
            required
            value={alunoId}
            onChange={(e) => setAlunoId(e.target.value)}
            disabled={carregandoUsuarios || carregandoAlunos || !!erroUsuarios || !!erroAlunos}
          >
            <option value="">
              {carregandoUsuarios || carregandoAlunos ? 'Carregando alunos...' : 'Selecione'}
            </option>
            {alunos?.map((a) => (
              <option key={a.id} value={a.id}>
                {a.nome} · {a.matricula}
              </option>
            ))}
          </select>
        </label>
        {(erroUsuarios || erroAlunos) && (
          <p className="error" role="alert">
            {erroUsuarios || erroAlunos}
          </p>
        )}
        <label>
          Laboratório
          <select required value={laboratorioId} onChange={(e) => setLaboratorioId(e.target.value)}>
            <option value="">Selecione</option>
            {espacos
              ?.filter((e) => e.tipo === 'LABORATORIO')
              .map((e) => (
                <option key={e.id} value={e.id}>
                  {e.nome}
                </option>
              ))}
          </select>
        </label>
        <button>Vincular</button>
      </form>
      {mensagem && <p role="status">{mensagem}</p>}
    </>
  )
}

export default AdminBolsasPage
