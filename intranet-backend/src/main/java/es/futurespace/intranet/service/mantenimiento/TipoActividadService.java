package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

/**
 * Interfaz del servicio de TipoActividad
 */
public interface TipoActividadService {

    /**
     * Método para dar de alta un nuevo ctTiposActividad
     * @param ctTiposActividad ctTiposActividad que se va a insertar en Base de Datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el ctTiposActividad que se da de alta
     * @throws Exception en el caso de que no se pueda dar de alta (nombre nulo o repetido)
     */
    CtTiposActividad createTipoActividad (CtTiposActividad ctTiposActividad, String userLoggedIn) throws Exception;

    /**
     * Método para actualizar un ctTiposActividad
     * @param ctTiposActividad ctTiposActividad modificado para actualizar en Base de datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el ctTiposActividad modificado
     * @throws Exception en el caso de que no se pueda modificar (nombre nulo o repetido)
     */
    CtTiposActividad updateTipoActividad(CtTiposActividad ctTiposActividad, String userLoggedIn) throws Exception;

    /**
     * Método para dar de baja un tipoActividad
     * @param idTipoActividad id del tipoActividad al que se quiere dar de baja
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el tipoActividad dado de baja
     * @throws Exception en el caso de que no se pueda dar de baja un tipoActividad porque no exista
     */
    CtTiposActividad bajaTipoActividad(Integer idTipoActividad, String userLoggedIn) throws Exception;

    /**
     * Método que obtiene una lista con todos los tipoActividad de la Base de Datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @param filterActive booleano que indica si tiene que filtrar por activos
     * @return la lista de tipoActividad
     */
    List<CtTiposActividad> getAllTipoActividad(String userLoggedIn, boolean filterActive);

    /**
     * Método que obtiene una lista con tipoActividad de la Base de Datos que no tengan fechaBaja
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @param filterActive booleano que indica si tiene que filtrar por activos
     * @return la lista de tipoActividad
     */
    List<CtTiposActividad> getTipoActividadActivas(String userLoggedIn, boolean filterActive);

    /**
     * Método que obtiene un tipoActividad en función del idTipoActividad pasado por parámetro
     * @param idTipoActividad id del tipoActividad que se quiere obtener
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el tipoActividad que coincide con el idTipoActividad pasado por parámetro
     * @throws IntranetException si no encuentra el tipoActividad
     */
    CtTiposActividad getTipoActividad(Integer idTipoActividad, String userLoggedIn) throws IntranetException;

    /**
     * Método que obtiene una lista con los tipoActividad 20 y 21
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return la lista de tipoActividad con id 20 y 21
     */
    List<CtTiposActividad> getAllTipoActividadIQA(String userLoggedIn);

    /**
     * Método que obtiene una lista con los tipoActividad 1 y 21
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return la lista de tipoActividad con id 1 y 21
     */
    List<CtTiposActividad> getAllTipoActividadIQAFuture(String userLoggedIn);

    /**
     * Método que obtiene todos los tipoActividad para el proyecto 0 incluyendo Vacaciones
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return la lista de tipoActividad con id 21
     */
    List<CtTiposActividad> getAllTipoActividadIQAFutureLargoPlazo(String userLoggedIn);
}
