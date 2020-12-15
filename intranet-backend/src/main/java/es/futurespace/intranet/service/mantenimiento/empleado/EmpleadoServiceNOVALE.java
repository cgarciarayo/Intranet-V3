package es.futurespace.intranet.service.mantenimiento.empleado;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import java.sql.Date;
import java.util.List;

public interface EmpleadoServiceNOVALE {

    String getProcedenciaEnFechaIAS (Integer idCiaEmpleado, Date fechaActividad);

    EmEmpleados findByEmailAndActive(String email);

    EmEmpleados findEmpleadoById(Long id);

    List<EmEmpleados> empleadosPorIds(List<Long> ids);
}
