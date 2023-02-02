package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.CalidadDTO;
import es.futurespace.intranet.dto.rentabilidad.EstadoRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.RentabilidadProyectoDTO;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.util.Pair;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.util.List;

public interface EstadosRentabilidadService {


//    Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> getRentProjectAdmin(Date fechaInicio, Date fechaFin, List<Integer> idsProjects,
//                                                                                           List<Integer> idsUnits, List<Integer> idsRT,
//                                                                                           List<Integer> idsRC, List<Integer> idsCliente) throws IntranetException;
//
//    Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> getRentDirector(Date fechaInicio, Date fechaFin, List<Integer> idsProjects,
//                                                                                       List<Integer> idsUnits, List<Integer> idsRT,
//                                                                                       List<Integer> idsRC, List<Integer> idsCliente) throws IntranetException;
//
//    Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> getRentRC(Date fechaInicio, Date fechaFin,
//                                                                                 Integer idCiaEmpleado, List<Integer> idsProjects,
//                                                                                 List<Integer> idsClientes) throws IntranetException;
//
//    Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> getRentRT(Date fechaInicio, Date fechaFin,
//                                                                                 Integer idCiaEmpleado, List<Integer> idsProjects,
//                                                                                 List<Integer> idsClientes) throws IntranetException;
    Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> getRentProject(String originView, Date fechaInicio, Date fechaFin, Integer idCiaEmpleado, List<Integer> idsProjects,
                                                                                           List<Integer> idsUnits, List<Integer> idsRT,
                                                                                           List<Integer> idsRC, List<Integer> idsCliente) throws IntranetException;
    EstadoRentabilidadDTO getEstadosRentabilidadByIdProyecto(Integer idProyecto) throws IntranetException;

    void saveEstadosOferta(Integer idProyecto, Double valorOferta, Double rentabilidadInicial,
                           Double rentabilidadMinimaObjetivo) throws IntranetException;

    void updateRentabilidadActualFinal(Integer idProyecto) throws IntranetException;

    ///////////////////////////////// Calidad ////////////////////////////////////
    List<CalidadDTO> getCalidadProject(Date fechaInicio, Date fechaFin, List<Integer> idsProjects, List<Integer> idsRT);

    //////////////////////////     EXPORTACIONES A EXCEL    /////////////////////////////////

//    ModelAndView exportConsultaRentAdminYDirector(Date fechaInicio, Date fechaFin,
//                                                  List<Integer> idsProjects, List<Integer> idsUnits,
//                                                  List<Integer> idsRT, List<Integer> idsRC,
//                                                  List<Integer> idsCliente, HttpServletResponse response) throws IntranetException;
//
//    ModelAndView exportConsultaRt(Date fechaInicio, Date fechaFin,
//                                  Integer idCiaEmpleado,
//                                  List<Integer> idsProjects, List<Integer> idsCliente,
//                                  HttpServletResponse response) throws IntranetException;
//
//    ModelAndView exportConsultaRc(Date fechaInicio, Date fechaFin,
//                                  Integer idCiaEmpleado,
//                                  List<Integer> idsProjects, List<Integer> idsCliente,
//                                  HttpServletResponse response) throws IntranetException;
    ModelAndView exportConsultaRent(String originView, Date fechaInicio, Date fechaFin, Integer idCiaEmpleado,
                                              List<Integer> idsProjects, List<Integer> idsUnits,
                                              List<Integer> idsRT, List<Integer> idsRC,
                                              List<Integer> idsCliente, HttpServletResponse response) throws IntranetException;
    ModelAndView exportConsultaCalidad(Date fechaInicio, Date fechaFin,
                                       List<Integer> idsProjects, List<Integer> idsRT,
                                       List<String> rtNames, List<String> proNames,
                                       HttpServletResponse response) throws IntranetException;

    ModelAndView getMensualIncomesDistributionExcel(Date fechaInicio,
                                                    Date fechaFin,
                                                    List<Integer> idsProjects,
                                                    List<Integer> idsUnit,
                                                    List<Integer> idsCostumers,
                                                    HttpServletResponse response)
            throws IntranetException;

    /**
     * Metodo para obtener el valor oferta disponible  en proyectos padre- hijo cuando se asigna un nuevo padre. Tambien devuelve si es padre o hijo
     * @param idProyecto - Id del proyecto
     * @param idProyectoPadre - Id del proyecto Padre
     * @return - Devuelve una lista de datos de los proyectos Padre-Hijo
     */
//    List<Object> getDatosAsignarNuevoPadre(Integer idProyecto, Integer idProyectoPadre);

    /**
     * Metodo para obtener el valor oferta disponible  en proyectos padre- hijo. Tambien devuelve si es padre o hijo
     * @param idProyecto - Id del proyecto
     * @return - Devuelve una lista de datos de los proyectos Padre-Hijo
     */
//    List<Object> getPadre(Integer idProyecto);

    /**
     * Metodo para obtener los datos de la estados de rentabilidad de todos los proyectos
     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad
     */
//    List<RtEstadosRentabilidad> getAllrentabilidadEstados();
    /**
     * Metodo para obtener los datos de la estados de rentabilidad de todos los proyectos activos
     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad
     */
//    List<RtEstadosRentabilidad> getActivosrentabilidadEstados();

    /**
     * Metodo para obtener los datos de la estados de rentabilidad de un proyecto por su id
     * @param idProyecto - ide del proyecto
     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad para el proyecto introducido por parametros
     */
//    public RtEstadosRentabilidad getProyectosRentabilidad(Integer idProyecto);
}
