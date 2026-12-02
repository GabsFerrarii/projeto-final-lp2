package br.ufrn.lp2.reservaespacos.service;

import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.domain.Vinculo;
import br.ufrn.lp2.reservaespacos.domain.VinculoAluno;
import br.ufrn.lp2.reservaespacos.domain.VinculoProfessor;
import br.ufrn.lp2.reservaespacos.exception.RecursoNaoEncontradoException;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;

    public UsuarioService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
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
        usuarios.save(usuario);
        return vinculo;
    }

    @Transactional
    public VinculoProfessor cadastrarVinculoProfessor(UUID usuarioId, String matricula, LocalDate dataInicio) {
        if (matricula == null || matricula.isBlank() || dataInicio == null) {
            throw new IllegalArgumentException("Matricula e data de inicio sao obrigatorias");
        }
        Usuario usuario = buscar(usuarioId);
        VinculoProfessor vinculo = new VinculoProfessor(usuario, matricula, dataInicio);
        usuario.getVinculos().add(vinculo);
        usuarios.save(usuario);
        return vinculo;
    }
}
