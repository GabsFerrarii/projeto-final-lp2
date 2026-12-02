import { useState, type SubmitEvent } from 'react'
import FormField from '../components/FormField'
import { navigate } from '../routing/navigate'
import { authApi } from '../services/api'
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
      atualizar(await authApi.login(login.trim(), senha))
      navigate('/espacos')
    } catch (e) {
      setErro(e instanceof Error ? e.message : 'Falha no login')
    } finally {
      setEnviando(false)
    }
  }
  return (
    <form className="form-panel" onSubmit={entrar}>
      <FormField label="Login">
        <input
          required
          value={login}
          onChange={(e) => setLogin(e.target.value)}
          autoComplete="username"
        />
      </FormField>
      <FormField label="Senha">
        <input
          required
          type="password"
          value={senha}
          onChange={(e) => setSenha(e.target.value)}
          autoComplete="current-password"
        />
      </FormField>
      {erro && (
        <p className="error" role="alert">
          {erro}
        </p>
      )}
      <button disabled={enviando}>{enviando ? 'Entrando...' : 'Entrar'}</button>
    </form>
  )
}

export default LoginPage
