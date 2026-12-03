package br.ufrn.lp2.reservaespacos.service;

import br.ufrn.lp2.reservaespacos.domain.Espaco;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.exception.RecursoNaoEncontradoException;
import br.ufrn.lp2.reservaespacos.exception.OperacaoNaoPermitidaException;
import br.ufrn.lp2.reservaespacos.repository.EspacoRepository;
import br.ufrn.lp2.reservaespacos.repository.ReservaRepository;
import br.ufrn.lp2.reservaespacos.repository.BolsaRepository;
import br.ufrn.lp2.reservaespacos.domain.Laboratorio;
import br.ufrn.lp2.reservaespacos.domain.SituacaoReserva;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EspacoService {
    private final EspacoRepository espacos;
    private final ReservaRepository reservas;
    private final BolsaRepository bolsas;

    public EspacoService(EspacoRepository espacos, ReservaRepository reservas, BolsaRepository bolsas) {
        this.espacos = espacos;
        this.reservas = reservas;
        this.bolsas = bolsas;
    }

    @Transactional(readOnly = true)
    public Espaco buscar(UUID id) {
        return espacos.findById(id).filter(espaco -> !espaco.isExcluido())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Espaco nao encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public List<Espaco> listar() {
        return espacos.findAll().stream().filter(espaco -> !espaco.isExcluido()).toList();
    }

    @Transactional(readOnly = true)
    public List<Espaco> buscarPorNome(String nome) {
        return espacos.findByNomeContainingIgnoreCase(nome).stream().filter(espaco -> !espaco.isExcluido()).toList();
    }

    @Transactional(readOnly = true)
    public List<Espaco> buscarPorDepartamento(String departamento) {
        return espacos.findByDepartamentoIgnoreCase(departamento).stream().filter(espaco -> !espaco.isExcluido()).toList();
    }

    @Transactional(readOnly = true)
    public List<Espaco> buscarPorCapacidadeMinima(int capacidade) {
        return espacos.findByCapacidadeGreaterThanEqual(capacidade).stream().filter(espaco -> !espaco.isExcluido()).toList();
    }

    @Transactional
    public Espaco cadastrar(Espaco espaco) {
        if (espaco == null || espaco.getId() != null) {
            throw new IllegalArgumentException("Informe um novo espaco");
        }
        return espacos.save(espaco);
    }

    @Transactional
    public Espaco atualizar(UUID id, String nome, String departamento, int capacidade, int qtdProjetores) {
        if (nome == null || nome.isBlank() || departamento == null || departamento.isBlank()
            || capacidade <= 0 || qtdProjetores < 0) {
            throw new IllegalArgumentException("Dados do espaco invalidos");
        }
        Espaco espaco = buscar(id);
        espaco.setNome(nome);
        espaco.setDepartamento(departamento);
        espaco.setCapacidade(capacidade);
        espaco.setQtdProjetores(qtdProjetores);
        return espaco;
    }

    @Transactional
    public void excluir(UUID id) {
        Espaco espaco = buscar(id);
        if (reservas.existeReservaQueImpedeExclusao(id, LocalDateTime.now(),
            List.of(SituacaoReserva.EM_ANALISE, SituacaoReserva.ATIVA))) {
            throw new OperacaoNaoPermitidaException("Espaco possui reservas pendentes, ativas ou futuras e nao pode ser excluido");
        }
        if (espaco instanceof Laboratorio laboratorio
            && (bolsas.existsByLaboratorioId(id) || !laboratorio.getProfessores().isEmpty())) {
            throw new OperacaoNaoPermitidaException("Laboratorio possui bolsas ou professores associados e nao pode ser excluido");
        }
        espaco.excluir();
    }

    @Transactional(readOnly = true)
    public boolean podeSerReservadoPor(UUID espacoId, Usuario usuario) {
        return buscar(espacoId).podeSerReservadoPor(usuario);
    }
}
