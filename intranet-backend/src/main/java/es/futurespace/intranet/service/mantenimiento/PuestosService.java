package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;

import java.util.Date;
import java.util.List;

/**
 * Interfaz con los Métodos para la gestion de operaciones relativas a Puestos
 */
public interface PuestosService {

    /**
     * Método que obtiene una lista con todos los puestos de la Base de Datos
     *
     * @return la lista de CtPuestos
     */
    List<CtPuestos> getAllPuestos();


    /**
     * Método para dar de alta un nuevo puesto
     *
     * @param puestos Puesto que se va a insertar en Base de Datos
     * @return el puesto que se da de alta
     * @throws IntranetException en el caso de que no se pueda dar de alta (nombre o costeHora nulos, o ya
     *                           exista el puesto)
     */
    CtPuestos createPuesto(CtPuestos puestos) throws IntranetException;

    /**
     * Método para actualizar un Puesto
     *
     * @param puestos Puesto modificado para actualizar en Base de datos
     * @return el puesto modificado
     * @throws IntranetException en el caso de que no se pueda modificar (nombre o costeHora nulos, o ya
     *                           exista la nombre)
     */
    CtPuestos updatePuestos(CtPuestos puestos) throws IntranetException;

    /**
     * Método para dar de baja de manera logica un Puesto
     *
     * @param idPuesto id del puesto al que se quiere dar de baja
     * @return el puesto dado de baja
     * @throws IntranetException en el caso de que no se pueda dar de baja un puesto porque no exista
     */
    CtPuestos bajaPuestos(Integer idPuesto) throws IntranetException;

    /**
     * Método que obtiene todos los puestos activos
     *
     * @return listado de objetos Ctpuestos con los puestos activos
     * @throws IntranetException en el caso de que no pueda recuperarse el listado de puestos activos
     */
    List<CtPuestos> getAllPuestosActivos() throws IntranetException;

    CtPuestos obtenerPuestoAplicableAProyecto(Integer idPuesto, Date proyectoFechaInicio);

    CtPuestos activarPuestos(CtPuestos puesto) throws IntranetException;

}
