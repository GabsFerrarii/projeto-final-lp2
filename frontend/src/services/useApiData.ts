import { useCallback, useEffect, useRef, useState } from 'react'

export function useApiData<T>(load: () => Promise<T>, key = '') {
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
    queueMicrotask(reload)
  }, [reload, key])
  return { data, loading, error, reload }
}
