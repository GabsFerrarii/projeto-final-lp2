package br.ufrn.lp2.reservaespacos.service;

import br.ufrn.lp2.reservaespacos.domain.Espaco;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.exception.RecursoNaoEncontradoException;
import br.ufrn.lp2.reservaespacos.repository.EspacoRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EspacoService {
    private final EspacoRepository espacos;

    public EspacoService(EspacoRepository espacos) {
        this.espacos = espacos;
    }

    @Transactional(readOnly = true)
    public Espaco buscar(UUID id) {
        return espacos.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Espaco nao encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public List<Espaco> listar() {
        return espacos.findAll();
    }

    @Transactional(readOnly = true)
    public List<Espaco> buscarPorNome(String nome) {
        return espacos.findByNomeContainingIgnoreCase(nome);
    }

    @Transactional(readOnly = true)
    public List<Espaco> buscarPorDepartamento(String departamento) {
        return espacos.findByDepartamentoIgnoreCase(departamento);
    }

    @Transactional(readOnly = true)
    public List<Espaco> buscarPorCapacidadeMinima(int capacidade) {
        return espacos.findByCapacidadeGreaterThanEqual(capacidade);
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

    @Transactional(readOnly = true)
    public boolean podeSerReservadoPor(UUID espacoId, Usuario usuario) {
        return buscar(espacoId).podeSerReservadoPor(usuario);
    }
}
