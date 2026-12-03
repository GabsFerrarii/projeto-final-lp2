package br.ufrn.lp2.reservaespacos.service;

import br.ufrn.lp2.reservaespacos.domain.Bolsa;
import br.ufrn.lp2.reservaespacos.domain.Espaco;
import br.ufrn.lp2.reservaespacos.domain.Laboratorio;
import br.ufrn.lp2.reservaespacos.domain.PerfilAdministrador;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.domain.VinculoAluno;
import br.ufrn.lp2.reservaespacos.exception.OperacaoNaoPermitidaException;
import br.ufrn.lp2.reservaespacos.exception.RecursoNaoEncontradoException;
import br.ufrn.lp2.reservaespacos.repository.BolsaRepository;
import br.ufrn.lp2.reservaespacos.repository.EspacoRepository;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import br.ufrn.lp2.reservaespacos.repository.VinculoAlunoRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BolsaService {

    private final BolsaRepository bolsas;
    private final UsuarioRepository usuarios;
    private final VinculoAlunoRepository vinculosAluno;
    private final EspacoRepository espacos;

    public BolsaService(
        BolsaRepository bolsas,
        UsuarioRepository usuarios,
        VinculoAlunoRepository vinculosAluno,
        EspacoRepository espacos
    ) {
        this.bolsas = bolsas;
        this.usuarios = usuarios;
        this.vinculosAluno = vinculosAluno;
        this.espacos = espacos;
    }

    @Transactional(readOnly = true)
    public Bolsa buscar(UUID id) {
        return bolsas.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Bolsa nao encontrada: " + id));
    }

    @Transactional(readOnly = true)
    public List<Bolsa> listarAtivas() {
        return bolsas.findByAtivoTrue();
    }

    @Transactional
    public Bolsa vincular(UUID administradorId, UUID alunoId, UUID laboratorioId,
                          LocalDate dataInicio, LocalDate dataFim) {
        PerfilAdministrador admin = buscarAdministradorAtivo(administradorId);
        VinculoAluno aluno = vinculosAluno.findById(alunoId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Vinculo de aluno nao encontrado: " + alunoId));
        Espaco espaco = espacos.findById(laboratorioId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Laboratorio nao encontrado: " + laboratorioId));
        if (espaco.isExcluido()) {
            throw new RecursoNaoEncontradoException("Laboratorio nao encontrado: " + laboratorioId);
        }
        if (!(espaco instanceof Laboratorio laboratorio)) {
            throw new IllegalArgumentException("Espaco informado nao e um laboratorio: " + laboratorioId);
        }
        LocalDate inicio = (dataInicio != null) ? dataInicio : LocalDate.now();
        Bolsa bolsa = admin.vincularBolsa(aluno, laboratorio, inicio, dataFim);
        return bolsas.save(bolsa);
    }

    @Transactional
    public Bolsa inativar(UUID bolsaId, UUID administradorId) {
        buscarAdministradorAtivo(administradorId);
        Bolsa bolsa = buscar(bolsaId);
        bolsa.inativar();
        return bolsas.save(bolsa);
    }

    private PerfilAdministrador buscarAdministradorAtivo(UUID administradorId) {
        if (administradorId == null) {
            throw new IllegalArgumentException("Administrador executor e obrigatorio");
        }
        Usuario admin = usuarios.findById(administradorId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado: " + administradorId));
        if (!admin.estaAtivoComoAdmin()) {
            throw new OperacaoNaoPermitidaException("Administrador ativo e obrigatorio");
        }
        return admin.getPerfilAdministrador();
    }
}

