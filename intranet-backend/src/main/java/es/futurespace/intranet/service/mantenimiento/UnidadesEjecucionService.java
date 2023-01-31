package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;

import java.sql.Date;
import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a Unidades de Ejecucion
 */
public interface UnidadesEjecucionService {

    CtUnidadesEjecucion createUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion, String userLoggedIn) throws IntranetException;

    CtUnidadesEjecucion updateUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion, String userLoggedIn) throws IntranetException;

    List<CtUnidadesEjecucion> getAllUnits();

    List<CtUnidadesEjecucion> getUnidadesEjecucionActivasList(String userLoggedIn) throws IntranetException;

    List<CtUnidadesEjecucion> getAllUnidadesEjecucionNoPage(String userLoggedIn) throws IntranetException;

    List<CtUnidadesEjecucion> listUnidadesEjecucionByUserAuthority(EmEmpleados empleado, String userLoggedIn) throws IntranetException;

    CtUnidadesEjecucion getUnidadEjecucionById(Integer id, String userLoggedIn) throws IntranetException;

    List<Integer> getAllIdsUnidadesEjecucion(String userLoggedIn) throws IntranetException;

    //Obtención de las Unidades de Ejecución para un empleado por su id
    CtUnidadesEjecucion findUnidadEjecucionByName(String nombre, String userLoggedIn) throws IntranetException;

    List<CtUnidadesEjecucion> getUnidadesEjecucionWithouthDirector(List<Integer> idsUnidadesEjecucionConDirector, String userLoggedIn)
            throws IntranetException;

    CtUnidadesEjecucion deleteUnidadEjecucion(Integer idUnidadEjecucion, String userLoggedIn) throws IntranetException;
    CtUnidadesEjecucion activarUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion, String userLoggedIn) throws Exception;

    //Encuentra el empleado que es Director de una Unidad de ejecución
    EmEmpleados findEmpleadoPM(UnidadesEjecucionDTO u, String userLoggedIn) throws IntranetException;

    EmEmpleados findEmpleadoDirector(UnidadesEjecucionDTO u, String userLoggedIn) throws IntranetException;

    List<UnidadesEjecucionDTO> setEmpleados(List<CtUnidadesEjecucion> unidadesEjecucion, String userLoggedIn);

    List<CtUnidadesEjecucion> getAllActiveExecutionUnitsOnDateRange(Date fechaInicio, Date fechaFin, Integer userUidCia,
                                                                    String userLoggedIn);

    List<CtUnidadesEjecucion> getUnidadEjecucionByIdCiaDirector(Integer idCiaEmpleado, String userLoggedIn);

    List<CtUnidadesEjecucion> getEUFromProjectsByCurrentUser(boolean fromActiveProjects) throws IntranetException;
}
