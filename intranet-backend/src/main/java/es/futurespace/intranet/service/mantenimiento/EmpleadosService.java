package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

public interface EmpleadosService {

    List<EmEmpleados> getAllEmployees (boolean actives);

    EmEmpleados findEmpleadoByIdCia (Integer IdCiaEmpleado);

    List<EmEmpleados> findEmpleadoByIdPuesto (Integer idPuesto);

    EmEmpleados newEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn );

    /**
     * Clase que devuelve todos los Managers de la BDD
     * @return Una lista con todos los Manager del momento
     * @throws IntranetException
     */
    List<EmEmpleados> getAllManager() throws IntranetException;

    List<EmEmpleados> getAllEmpleadosManagerById(Integer idManager) throws IntranetException;

    Map<String,List<EmEmpleados>> getAllEmpleadoPorManager(List<EmEmpleados> Manager) throws IntranetException;
}
