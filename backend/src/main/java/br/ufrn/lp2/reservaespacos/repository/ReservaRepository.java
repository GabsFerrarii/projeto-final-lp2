package br.ufrn.lp2.reservaespacos.repository;

import br.ufrn.lp2.reservaespacos.domain.Reserva;
import br.ufrn.lp2.reservaespacos.domain.SituacaoReserva;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, UUID> {

    List<Reserva> findBySolicitanteId(UUID solicitanteId);

    List<Reserva> findByEspacoId(UUID espacoId);

    List<Reserva> findBySituacao(SituacaoReserva situacao);

    List<Reserva> findBySolicitanteIdAndSituacao(UUID solicitanteId, SituacaoReserva situacao);

    List<Reserva> findBySituacaoAndFimReservaLessThanEqual(SituacaoReserva situacao, LocalDateTime fimReserva);

    @Query("""
        SELECT r FROM Reserva r
        WHERE r.espaco.id = :espacoId
          AND r.situacao IN :situacoes
          AND r.inicioReserva < :fim
          AND r.fimReserva > :inicio
        """)
    List<Reserva> findConflitosHorario(
        @Param("espacoId") UUID espacoId,
        @Param("situacoes") Collection<SituacaoReserva> situacoes,
        @Param("inicio") LocalDateTime inicio,
        @Param("fim") LocalDateTime fim
    );
}

