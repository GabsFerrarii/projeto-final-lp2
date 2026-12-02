import { useState, type SubmitEvent } from 'react'
import { espacosApi, reservasApi } from '../services/api'
import { useApiData } from '../services/useApiData'
import AppLink from '../routing/AppLink'

function NovaReservaPage() {
  const { data: espacos, loading, error } = useApiData(espacosApi.listar)
  const [espacoId, setEspacoId] = useState(
    new URLSearchParams(window.location.search).get('espaco') ?? '',
  )
  const [inicioReserva, setInicio] = useState('')
  const [fimReserva, setFim] = useState('')
  const [qtdPessoas, setQuantidade] = useState('')
  const [resultado, setResultado] = useState('')
  const [enviando, setEnviando] = useState(false)
  async function solicitar(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setResultado('')
    setEnviando(true)
    try {
      await reservasApi.solicitar({
        espacoId,
        inicioReserva,
        fimReserva,
        qtdPessoas: Number(qtdPessoas),
      })
      setResultado('Solicitação enviada.')
    } catch (e) {
      setResultado(e instanceof Error ? e.message : 'Falha na solicitação')
    } finally {
      setEnviando(false)
    }
  }
  if (loading) return <p>Carregando...</p>
  if (error) return <p className="error">{error}</p>
  return (
    <form className="form-panel" onSubmit={solicitar}>
      <label>
        Espaço
        <select required value={espacoId} onChange={(e) => setEspacoId(e.target.value)}>
          <option value="">Selecione</option>
          {espacos?.map((e) => (
            <option key={e.id} value={e.id}>
              {e.nome} ({e.tipo.replaceAll('_', ' ')})
            </option>
          ))}
        </select>
      </label>
      <label>
        Início
        <input
          required
          type="datetime-local"
          value={inicioReserva}
          onChange={(e) => setInicio(e.target.value)}
        />
      </label>
      <label>
        Fim
        <input
          required
          type="datetime-local"
          value={fimReserva}
          onChange={(e) => setFim(e.target.value)}
        />
      </label>
      <label>
        Quantidade de pessoas
        <input
          required
          type="number"
          min="1"
          step="1"
          value={qtdPessoas}
          onChange={(e) => setQuantidade(e.target.value.replace(/^0+(?=\d)/, ''))}
        />
      </label>
      {resultado && <p role="status">{resultado}</p>}
      <button disabled={enviando}>{enviando ? 'Enviando...' : 'Solicitar reserva'}</button>
      <AppLink to="/reservas/minhas">Minhas reservas</AppLink>
    </form>
  )
}

export default NovaReservaPage
