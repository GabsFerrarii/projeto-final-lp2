import { useState } from 'react'
import AppLink from '../routing/AppLink'
import AsyncState from '../components/AsyncState'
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
    <section className="spaces-page">
      <div className="catalog-intro">
        <p>Encontre o lugar certo para a sua atividade acadêmica.</p>
        <AppLink className="button-link" to="/reservas">
          Solicitar uma reserva
        </AppLink>
      </div>
      <div className="catalog-toolbar">
        <label className="search-field">
          <span className="search-icon" aria-hidden="true" />
          <input
            type="search"
            aria-label="Filtrar espaços"
            placeholder="Buscar por nome"
            value={filtro}
            onChange={(e) => setFiltro(e.target.value)}
          />
        </label>
        <label className="filter-field">
          <span>Tipo de espaço</span>
          <select
            aria-label="Tipo de espaço"
            value={tipo}
            onChange={(e) => setTipo(e.target.value)}
          >
            <option value="">Todos os tipos</option>
            <option value="SALA_DE_AULA">Sala de aula</option>
            <option value="AUDITORIO">Auditório</option>
            <option value="LABORATORIO">Laboratório</option>
          </select>
        </label>
      </div>
      <AsyncState
        loading={loading}
        error={error}
        isEmpty={espacos.length === 0}
        emptyTitle={data?.length ? 'Nenhum espaço corresponde à busca.' : 'Nenhum espaço disponível.'}
        emptyDescription={
          data?.length
            ? 'Tente outro nome ou tipo de espaço para ampliar os resultados.'
            : 'Os espaços disponíveis para consulta aparecerão nesta lista.'
        }
      >
        <div className="space-grid">
          {espacos.map((e) => (
            <article
              className={`space-card space-card-${e.tipo.toLowerCase().replaceAll('_', '-')}`}
              key={e.id}
            >
              <div className="space-card-visual">
                <div
                  className="space-visual-plan"
                  role="img"
                  aria-label={`${e.capacidade} lugares de capacidade`}
                >
                  <strong className="space-capacity-mark">{e.capacidade}</strong>
                  <span className="capacity-unit">lugares</span>
                </div>
                <span className="space-coordinate" aria-hidden="true">
                  Capacidade
                </span>
              </div>
              <div className="space-card-body">
                <span className="space-kind">{e.tipo.replaceAll('_', ' ')}</span>
                <h2>{e.nome}</h2>
                <p className="space-department">{e.departamento}</p>
                <AppLink className="space-card-link" to={`/espacos/${e.id}`}>
                  Ver detalhes
                </AppLink>
              </div>
            </article>
          ))}
        </div>
      </AsyncState>
    </section>
  )
}

export default EspacosPage
