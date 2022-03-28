package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.dto.rentabilidad.EjecucionesProyectoDTO;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.Mail;
import org.springframework.boot.autoconfigure.context.LifecycleAutoConfiguration;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

public interface RentabilidadService {

    void saveEjecucionesAndUpdateRentabilidad(EjecucionesProyectoDTO ejecucionesProyectoDTO, Double valorOferta) throws IntranetException;

    void saveEstadosRentabilidadAndUpdateDistribucionesAndCostes(Integer idProyecto, Double valorOferta,
                                                                 Double rentabilidadInicial,
                                                                 Double rentabilidadMinimaObjetivo) throws IntranetException;
    /////////////////////////////////////////////ESTADOS RENTABILIDAD//////////////////////////////////////////////
//    BigDecimal getValorOferta(Integer idProyecto, String userLoggedIn) throws IntranetException;
//
//    BigDecimal getRentMinObjetivo(Integer idProyecto, String userLoggedIn) throws IntranetException;
//
//    BigDecimal getRentInicial(Integer idProyecto, String userLoggedIn) throws IntranetException;
//
//    BigDecimal getRentActualFinal(Integer idProyecto, String userLoggedIn) throws IntranetException;

//    BigDecimal updateValorOferta(Integer idProyecto, BigDecimal valorOferta, String userLoggedIn) throws IntranetException;

//    BigDecimal updateRentMinObjetivo(Integer idProyecto, BigDecimal rentMinObjetivo, String userLoggedIn) throws IntranetException;
//
//    RtEstadosRentabilidad getEstadosRentabilidadProyecto(Integer idProyecto, String userLoggedIn) throws IntranetException;
//
//    List<Object> getValorOfertaDisponiblePadre(Integer idProyecto) throws IntranetException;
//
//    List<Mail> rentabilidadActualFinalPadre(PanelProyectoDTO proyectoDTO) throws IntranetException;
//
//    List<Mail> saveEstadosRentabilidad(Integer idProyecto, RtEstadosRentabilidad estadosRentabilidad, Boolean cambioEstado, String userLoggedIn) throws IntranetException;
//
//    ////////////////////////////////////////////////EJECUION//////////////////////////////////////////////////////
//
//    List<RtEjecuciones> getEjecuciones(Integer idProyecto, String userLoggedIn) throws IntranetException;
//
//    List<Object[]> periodoFechaFinAmpliada(String fInicio, String fFin);
//
//    List<Object[]> getPeriodoEjecucion(Integer idP);
//
//    List<BigDecimal> getCosteHora(Integer idP);
//
//    void saveRtEjecuciones(List<RtEjecuciones> ejecuciones, Integer idProyecto) throws  IntranetException;
//
//    RtEjecuciones updateDatosEjecucion(Integer idProyecto,  List<RtEjecuciones> datosEjecucion, String userLoggedIn) throws IntranetException;
//
//    void updateGradoAvance(Integer idProyecto, Boolean esPrimerViernes, Date mes) throws IntranetException;
//
//    void deleteRtEjecuciones(List<RtEjecuciones> ejecucionesFront, List<RtEjecuciones> ejecucionesBDD, Integer idPRoyecto) throws IntranetException;
//
//    BigDecimal ingresosMenosGastos(Integer idP);
//
//    void deleteRentabilidad(Integer idProyecto);

///////////////////////////////////////////////////CONSULTA RENTABILIDAD/////////////////////////////////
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
//    Boolean projectWithAnalysts(Integer idP);
//
//    /**
//     * Metodo para calcular la rentabilidad de los proyectos padre en funcion del los hijos
//     */
//    void getProyectosHijosToUpdateProyectoPadre();
//
//    //////////////////////////////////////////////VALIDACIONES/////////////////////////////////////////
//
//    void validarEjecuacioRentabilidad(List<RtEjecuciones> tablaEjecucion, PrProyectos proyecto, String trid) throws IntranetException;
//
//    void validarEstadosRentabilidad(RtEstadosRentabilidad estadosRentabilidad, PrProyectos proyecto, String trid) throws IntranetException;

//    void validarOfertaRentabilidad (List<RtEjecuciones> tablaOferta, RtEstadosRentabilidad estadosRentabilidad, PrProyectos proyecto, String trid) throws IntranetException;


}