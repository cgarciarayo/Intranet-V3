package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.mantenimiento.Empleado;

import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a roles
 */
public interface RolesService {

    List<Empleado> getAllRolesEmpleados(String userLoggedIn);

    List<Empleado> getAllRolesEmpleadosExcept (Integer idRol, String userLoggedIn);

}
