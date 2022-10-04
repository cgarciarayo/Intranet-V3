package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmRolesEmpleado;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a roles
 */
public interface RolesService {

    List<EmpleadosDTO> getAllEmpleadosWithoutIdRol(Integer idRol, String userLoggedIn) throws IntranetException;

    List<EmpleadosDTO> getAllEmpleadosWithIdRol(Integer idRol, String userLoggedIn) throws IntranetException;

    List<EmRolesEmpleado> addRoleToEmpleados(Integer idRol, List<Integer> idCiasEmpleado, String userLoggedIn) throws IntranetException;

    List<EmRolesEmpleado> addRolesToAnEmpleado(Integer idCiaEmpleado, List<Integer> idRoles, String userLoggedIn) throws IntranetException;

    void deleteRolesFromAnEmpleado(Integer idCiaEmpleado, List<Integer> idRoles, String userLoggedIn) throws IntranetException;

    EmpleadosDTO getEmpleadoWithRoles(Integer idCiaEmpleado) throws IntranetException;

    List<Integer> getFilterOptionsByIdCia(Integer idCiaEmpleado);
}
