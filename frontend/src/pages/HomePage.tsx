import ApiStatus from '../components/ApiStatus'
import '../App.css'

function HomePage() {
  return (
    <main className="page">
      <div className="content">
        <p className="eyebrow">UFRN · Linguagens de Programação II</p>
        <h1>Sistema de Reserva de Espaços Universitários</h1>
        <p className="description">
          Projeto acadêmico para organizar a consulta e a reserva de ambientes
          universitários. As funcionalidades do sistema serão definidas após a
          conclusão da modelagem pela equipe.
        </p>
        <ApiStatus />
        <p className="footer">Projeto em fase inicial de desenvolvimento.</p>
      </div>
    </main>
  )
}

export default HomePage
