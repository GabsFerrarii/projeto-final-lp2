import { useEffect, useState } from 'react'
import { getHealth } from '../services/api'

type ConnectionState = 'checking' | 'connected' | 'unavailable'

const labels: Record<ConnectionState, string> = {
  checking: 'Verificando conexão com a API…',
  connected: 'API conectada',
  unavailable: 'API indisponível',
}

function ApiStatus() {
  const [state, setState] = useState<ConnectionState>('checking')

  useEffect(() => {
    const controller = new AbortController()

    getHealth(controller.signal)
      .then((health) => {
        setState(health.status === 'UP' ? 'connected' : 'unavailable')
      })
      .catch(() => {
        if (!controller.signal.aborted) setState('unavailable')
      })

    return () => controller.abort()
  }, [])

  return (
    <div className="connection" data-state={state} role="status" aria-live="polite">
      {labels[state]}
    </div>
  )
}

export default ApiStatus
