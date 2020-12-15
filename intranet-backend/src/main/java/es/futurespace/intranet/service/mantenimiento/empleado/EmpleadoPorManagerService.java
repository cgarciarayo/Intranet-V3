package es.futurespace.intranet.service.mantenimiento.empleado;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface EmpleadoPorManagerService {

    /**
     * Clase que devuelve todos los Managers de la BDD
     * @return Una lista con todos los Manager del momento
     * @throws IntranetException
     */
    List<EmEmpleados> getAllManager() throws IntranetException;
}
