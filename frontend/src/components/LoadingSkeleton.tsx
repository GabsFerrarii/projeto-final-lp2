type LoadingSkeletonProps = {
  rows?: number
}

export default function LoadingSkeleton({ rows = 3 }: LoadingSkeletonProps) {
  return (
    <div className="skeleton-list" role="status" aria-label="Carregando conteúdo">
      {Array.from({ length: rows }, (_, index) => (
        <div className="skeleton-row" key={index} aria-hidden="true">
          <span className="skeleton-block skeleton-icon" />
          <span className="skeleton-copy">
            <i className="skeleton-block skeleton-title" />
            <i className="skeleton-block skeleton-line" />
          </span>
          <i className="skeleton-block skeleton-trailing" />
        </div>
      ))}
    </div>
  )
}
