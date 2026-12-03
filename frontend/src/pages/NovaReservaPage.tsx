import { useState, type SubmitEvent } from 'react'
import LoadingSkeleton from '../components/LoadingSkeleton'
import { navigate } from '../routing/navigate'
import { espacosApi, reservasApi } from '../services/api'
import { errorMessage, notify } from '../services/notifications'
import { useApiData } from '../services/useApiData'

function NovaReservaPage() {
  const { data: espacos, loading, error } = useApiData(espacosApi.listar)
  const [espacoId, setEspacoId] = useState(
    new URLSearchParams(window.location.search).get('espaco') ?? '',
  )
  const [inicioReserva, setInicio] = useState('')
  const [fimReserva, setFim] = useState('')
  const [qtdPessoas, setQuantidade] = useState('')
  const [enviando, setEnviando] = useState(false)
  async function solicitar(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    if (new Date(fimReserva) <= new Date(inicioReserva)) {
      notify.warning('Confira o período', 'O horário final deve ser posterior ao horário inicial.')
      return
    }
    setEnviando(true)
    try {
      await reservasApi.solicitar({
        espacoId,
        inicioReserva,
        fimReserva,
        qtdPessoas: Number(qtdPessoas),
      })
      notify.success('Solicitação enviada.', 'Acompanhe a decisão em Minhas reservas.')
      navigate('/espacos')
    } catch (e) {
      notify.error(errorMessage(e, 'Falha ao enviar a solicitação'))
    } finally {
      setEnviando(false)
    }
  }
  if (loading) return <LoadingSkeleton />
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
      <button disabled={enviando}>{enviando ? 'Enviando...' : 'Solicitar reserva'}</button>
    </form>
  )
}

export default NovaReservaPage
