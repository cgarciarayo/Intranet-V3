package es.futurespace.intranet.service.mantenimiento.empleado;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import java.sql.Date;
import java.util.List;

public interface EmpleadoService {

    String getProcedenciaEnFechaIAS (Integer idCiaEmpleado, Date fechaActividad);

    Empleado findByEmailAndActive(String email);

    Empleado findEmpleadoById(Long id);

    List<Empleado> empleadosPorIds(List<Long> ids);
}
