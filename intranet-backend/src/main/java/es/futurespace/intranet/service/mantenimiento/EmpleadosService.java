package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;
import java.util.Map;

public interface EmpleadosService {

    ////////////////// REVISADOS \\\\\\\\\\\

    List<EmEmpleados> getAllEmployees (boolean actives);

    EmEmpleados findEmpleadoByIdCia (Integer idCiaEmpleado);

    List<EmEmpleados> findEmpleadoByIdPuesto (Integer idPuesto);

    EmEmpleados newEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn );

    EmEmpleados updateEmployee(EmEmpleados empleado,Integer userUidCia, String userLoggedIn) throws IntranetException;

    /////////////////////////////////////////////7

    /**
     * Clase que devuelve todos los Managers de la BDD
     * @return Una lista con todos los Manager del momento
     * @throws IntranetException
     */
    List<EmEmpleados> getAllManager() throws IntranetException;

    List<EmEmpleados> getAllEmpleadosManagerById(Integer idManager) throws IntranetException;

    Map<Integer,List<EmEmpleados>> getAllEmpleadoPorManager(List<Integer> Manager) throws IntranetException;

    Integer findNumTotalVacationsAvailableByEmpleado();

    Integer findNumPendingVacationsByEmpleado();
}
