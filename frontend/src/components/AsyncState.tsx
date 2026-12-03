import type { ReactNode } from 'react'
import EmptyState from './EmptyState'
import LoadingSkeleton from './LoadingSkeleton'

type AsyncStateProps = {
  loading: boolean
  error: string | null
  isEmpty: boolean
  emptyTitle: string
  emptyDescription: string
  children: ReactNode
}

export default function AsyncState({
  loading,
  error,
  isEmpty,
  emptyTitle,
  emptyDescription,
  children,
}: AsyncStateProps) {
  if (loading) return <LoadingSkeleton />
  if (error)
    return (
      <p className="error" role="alert">
        {error}
      </p>
    )
  if (isEmpty) return <EmptyState title={emptyTitle} description={emptyDescription} />
  return children
}
