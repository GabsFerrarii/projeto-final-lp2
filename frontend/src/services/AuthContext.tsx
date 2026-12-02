import { createContext, useContext } from 'react'
import type { Usuario } from './api'

export type AuthState = {
  usuario: Usuario | null
  carregando: boolean
  atualizar: (usuario: Usuario | null) => void
  sair: () => Promise<void>
}
export const Context = createContext<AuthState | null>(null)

export function useAuth() {
  const state = useContext(Context)
  if (!state) throw new Error('AuthProvider ausente')
  return state
}
