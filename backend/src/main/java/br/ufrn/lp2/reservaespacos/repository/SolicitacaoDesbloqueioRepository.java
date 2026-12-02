package br.ufrn.lp2.reservaespacos.repository;

import br.ufrn.lp2.reservaespacos.domain.SituacaoSolicitacao;
import br.ufrn.lp2.reservaespacos.domain.SolicitacaoDesbloqueio;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitacaoDesbloqueioRepository extends JpaRepository<SolicitacaoDesbloqueio, UUID> {

    List<SolicitacaoDesbloqueio> findBySituacao(SituacaoSolicitacao situacao);

    Optional<SolicitacaoDesbloqueio> findByBloqueioId(UUID bloqueioId);

    List<SolicitacaoDesbloqueio> findByBloqueioUsuarioId(UUID usuarioId);

    List<SolicitacaoDesbloqueio> findByAvaliadorId(UUID avaliadorId);
}

