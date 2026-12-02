import AppLink from '../routing/AppLink'

function NotFoundPage() {
  return (
    <section className="placeholder">
      <p>Esta página não existe.</p>
      <AppLink to="/espacos">Voltar para Início</AppLink>
    </section>
  )
}

export default NotFoundPage
