package br.ufrn.lp2.reservaespacos.repository;

import br.ufrn.lp2.reservaespacos.domain.Espaco;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EspacoRepository extends JpaRepository<Espaco, UUID> {

    List<Espaco> findByNomeContainingIgnoreCase(String nome);

    List<Espaco> findByDepartamentoIgnoreCase(String departamento);

    List<Espaco> findByReservadoFalse();

    List<Espaco> findByCapacidadeGreaterThanEqual(Integer capacidadeMinima);
}

