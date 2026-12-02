import type { ReactNode } from 'react'

type AsyncStateProps = {
  loading: boolean
  error: string | null
  isEmpty: boolean
  emptyMessage: string
  children: ReactNode
}

export default function AsyncState({
  loading,
  error,
  isEmpty,
  emptyMessage,
  children,
}: AsyncStateProps) {
  if (loading) return <p role="status">Carregando...</p>
  if (error) return <p className="error" role="alert">{error}</p>
  if (isEmpty) return <p>{emptyMessage}</p>
  return children
}
