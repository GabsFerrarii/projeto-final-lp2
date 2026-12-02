type PagePlaceholderProps = {
  description: string
}

function PagePlaceholder({ description }: PagePlaceholderProps) {
  return (
    <section className="placeholder" aria-labelledby="placeholder-heading">
      <h2 id="placeholder-heading">Em desenvolvimento</h2>
      <p>{description}</p>
    </section>
  )
}

export default PagePlaceholder
