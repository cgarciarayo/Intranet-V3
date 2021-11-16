package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.transaction.Transactional;
import java.util.List;

public interface SolicitudesVacacionesRepository extends JpaRepository<VcSolicitudesVacaciones, Integer> {

    @Query(value = "SELECT sv FROM VcSolicitudesVacaciones sv " +
            "WHERE(sv.idSolicitudVacaciones = :idSolicitudVacaciones)")
    VcSolicitudesVacaciones findByIdSolicitudVacaciones(@Param("idSolicitudVacaciones")Integer idSolicitudVacaciones);

};


