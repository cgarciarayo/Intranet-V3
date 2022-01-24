package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.CtUnidadEjecucion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CtUnidadEjecucionRepository extends JpaRepository<CtUnidadEjecucion, Integer> {

}
