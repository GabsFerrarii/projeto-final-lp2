package br.ufrn.lp2.reservaespacos.service;

import br.ufrn.lp2.reservaespacos.domain.Espaco;
import br.ufrn.lp2.reservaespacos.domain.Laboratorio;
import br.ufrn.lp2.reservaespacos.domain.PerfilAdministrador;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.domain.Vinculo;
import br.ufrn.lp2.reservaespacos.domain.VinculoAluno;
import br.ufrn.lp2.reservaespacos.domain.VinculoProfessor;
import br.ufrn.lp2.reservaespacos.exception.OperacaoNaoPermitidaException;
import br.ufrn.lp2.reservaespacos.exception.RecursoNaoEncontradoException;
import br.ufrn.lp2.reservaespacos.repository.EspacoRepository;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final EspacoRepository espacos;

    public UsuarioService(UsuarioRepository usuarios, EspacoRepository espacos) {
        this.usuarios = usuarios;
        this.espacos = espacos;
    }

    @Transactional(readOnly = true)
    public Usuario buscar(UUID id) {
        return usuarios.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarios.findAll();
    }

    @Transactional(readOnly = true)
    public List<Usuario> buscarPorNome(String nome) {
        return usuarios.findByNomeContainingIgnoreCase(nome);
    }

    @Transactional
    public Usuario cadastrar(String nome, String senha) {
        if (nome == null || nome.isBlank() || senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("Nome e senha sao obrigatorios");
        }
        return usuarios.save(new Usuario(nome, senha));
    }

    @Transactional
    public Usuario atualizarNome(UUID id, String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome e obrigatorio");
        }
        Usuario usuario = buscar(id);
        usuario.setNome(nome);
        return usuario;
    }

    @Transactional(readOnly = true)
    public List<Vinculo> listarVinculos(UUID usuarioId) {
        return List.copyOf(buscar(usuarioId).getVinculos());
    }

    @Transactional(readOnly = true)
    public boolean possuiVinculoAtivo(UUID usuarioId) {
        return buscar(usuarioId).getVinculos().stream().anyMatch(Vinculo::isAtivo);
    }

    @Transactional
    public VinculoAluno cadastrarVinculoAluno(UUID usuarioId, String matricula, LocalDate dataInicio) {
        if (matricula == null || matricula.isBlank() || dataInicio == null) {
            throw new IllegalArgumentException("Matricula e data de inicio sao obrigatorias");
        }
        Usuario usuario = buscar(usuarioId);
        VinculoAluno vinculo = new VinculoAluno(usuario, matricula, dataInicio);
        usuario.getVinculos().add(vinculo);
        Usuario salvo = usuarios.save(usuario);
        return (VinculoAluno) salvo.getVinculos().getLast();
    }

    @Transactional
    public VinculoProfessor cadastrarVinculoProfessor(UUID usuarioId, String matricula, LocalDate dataInicio) {
        if (matricula == null || matricula.isBlank() || dataInicio == null) {
            throw new IllegalArgumentException("Matricula e data de inicio sao obrigatorias");
        }
        Usuario usuario = buscar(usuarioId);
        VinculoProfessor vinculo = new VinculoProfessor(usuario, matricula, dataInicio);
        usuario.getVinculos().add(vinculo);
        Usuario salvo = usuarios.save(usuario);
        return (VinculoProfessor) salvo.getVinculos().getLast();
    }

    @Transactional
    public Usuario nomearAdministrador(UUID usuarioAlvoId, UUID administradorId) {
        PerfilAdministrador executor = buscarAdministradorAtivo(administradorId);
        Usuario usuarioAlvo = buscar(usuarioAlvoId);
        executor.nomearAdministrador(usuarioAlvo);
        return usuarios.save(usuarioAlvo);
    }

    @Transactional
    public VinculoProfessor associarLaboratorioProfessor(UUID usuarioId, UUID laboratorioId, UUID administradorId) {
        PerfilAdministrador executor = buscarAdministradorAtivo(administradorId);
        Usuario usuario = buscar(usuarioId);
        VinculoProfessor professor = usuario.getVinculos().stream()
            .filter(VinculoProfessor.class::isInstance)
            .map(VinculoProfessor.class::cast)
            .filter(Vinculo::isAtivo)
            .findFirst()
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Vinculo de professor ativo nao encontrado para o usuario: " + usuarioId
            ));
        Espaco espaco = espacos.findById(laboratorioId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Laboratorio nao encontrado: " + laboratorioId));
        if (!(espaco instanceof Laboratorio laboratorio)) {
            throw new IllegalArgumentException("Espaco informado nao e um laboratorio: " + laboratorioId);
        }
        executor.associarLaboratorioProfessor(professor, laboratorio);
        usuarios.save(usuario);
        return professor;
    }

    private PerfilAdministrador buscarAdministradorAtivo(UUID administradorId) {
        if (administradorId == null) {
            throw new IllegalArgumentException("Administrador executor e obrigatorio");
        }
        Usuario admin = buscar(administradorId);
        if (!admin.estaAtivoComoAdmin()) {
            throw new OperacaoNaoPermitidaException("Administrador ativo e obrigatorio");
        }
        return admin.getPerfilAdministrador();
    }
}
