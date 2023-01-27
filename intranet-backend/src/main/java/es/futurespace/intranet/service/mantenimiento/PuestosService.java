package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

/**
 * Interfaz con los metodos para la gestion de operaciones relativas a Puestos
 */
public interface PuestosService {

    /**
     * Metodo que obtiene una lista con todos los puestos de la Base de Datos
     *
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return la lista de CtPuestos
     */
    List<CtPuestos> getAllPuestos(String userLoggedIn);

    /**
     * Metodo que obtiene un puesto en función del id pasado por parámetro
     *
     * @param idPuesto     id del puesto que se quiere obtener
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto que coincide con el id pasado por parámetro
     * @throws IntranetException si no encuentra el puesto
     */
    CtPuestos getPuestos(Integer idPuesto, String userLoggedIn) throws IntranetException;

    /**
     * Metodo para dar de alta un nuevo puesto
     *
     * @param puestos      Puesto que se va a insertar en Base de Datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto que se da de alta
     * @throws Exception en el caso de que no se pueda dar de alta (nombre o costeHora nulos, o ya
     *                   exista el puesto)
     */
    CtPuestos createPuestos(CtPuestos puestos, String userLoggedIn) throws Exception;

    /**
     * Metodo para actualizar un Puesto
     *
     * @param puestos      Puesto modificado para actualizar en Base de datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto modificado
     * @throws Exception en el caso de que no se pueda modificar (nombre o costeHora nulos, o ya
     *                   exista la nombre)
     */
    CtPuestos updatePuestos(CtPuestos puestos, String userLoggedIn) throws Exception;

    /**
     * Metodo para dar de baja de manera logica un Puesto
     *
     * @param idPuesto     id del puesto al que se quiere dar de baja
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto dado de baja
     * @throws Exception en el caso de que no se pueda dar de baja un puesto porque no exista
     */
    CtPuestos bajaPuestos(Integer idPuesto, String userLoggedIn) throws Exception;

    /**
     * Metodo que obtiene todos los puestos activos
     *
     * @param userLoggedIn String con el usuario logado
     * @return listado de objetos Ctpuestos con los puestos activos
     * @throws IntranetException en el caso de que no pueda recuperarse el listado de puestos activos
     */
    List<CtPuestos> getPuestosActivosList(String userLoggedIn) throws IntranetException;

    CtPuestos altaPuestos(CtPuestos puestos, String userLoggedIn) throws Exception;

}
