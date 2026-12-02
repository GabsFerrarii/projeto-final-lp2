import { useState } from 'react'
import AppLink from '../routing/AppLink'
import { espacosApi, type Espaco } from '../services/api'
import { useApiData } from '../services/useApiData'

function EspacosPage() {
  const { data, loading, error } = useApiData(espacosApi.listar)
  const [filtro, setFiltro] = useState('')
  const [tipo, setTipo] = useState('')
  const espacos = (data ?? []).filter(
    (e: Espaco) =>
      (!tipo || e.tipo === tipo) &&
      (!filtro || `${e.nome} ${e.departamento}`.toLowerCase().includes(filtro.toLowerCase())),
  )
  return (
    <section>
      <div className="toolbar">
        <input
          aria-label="Filtrar espaços"
          placeholder="Nome ou departamento"
          value={filtro}
          onChange={(e) => setFiltro(e.target.value)}
        />
        <select aria-label="Tipo de espaço" value={tipo} onChange={(e) => setTipo(e.target.value)}>
          <option value="">Todos os tipos</option>
          <option value="SALA_DE_AULA">Sala de aula</option>
          <option value="AUDITORIO">Auditório</option>
          <option value="LABORATORIO">Laboratório</option>
        </select>
      </div>
      {loading ? (
        <p>Carregando...</p>
      ) : error ? (
        <p className="error">{error}</p>
      ) : espacos.length === 0 ? (
        <p>Nenhum espaço encontrado.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Nome</th>
                <th>Tipo</th>
                <th>Departamento</th>
                <th>Capacidade</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {espacos.map((e) => (
                <tr key={e.id}>
                  <td>{e.nome}</td>
                  <td>{e.tipo.replaceAll('_', ' ')}</td>
                  <td>{e.departamento}</td>
                  <td>{e.capacidade}</td>
                  <td>
                    <AppLink to={`/espacos/${e.id}`}>Detalhes</AppLink>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <AppLink className="button-link" to="/reservas/nova">
        Nova reserva
      </AppLink>
    </section>
  )
}

export default EspacosPage
