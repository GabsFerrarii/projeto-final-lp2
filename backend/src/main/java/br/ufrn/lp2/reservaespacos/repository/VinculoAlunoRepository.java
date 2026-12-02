package br.ufrn.lp2.reservaespacos.repository;

import br.ufrn.lp2.reservaespacos.domain.VinculoAluno;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VinculoAlunoRepository extends JpaRepository<VinculoAluno, UUID> {
}

