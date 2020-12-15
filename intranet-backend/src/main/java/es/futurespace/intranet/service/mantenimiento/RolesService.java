package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.EmRolesEmpleado;

import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a roles
 */
public interface RolesService {

    List<EmEmpleados> getAllRolesEmpleados(String userLoggedIn);

    List<EmEmpleados> getAllRolesEmpleadosExcept (Integer idRol, String userLoggedIn);

    List<EmRolesEmpleado> addRoleToEmpleados(Integer idRol, List<Integer> idCiasEmpleado, String userLoggedIn);

    List<EmRolesEmpleado> addRolesToAnEmpleados(Integer idCiaEmpleado, List<Integer> idRoles, String userLoggedIn);

    void deleteRolesFromAnEmpleado(Integer idCiaEmpleado, List<Integer> idRoles, String userLoggedIn);
}
