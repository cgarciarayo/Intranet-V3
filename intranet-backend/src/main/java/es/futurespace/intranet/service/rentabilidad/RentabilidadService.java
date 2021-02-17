package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.Mail;

import java.math.BigDecimal;
import java.util.List;

public interface RentabilidadService {

//////////////////////////////////////////////ESTADOS RENTABILIDAD//////////////////////////////////////////////////////
//    BigDecimal getValorOferta(Integer idProyecto, String userLoggedIn) throws IntranetException;
//
//    BigDecimal getRentMinObjetivo(Integer idProyecto, String userLoggedIn) throws IntranetException;
//
//    BigDecimal getRentInicial(Integer idProyecto, String userLoggedIn) throws IntranetException;
//
//    BigDecimal getRentActualFinal(Integer idProyecto, String userLoggedIn) throws IntranetException;

    RtEstadosRentabilidad getEstadosRentabilidadProyecto(Integer idProyecto, String userLoggedIn) throws IntranetException;

//    BigDecimal updateValorOferta(Integer idProyecto, BigDecimal valorOferta, String userLoggedIn) throws IntranetException;

//    BigDecimal updateRentMinObjetivo(Integer idProyecto, BigDecimal rentMinObjetivo, String userLoggedIn) throws IntranetException;

    List<Mail> saveEstadosRentabilidad(Integer idProyecto, RtEstadosRentabilidad estadosRentabilidad, Boolean cambioEstado, String userLoggedIn) throws IntranetException;

    List<RtEjecuciones> getEjecuciones(Integer idProyecto, String userLoggedIn) throws IntranetException;

    RtEjecuciones updateDatosEjecucion(Integer idProyecto,  List<RtEjecuciones> datosEjecucion, String userLoggedIn) throws IntranetException;

//    /**
//     * Método para calcular (ingresos - gastos) del proyecto pasado por parámetro
//     * @param idP el id del proyecto hijo
//     * @return BigDecimal de (ingresos - gastos) del hijo pasado por parámetro
//     */
//    BigDecimal ingresosMenosGastos(Integer idP);
//
//
//    List<RtEstadosRentabilidad>  getAllConRentabilidad(boolean activos, String userTextFilter, String filtro, int rol, List<Integer> seccionesElegidas, java.util.Date fInicio, java.util.Date fFin, List<Integer> idsProyectos,
//                                                              List<Integer> idsCliente, List<Integer> idsResponsablesComercial, List<Integer> idsResponsablesTecnicos);
//
//    /**
//     * Obtiene todos los proyectos que no tienen datos de rentabilidad. Se usa para la consulta de rentabilidad
//     */
//    List<PrProyectos>  getAllSinRentabilidad(boolean activos, String userTextFilter, String filtro, int rol, List<Integer> seccionesElegidas, java.util.Date fInicio, java.util.Date fFin, List<Integer> idsProyectos,
//                                             List<Integer> idsCliente, List<Integer> idsResponsablesComercial, List<Integer> idsResponsablesTecnicos);
//
//    Page<RtEstadosRentabilidad> getAllConRentabilidadPageable(Pageable pageable, boolean activos, String userTextFilter, String filtro, int rol, List<Integer> seccionesElegidas, java.util.Date fInicio, java.util.Date fFin, List<Integer> idsProyectos,
//                                                                     List<Integer> idsCliente, List<Integer> idsResponsablesComercial, List<Integer> idsResponsablesTecnicos);
//
//    /**
//     * Obtiene todos los proyectos que no tienen datos de rentabilidad. Se usa para la consulta de rentabilidad
//     */
//     Page<PrProyectos>  getAllSinRentabilidadPageable(Pageable pageable, boolean activos, String userTextFilter, String filtro, int rol, List<Integer> seccionesElegidas, java.util.Date fInicio, java.util.Date fFin, List<Integer> idsProyectos,
//                                                         List<Integer> idsCliente, List<Integer> idsResponsablesComercial, List<Integer> idsResponsablesTecnicos);
//
//    /**
//     *  Metodo que devuelve las fechas para la tabla de ejecucion cuando se amplia la fecha fin de proyecto
//     * @param fInicio - fecha de inicio
//     * @param fFin - fecha de fin
//     * @return - Lista de dias
//     */
//     List<Object[]> periodoFechaFinAmpliada(String fInicio, String fFin);
//
//    /**
//     *  Metodo que devuelve las fechas para la tabla de ejecucion
//     * @return - Lista de dias
//     */
//     List<Object[]> getPeriodo(Integer idP);
//
//
//    /**
//     * Metodo para obtener los costes hora de los puestos de un proyecto utilizando la tabla historico y master
//     * @param idP - id del proyecto
//     * @return - Lista con los costes
//     */
//     List<BigDecimal> getCosteHora(Integer idP);
//
//
//    /**
//     * Metodo que comprueba si el proyecto introducido por parametros tiene analistas
//     * @param idP - ide del proyecto a comprobar
//     * @return Boolean indicando si contiene empleados con puesto de analista
//     */
//    Boolean projectWithAnalysts(Integer idP);
//
//
//    /**
//     * Metodo para calcular la rentabilidad de los proyectos padre en funcion del los hijos
//     */
//    void getProyectosHijosToUpdateProyectoPadre();
//
//
//
//    /** Metodo que elimina los datos de rentabilidad de un proyecto*/
//    void deleteRentabilidad(Integer idProyecto);

}