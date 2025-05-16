package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public interface CtEstadosImputacionesBecaRepository extends JpaRepository<CtEstadosImputaciones, Integer> {
}
