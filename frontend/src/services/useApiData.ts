import { useCallback, useEffect, useRef, useState } from 'react'

export function useApiData<T>(load: () => Promise<T>, key = '', enabled = true) {
  const loadRef = useRef(load)
  useEffect(() => {
    loadRef.current = load
  })
  const [data, setData] = useState<T | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const reload = useCallback(() => {
    setLoading(true)
    setError('')
    loadRef
      .current()
      .then(setData)
      .catch((e: unknown) => setError(e instanceof Error ? e.message : 'Falha na consulta'))
      .finally(() => setLoading(false))
  }, [])
  useEffect(() => {
    if (!enabled) {
      setLoading(false)
      return
    }
    queueMicrotask(reload)
  }, [reload, key, enabled])
  return { data, loading, error, reload }
}
