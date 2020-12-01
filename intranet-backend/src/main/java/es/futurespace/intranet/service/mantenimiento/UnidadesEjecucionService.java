package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoUnidadesEjecucionDTO;
import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a Unidades de Ejecucion
 */
public interface UnidadesEjecucionService {

    /**
     * Metodo para dar de alta una nueva unidad de ejecucion
     * @param unidadEjecucion Unidad de ejecucion a insertar en Base de Datos
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return la unidad de ejecucion dada de alta
     * @throws Exception en el caso de que no se pueda dar de alta 
     */
    CtUnidadesEjecucion createUnidadEjecucion (CtUnidadesEjecucion unidadEjecucion, String userLoggedIn) throws IntranetException, Exception;

    /**
     * Metodo para actualizar una unidad de ejecucion
     * @param unidadEjecucion CtUnidadesEjecucion para actualizar en Base de datos
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return la unidad de ejecucion actualizada
     * @throws Exception en el caso de que no se pueda modificar
     */
    CtUnidadesEjecucion updateUnidadEjecucion (CtUnidadesEjecucion unidadEjecucion, String userLoggedIn) throws Exception;

    /**
     * Metodo que obtiene todas las unidades de ejecucion activas
     * @param userLoggedIn String con el usuario logado
     * @return listado de objetos CtUnidadesEjecucion con las unidades de ejecucion activas
     * @throws IntranetException en el caso de que no pueda recuperarse el listado de unidades de ejecucion activas
     */
    List<CtUnidadesEjecucion> getUnidadesEjecucionActivasList(String userLoggedIn)throws IntranetException;

    /**
     * Metodo que obtiene una lista con todos las unidades de ejecucion en formato no pageable
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return la lista de CtUnidadesEjecucion
     * @throws IntranetException en el caso de que no pueda recuperarse el listado de unidades de ejecucion
     */
    List<CtUnidadesEjecucion> getAllUnidadesEjecucionNoPage(String userLoggedIn) throws IntranetException;

    /**
     * Metodo que obtiene una lista de Unidades Ejecucion con comprobación de si el usuario es ADMIN
     * @param empleado empleado sobre el que se realiza la busqueda
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return la lista de CtUnidadesEjecucion
     * @throws IntranetException en el caso de que no pueda recuperarse el listado de unidades de ejecucion
     */
    List<CtUnidadesEjecucion> listUnidadesEjecucionByUserAuthority (Empleado empleado, String userLoggedIn) throws IntranetException;

    /**
     * Metodo que recupera una unidad de ejecucion a partir de su id
     * @param id id a partir del que realizar la busqueda de unidad de ejecucion
     * @param userLoggedIn String con el usuario logado
     * @return objeto CtUnidadesEjecucion con la informacion de la unidad de dejecucion solicitada
     * @throws IntranetException en el caso de que no pueda recuperarse la unidad de eejcucion
     */
    CtUnidadesEjecucion getUnidadEjecucionById(Integer id, String userLoggedIn) throws IntranetException;

    /**
     * Metodo que obtiene todos los id de unidades de ejecucion
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return la lista de id
     * @throws IntranetException en el caso de que no puedan recuperarse los id
     */
    List<Integer> getAllIdsUnidadesEjecucion (String userLoggedIn) throws IntranetException;

    /**
     * Metodo que obtiene una unidad de ejecucion a partir de su nombre
     * @param nombre nombre sobre el que realizar la busqueda de unidades de ejecucion
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return objeto CtUnidadesEjecucion con la informacion de la unidad de ejecucion solicitada
     * @throws IntranetException en el caso de que no pueda recuperarse la unidad de ejecucion
     */
    CtUnidadesEjecucion findUnidadEjecucionByName(String nombre, String userLoggedIn) throws IntranetException;
    //Obtención de las Unidades de Ejecución para un empleado por su id

    /**
     * Metodo que obtiene una lista con todas las unidades de ejecucion de un empleado
     * @param idEmpleado id del empleado
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return la lista de CtUnidadesEjecucion
     * @throws IntranetException en el caso de que no pueda recuperarse el listado de unidades de ejecucion
     */
    List<CtUnidadesEjecucion> listUnidadesEjecucionByIdEmpleado (Long idEmpleado, String userLoggedIn) throws IntranetException;

    /**
     * Metodo que obtiene una lista de unidades de ejecucion sin director
     * @param idsUnidadesEjecucionConDirector listado de id de unidades de ejecucion con director
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return la lista de CtUnidadesEjecucion
     * @throws IntranetException en el caso de que no pueda recuperarse el listado de unidades de ejecucion
     */
    List<CtUnidadesEjecucion> getUnidadesEjecucionWithouthDirector(List<Integer> idsUnidadesEjecucionConDirector, String userLoggedIn)
        throws IntranetException;

    /**
     * Metodo para dar de baja de manera logica una Unidad de Ejecucion
     * @param idUnidadEjecucion id de la unidad de ejeecucion a dar de baja
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return la unidad de ejecucion dada de baja
     * @throws Exception en el caso de que no se pueda dar de baja la unidad de ejecucion
     */
    CtUnidadesEjecucion deleteUnidadEjecucion (Integer idUnidadEjecucion, String userLoggedIn) throws Exception;

    /**
     * Metodo que encuentra el empleado PM de una unidad de ejecucion
     * @param userLoggedIn String con el usuario logado
     * @return listado de objetos EmpleadoUnidadesEjecucionDTO de la consulta
     * @throws IntranetException en el caso de que no pueda recuperarse el empleado
     */
    EmpleadoUnidadesEjecucionDTO findEmpleadoPM (UnidadesEjecucionDTO u, String userLoggedIn) throws IntranetException;
    //Encuentra el empleado que es Director de una Unidad de ejecución

    /**
     * Metodo que obtiene el empleado ddirector de una unidad de ejecucion
     * @param u objeto UnidadesEjecucionDTO con la informacion de la unidad de ejecucion
     * @param userLoggedIn String con el usuario logado
     * @return objeto EmpleadoUnidadesEjecucionDTO con la informacion del empleado director
     * @throws IntranetException en el caso de que no pueda recuperarse el empleado director
     */
    EmpleadoUnidadesEjecucionDTO findEmpleadoDirector (UnidadesEjecucionDTO u, String userLoggedIn) throws IntranetException;

    /**
     * Metodo que setea la informacion completa del empleado director y PM (si existe) en la unidad de ejecucion
     * a partir de los campos idEmpleado
     * @param unidadesEjecucion listado de CtUnidadesEjecucion con los campos de director y PM a incluir
     * @param userLoggedIn String con el usuario logado
     * @return listado de objetos UnidadesEjecucionDTO con los empleados añadidos
     */
    List<UnidadesEjecucionDTO> setEmpleados (List<CtUnidadesEjecucion> unidadesEjecucion, String userLoggedIn);
}
