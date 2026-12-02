package br.ufrn.lp2.reservaespacos.controller;

import br.ufrn.lp2.reservaespacos.domain.Reserva;
import br.ufrn.lp2.reservaespacos.domain.SituacaoReserva;
import br.ufrn.lp2.reservaespacos.service.ReservaService;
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
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;
    private final UsuarioAtual atual;

    public ReservaController(ReservaService reservaService, UsuarioAtual atual) {
        this.reservaService = reservaService;
        this.atual = atual;
    }

    public record SolicitarReservaRequest(
        UUID usuarioId,
        UUID espacoId,
        LocalDateTime inicioReserva,
        LocalDateTime fimReserva,
        Integer qtdPessoas
    ) {
    }

    public record AprovarReservaRequest(UUID administradorId) {
    }

    public record RejeitarReservaRequest(UUID administradorId, String motivo) {
    }

    public record CancelarReservaRequest(UUID usuarioId) {
    }

    public record ReservaResponse(
        UUID id,
        UUID solicitanteId,
        String solicitanteNome,
        UUID espacoId,
        String espacoNome,
        LocalDateTime inicioReserva,
        LocalDateTime fimReserva,
        Integer qtdPessoas,
        SituacaoReserva situacao,
        String motivoRecusa
    ) {
        public static ReservaResponse from(Reserva reserva) {
            return new ReservaResponse(
                reserva.getId(),
                reserva.getSolicitante().getId(),
                reserva.getSolicitante().getNome(),
                reserva.getEspaco().getId(),
                reserva.getEspaco().getNome(),
                reserva.getInicioReserva(),
                reserva.getFimReserva(),
                reserva.getQtdPessoas(),
                reserva.getSituacao(),
                reserva.getMotivoRecusa()
            );
        }
    }

    @GetMapping("/{id}")
    public ReservaResponse buscar(@PathVariable UUID id) {
        Reserva reserva = reservaService.buscar(id);
        atual.exigirProprioOuAdmin(reserva.getSolicitante().getId());
        return ReservaResponse.from(reserva);
    }

    @GetMapping("/em-analise")
    public List<ReservaResponse> listarEmAnalise() {
        atual.exigirAdmin();
        return reservaService.listarEmAnalise().stream()
            .map(ReservaResponse::from)
            .toList();
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<ReservaResponse> listarPorUsuario(@PathVariable UUID usuarioId) {
        atual.exigirProprioOuAdmin(usuarioId);
        return reservaService.listarPorUsuario(usuarioId).stream()
            .map(ReservaResponse::from)
            .toList();
    }

    @GetMapping("/espaco/{espacoId}")
    public List<ReservaResponse> listarPorEspaco(@PathVariable UUID espacoId) {
        atual.exigirAdmin();
        return reservaService.listarPorEspaco(espacoId).stream()
            .map(ReservaResponse::from)
            .toList();
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> solicitar(@RequestBody SolicitarReservaRequest request) {
        if (request.espacoId() == null || request.qtdPessoas() == null) {
            throw new IllegalArgumentException("Espaco e quantidade de pessoas sao obrigatorios");
        }
        Reserva criada = reservaService.solicitar(
            atual.id(),
            request.espacoId(),
            request.inicioReserva(),
            request.fimReserva(),
            request.qtdPessoas()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ReservaResponse.from(criada));
    }

    @PostMapping("/{id}/aprovar")
    public ReservaResponse aprovar(@PathVariable UUID id, @RequestBody AprovarReservaRequest request) {
        atual.exigirAdmin();
        return ReservaResponse.from(reservaService.aprovar(id, atual.id()));
    }

    @PostMapping("/{id}/rejeitar")
    public ReservaResponse rejeitar(@PathVariable UUID id, @RequestBody RejeitarReservaRequest request) {
        atual.exigirAdmin();
        return ReservaResponse.from(reservaService.rejeitar(id, atual.id(), request.motivo()));
    }

    @PostMapping("/{id}/cancelar")
    public ReservaResponse cancelar(@PathVariable UUID id, @RequestBody CancelarReservaRequest request) {
        atual.exigirProprioOuAdmin(reservaService.buscar(id).getSolicitante().getId());
        return ReservaResponse.from(reservaService.cancelar(id, atual.id()));
    }

    @PostMapping("/{id}/concluir")
    public ReservaResponse concluir(@PathVariable UUID id) {
        atual.exigirAdmin();
        return ReservaResponse.from(reservaService.concluir(id));
    }
}
