package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoUnidadesEjecucionDTO;
import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface UnidadesEjecucionService {

    // Creación de una nueva Unidad de Ejecución
    CtUnidadesEjecucion createUnidadEjecucion (CtUnidadesEjecucion unidadEjecucion, String trid) throws IntranetException, Exception;
    //Actualización de una Unidad de Ejecución
    CtUnidadesEjecucion updateUnidadEjecucion (CtUnidadesEjecucion unidadEjecucion, String trid) throws Exception;
    //Obtención de Unidades de Ejecución en formato pageable
//    List<CtUnidadesEjecucion> getAllUnidadesEjecucionList(String trid) throws IntranetException;
    //Obtención de Unidades de Ejecución activas en formato pageable
    List<CtUnidadesEjecucion> getUnidadesEjecucionActivasList(String trid)throws IntranetException;
    //Obtención de Unidades de Ejecución sin formato pageable
    List<CtUnidadesEjecucion> getAllUnidadesEjecucionNoPage(String trid) throws IntranetException;
    //Listado de Unidades Ejecucion con comprobación de si el usuario es ADMIN
    List<CtUnidadesEjecucion> listUnidadesEjecucionByUserAuthority (Empleado empleado, String trid) throws IntranetException;
    //Obtención de Unidad de Ejecución por id
    CtUnidadesEjecucion getUnidadEjecucionById(Integer id, String trid) throws IntranetException;
    //Obtención de IDs de Unidades de Ejecucion
    List<Integer> getAllIdsUnidadesEjecucion (String trid) throws IntranetException;
    //Obtención de Unidad de Ejecución coincidente con un nombre
    CtUnidadesEjecucion findUnidadEjecucionByName(String nombre, String trid) throws IntranetException;
    //Obtención de las Unidades de Ejecución para un empleado por su id
    List<CtUnidadesEjecucion> listUnidadesEjecucionByIdEmpleado (Long idEmpleado, String trid) throws IntranetException;
    //Lista de Unidades Ejecución que no tienen director
    List<CtUnidadesEjecucion> getUnidadesEjecucionWithouthDirector(List<Integer> idsUnidadesEjecucionConDirector, String trid)
        throws IntranetException;
    //Baja de una Unidad de Ejecucion
    CtUnidadesEjecucion deleteUnidadEjecucion (Integer idUnidadEjecucion, String trid) throws Exception;
    //Encuentra el Empleado que es PM de una Unidad de Ejecución
    EmpleadoUnidadesEjecucionDTO findEmpleadoPM (UnidadesEjecucionDTO u, String trid) throws IntranetException;
    //Encuentra el empleado que es Director de una Unidad de ejecución
    EmpleadoUnidadesEjecucionDTO findEmpleadoDirector (UnidadesEjecucionDTO u, String trid) throws IntranetException;
    //Setea empleados en unidades de ejecución
    List<UnidadesEjecucionDTO> setEmpleados (List<CtUnidadesEjecucion> unidadEjecucion, String trid);
}
