package br.ufrn.lp2.reservaespacos.controller;

import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.domain.Vinculo;
import br.ufrn.lp2.reservaespacos.domain.VinculoAluno;
import br.ufrn.lp2.reservaespacos.domain.VinculoProfessor;
import br.ufrn.lp2.reservaespacos.service.UsuarioService;
import br.ufrn.lp2.reservaespacos.security.UsuarioAtual;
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
    private final UsuarioAtual atual;

    public UsuarioController(UsuarioService usuarioService, UsuarioAtual atual) {
        this.usuarioService = usuarioService;
        this.atual = atual;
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

    public record UsuarioResponse(UUID id, String nome, String login, boolean administradorAtivo) {
        public static UsuarioResponse from(Usuario usuario) {
            return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getLogin(),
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
        atual.exigirAdmin();
        List<Usuario> usuarios = (nome != null && !nome.isBlank())
            ? usuarioService.buscarPorNome(nome)
            : usuarioService.listar();
        return usuarios.stream().map(UsuarioResponse::from).toList();
    }

    @GetMapping("/{id}")
    public UsuarioResponse buscar(@PathVariable UUID id) {
        atual.exigirProprioOuAdmin(id);
        return UsuarioResponse.from(usuarioService.buscar(id));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> cadastrar(@RequestBody CadastrarUsuarioRequest request) {
        atual.exigirAdmin();
        Usuario criado = usuarioService.cadastrar(request.nome(), request.senha());
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.from(criado));
    }

    @PatchMapping("/{id}/nome")
    public UsuarioResponse atualizarNome(@PathVariable UUID id, @RequestBody AtualizarNomeRequest request) {
        atual.exigirProprioOuAdmin(id);
        return UsuarioResponse.from(usuarioService.atualizarNome(id, request.nome()));
    }

    @GetMapping("/{id}/vinculos")
    public List<VinculoResponse> listarVinculos(@PathVariable UUID id) {
        atual.exigirProprioOuAdmin(id);
        return usuarioService.listarVinculos(id).stream()
            .map(VinculoResponse::from)
            .toList();
    }

    @GetMapping("/{id}/vinculos/ativo")
    public VinculoAtivoResponse possuiVinculoAtivo(@PathVariable UUID id) {
        atual.exigirProprioOuAdmin(id);
        return new VinculoAtivoResponse(usuarioService.possuiVinculoAtivo(id));
    }

    @PostMapping("/{id}/vinculos/aluno")
    public ResponseEntity<VinculoResponse> cadastrarVinculoAluno(
        @PathVariable UUID id,
        @RequestBody CadastrarVinculoRequest request
    ) {
        atual.exigirProprioOuAdmin(id);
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
        atual.exigirAdmin();
        VinculoProfessor vinculo = usuarioService.cadastrarVinculoProfessor(
            id, request.matricula(), request.dataInicio()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(VinculoResponse.from(vinculo));
    }

    @PostMapping("/{id}/administrador")
    public UsuarioResponse nomearAdministrador(@PathVariable UUID id,
                                                @RequestBody NomearAdministradorRequest request) {
        atual.exigirAdmin();
        return UsuarioResponse.from(usuarioService.nomearAdministrador(id, atual.id()));
    }

    @PostMapping("/{id}/vinculos/professor/laboratorios/{laboratorioId}")
    public VinculoResponse associarLaboratorioProfessor(@PathVariable UUID id,
                                                        @PathVariable UUID laboratorioId,
                                                        @RequestBody AssociarLaboratorioProfessorRequest request) {
        atual.exigirAdmin();
        return VinculoResponse.from(usuarioService.associarLaboratorioProfessor(id, laboratorioId, atual.id()));
    }
}
