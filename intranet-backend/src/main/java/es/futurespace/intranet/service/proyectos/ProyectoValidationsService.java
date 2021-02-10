package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;

public interface ProyectoValidationsService {

    /** Validar el estado del proyecto en funcion de los roles y el estado anterior (bbdd)*/
    void validateStatusProject(PrProyectos proyectoBDD, PanelProyectoDTO proyectoDTO, EmEmpleados empleadoPersistido) throws IntranetException;

    /** Metodo para validar un ProyectoDTO (Proyecto, ofertas, pedidos, etc) */
    //void validateProjectDTO(PanelProyectoDTO proyectoDTO) throws IntranetException;

    /** Metodo para validar el tipo de proyecto para la rentabilidad */
    //void validateTipoProyecto(PanelProyectoDTO proyectoDTO, PrProyectos proyectoBDD) throws IntranetException;

    /** Metodo para validar que el RT del proyecto no tenga vacaciones para validar del proyecto en el caso de que
     * modifique fecha fin o RT del propio proyecto*/
    //void validateVacacionesProyecto(PanelProyectoDTO proyectoDTO) throws Exception;
}
