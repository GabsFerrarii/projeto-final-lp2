import { useState, type SubmitEvent } from 'react'
import EmptyState from '../components/EmptyState'
import LoadingSkeleton from '../components/LoadingSkeleton'
import Modal from '../components/Modal'
import { espacosApi } from '../services/api'
import { errorMessage, notify } from '../services/notifications'
import { useApiData } from '../services/useApiData'

function AdminEspacosPage() {
  const { data, loading, error, reload } = useApiData(espacosApi.listar)
  const [tipo, setTipo] = useState('SALA_DE_AULA')
  const [nome, setNome] = useState('')
  const [departamento, setDepartamento] = useState('')
  const [capacidade, setCapacidade] = useState('')
  const [qtdProjetores, setProjetores] = useState('')
  const [area, setArea] = useState('')
  const [possuiSistemaDeSom, setSom] = useState(false)
  const [editando, setEditando] = useState('')
  const [excluindo, setExcluindo] = useState<{ id: string; nome: string } | null>(null)
  const [exclusaoEmAndamento, setExclusaoEmAndamento] = useState(false)
  async function excluir() {
    if (!excluindo) return
    setExclusaoEmAndamento(true)
    try {
      await espacosApi.excluir(excluindo.id)
      if (editando === excluindo.id) setEditando('')
      setExcluindo(null)
      notify.success('Espaço excluído.')
      reload()
    } catch (e) {
      notify.error(errorMessage(e, 'Falha ao excluir o espaço'))
    } finally {
      setExclusaoEmAndamento(false)
    }
  }
  function selecionar(e: NonNullable<typeof data>[number]) {
    setEditando(e.id)
    setTipo(e.tipo)
    setNome(e.nome)
    setDepartamento(e.departamento)
    setCapacidade(String(e.capacidade))
    setProjetores(String(e.qtdProjetores))
    setArea(e.area == null ? '' : String(e.area))
    setSom(e.possuiSistemaDeSom ?? false)
  }
  async function cadastrar(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    try {
      if (editando)
        await espacosApi.atualizar(editando, {
          nome,
          departamento,
          capacidade: Number(capacidade),
          qtdProjetores: Number(qtdProjetores),
        })
      else
        await espacosApi.cadastrar({
          tipo,
          nome,
          departamento,
          capacidade: Number(capacidade),
          qtdProjetores: Number(qtdProjetores),
          area: Number(area),
          possuiSistemaDeSom,
        })
      setNome('')
      setCapacidade('')
      setProjetores('')
      setArea('')
      setEditando('')
      notify.success(editando ? 'Espaço atualizado.' : 'Espaço cadastrado.')
      reload()
    } catch (e) {
      notify.error(errorMessage(e, 'Falha ao salvar o espaço'))
    }
  }
  return (
    <>
      {loading ? (
        <LoadingSkeleton />
      ) : error ? (
        <p className="error">{error}</p>
      ) : !data?.length ? (
        <EmptyState
          title="Nenhum espaço cadastrado ainda."
          description="Cadastre salas, laboratórios ou auditórios para que apareçam na consulta de espaços."
        />
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Nome</th>
                <th>Tipo</th>
                <th>Departamento</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {data.map((e) => (
                <tr key={e.id}>
                  <td>{e.nome}</td>
                  <td>{e.tipo}</td>
                  <td>{e.departamento}</td>
                  <td>
                    <div className="table-actions">
                      <button onClick={() => selecionar(e)}>Editar</button>
                      <button
                        type="button"
                        className="button-secondary"
                        onClick={() => setExcluindo({ id: e.id, nome: e.nome })}
                      >
                        Excluir
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {excluindo && (
        <Modal title="Excluir espaço" onClose={() => !exclusaoEmAndamento && setExcluindo(null)}>
          <p>Excluir {excluindo.nome}?</p>
          <div className="toolbar">
            <button type="button" disabled={exclusaoEmAndamento} onClick={excluir}>
              {exclusaoEmAndamento ? 'Excluindo…' : 'Confirmar exclusão'}
            </button>
            <button type="button" className="button-secondary" disabled={exclusaoEmAndamento} onClick={() => setExcluindo(null)}>Cancelar</button>
          </div>
        </Modal>
      )}
      <h3>{editando ? 'Editar espaço' : 'Cadastrar espaço'}</h3>
      <form className="form-panel" onSubmit={cadastrar}>
        <label>
          Tipo
          <select disabled={!!editando} value={tipo} onChange={(e) => setTipo(e.target.value)}>
            <option value="SALA_DE_AULA">Sala de aula</option>
            <option value="AUDITORIO">Auditório</option>
            <option value="LABORATORIO">Laboratório</option>
          </select>
        </label>
        <label>
          Nome
          <input required value={nome} onChange={(e) => setNome(e.target.value)} />
        </label>
        <label>
          Departamento
          <input required value={departamento} onChange={(e) => setDepartamento(e.target.value)} />
        </label>
        <label>
          Capacidade
          <input
            required
            min="1"
            step="1"
            type="number"
            value={capacidade}
            onChange={(e) => setCapacidade(e.target.value.replace(/^0+(?=\d)/, ''))}
          />
        </label>
        <label>
          Projetores
          <input
            required
            min="0"
            step="1"
            type="number"
            value={qtdProjetores}
            onChange={(e) => setProjetores(e.target.value.replace(/^0+(?=\d)/, ''))}
          />
        </label>
        {!editando && tipo === 'SALA_DE_AULA' && (
          <label>
            Área (m²)
            <input
              required
              min="1"
              step="1"
              type="number"
              value={area}
              onChange={(e) => setArea(e.target.value.replace(/^0+(?=\d)/, ''))}
            />
          </label>
        )}
        {!editando && tipo === 'AUDITORIO' && (
          <label className="checkbox-field">
            <input
              type="checkbox"
              checked={possuiSistemaDeSom}
              onChange={(e) => setSom(e.target.checked)}
            />{' '}
            Sistema de som
          </label>
        )}
        <div className="toolbar">
          <button>{editando ? 'Salvar' : 'Cadastrar'}</button>
          {editando && (
            <button
              type="button"
              onClick={() => {
                setEditando('')
                setNome('')
                notify.info('Edição cancelada.')
              }}
            >
              Cancelar edição
            </button>
          )}
        </div>
      </form>
    </>
  )
}

export default AdminEspacosPage
