package br.ufrn.lp2.reservaespacos.controller;

import br.ufrn.lp2.reservaespacos.domain.SituacaoSolicitacao;
import br.ufrn.lp2.reservaespacos.domain.SolicitacaoDesbloqueio;
import br.ufrn.lp2.reservaespacos.domain.StatusBloqueio;
import br.ufrn.lp2.reservaespacos.service.SolicitacaoDesbloqueioService;
import br.ufrn.lp2.reservaespacos.security.UsuarioAtual;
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
    private final UsuarioAtual atual;

    public SolicitacaoDesbloqueioController(SolicitacaoDesbloqueioService solicitacaoService, UsuarioAtual atual) {
        this.solicitacaoService = solicitacaoService;
        this.atual = atual;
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
        SolicitacaoDesbloqueio solicitacao = solicitacaoService.buscar(id);
        atual.exigirProprioOuAdmin(solicitacao.getBloqueio().getUsuario().getId());
        return SolicitacaoDesbloqueioResponse.from(solicitacao);
    }

    @GetMapping("/pendentes")
    public List<SolicitacaoDesbloqueioResponse> listarPendentes() {
        atual.exigirAdmin();
        return solicitacaoService.listarPendentes().stream()
            .map(SolicitacaoDesbloqueioResponse::from)
            .toList();
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<SolicitacaoDesbloqueioResponse> listarPorUsuario(@PathVariable UUID usuarioId) {
        atual.exigirProprioOuAdmin(usuarioId);
        return solicitacaoService.listarPorUsuario(usuarioId).stream()
            .map(SolicitacaoDesbloqueioResponse::from)
            .toList();
    }

    @PostMapping
    public ResponseEntity<SolicitacaoDesbloqueioResponse> solicitar(
        @RequestBody CriarSolicitacaoDesbloqueioRequest request
    ) {
        if (request.bloqueioId() == null) {
            throw new IllegalArgumentException("Bloqueio e obrigatorio");
        }
        SolicitacaoDesbloqueio criada = solicitacaoService.solicitar(
            atual.id(),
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
        atual.exigirAdmin();
        if (request.acatar() == null) {
            throw new IllegalArgumentException("Decisao de avaliacao e obrigatoria");
        }
        SolicitacaoDesbloqueio avaliada = solicitacaoService.avaliar(
            id,
            atual.id(),
            request.acatar(),
            request.parecer(),
            request.diasPenalidade()
        );
        return SolicitacaoDesbloqueioResponse.from(avaliada);
    }
}
