import { useState, type SubmitEvent } from 'react'
import EmptyState from '../components/EmptyState'
import LoadingSkeleton from '../components/LoadingSkeleton'
import Modal from '../components/Modal'
import { adminApi, espacosApi, reservasApi, type Reserva } from '../services/api'
import { errorMessage, notify } from '../services/notifications'
import { useApiData } from '../services/useApiData'

function AdminBloqueiosPage() {
  const { data, loading, error, reload } = useApiData(adminApi.solicitacoesPendentes)
  const bloqueios = useApiData(async () => {
    const usuarios = await adminApi.usuarios()
    return (
      await Promise.all(usuarios.map((usuario) => adminApi.bloqueiosUsuario(usuario.id)))
    ).flat()
  })
  const reservasEmAndamento = useApiData(async () => {
    const espacos = await espacosApi.listar()
    const porEspaco = await Promise.all(espacos.map((espaco) => reservasApi.porEspaco(espaco.id)))
    const agora = Date.now()
    return porEspaco
      .flat()
      .filter(
        (reserva) =>
          reserva.situacao === 'ATIVA' &&
          new Date(reserva.inicioReserva).getTime() <= agora &&
          new Date(reserva.fimReserva).getTime() > agora,
      )
      .sort((a, b) => a.inicioReserva.localeCompare(b.inicioReserva))
  })
  const [avaliacao, setAvaliacao] = useState<{ id: string; acatar: boolean } | null>(null)
  const [reservaMarcando, setReservaMarcando] = useState<Reserva | null>(null)
  const [parecer, setParecer] = useState('')
  const [enviando, setEnviando] = useState(false)
  const [registrando, setRegistrando] = useState(false)
  async function decidir(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!avaliacao || !parecer.trim()) return
    setEnviando(true)
    try {
      await adminApi.avaliarDesbloqueio(avaliacao.id, avaliacao.acatar, parecer.trim())
      notify.success('Pedido de desbloqueio avaliado.')
      setAvaliacao(null)
      setParecer('')
      reload()
      bloqueios.reload()
    } catch (e) {
      notify.error(errorMessage(e, 'Falha na avaliação'))
    } finally {
      setEnviando(false)
    }
  }

  async function registrarNaoComparecimento() {
    if (!reservaMarcando) return
    setRegistrando(true)
    try {
      await adminApi.registrarNaoComparecimento(reservaMarcando.id)
      notify.success('Não comparecimento registrado.', 'O bloqueio foi aplicado ao usuário.')
      setReservaMarcando(null)
      reservasEmAndamento.reload()
      bloqueios.reload()
    } catch (e) {
      notify.error(errorMessage(e, 'Falha ao registrar não comparecimento'))
    } finally {
      setRegistrando(false)
    }
  }

  return (
    <>
      <p className="section-description">
        Revise os pedidos enviados por usuários e consulte os bloqueios registrados. A decisão de
        desbloqueio exige um parecer administrativo.
      </p>
      <h2>Reservas em andamento</h2>
      <p className="section-description">
        Registre o não comparecimento somente depois do início da reserva e após confirmar a
        ausência. Essa ação cria um bloqueio para o usuário.
      </p>
      {reservasEmAndamento.loading ? (
        <LoadingSkeleton />
      ) : reservasEmAndamento.error ? (
        <p className="error">{reservasEmAndamento.error}</p>
      ) : !reservasEmAndamento.data?.length ? (
        <EmptyState
          title="Não há reservas em andamento para revisar agora."
          description="Reservas que estejam dentro do horário reservado aparecerão aqui para avaliação de não comparecimento."
        />
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Usuário</th>
                <th>Espaço</th>
                <th>Início</th>
                <th>Fim</th>
                <th>Ação</th>
              </tr>
            </thead>
            <tbody>
              {reservasEmAndamento.data.map((reserva) => (
                <tr key={reserva.id}>
                  <td>{reserva.solicitanteNome}</td>
                  <td>{reserva.espacoNome}</td>
                  <td>{new Date(reserva.inicioReserva).toLocaleString('pt-BR')}</td>
                  <td>{new Date(reserva.fimReserva).toLocaleString('pt-BR')}</td>
                  <td>
                    <button
                      className="button-secondary"
                      type="button"
                      onClick={() => setReservaMarcando(reserva)}
                    >
                      Registrar falta
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <h2>Bloqueios registrados</h2>
      {bloqueios.loading ? (
        <LoadingSkeleton />
      ) : bloqueios.error ? (
        <p className="error">{bloqueios.error}</p>
      ) : !bloqueios.data?.length ? (
        <EmptyState
          title="Nenhum bloqueio registrado."
          description="Quando um bloqueio for aplicado, ele aparecerá nesta lista com sua situação e data de criação."
        />
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Usuário</th>
                <th>Situação</th>
                <th>Criado em</th>
              </tr>
            </thead>
            <tbody>
              {bloqueios.data.map((b) => (
                <tr key={b.id}>
                  <td>{b.usuarioNome}</td>
                  <td>{b.status}</td>
                  <td>{new Date(b.dataCriacao).toLocaleString('pt-BR')}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <h2>Pedidos de desbloqueio em análise</h2>
      {loading ? (
        <LoadingSkeleton />
      ) : error ? (
        <p className="error">{error}</p>
      ) : !data?.length ? (
        <EmptyState
          title="Não há pedidos aguardando análise."
          description="Novos pedidos de desbloqueio enviados pelos usuários aparecerão aqui."
        />
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Usuário</th>
                <th>Justificativa</th>
                <th>Ações</th>
              </tr>
            </thead>
            <tbody>
              {data.map((s) => (
                <tr key={s.id}>
                  <td>{s.usuarioNome}</td>
                  <td>{s.justificativa}</td>
                  <td>
                    <button
                      onClick={() => {
                        setAvaliacao({ id: s.id, acatar: true })
                        setParecer('')
                      }}
                    >
                      Acatar
                    </button>{' '}
                    <button
                      className="button-secondary"
                      onClick={() => {
                        setAvaliacao({ id: s.id, acatar: false })
                        setParecer('')
                      }}
                    >
                      Rejeitar
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {avaliacao && (
        <Modal
          title={avaliacao.acatar ? 'Acatar solicitação' : 'Rejeitar solicitação'}
          onClose={() => setAvaliacao(null)}
        >
          <form className="dialog-form" onSubmit={decidir}>
            <label>
              Parecer
              <textarea
                required
                autoFocus
                value={parecer}
                onChange={(event) => setParecer(event.target.value)}
              />
            </label>
            <div className="toolbar">
              <button disabled={enviando || !parecer.trim()}>
                {enviando ? 'Enviando…' : 'Confirmar avaliação'}
              </button>
              <button className="button-secondary" type="button" onClick={() => setAvaliacao(null)}>
                Cancelar
              </button>
            </div>
          </form>
        </Modal>
      )}
      {reservaMarcando && (
        <Modal
          title="Registrar não comparecimento"
          onClose={() => {
            if (!registrando) setReservaMarcando(null)
          }}
        >
          <p>
            Confirme que o usuário não compareceu. O registro altera a situação da reserva e aplica
            um bloqueio.
          </p>
          <dl className="no-show-reservation-context">
            <dt>Usuário</dt>
            <dd>{reservaMarcando.solicitanteNome}</dd>
            <dt>Espaço</dt>
            <dd>{reservaMarcando.espacoNome}</dd>
            <dt>Horário</dt>
            <dd>
              {new Date(reservaMarcando.inicioReserva).toLocaleString('pt-BR')} –{' '}
              {new Date(reservaMarcando.fimReserva).toLocaleString('pt-BR')}
            </dd>
          </dl>
          <div className="toolbar">
            <button
              className="button-danger"
              disabled={registrando}
              onClick={() => void registrarNaoComparecimento()}
            >
              {registrando ? 'Registrando…' : 'Confirmar e aplicar bloqueio'}
            </button>
            <button
              className="button-secondary"
              type="button"
              disabled={registrando}
              onClick={() => setReservaMarcando(null)}
            >
              Cancelar
            </button>
          </div>
        </Modal>
      )}
    </>
  )
}

export default AdminBloqueiosPage
