import { useState, type FormEvent } from 'react'
import { navigate } from '../routing/navigate'
import { authApi } from '../services/api'
import { useAuth } from '../services/AuthContext'

function LoginPage() {
  const { atualizar } = useAuth()
  const [login, setLogin] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)
  async function entrar(event: FormEvent) {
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
      <label>
        Login
        <input
          required
          value={login}
          onChange={(e) => setLogin(e.target.value)}
          autoComplete="username"
        />
      </label>
      <label>
        Senha
        <input
          required
          type="password"
          value={senha}
          onChange={(e) => setSenha(e.target.value)}
          autoComplete="current-password"
        />
      </label>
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
