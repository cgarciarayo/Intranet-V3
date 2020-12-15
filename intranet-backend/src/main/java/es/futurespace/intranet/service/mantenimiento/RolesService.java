package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a roles
 */
public interface RolesService {

    List<EmEmpleados> getAllRolesEmpleados(String userLoggedIn);

    List<EmEmpleados> getAllRolesEmpleadosExcept (Integer idRol, String userLoggedIn);

}
