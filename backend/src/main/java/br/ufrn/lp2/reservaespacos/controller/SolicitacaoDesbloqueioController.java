package br.ufrn.lp2.reservaespacos.controller;

import br.ufrn.lp2.reservaespacos.domain.SituacaoSolicitacao;
import br.ufrn.lp2.reservaespacos.domain.SolicitacaoDesbloqueio;
import br.ufrn.lp2.reservaespacos.domain.StatusBloqueio;
import br.ufrn.lp2.reservaespacos.service.SolicitacaoDesbloqueioService;
import java.time.LocalDateTime;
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
@RequestMapping("/api/solicitacoes-desbloqueio")
public class SolicitacaoDesbloqueioController {

    private final SolicitacaoDesbloqueioService solicitacaoService;

    public SolicitacaoDesbloqueioController(SolicitacaoDesbloqueioService solicitacaoService) {
        this.solicitacaoService = solicitacaoService;
    }

    public record CriarSolicitacaoDesbloqueioRequest(
        UUID usuarioId,
        UUID bloqueioId,
        String justificativa
    ) {
    }

    public record AvaliarSolicitacaoDesbloqueioRequest(
        UUID administradorId,
        Boolean acatar,
        String parecer,
        Integer diasPenalidade
    ) {
    }

    public record SolicitacaoDesbloqueioResponse(
        UUID id,
        UUID bloqueioId,
        StatusBloqueio statusBloqueio,
        Integer prazoPenalidadeDias,
        UUID usuarioId,
        String usuarioNome,
        String justificativa,
        LocalDateTime dataSolicitacao,
        SituacaoSolicitacao situacao,
        UUID avaliadorId,
        String avaliadorNome,
        String parecerAdmin,
        LocalDateTime dataAvaliacao
    ) {
        public static SolicitacaoDesbloqueioResponse from(SolicitacaoDesbloqueio solicitacao) {
            UUID avaliadorId = null;
            String avaliadorNome = null;
            if (solicitacao.getAvaliador() != null) {
                avaliadorId = solicitacao.getAvaliador().getId();
                if (solicitacao.getAvaliador().getUsuario() != null) {
                    avaliadorNome = solicitacao.getAvaliador().getUsuario().getNome();
                }
            }

            return new SolicitacaoDesbloqueioResponse(
                solicitacao.getId(),
                solicitacao.getBloqueio().getId(),
                solicitacao.getBloqueio().getStatus(),
                solicitacao.getBloqueio().getPrazoPenalidadeDias(),
                solicitacao.getBloqueio().getUsuario().getId(),
                solicitacao.getBloqueio().getUsuario().getNome(),
                solicitacao.getJustificativa(),
                solicitacao.getDataSolicitacao(),
                solicitacao.getSituacao(),
                avaliadorId,
                avaliadorNome,
                solicitacao.getParecerAdmin(),
                solicitacao.getDataAvaliacao()
            );
        }
    }

    @GetMapping("/{id}")
    public SolicitacaoDesbloqueioResponse buscar(@PathVariable UUID id) {
        return SolicitacaoDesbloqueioResponse.from(solicitacaoService.buscar(id));
    }

    @GetMapping("/pendentes")
    public List<SolicitacaoDesbloqueioResponse> listarPendentes() {
        return solicitacaoService.listarPendentes().stream()
            .map(SolicitacaoDesbloqueioResponse::from)
            .toList();
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<SolicitacaoDesbloqueioResponse> listarPorUsuario(@PathVariable UUID usuarioId) {
        return solicitacaoService.listarPorUsuario(usuarioId).stream()
            .map(SolicitacaoDesbloqueioResponse::from)
            .toList();
    }

    @PostMapping
    public ResponseEntity<SolicitacaoDesbloqueioResponse> solicitar(
        @RequestBody CriarSolicitacaoDesbloqueioRequest request
    ) {
        if (request.usuarioId() == null || request.bloqueioId() == null) {
            throw new IllegalArgumentException("Usuario e bloqueio sao obrigatorios");
        }
        SolicitacaoDesbloqueio criada = solicitacaoService.solicitar(
            request.usuarioId(),
            request.bloqueioId(),
            request.justificativa()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(SolicitacaoDesbloqueioResponse.from(criada));
    }

    @PostMapping("/{id}/avaliar")
    public SolicitacaoDesbloqueioResponse avaliar(
        @PathVariable UUID id,
        @RequestBody AvaliarSolicitacaoDesbloqueioRequest request
    ) {
        if (request.administradorId() == null || request.acatar() == null) {
            throw new IllegalArgumentException("Administrador e decisao de avaliacao sao obrigatorios");
        }
        SolicitacaoDesbloqueio avaliada = solicitacaoService.avaliar(
            id,
            request.administradorId(),
            request.acatar(),
            request.parecer(),
            request.diasPenalidade()
        );
        return SolicitacaoDesbloqueioResponse.from(avaliada);
    }
}