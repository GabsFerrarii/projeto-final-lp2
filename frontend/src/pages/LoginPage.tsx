import { useState, type SubmitEvent } from 'react'
import FormField from '../components/FormField'
import { navigate } from '../routing/navigate'
import { authApi } from '../services/api'
import { errorMessage, notify } from '../services/notifications'
import { useAuth } from '../services/AuthContext'

function LoginPage() {
  const { atualizar } = useAuth()
  const [login, setLogin] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)
  async function entrar(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      const usuario = await authApi.login(login.trim(), senha)
      atualizar(usuario)
      notify.success('Login realizado.', `Olá, ${usuario.nome}.`)
      navigate('/espacos')
    } catch (e) {
      setErro(errorMessage(e, 'Falha no login'))
    } finally {
      setEnviando(false)
    }
  }
  return (
    <section className="login-composition">
      <div className="login-story">
        <span className="login-seal" aria-hidden="true">
          <i />
          <i />
          <i />
        </span>
        <h1>A universidade acontece em muitos lugares.</h1>
        <p className="login-copy">
          Encontre um ambiente para sua próxima aula, encontro ou atividade acadêmica.
        </p>
      </div>
      <form className="login-form" onSubmit={entrar}>
        <div className="login-form-heading">
          <h2>Entrar</h2>
          <span>Entre com os dados da sua conta institucional.</span>
        </div>
        <FormField label="Login" className="login-field">
          <input
            required
            value={login}
            onChange={(e) => setLogin(e.target.value)}
            autoComplete="username"
            placeholder="Seu login institucional"
          />
        </FormField>
        <FormField label="Senha" className="login-field">
          <input
            required
            type="password"
            value={senha}
            onChange={(e) => setSenha(e.target.value)}
            autoComplete="current-password"
            placeholder="Sua senha"
          />
        </FormField>
        {erro && (
          <p className="error login-error" role="alert">
            {erro}
          </p>
        )}
        <button className="login-submit" disabled={enviando}>
          {enviando ? 'Entrando...' : 'Entrar na plataforma'}
        </button>
        <p className="login-help">Problemas com o acesso? Procure o suporte da sua unidade.</p>
      </form>
    </section>
  )
}

export default LoginPage
