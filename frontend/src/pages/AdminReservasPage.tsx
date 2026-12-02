import { useState } from 'react'
import { reservasApi } from '../services/api'
import { useApiData } from '../services/useApiData'

function AdminReservasPage() {
  const { data, loading, error, reload } = useApiData(reservasApi.pendentes)
  const [mensagem, setMensagem] = useState('')
  async function decidir(id: string, aprovar: boolean) {
    try {
      if (aprovar) await reservasApi.aprovar(id)
      else {
        const motivo = window.prompt('Motivo da rejeição:')
        if (!motivo) return
        await reservasApi.rejeitar(id, motivo)
      }
      setMensagem('Reserva atualizada.')
      reload()
    } catch (e) {
      setMensagem(e instanceof Error ? e.message : 'Falha ao atualizar')
    }
  }
  return (
    <>
      <h2>Solicitações de reserva</h2>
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
                    <button onClick={() => decidir(r.id, true)}>Aprovar</button>{' '}
                    <button onClick={() => decidir(r.id, false)}>Rejeitar</button>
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

export default AdminReservasPage
