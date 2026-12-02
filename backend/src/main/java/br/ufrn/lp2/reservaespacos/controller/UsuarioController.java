package br.ufrn.lp2.reservaespacos.controller;

import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.domain.Vinculo;
import br.ufrn.lp2.reservaespacos.domain.VinculoAluno;
import br.ufrn.lp2.reservaespacos.domain.VinculoProfessor;
import br.ufrn.lp2.reservaespacos.service.UsuarioService;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public record CadastrarUsuarioRequest(String nome, String senha) {
    }

    public record AtualizarNomeRequest(String nome) {
    }

    public record CadastrarVinculoRequest(String matricula, LocalDate dataInicio) {
    }

    public record NomearAdministradorRequest(UUID administradorId) {
    }

    public record AssociarLaboratorioProfessorRequest(UUID administradorId) {
    }

    public record UsuarioResponse(UUID id, String nome, boolean administradorAtivo) {
        public static UsuarioResponse from(Usuario usuario) {
            return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.estaAtivoComoAdmin()
            );
        }
    }

    public record VinculoResponse(
        UUID id,
        UUID usuarioId,
        String tipo,
        String matricula,
        LocalDate dataInicio,
        LocalDate dataFim,
        boolean ativo
    ) {
        public static VinculoResponse from(Vinculo vinculo) {
            String tipo = vinculo.getClass().getSimpleName();
            String matricula = null;

            if (vinculo instanceof VinculoAluno aluno) {
                tipo = "ALUNO";
                matricula = aluno.getMatricula();
            } else if (vinculo instanceof VinculoProfessor professor) {
                tipo = "PROFESSOR";
                matricula = professor.getMatricula();
            }

            return new VinculoResponse(
                vinculo.getId(),
                vinculo.getUsuario().getId(),
                tipo,
                matricula,
                vinculo.getDataInicio(),
                vinculo.getDataFim(),
                vinculo.isAtivo()
            );
        }
    }

    public record VinculoAtivoResponse(boolean possuiVinculoAtivo) {
    }

    @GetMapping
    public List<UsuarioResponse> listar(@RequestParam(required = false) String nome) {
        List<Usuario> usuarios = (nome != null && !nome.isBlank())
            ? usuarioService.buscarPorNome(nome)
            : usuarioService.listar();
        return usuarios.stream().map(UsuarioResponse::from).toList();
    }

    @GetMapping("/{id}")
    public UsuarioResponse buscar(@PathVariable UUID id) {
        return UsuarioResponse.from(usuarioService.buscar(id));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> cadastrar(@RequestBody CadastrarUsuarioRequest request) {
        Usuario criado = usuarioService.cadastrar(request.nome(), request.senha());
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.from(criado));
    }

    @PatchMapping("/{id}/nome")
    public UsuarioResponse atualizarNome(@PathVariable UUID id, @RequestBody AtualizarNomeRequest request) {
        return UsuarioResponse.from(usuarioService.atualizarNome(id, request.nome()));
    }

    @GetMapping("/{id}/vinculos")
    public List<VinculoResponse> listarVinculos(@PathVariable UUID id) {
        return usuarioService.listarVinculos(id).stream()
            .map(VinculoResponse::from)
            .toList();
    }

    @GetMapping("/{id}/vinculos/ativo")
    public VinculoAtivoResponse possuiVinculoAtivo(@PathVariable UUID id) {
        return new VinculoAtivoResponse(usuarioService.possuiVinculoAtivo(id));
    }

    @PostMapping("/{id}/vinculos/aluno")
    public ResponseEntity<VinculoResponse> cadastrarVinculoAluno(
        @PathVariable UUID id,
        @RequestBody CadastrarVinculoRequest request
    ) {
        VinculoAluno vinculo = usuarioService.cadastrarVinculoAluno(
            id, request.matricula(), request.dataInicio()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(VinculoResponse.from(vinculo));
    }

    @PostMapping("/{id}/vinculos/professor")
    public ResponseEntity<VinculoResponse> cadastrarVinculoProfessor(
        @PathVariable UUID id,
        @RequestBody CadastrarVinculoRequest request
    ) {
        VinculoProfessor vinculo = usuarioService.cadastrarVinculoProfessor(
            id, request.matricula(), request.dataInicio()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(VinculoResponse.from(vinculo));
    }

    @PostMapping("/{id}/administrador")
    public UsuarioResponse nomearAdministrador(
        @PathVariable UUID id,
        @RequestBody NomearAdministradorRequest request
    ) {
        if (request == null || request.administradorId() == null) {
            throw new IllegalArgumentException("Administrador executor e obrigatorio");
        }
        return UsuarioResponse.from(usuarioService.nomearAdministrador(id, request.administradorId()));
    }

    @PostMapping("/{id}/vinculos/professor/laboratorios/{laboratorioId}")
    public VinculoResponse associarLaboratorioProfessor(
        @PathVariable UUID id,
        @PathVariable UUID laboratorioId,
        @RequestBody AssociarLaboratorioProfessorRequest request
    ) {
        if (request == null || request.administradorId() == null) {
            throw new IllegalArgumentException("Administrador executor e obrigatorio");
        }
        VinculoProfessor professor = usuarioService.associarLaboratorioProfessor(
            id, laboratorioId, request.administradorId()
        );
        return VinculoResponse.from(professor);
    }
}