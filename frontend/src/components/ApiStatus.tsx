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
    const check = () => {
      if (document.visibilityState === 'hidden') return
      getHealth(controller.signal)
        .then((health) => setState(health.status === 'UP' ? 'connected' : 'unavailable'))
        .catch(() => {
          if (!controller.signal.aborted) setState('unavailable')
        })
    }
    check()
    const interval = window.setInterval(check, 60_000)
    window.addEventListener('focus', check)
    document.addEventListener('visibilitychange', check)
    return () => {
      controller.abort()
      window.clearInterval(interval)
      window.removeEventListener('focus', check)
      document.removeEventListener('visibilitychange', check)
    }
  }, [])

  return (
    <div className="connection" data-state={state} role="status" aria-live="polite">
      {labels[state]}
    </div>
  )
}

export default ApiStatus
