package br.ufrn.lp2.reservaespacos.repository;

import br.ufrn.lp2.reservaespacos.domain.Bloqueio;
import br.ufrn.lp2.reservaespacos.domain.StatusBloqueio;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BloqueioRepository extends JpaRepository<Bloqueio, UUID> {

    List<Bloqueio> findByUsuarioId(UUID usuarioId);

    List<Bloqueio> findByStatus(StatusBloqueio status);

    List<Bloqueio> findByUsuarioIdAndStatus(UUID usuarioId, StatusBloqueio status);

    Optional<Bloqueio> findByReservaId(UUID reservaId);
}

