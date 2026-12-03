package br.ufrn.lp2.reservaespacos.service;

import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.domain.Espaco;
import br.ufrn.lp2.reservaespacos.domain.Laboratorio;
import br.ufrn.lp2.reservaespacos.domain.PerfilAdministrador;
import br.ufrn.lp2.reservaespacos.domain.Vinculo;
import br.ufrn.lp2.reservaespacos.domain.VinculoAluno;
import br.ufrn.lp2.reservaespacos.domain.VinculoProfessor;
import br.ufrn.lp2.reservaespacos.exception.RecursoNaoEncontradoException;
import br.ufrn.lp2.reservaespacos.exception.OperacaoNaoPermitidaException;
import br.ufrn.lp2.reservaespacos.repository.EspacoRepository;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import java.time.LocalDate;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    private static final Set<String> PREPOSICOES = Set.of("de", "da", "do", "das", "dos");
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final EspacoRepository espacos;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder encoder, EspacoRepository espacos) {
        this.usuarios = usuarios;
        this.encoder = encoder;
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

    public Usuario cadastrar(String nome, String senha) {
        if (nome == null || nome.isBlank() || senha == null || senha.length() < 8) {
            throw new IllegalArgumentException("Nome e senha de ao menos 8 caracteres sao obrigatorios");
        }
        String base = gerarBaseLogin(nome);
        String senhaHash = encoder.encode(senha);
        for (int sufixo = 1; ; sufixo++) {
            String login = base + (sufixo == 1 ? "" : sufixo);
            if (usuarios.existsByLogin(login)) continue;
            try {
                return usuarios.saveAndFlush(new Usuario(nome.trim(), login, senhaHash));
            } catch (DataIntegrityViolationException ex) {
                // Outro cadastro pode ter ocupado o login entre a consulta e o INSERT.
                if (!usuarios.existsByLogin(login)) throw ex;
            }
        }
    }

    private static String gerarBaseLogin(String nome) {
        String normalizado = Normalizer.normalize(nome.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "");
        List<String> partes = Arrays.stream(normalizado.split("[^a-z0-9]+"))
            .filter(parte -> !parte.isBlank()).toList();
        if (partes.isEmpty()) throw new IllegalArgumentException("Nome deve conter letras ou numeros");
        String primeiro = partes.getFirst();
        String ultimo = partes.reversed().stream()
            .filter(parte -> !PREPOSICOES.contains(parte))
            .findFirst().orElse(primeiro);
        return primeiro.equals(ultimo) ? primeiro : primeiro + "." + ultimo;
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
                "Vinculo de professor ativo nao encontrado para o usuario: " + usuarioId));
        Espaco espaco = espacos.findById(laboratorioId).filter(item -> !item.isExcluido())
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
