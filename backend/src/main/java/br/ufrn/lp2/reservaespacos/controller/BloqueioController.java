package br.ufrn.lp2.reservaespacos.controller;

import br.ufrn.lp2.reservaespacos.domain.Bloqueio;
import br.ufrn.lp2.reservaespacos.domain.StatusBloqueio;
import br.ufrn.lp2.reservaespacos.service.BloqueioService;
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
@RequestMapping("/api/bloqueios")
public class BloqueioController {

    private final BloqueioService bloqueioService;

    public BloqueioController(BloqueioService bloqueioService) {
        this.bloqueioService = bloqueioService;
    }

    public record RegistrarNaoComparecimentoRequest(UUID reservaId) {
    }

    public record StatusBloqueioUsuarioResponse(UUID usuarioId, boolean bloqueado) {
    }

    public record BloqueioResponse(
        UUID id,
        UUID usuarioId,
        String usuarioNome,
        UUID reservaId,
        LocalDateTime dataCriacao,
        LocalDateTime dataLiberacao,
        Integer prazoPenalidadeDias,
        StatusBloqueio status,
        boolean vigente,
        UUID solicitacaoDesbloqueioId
    ) {
        public static BloqueioResponse from(Bloqueio bloqueio) {
            return new BloqueioResponse(
                bloqueio.getId(),
                bloqueio.getUsuario().getId(),
                bloqueio.getUsuario().getNome(),
                bloqueio.getReserva().getId(),
                bloqueio.getDataCriacao(),
                bloqueio.getDataLiberacao(),
                bloqueio.getPrazoPenalidadeDias(),
                bloqueio.getStatus(),
                bloqueio.estaVigente(),
                bloqueio.getSolicitacao() != null ? bloqueio.getSolicitacao().getId() : null
            );
        }
    }

    @GetMapping("/{id}")
    public BloqueioResponse buscar(@PathVariable UUID id) {
        return BloqueioResponse.from(bloqueioService.buscar(id));
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<BloqueioResponse> listarPorUsuario(@PathVariable UUID usuarioId) {
        return bloqueioService.listarPorUsuario(usuarioId).stream()
            .map(BloqueioResponse::from)
            .toList();
    }

    @GetMapping("/usuario/{usuarioId}/status")
    public StatusBloqueioUsuarioResponse estaBloqueado(@PathVariable UUID usuarioId) {
        return new StatusBloqueioUsuarioResponse(usuarioId, bloqueioService.estaBloqueado(usuarioId));
    }

    @PostMapping("/nao-comparecimento")
    public ResponseEntity<BloqueioResponse> registrarNaoComparecimento(
        @RequestBody RegistrarNaoComparecimentoRequest request
    ) {
        if (request.reservaId() == null) {
            throw new IllegalArgumentException("Reserva e obrigatoria");
        }
        Bloqueio criado = bloqueioService.registrarNaoComparecimento(request.reservaId());
        return ResponseEntity.status(HttpStatus.CREATED).body(BloqueioResponse.from(criado));
    }
}