package br.ufrn.lp2.reservaespacos.controller;

import br.ufrn.lp2.reservaespacos.domain.Bolsa;
import br.ufrn.lp2.reservaespacos.service.BolsaService;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bolsas")
public class BolsaController {

    private final BolsaService bolsaService;

    public BolsaController(BolsaService bolsaService) {
        this.bolsaService = bolsaService;
    }

    public record VincularBolsaRequest(
        UUID administradorId,
        UUID alunoId,
        UUID laboratorioId,
        LocalDate dataInicio,
        LocalDate dataFim
    ) {
    }

    public record InativarBolsaRequest(UUID administradorId) {
    }

    public record BolsaResponse(
        UUID id,
        UUID alunoId,
        UUID usuarioId,
        String matriculaAluno,
        UUID laboratorioId,
        String laboratorioNome,
        LocalDate dataInicio,
        LocalDate dataFim,
        boolean ativo
    ) {
        public static BolsaResponse from(Bolsa bolsa) {
            return new BolsaResponse(
                bolsa.getId(),
                bolsa.getAluno().getId(),
                bolsa.getAluno().getUsuario().getId(),
                bolsa.getAluno().getMatricula(),
                bolsa.getLaboratorio().getId(),
                bolsa.getLaboratorio().getNome(),
                bolsa.getDataInicio(),
                bolsa.getDataFim(),
                bolsa.isAtivo()
            );
        }
    }

    @GetMapping
    public List<BolsaResponse> listarAtivas() {
        return bolsaService.listarAtivas().stream()
            .map(BolsaResponse::from)
            .toList();
    }

    @GetMapping("/{id}")
    public BolsaResponse buscar(@PathVariable UUID id) {
        return BolsaResponse.from(bolsaService.buscar(id));
    }

    @PostMapping
    public ResponseEntity<BolsaResponse> vincular(@RequestBody VincularBolsaRequest request) {
        if (request == null || request.administradorId() == null
            || request.alunoId() == null || request.laboratorioId() == null) {
            throw new IllegalArgumentException("Administrador, aluno e laboratorio sao obrigatorios");
        }
        Bolsa bolsa = bolsaService.vincular(
            request.administradorId(),
            request.alunoId(),
            request.laboratorioId(),
            request.dataInicio(),
            request.dataFim()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(BolsaResponse.from(bolsa));
    }

    @PostMapping("/{id}/inativar")
    public BolsaResponse inativar(@PathVariable UUID id, @RequestBody InativarBolsaRequest request) {
        if (request == null || request.administradorId() == null) {
            throw new IllegalArgumentException("Administrador executor e obrigatorio");
        }
        return BolsaResponse.from(bolsaService.inativar(id, request.administradorId()));
    }
}

