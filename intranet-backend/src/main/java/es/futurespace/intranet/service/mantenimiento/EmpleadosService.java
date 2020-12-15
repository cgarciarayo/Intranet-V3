package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface EmpleadosService {

    List<EmEmpleados> findEmpleadoByIdPuesto (Integer idPuesto);

    EmEmpleados newEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn );
}
