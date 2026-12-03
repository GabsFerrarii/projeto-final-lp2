package br.ufrn.lp2.reservaespacos.repository;

import br.ufrn.lp2.reservaespacos.domain.Bolsa;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BolsaRepository extends JpaRepository<Bolsa, UUID> {

    boolean existsByLaboratorioId(UUID laboratorioId);

    Optional<Bolsa> findByAlunoId(UUID alunoId);

    List<Bolsa> findByLaboratorioIdAndAtivoTrue(UUID laboratorioId);

    List<Bolsa> findByAtivoTrue();
}

