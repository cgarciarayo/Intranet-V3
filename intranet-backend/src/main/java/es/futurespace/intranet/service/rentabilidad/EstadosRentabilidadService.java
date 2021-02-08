package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.utils.Mail;

import java.util.List;

public interface EstadosRentabilidadService {
//
//    /** Metodo que se utiliza para guardar o editar los estados de rentabilidad de un proyecto
//     * @ Return devuelve una lista del tipo correo con los correos que tiene que mandar el servicio de envio de correos*/
//    public List<Mail> saveEstadosRentabilidad(RtEstadosRentabilidad estadosRentabilidad,
//                                              boolean cambioEstado, String estado) throws Exception;
//
//    /**
//     * Método que calcula la Rentabilidad Actual-Final de un proyecto padre al pasarle por parámetro uno de sus hijos
//     * @param proyectoDTO PanelProyectoDTO de un proyecto hijo
//     * @return lista de Mail enviado al proeycto padre en el caso de que aún no se haya actualizado su Rentabilidad
//     * Actual-Final
//     */
//    public List<Mail> rentabilidadActualFinalPadre(PanelProyectoDTO proyectoDTO);
//
//    /**
//     * Metodo para obtener el valor oferta disponible  en proyectos padre- hijo cuando se asigna un nuevo padre. Tambien devuelve si es padre o hijo
//     * @param idProyecto - Id del proyecto
//     * @param idProyectoPadre - Id del proyecto Padre
//     * @return - Devuelve una lista de datos de los proyectos Padre-Hijo
//     */
//    List<Object> getDatosAsignarNuevoPadre(Integer idProyecto, Integer idProyectoPadre);
//
//    /**
//     * Metodo para obtener el valor oferta disponible  en proyectos padre- hijo. Tambien devuelve si es padre o hijo
//     * @param idProyecto - Id del proyecto
//     * @return - Devuelve una lista de datos de los proyectos Padre-Hijo
//     */
//    List<Object> getPadre(Integer idProyecto);
//
//    /**
//     * Metodo para obtener los datos de la estados de rentabilidad de todos los proyectos
//     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad
//     */
//    List<RtEstadosRentabilidad> getAllrentabilidadEstados();
//    /**
//     * Metodo para obtener los datos de la estados de rentabilidad de todos los proyectos activos
//     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad
//     */
//    List<RtEstadosRentabilidad> getActivosrentabilidadEstados();
//
//    /**
//     * Metodo para obtener los datos de la estados de rentabilidad de un proyecto por su id
//     * @param idProyecto - ide del proyecto
//     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad para el proyecto introducido por parametros
//     */
//    public RtEstadosRentabilidad getProyectosRentabilidad(Integer idProyecto);
}
