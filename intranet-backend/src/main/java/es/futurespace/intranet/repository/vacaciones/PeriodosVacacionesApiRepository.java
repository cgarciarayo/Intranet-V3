package es.futurespace.intranet.repository.vacaciones;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Date;

public interface PeriodosVacacionesApiRepository extends JpaRepository<VcPeriodosVacaciones, Integer> {

    List<VcPeriodosVacaciones> findByIdCiaEmpleado(Integer idCiaEmpleado);

    // Para buscar por ID de solicitud
    List<VcPeriodosVacaciones> findByIdSolicitudVacaciones(Integer idSolicitudVacaciones);

    // Para buscar periodos dentro de un rango de fechas
    List<VcPeriodosVacaciones> findByFechaInicioGreaterThanEqualAndFechaFinLessThanEqual(java.sql.Date from, java.sql.Date to);

    // Para buscar por fecha de modificación (solo si fechaModi no es null)
    List<VcPeriodosVacaciones> findByFechaModiAfter(Date since);

}
