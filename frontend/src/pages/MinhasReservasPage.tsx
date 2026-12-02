import { useState } from 'react'
import AppLink from '../routing/AppLink'
import { reservasApi } from '../services/api'
import { useAuth } from '../services/AuthContext'
import { useApiData } from '../services/useApiData'

function MinhasReservasPage() {
  const { usuario } = useAuth()
  const { data, loading, error, reload } = useApiData(
    () => reservasApi.minhas(usuario!.id),
    usuario?.id,
  )
  const [filtro, setFiltro] = useState('')
  const [periodo, setPeriodo] = useState('')
  const [mensagem, setMensagem] = useState('')
  async function cancelar(id: string) {
    try {
      await reservasApi.cancelar(id)
      setMensagem('Reserva cancelada.')
      reload()
    } catch (e) {
      setMensagem(e instanceof Error ? e.message : 'Falha ao cancelar')
    }
  }
  const reservas = (data ?? []).filter(
    (r) =>
      (!filtro || r.situacao === filtro) &&
      (!periodo ||
        (periodo === 'atuais'
          ? new Date(r.fimReserva) >= new Date()
          : new Date(r.fimReserva) < new Date())),
  )
  return (
    <section>
      <div className="toolbar">
        <select
          aria-label="Filtrar situação"
          value={filtro}
          onChange={(e) => setFiltro(e.target.value)}
        >
          <option value="">Todas</option>
          {[...new Set((data ?? []).map((r) => r.situacao))].map((s) => (
            <option key={s}>{s}</option>
          ))}
        </select>
        <select
          aria-label="Filtrar período"
          value={periodo}
          onChange={(e) => setPeriodo(e.target.value)}
        >
          <option value="">Todos os períodos</option>
          <option value="atuais">Atuais</option>
          <option value="anteriores">Anteriores</option>
        </select>
      </div>
      {mensagem && <p role="status">{mensagem}</p>}
      {loading ? (
        <p>Carregando...</p>
      ) : error ? (
        <p className="error">{error}</p>
      ) : reservas.length === 0 ? (
        <p>Nenhuma reserva encontrada.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Espaço</th>
                <th>Início</th>
                <th>Fim</th>
                <th>Situação</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {reservas.map((r) => (
                <tr key={r.id}>
                  <td>
                    <AppLink to={`/espacos/${r.espacoId}`}>{r.espacoNome}</AppLink>
                  </td>
                  <td>{new Date(r.inicioReserva).toLocaleString('pt-BR')}</td>
                  <td>{new Date(r.fimReserva).toLocaleString('pt-BR')}</td>
                  <td>{r.situacao}</td>
                  <td>
                    {['EM_ANALISE', 'ATIVA'].includes(r.situacao) && (
                      <button onClick={() => cancelar(r.id)}>Cancelar</button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}

export default MinhasReservasPage
