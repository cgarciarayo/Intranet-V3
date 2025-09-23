package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.CalidadDTO;
import es.futurespace.intranet.dto.rentabilidad.EstadoRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.RentabilidadProyectoDTO;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidadRent;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Pair;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.util.List;

public interface EstadosRentabilidadService {

    Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> getRentProject(String originView, Date fechaInicio, Date fechaFin, Integer idCiaEmpleado, List<Integer> idsProjects,
                                                                                      List<Integer> idsUnits, List<Integer> idsRT,
                                                                                      List<Integer> idsRC, List<Integer> idsCliente) throws IntranetException;
    EstadoRentabilidadDTO getEstadosRentabilidadByIdProyecto(Integer idProyecto) throws IntranetException;

    EstadoRentabilidadDTO getEstadosRentabilidadByIDProyectoRent(Integer idProyecto ) throws IntranetException;

    void saveEstadosOferta(Integer idProyecto, Double valorOferta, Double rentabilidadInicial,
                           Double rentabilidadMinimaObjetivo) throws IntranetException;

    void updateRentabilidadActualFinal(Integer idProyecto) throws IntranetException;

    ///////////////////////////////// Calidad ////////////////////////////////////
    List<CalidadDTO> getCalidadProject(Date fechaInicio, Date fechaFin, List<Integer> idsProjects, List<Integer> idsRT);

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
                                                    HttpServletResponse response,
                                                    String rolEmpleado,
                                                    Boolean filterActive) throws IntranetException;

    boolean getRentProjectRtRc() throws IntranetException;

    Page<RtEstadosRentabilidadRent> obtenerEstadosRentabilidadEjCreadosOModificadosDesde(java.util.Date fecha, Pageable pageable);

}