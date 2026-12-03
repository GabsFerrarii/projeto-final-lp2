export type Usuario = {
  id: string
  nome: string
  login: string | null
  permissao: 'USUARIO_PADRAO' | 'ADMINISTRADOR'
}
export type Espaco = {
  id: string
  tipo: string
  nome: string
  departamento: string
  capacidade: number
  reservado: boolean
  qtdProjetores: number
  area: number | null
  possuiSistemaDeSom: boolean | null
}
export type Reserva = {
  id: string
  solicitanteId: string
  solicitanteNome: string
  espacoId: string
  espacoNome: string
  inicioReserva: string
  fimReserva: string
  qtdPessoas: number
  situacao: string
  motivoRecusa: string | null
}
export type Vinculo = {
  id: string
  tipo: string
  matricula: string
  dataInicio: string
  dataFim: string | null
  ativo: boolean
}
export type Bloqueio = {
  id: string
  usuarioNome: string
  reservaId: string
  status: string
  vigente: boolean
  dataCriacao: string
  dataLiberacao: string | null
  solicitacaoDesbloqueioId: string | null
}
export type Solicitacao = {
  id: string
  bloqueioId: string
  usuarioId: string
  usuarioNome: string
  justificativa: string
  situacao: string
  parecerAdmin: string | null
}
export type UsuarioResumo = {
  id: string
  nome: string
  login: string | null
  administradorAtivo: boolean
}
export type Bolsa = {
  id: string
  alunoId: string
  usuarioId: string
  matriculaAluno: string
  laboratorioId: string
  laboratorioNome: string
  dataInicio: string
  dataFim: string | null
  ativo: boolean
}

let csrfToken: string | null = null

export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  const method = options.method?.toUpperCase() ?? 'GET'
  if (!['GET', 'HEAD', 'OPTIONS'].includes(method) && !csrfToken) {
    const csrf = await fetch('/api/auth/csrf', { credentials: 'same-origin' })
    if (!csrf.ok) throw new Error('Não foi possível iniciar a sessão segura.')
    csrfToken = ((await csrf.json()) as { token: string }).token
  }
  const response = await fetch(`/api${path}`, {
    ...options,
    credentials: 'same-origin',
    headers: {
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...(!['GET', 'HEAD', 'OPTIONS'].includes(method) ? { 'X-XSRF-TOKEN': csrfToken ?? '' } : {}),
      ...options.headers,
    },
  })
  if (!response.ok) {
    let message = `Erro HTTP ${response.status}`
    try {
      message = ((await response.json()) as { mensagem?: string }).mensagem ?? message
    } catch {
      /* resposta sem JSON */
    }
    if (response.status === 401 || response.status === 403) csrfToken = null
    if (response.status === 401) window.dispatchEvent(new Event('auth-expired'))
    throw new Error(message)
  }
  if (response.status === 204) return undefined as T
  return response.json() as Promise<T>
}

export const authApi = {
  me: () => api<Usuario>('/auth/me'),
  login: (login: string, senha: string) =>
    api<Usuario>('/auth/login', { method: 'POST', body: JSON.stringify({ login, senha }) }),
  logout: () => api<void>('/auth/logout', { method: 'POST' }),
}
export const espacosApi = {
  listar: () => api<Espaco[]>('/espacos'),
  buscar: (id: string) => api<Espaco>(`/espacos/${id}`),
  cadastrar: (dados: object) =>
    api<Espaco>('/espacos', { method: 'POST', body: JSON.stringify(dados) }),
  atualizar: (id: string, dados: object) =>
    api<Espaco>(`/espacos/${id}`, { method: 'PUT', body: JSON.stringify(dados) }),
  excluir: (id: string) => api<void>(`/espacos/${id}`, { method: 'DELETE' }),
}
export const reservasApi = {
  minhas: (id: string) => api<Reserva[]>(`/reservas/usuario/${id}`),
  porEspaco: (id: string) => api<Reserva[]>(`/reservas/espaco/${id}`),
  pendentes: () => api<Reserva[]>('/reservas/em-analise'),
  solicitar: (dados: object) =>
    api<Reserva>('/reservas', { method: 'POST', body: JSON.stringify(dados) }),
  cancelar: (id: string) =>
    api<Reserva>(`/reservas/${id}/cancelar`, { method: 'POST', body: '{}' }),
  aprovar: (id: string) => api<Reserva>(`/reservas/${id}/aprovar`, { method: 'POST', body: '{}' }),
  rejeitar: (id: string, motivo: string) =>
    api<Reserva>(`/reservas/${id}/rejeitar`, { method: 'POST', body: JSON.stringify({ motivo }) }),
}
export const perfilApi = {
  vinculos: (id: string) => api<Vinculo[]>(`/usuarios/${id}/vinculos`),
  cadastrarVinculoAluno: (
    id: string,
    matricula: string,
    dataInicio: string,
    dataFim: string | null,
  ) =>
    api<Vinculo>(`/usuarios/${id}/vinculos/aluno`, {
      method: 'POST',
      body: JSON.stringify({ matricula, dataInicio, dataFim }),
    }),
  bloqueios: (id: string) => api<Bloqueio[]>(`/bloqueios/usuario/${id}`),
  solicitacoes: (id: string) => api<Solicitacao[]>(`/solicitacoes-desbloqueio/usuario/${id}`),
  solicitarDesbloqueio: (bloqueioId: string, justificativa: string) =>
    api<Solicitacao>('/solicitacoes-desbloqueio', {
      method: 'POST',
      body: JSON.stringify({ bloqueioId, justificativa }),
    }),
}
export const adminApi = {
  usuarios: () => api<UsuarioResumo[]>('/usuarios'),
  bloqueiosUsuario: (id: string) => api<Bloqueio[]>(`/bloqueios/usuario/${id}`),
  registrarNaoComparecimento: (reservaId: string) =>
    api<Bloqueio>('/bloqueios/nao-comparecimento', {
      method: 'POST',
      body: JSON.stringify({ reservaId }),
    }),
  cadastrarUsuario: (nome: string, senha: string) =>
    api<UsuarioResumo>('/usuarios', { method: 'POST', body: JSON.stringify({ nome, senha }) }),
  cadastrarVinculoProfessor: (id: string, matricula: string, dataInicio: string) =>
    api<Vinculo>(`/usuarios/${id}/vinculos/professor`, {
      method: 'POST',
      body: JSON.stringify({ matricula, dataInicio }),
    }),
  nomearAdministrador: (id: string) =>
    api<UsuarioResumo>(`/usuarios/${id}/administrador`, { method: 'POST', body: '{}' }),
  vinculos: (id: string) => api<Vinculo[]>(`/usuarios/${id}/vinculos`),
  associarLaboratorio: (usuarioId: string, laboratorioId: string) =>
    api<Vinculo>(`/usuarios/${usuarioId}/vinculos/professor/laboratorios/${laboratorioId}`, {
      method: 'POST',
      body: '{}',
    }),
  bolsas: () => api<Bolsa[]>('/bolsas'),
  vincularBolsa: (alunoId: string, laboratorioId: string, dataInicio: string) =>
    api<Bolsa>('/bolsas', {
      method: 'POST',
      body: JSON.stringify({ alunoId, laboratorioId, dataInicio }),
    }),
  inativarBolsa: (id: string) =>
    api<Bolsa>(`/bolsas/${id}/inativar`, { method: 'POST', body: '{}' }),
  solicitacoesPendentes: () => api<Solicitacao[]>('/solicitacoes-desbloqueio/pendentes'),
  avaliarDesbloqueio: (id: string, acatar: boolean, parecer: string) =>
    api<Solicitacao>(`/solicitacoes-desbloqueio/${id}/avaliar`, {
      method: 'POST',
      body: JSON.stringify({ acatar, parecer }),
    }),
}
