package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import java.util.List;

public interface EmpleadosService {

    List<EmEmpleados> getAllEmployees (boolean actives);

    List<EmEmpleados> findEmpleadoByIdPuesto (Integer idPuesto);

    EmEmpleados newEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn );
}
