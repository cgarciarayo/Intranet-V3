package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import javax.transaction.Transactional;

@Repository
@Transactional
public interface SolicitudesVacacionesProyectoRepository extends JpaRepository<VcSolicitudesVacacionesProyecto, Integer> {


}

