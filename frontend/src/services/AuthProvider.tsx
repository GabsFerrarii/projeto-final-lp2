import { useEffect, useState, type ReactNode } from 'react'
import { authApi, type Usuario } from './api'
import { Context } from './AuthContext'

export function AuthProvider({ children }: { children: ReactNode }) {
  const [usuario, atualizar] = useState<Usuario | null>(null)
  const [carregando, setCarregando] = useState(true)
  useEffect(() => {
    authApi
      .me()
      .then(atualizar)
      .catch(() => atualizar(null))
      .finally(() => setCarregando(false))
  }, [])
  useEffect(() => {
    const expired = () => atualizar(null)
    window.addEventListener('auth-expired', expired)
    return () => window.removeEventListener('auth-expired', expired)
  }, [])
  async function sair() {
    await authApi.logout()
    atualizar(null)
  }
  return (
    <Context.Provider value={{ usuario, carregando, atualizar, sair }}>{children}</Context.Provider>
  )
}
