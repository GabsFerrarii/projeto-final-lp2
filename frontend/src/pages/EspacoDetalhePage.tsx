import AppLink from '../routing/AppLink'
import LoadingSkeleton from '../components/LoadingSkeleton'
import { espacosApi } from '../services/api'
import { useApiData } from '../services/useApiData'

function EspacoDetalhePage({ id }: { id: string }) {
  const { data: espaco, loading, error } = useApiData(() => espacosApi.buscar(id), id)
  if (loading) return <LoadingSkeleton />
  if (error) return <p className="error">{error}</p>
  if (!espaco) return null
  return (
    <section className="detail-panel">
      <h2>{espaco.nome}</h2>
      <dl>
        <dt>Tipo</dt>
        <dd>{espaco.tipo.replaceAll('_', ' ')}</dd>
        <dt>Departamento</dt>
        <dd>{espaco.departamento}</dd>
        <dt>Capacidade</dt>
        <dd>{espaco.capacidade}</dd>
        <dt>Projetores</dt>
        <dd>{espaco.qtdProjetores}</dd>
        {espaco.area !== null && (
          <>
            <dt>Área</dt>
            <dd>{espaco.area} m²</dd>
          </>
        )}
        {espaco.possuiSistemaDeSom !== null && (
          <>
            <dt>Sistema de som</dt>
            <dd>{espaco.possuiSistemaDeSom ? 'Sim' : 'Não'}</dd>
          </>
        )}
      </dl>
      <AppLink className="button-link" to={`/reservas?espaco=${espaco.id}`}>
        Reservar
      </AppLink>
    </section>
  )
}
export default EspacoDetalhePage
