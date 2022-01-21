package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


@Repository
@Transactional
public interface CtEstadosImputacionesRepository extends JpaRepository<CtEstadosImputaciones, Integer> {
}
