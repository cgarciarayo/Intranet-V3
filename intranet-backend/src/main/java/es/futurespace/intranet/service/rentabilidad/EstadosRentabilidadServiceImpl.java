package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.CalidadDTO;
import es.futurespace.intranet.dto.rentabilidad.DistribucionRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.EstadoRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.RentabilidadProyectoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.excel.ConsultaCalidadExcelView;
import es.futurespace.intranet.excel.ConsultasRentabilidadExcelView;
import es.futurespace.intranet.excel.DistribucionMensualIngresosExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.constants.LogConstants.ERROR_LOG;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.ErroresEnum.*;
import static es.futurespace.intranet.utils.enums.EstadosProyectoEnum.PROPUESTA;
import static es.futurespace.intranet.utils.enums.RentabilidadEnum.COSTES_TOTAL;
import static es.futurespace.intranet.utils.enums.RentabilidadEnum.DISTRIBUCION_INGRESOS;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;

@Service
public class EstadosRentabilidadServiceImpl implements EstadosRentabilidadService {

    private final Logger log = FsLogManager.getLogger(EstadosRentabilidadServiceImpl.class);
    private final Logger errorLog = FsLogManager.getErrorLog();
    private final RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;
    private final ProyectoRepository proyectoRepository;
    private final EjecucionesRepository ejecucionesRepository;
    private final Environment env;
    private final UnidadEjecucionRepository unidadEjecucionRepository;
    private final ConsultasRentabilidadExcelView consultasRentabilidadExcelView;
    private final ConsultaCalidadExcelView consultaCalidadExcelView;
    private final DistribucionMensualIngresosExcelView distribucionMensualIngresosExcelView;
    private final EjecucionesService ejecucionesService;
    private final EmpleadosRepository empleadosRepository;
    private static final String ADMINISTRACION = Constants.ADMINISTRACION;
    private static final String DIRECTOR = Constants.DIRECTOR;
    private static final String RC = Constants.RC;
    private static final String RT = Constants.RT;
    private static final String CONTENIDO = Constants.CONTENIDO_LITERAL;
    private static final String FECHA_INICIO = Constants.ESTADO_FECHA;
    private static final String FECHA_FIN = Constants.ESTADO_FECHA2;
    private static final String FORMATO_EXCEL = Constants.FORMATO_EXCEL;
    private static final String CONTENT_DISPOSITION = Constants.CONTENT_DISPOSITION2;
    private static final String RT_NAMES = Constants.RT_NAMES;
    private static final String PRO_NAMES = Constants.PRO_NAMES;

    @Autowired
    public EstadosRentabilidadServiceImpl(RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository,
                                          ProyectoRepository proyectoRepository,
                                          EjecucionesRepository ejecucionesRepository,
                                          Environment env, UnidadEjecucionRepository unidadEjecucionRepository,
                                          ConsultasRentabilidadExcelView consultasRentabilidadExcelView,
                                          ConsultaCalidadExcelView consultaCalidadExcelView,
                                          DistribucionMensualIngresosExcelView distribucionMensualIngresosExcelView,
                                          EjecucionesService ejecucionesService,
                                          EmpleadosRepository empleadosRepository) {

        this.rtEstadosRentabilidadRepository = rtEstadosRentabilidadRepository;
        this.proyectoRepository = proyectoRepository;
        this.ejecucionesRepository = ejecucionesRepository;
        this.env = env;
        this.unidadEjecucionRepository = unidadEjecucionRepository;
        this.consultasRentabilidadExcelView = consultasRentabilidadExcelView;
        this.consultaCalidadExcelView = consultaCalidadExcelView;
        this.distribucionMensualIngresosExcelView = distribucionMensualIngresosExcelView;
        this.ejecucionesService = ejecucionesService;
        this.empleadosRepository = empleadosRepository;
    }


    //////////////////////////////////MÉTODOS PARA LA CONSULTA DE RENTABILIDAD ////////////////////////

    /**
     * Método que devuelve una lista de DTO de rentabilidad de proyectos usando query dinamica del repository
     *
     * @param originView    vista origen
     * @param fechaInicio   fecha donde comineza la búsqueda
     * @param fechaFin      fecha donde acaba la búsqueda
     * @param idCiaEmpleado identificador del empleado
     * @param idsProjects   una lista de ids de los proyectos a consultar
     * @param idsUnits      una lista de ids de las unidades de ejecución
     * @param idsRT         una lista con los ids de los responsable técnicos
     * @param idsRC         una lista con los ids de los responsables comerciales
     * @param idsCliente    una lista con los ids de los clientes
     * @return una lista con proyectos con datos de rentabilidad y otra lista con proyectos sin datos de rentabilidad
     **/
    @Override
    public Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> getRentProject(String originView, Date fechaInicio, Date fechaFin, Integer idCiaEmpleado,
                                                                                             List<Integer> idsProjects,
                                                                                             List<Integer> idsUnits, List<Integer> idsRT,
                                                                                             List<Integer> idsRC, List<Integer> idsCliente) throws IntranetException {
        List<RtEstadosRentabilidad> lista;
        try {
            switch (originView) {
                case ADMINISTRACION:
                    //Se comprueba que se tiene el rol de administración
                    this.checkDirectorOrAdminPermissions();
                    lista = rtEstadosRentabilidadRepository.getRentByDinamicQuery(fechaInicio, fechaFin, idsProjects,
                            idsUnits, idsRT, idsRC, idsCliente);
                    return this.builderRentList(lista);
                case DIRECTOR:
                    //Se comprueba que se tiene el rol de director
                    this.checkDirectorOrAdminPermissions();
                    if (idsUnits.isEmpty()) {
                        idsUnits = unidadEjecucionRepository.findIdUnidadEjecucionByIdCiaDirector(SecurityUtils.getCurrentUserUidCia());
                    }
                    lista = rtEstadosRentabilidadRepository.getRentByDinamicQuery(fechaInicio, fechaFin, idsProjects,
                            idsUnits, idsRT, idsRC, idsCliente);
                    return this.builderRentList(lista);
                case RT:
                    //Se comprueba que se tiene el rol responsable técnico
                    this.checkRTPermissions();
                    lista = rtEstadosRentabilidadRepository.getRentByRT(fechaInicio, fechaFin, idCiaEmpleado,
                            idsProjects, idsCliente);
                    return this.builderRentList(lista);
                case RC:
                    //Se comprueba que se tiene el rol responsable comercial
                    this.checkRCPermissions();
                    lista = rtEstadosRentabilidadRepository.getRentByRC(fechaInicio, fechaFin, idCiaEmpleado,
                            idsProjects, idsCliente);
                    return this.builderRentList(lista);
                default:
                    return null;
            }
        } catch (Exception e) {
            throw e;
        }
    }
//    NO UTILIZADO
//    /**
//     * Método que devuelve una lista de DTO de rentabilidad de proyectos usando query dinamica del repository
//     *
//     * @param fechaInicio fecha donde comineza la búsqueda
//     * @param fechaFin    fecha donde acaba la búsqueda
//     * @param idsProjects una lista de ids de los proyectos a consultar
//     * @param idsUnits    una lista de ids de las unidades de ejecución
//     * @param idsRT       una lista con los ids de los responsable técnicos
//     * @param idsRC       una lista con los ids de los responsables comerciales
//     * @param idsCliente  una lista con los ids de los clientes
//     * @return una lista con proyectos con datos de rentabilidad y otra lista con proyectos sin datos de rentabilidad
//     **/
//    @Override
//    public Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> getRentProjectAdmin(Date fechaInicio, Date fechaFin,
//                                                                                                  List<Integer> idsProjects,
//                                                                                                  List<Integer> idsUnits, List<Integer> idsRT,
//                                                                                                  List<Integer> idsRC, List<Integer> idsCliente) throws IntranetException {
//        //comprobamos si tiene rol de admin o director
//        this.checkDirectorOrAdminPermissions();
//
//        try {
//            List<RtEstadosRentabilidad> lista = rtEstadosRentabilidadRepository.getRentByDinamicQuery(fechaInicio, fechaFin, idsProjects,
//                    idsUnits, idsRT, idsRC, idsCliente);
//            return this.builderRentList(lista);
//
//        } catch (Exception e) {
//            throw e;
//        }
//    }

    /**
     * Metodo que devuelve el ModelAndView del Excel de las consultas de rentabilidad
     *
     * @param originView    vista origen
     * @param fechaInicio   fecha donde comineza la búsqueda
     * @param fechaFin      fecha donde acaba la búsqueda
     * @param idCiaEmpleado identificador del empleado
     * @param idsProjects   una lista de ids de los proyectos a consultar
     * @param idsUnits      una lista de ids de las unidades de ejecución
     * @param idsRT         una lista con los ids de los responsable técnicos
     * @param idsRC         una lista con los ids de los responsables comerciales
     * @param idsCliente    una lista con los ids de los clientes
     * @return una lista con proyectos con datos de rentabilidad y otra lista con proyectos sin datos de rentabilidad
     **/
    @Override
    public ModelAndView exportConsultaRent(String originView, Date fechaInicio, Date fechaFin, Integer idCiaEmpleado,
                                           List<Integer> idsProjects, List<Integer> idsUnits,
                                           List<Integer> idsRT, List<Integer> idsRC, List<Integer> idsCliente,
                                           HttpServletResponse response) throws IntranetException {

        Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> finalList = getRentProject(originView, fechaInicio,
                fechaFin, idCiaEmpleado,
                idsProjects, idsUnits,
                idsRT, idsRC, idsCliente);
        String fechaIn = this.formatDate(fechaInicio);
        String fechaFi = this.formatDate(fechaFin);
        Map<String, Object> mapaAuxiliar = new HashMap<>();

        mapaAuxiliar.put(CONTENIDO, finalList);
        mapaAuxiliar.put(FECHA_INICIO, fechaIn);
        mapaAuxiliar.put(FECHA_FIN, fechaFi);

        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"RentabilidadConsulta" + originView + fechaIn + "-" + fechaFi + FORMATO_EXCEL);

        return new ModelAndView(consultasRentabilidadExcelView, mapaAuxiliar);
    }
//    NO UTILIZADO
//    /**
//     * Método para exportar a excel la consulta de rentabilidad  Admin
//     **/
//    @Override
//    public ModelAndView exportConsultaRentAdminYDirector(Date fechaInicio, Date fechaFin,
//                                                         List<Integer> idsProjects, List<Integer> idsUnits,
//                                                         List<Integer> idsRT, List<Integer> idsRC, List<Integer> idsCliente,
//                                                         HttpServletResponse response) throws IntranetException {
//        //Se comprueba que se tienen los roles necesarios de director o administrador
//        this.checkDirectorOrAdminPermissions();
//
//        List<RtEstadosRentabilidad> lista = rtEstadosRentabilidadRepository.getRentByDinamicQuery(fechaInicio, fechaFin, idsProjects,
//                idsUnits, idsRT, idsRC, idsCliente);
//
//        Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> finalList = this.builderRentList(lista);
//
//        String fechaIn = this.formatDate(fechaInicio);
//        String fechaFi = this.formatDate(fechaFin);
//        Map<String, Object> mapaAuxiliar = new HashMap<>();
//
//        mapaAuxiliar.put("contenido", finalList);
//        mapaAuxiliar.put("fechaInicio", fechaIn);
//        mapaAuxiliar.put("fechaFin", fechaFi);
//
//        response.setHeader("CONTENT_DISPOSITION", "attachment; filename=\"RentabilidadConsultaAdminYDirector" + fechaIn + "-" + fechaFi + ".xlsx\"");
//
//        return new ModelAndView(consultasRentabilidadExcelView, mapaAuxiliar);
//    }

//    NO UTILIZADO
//    /**
//     * exportar a excel consulta de Responsable Técnico
//     **/
//    @Override
//    public ModelAndView exportConsultaRt(Date fechaInicio, Date fechaFin, Integer idCiaEmpleado,
//                                         List<Integer> idsProjects, List<Integer> idsCliente,
//                                         HttpServletResponse response) throws IntranetException {
//
//        //comprobamos si tiene el rol de RT
//        this.checkRTPermissions();
//
//        List<RtEstadosRentabilidad> lista = rtEstadosRentabilidadRepository.getRentByRT(fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsCliente);
//        Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> finalList = this.builderRentList(lista);
//
//        String fechaIn = this.formatDate(fechaInicio);
//        String fechaFi = this.formatDate(fechaFin);
//        Map<String, Object> mapaAuxiliar = new HashMap<>();
//
//        mapaAuxiliar.put("contenido", finalList);
//        mapaAuxiliar.put("fechaInicio", fechaIn);
//        mapaAuxiliar.put("fechaFin", fechaFi);
//
//        response.setHeader("CONTENT_DISPOSITION", "attachment; filename=\"RentabilidadConsultaRT" + fechaIn + "-" + fechaFi + ".xlsx\"");
//
//        return new ModelAndView(consultasRentabilidadExcelView, mapaAuxiliar);
//    }
//    NO UTILIZADO
//    /**
//     * exportar a excel consulta de Responsable Comercial
//     **/
//    @Override
//    public ModelAndView exportConsultaRc(Date fechaInicio, Date fechaFin, Integer idCiaEmpleado,
//                                         List<Integer> idsProjects, List<Integer> idsCliente,
//                                         HttpServletResponse response) throws IntranetException {
//
//        //comprobamos si tiene rol de RC
//        this.checkRCPermissions();
//
//        List<RtEstadosRentabilidad> lista = rtEstadosRentabilidadRepository.getRentByRC(fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsCliente);
//        Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> finalList = this.builderRentList(lista);
//
//        String fechaIn = this.formatDate(fechaInicio);
//        String fechaFi = this.formatDate(fechaFin);
//        Map<String, Object> mapaAuxiliar = new HashMap<>();
//
//        mapaAuxiliar.put("contenido", finalList);
//        mapaAuxiliar.put("fechaInicio", fechaIn);
//        mapaAuxiliar.put("fechaFin", fechaFi);
//
//        response.setHeader("CONTENT_DISPOSITION", "attachment; filename=\"RentabilidadConsultaRC" + fechaIn + "-" + fechaFi + ".xlsx\"");
//
//        return new ModelAndView(consultasRentabilidadExcelView, mapaAuxiliar);
//    }

    // EXPORTACIÓN A EXCEL DE CONSULTA CALIDAD PROYECTO
    @Override
    public ModelAndView exportConsultaCalidad(Date fechaInicio, Date fechaFin,
                                              List<Integer> idsProjects, List<Integer> idsRT,
                                              List<String> rtNames, List<String> proNames,
                                              HttpServletResponse response) throws IntranetException {

        //Se comprueba que se tienen los roles necesarios de director o administrador
        this.checkDirectorOrAdminPermissions();

        List<CalidadDTO> result = this.getCalidadProject(fechaInicio, fechaFin, idsProjects, idsRT);

        String fechaIn = this.formatDate(fechaInicio);
        String fechaFi = this.formatDate(fechaFin);
        Map<String, Object> mapaAuxiliar = new HashMap<>();

        mapaAuxiliar.put(CONTENIDO, result);
        mapaAuxiliar.put(FECHA_INICIO, fechaIn);
        mapaAuxiliar.put(FECHA_FIN, fechaFi);

        if (!rtNames.isEmpty()) mapaAuxiliar.put(RT_NAMES, rtNames);
        if (!proNames.isEmpty()) mapaAuxiliar.put(PRO_NAMES, proNames);

        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"RentabilidadConsultaCalidad" + fechaIn + "-" + fechaFi + FORMATO_EXCEL);

        return new ModelAndView(consultaCalidadExcelView, mapaAuxiliar);
    }

    // EXPORTACIÓN A EXCEL DE DISTRIBUCIÓN MENSUAL DE INGRESOS
    @Override
    public ModelAndView getMensualIncomesDistributionExcel(Date fechaInicio,
                                                           Date fechaFin,
                                                           List<Integer> idsProjects,
                                                           List<Integer> idsUnit,
                                                           List<Integer> idsCostumers,
                                                           HttpServletResponse response) throws IntranetException {

        //Se comprueba que se tienen los roles necesarios de director o administrador
        this.checkDirectorOrAdminPermissions();

        List<DistribucionRentabilidadDTO> result = ejecucionesService.getAllProjectsExecution(fechaInicio, fechaFin, idsProjects, idsUnit, idsCostumers);

        Map<String, Object> mapaAuxiliar = new HashMap<>();
        mapaAuxiliar.put(CONTENIDO, result);
        mapaAuxiliar.put(FECHA_INICIO, fechaInicio);
        mapaAuxiliar.put(FECHA_FIN, fechaFin);

        String strFInicio = fechaInicio.toString();
        String strFFin = fechaFin.toString();
        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"DistribucionMensualIngresos" + strFInicio + "-" + strFFin + FORMATO_EXCEL);

        return new ModelAndView(distribucionMensualIngresosExcelView, mapaAuxiliar);
    }
//    NO UTILIZADO
//
//    /**
//     * Método de consulta Director
//     **/
//    @Override
//    public Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> getRentDirector(Date fechaInicio, Date fechaFin,
//                                                                                              List<Integer> idsProjects,
//                                                                                              List<Integer> idsUnits, List<Integer> idsRT,
//                                                                                              List<Integer> idsRC, List<Integer> idsCliente) throws IntranetException {
//        //comprobamos si tiene rol de admin o director
//        this.checkDirectorOrAdminPermissions();
//
//        if (idsUnits.isEmpty())
//            idsUnits = unidadEjecucionRepository.findIdUnidadEjecucionByIdCiaDirector(SecurityUtils.getCurrentUserUidCia());
//
//        try {
//            List<RtEstadosRentabilidad> lista = rtEstadosRentabilidadRepository.getRentByDinamicQuery(fechaInicio, fechaFin, idsProjects,
//                    idsUnits, idsRT, idsRC, idsCliente);
//            return this.builderRentList(lista);
//
//        } catch (Exception e) {
//            throw e;
//        }
//    }

//    NO UTILIZADO
//    /**
//     * Método de consulta Responsable Comercial
//     **/
//    @Override
//    public Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> getRentRC(Date fechaInicio, Date fechaFin,
//                                                                                        Integer idCiaEmpleado, List<Integer> idsProjects,
//                                                                                        List<Integer> idsClientes) throws IntranetException {
//        //comprobamos si tiene rol de RC
//        this.checkRCPermissions();
//
//        try {
//            List<RtEstadosRentabilidad> lista = rtEstadosRentabilidadRepository.getRentByRC(fechaInicio, fechaFin, idCiaEmpleado,
//                    idsProjects, idsClientes);
//
//            return this.builderRentList(lista);
//
//        } catch (Exception e) {
//            throw e;
//        }
//    }

//    NO UTILIZADO
//    /**
//     * Método de consulta Responsable Técnico
//     **/
//    @Override
//    public Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> getRentRT(Date fechaInicio, Date fechaFin,
//                                                                                        Integer idCiaEmpleado, List<Integer> idsProjects,
//                                                                                        List<Integer> idsClientes) throws IntranetException {
//        //comprobamos si tiene el rol de RT
//        this.checkRTPermissions();
//        try {
//            List<RtEstadosRentabilidad> lista = rtEstadosRentabilidadRepository.getRentByRT(fechaInicio, fechaFin, idCiaEmpleado,
//                    idsProjects, idsClientes);
//
//            return this.builderRentList(lista);
//
//        } catch (Exception e) {
//            throw e;
//        }
//    }

    /**
     * Método para calcular el estado de rentabilidad del proyecto
     **/
    private String stateRent(Float ri, Float raf) {
        String estado = "";
        if (raf <= (ri - (ri * 0.2))) {
            estado = "Baja";

        } else if (raf < (ri - (ri * 0.1))) {
            estado = "Media";
        } else if (raf >= (ri - (ri * 0.1))) {
            estado = "Buena";
        }
        return estado;
    }

    /**
     * Método para comprobar si el usuario tiene rol de administrador o de director
     **/
    private void checkDirectorOrAdminPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) == null
                && empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error(LogConstants.LOG_NOT_ADMIN_MAN_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el usuario tiene rol de responsable comercial
     **/
    private void checkRCPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) == null) {
            log.error(LogConstants.LOG_NOT_RC_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de RT
     *
     * @throws IntranetException cuando no tiene permisos ni de RT
     */
    private void checkRTPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null) {
            log.error(LogConstants.LOG_NOT_RT_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comparar fecha de garantía y fecha actual
     **/
    private Boolean compareDates(Date fechaGarantia) {
        Date today = new Date(System.currentTimeMillis());
        return fechaGarantia == null || fechaGarantia.equals(today) || fechaGarantia.after(today);
    }

    /**
     * Método para formatear las fechas
     **/
    private String formatDate(Date fecha) {
        SimpleDateFormat formato = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);
        return formato.format(fecha);
    }

    /**
     * Método para construir la lista de rentabilidad de proyectos
     **/
    private Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> builderRentList(List<RtEstadosRentabilidad> listaRent) {

        List<RentabilidadProyectoDTO> listaRentabilidad = new ArrayList<>();
        List<RentabilidadProyectoDTO> listSinRentabilidad = new ArrayList<>();

        for (RtEstadosRentabilidad element : listaRent) {
            RentabilidadProyectoDTO project = new RentabilidadProyectoDTO();
            project.setCodigo(element.getIdProyecto());
            project.setNombre(element.getProyecto().getNombre());
            project.setUnidadEjecucion(element.getProyecto().getUnidadEjecucion() != null ? element.getProyecto().getUnidadEjecucion().getNombre() : null);
            project.setFechaInicio(this.formatDate(element.getProyecto().getFechaInicio()));
            project.setFechaFin(this.formatDate(element.getProyecto().getFechaFin()));
            project.setActivo(this.compareDates(element.getProyecto().getFechaGarantia()));
            project.setCodigoPadre(element.getProyecto().getIdProyectoPadre());
            project.setCliente(element.getProyecto().getCliente().getNombre());

            project.setValorOferta(element.getValorOferta() != null ? element.getValorOferta().floatValue() : 0);
            project.setRentabilidadMinimaObjetivo(element.getRentabilidadMinimaObjetivo() != null ? element.getRentabilidadMinimaObjetivo().floatValue() : 0);
            project.setRentabilidadInicial(element.getRentabilidadInicial() != null ? element.getRentabilidadInicial().floatValue() : 0);
            project.setRentabilidadActualFinal(element.getRentabilidadActualFinal() != null ? element.getRentabilidadActualFinal().floatValue() : 0);

            project.setEstado(element.getProyecto().getEstadoProyecto().getNombre());
            project.setRentabilidad(this.stateRent(project.getRentabilidadInicial(), project.getRentabilidadActualFinal()));

            if (project.getValorOferta() == 0 && project.getRentabilidadInicial() == 0 && project.getRentabilidadActualFinal() == 0 && project.getRentabilidadMinimaObjetivo() == 0) {
                listSinRentabilidad.add(project);

            } else {
                listaRentabilidad.add(project);
            }

        }

        return Pair.of(listaRentabilidad, listSinRentabilidad);
    }

//    /**
//     * Metodo para obtener los datos de la estados de rentabilidad de todos los proyectos
//     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad
//     */
//    public List<RtEstadosRentabilidad> getAllrentabilidadEstados() {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - getAllrentabilidadEstados", trid);
//
//        return rtEstadosRentabilidadRepository.proyectosRentabilidadGetAll();
//    }
//
//    /**
//     * Metodo para obtener los datos de la estados de rentabilidad de todos los proyectos activos
//     * @return - devuelve una lista con los valores de la tabla estados de rentabilidad
//     */
//    public List<RtEstadosRentabilidad> getActivosrentabilidadEstados() {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] - getActivosrentabilidadEstados", trid);
//
//        return rtEstadosRentabilidadRepository.proyectosRentabilidadGetActivos();
//    }

    /////////////////////////////////Métodos para obtener los estados de rentabilidad//////////////////////////////////

    /**
     * Método para obtener los estados de rentabilidad de un proyecto
     *
     * @param idProyecto el id del proyecto
     * @return un RtEstadosRentabilidad con los datos
     * @throws IntranetException si el empleado no tiene permisos para ver los datos
     */
    @Override
    @Transactional(readOnly = true)
    public EstadoRentabilidadDTO getEstadosRentabilidadByIdProyecto(Integer idProyecto) throws IntranetException {

        Integer userPermissions = this.checkPermissions2ReadEstadosRentailidad(idProyecto);
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userPermissions.equals(-1)) {
            log.error(LogConstants.LOG_EMPLOYEE_NOT_ALLOWED_RENTABILITY, userLoggedIn,
                    idProyecto);
            throw new IntranetException(EMPLOYEE_NOT_ALLOWED_TO_SEE_RENTABILITY_STATE);
        }

        RtEstadosRentabilidad estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);

        EstadoRentabilidadDTO estadoRentabilidadDTO = new EstadoRentabilidadDTO();

        if (estadosRentabilidad != null) {

            if (estadosRentabilidad.getRentabilidadActualFinal() != null) {
                estadoRentabilidadDTO.setRentabilidadActualFinal(estadosRentabilidad.getRentabilidadActualFinal().doubleValue());
            }

            estadoRentabilidadDTO.setRentabilidadInicial(estadosRentabilidad.getRentabilidadInicial().doubleValue());
            estadoRentabilidadDTO.setIdProyecto(estadosRentabilidad.getIdProyecto());
            estadoRentabilidadDTO.setRentabilidadMinimaObjetivo(estadosRentabilidad.getRentabilidadMinimaObjetivo().doubleValue());
            estadoRentabilidadDTO.setValorOferta(estadosRentabilidad.getValorOferta().doubleValue());
        }


        return estadoRentabilidadDTO;
    }

    /**
     * Método para comprobar si el empleado que intenta acceder a los datos de estados rentabilidad tiene permiso para leerlos
     *
     * @param idProyecto el id del proyecto cuya ejecución se quiere ver
     * @return el código del rol con el que el empleado tiene permiso para ver los datos o un -1 si no tiene permisos
     */
    private Integer checkPermissions2ReadEstadosRentailidad(Integer idProyecto) throws IntranetException {
        EmEmpleados empleadoLogged = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) != null) {
            log.info(LogConstants.LOG_EMPLOYEE_ADMIN, userLoggedIn);
            return ROLE_ADMIN.getIdRol();
        } else if (proyecto.getIdCiaRT().equals(empleadoLogged.getIdCiaEmpleado())) {
            log.info(LogConstants.LOG_EMPLOYEE_RT, userLoggedIn);
            return ROLE_JEFE_PROYECTO.getIdRol();
        } else if (proyecto.getUnidadEjecucion().getIdCiaDirector().equals(empleadoLogged.getIdCiaEmpleado())) {
            log.info(LogConstants.LOG_EMPLOYEE_DIRECTOR,
                    userLoggedIn);
            return ROLE_DIRECTOR.getIdRol();
        } else if (proyecto.getIdCiaRC().equals(empleadoLogged.getIdCiaEmpleado())) {
            log.info(LogConstants.LOG_EMPLOYEE_DIRECTOR,
                    userLoggedIn);
            return ROLE_RESP_COMERCIAL.getIdRol();
        }

        return -1;
    }

    ////////////////////////////Métodos para la actualización de los estados de rentabilidad/////////////////////////////

    /**
     * Método para guardar los estados de rentabilidad a excepción de la rentabilidad actual/final que se calcula en
     * otro método a parte
     *
     * @param idProyecto                 el id del proyecto al cual se le quiere guardar o editar los estados de rentabilidad
     * @param valorOferta                el valor de oferta en euros
     * @param rentabilidadInicial        la rentabilidad inicial en %
     * @param rentabilidadMinimaObjetivo la rentabilidad inicial en %
     * @throws IntranetException si el empleado no tiene permisos para hacer los cambios
     */
    @Override
    public void saveEstadosOferta(Integer idProyecto, Double valorOferta, Double rentabilidadInicial,
                                  Double rentabilidadMinimaObjetivo)
            throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userLoggedIdCia = SecurityUtils.getCurrentUserUidCia();
        Integer userPermissions = this.checkPermissions2SaveData(idProyecto);

        if (userPermissions.equals(-1)) {
            log.error(LogConstants.LOG_EMPLOYEE_EDIT_OFFER, userLoggedIn,
                    idProyecto);
            throw new IntranetException(EMPLOYEE_NOT_ALLOWED_TO_EDIT_OFFER_STATE);
        }

        if (valorOferta == null) {
            log.error(LogConstants.LOG_OFFER_VALUE, userLoggedIn, idProyecto);
            throw new IntranetException(OFFER_VALUE_NOT_FOUND);
        }

        if (rentabilidadInicial == null) {
            log.error(LogConstants.LOG_INICIAL_RENTABILITY, userLoggedIn, idProyecto);
            throw new IntranetException(INICIAL_RENTABILITY_CANNOT_BE_NULL);
        }

        PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);

        if (proyecto.getIdEstadoProyecto() != PROPUESTA.getIdEstadoProyecto() && userPermissions != ROLE_ADMIN.getIdRol()) {
            log.error(LogConstants.LOG_STATE_IS_NOT, userLoggedIn, idProyecto, proyecto.getEstadoProyecto().getNombre());
            throw new IntranetException(EMPLOYEE_NOT_ALLOWED_TO_EDIT_OFFER_STATE_IF_STATE_IS_NOT_PROPUESTA);
        }

        double rentabilidadMinimaObjetivoCalculada;

        if (userPermissions == ROLE_ADMIN.getIdRol() && rentabilidadMinimaObjetivo != null) {
            //Si es admin y la rentabilidad minima objetivo es diferente de null, se pone el valor que venga en lugar
            //de calcularlo
            rentabilidadMinimaObjetivoCalculada = rentabilidadMinimaObjetivo;
        } else {
            //Si el usuario no es admin, o no se indica un valor de rentabilidad minima objetivo, la rentabilidad minima
            // se calcula ocn la formula por defecto
            rentabilidadMinimaObjetivoCalculada = rentabilidadInicial - (rentabilidadInicial * 0.25);
        }

        try {
            RtEstadosRentabilidad estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);

            if (estadosRentabilidad != null) {
                rtEstadosRentabilidadRepository.updateEstadosRent(idProyecto, BigDecimal.valueOf(valorOferta),
                        BigDecimal.valueOf(rentabilidadMinimaObjetivoCalculada), BigDecimal.valueOf(rentabilidadInicial),
                        estadosRentabilidad.getRentabilidadActualFinal(), userLoggedIdCia);
                log.info(LogConstants.LOG_UPDATED_OFFER,
                        userLoggedIn, idProyecto, valorOferta, rentabilidadMinimaObjetivoCalculada, rentabilidadInicial);
            } else {
                RtEstadosRentabilidad nuevoEstadoRentabilidad = new RtEstadosRentabilidad();
                nuevoEstadoRentabilidad.setIdProyecto(idProyecto);
                nuevoEstadoRentabilidad.setValorOferta(BigDecimal.valueOf(valorOferta));
                nuevoEstadoRentabilidad.setRentabilidadInicial(BigDecimal.valueOf(rentabilidadInicial));
                nuevoEstadoRentabilidad.setRentabilidadMinimaObjetivo(BigDecimal.valueOf(rentabilidadMinimaObjetivoCalculada));
                nuevoEstadoRentabilidad.setRentabilidadActualFinal(BigDecimal.valueOf(0));
                nuevoEstadoRentabilidad.setIdCiaUsuarioAlta(userLoggedIdCia);
                rtEstadosRentabilidadRepository.save(nuevoEstadoRentabilidad);
                log.info(LogConstants.LOG_SAVED_OFFER,
                        userLoggedIn, idProyecto, valorOferta, rentabilidadMinimaObjetivoCalculada, rentabilidadInicial);
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_SAVE_OFFER, userLoggedIn, idProyecto);
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }


    /**
     * Método para iniciar la operación de actualización de la rentabilidad inicial/final. Busca en base de datos los
     * registros de distribución de ingresos y costes totales y calcula a partir de ellos la rentabilidad actual/final
     *
     * @param idProyecto el id del proyecto a actualizar
     */
    @Override
    public void updateRentabilidadActualFinal(Integer idProyecto) throws IntranetException {
        Integer userLoggedIdCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_CALCULATING, userLoggedIn, idProyecto);
        //Se obtienen los datos de distribución de ingresos y costes totales para calcular la rentabilidad actual/final
        List<RtEjecuciones> distribucionIngresos = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, DISTRIBUCION_INGRESOS.getIdTipoCal());
        List<RtEjecuciones> costesTotales = ejecucionesRepository.getEjecucionesByIdProyectoAndIdTipoRentabilidad(
                idProyecto, COSTES_TOTAL.getIdTipoCal());

        double costeTotalProyecto = costesTotales.stream().mapToDouble(RtEjecuciones::getValor).sum();
        double distribucionTotal = distribucionIngresos.stream().mapToDouble(RtEjecuciones::getValor).sum();

        log.info(LogConstants.LOG_TOTAL_COST, userLoggedIn,
                costeTotalProyecto, distribucionTotal, idProyecto);

        RtEstadosRentabilidad estadosRentabilidad = rtEstadosRentabilidadRepository.getEstadosRentabilidadByIDProyecto(idProyecto);

        //Si la distribución total es cero, dara un -infinito al hacer la división, asi que se tiene que controlar
        if (distribucionTotal == 0) {
            rtEstadosRentabilidadRepository.updateEstadosRent(idProyecto, estadosRentabilidad.getValorOferta(),
                    estadosRentabilidad.getRentabilidadMinimaObjetivo(), estadosRentabilidad.getRentabilidadInicial(),
                    null, userLoggedIdCia);
            log.info(LogConstants.LOG_NOT_CALCULATED,
                    userLoggedIn, idProyecto);
        } else {
            double rentabilidadActualFinal = ((distribucionTotal - costeTotalProyecto) / distribucionTotal) * 100;
            if (rentabilidadActualFinal < -200) {
                throw new IllegalArgumentException("Rentability is too low");
            }
            rtEstadosRentabilidadRepository.updateEstadosRent(idProyecto, estadosRentabilidad.getValorOferta(),

                    estadosRentabilidad.getRentabilidadMinimaObjetivo(), estadosRentabilidad.getRentabilidadInicial(),
                    BigDecimal.valueOf(rentabilidadActualFinal), userLoggedIdCia);
            log.info(LogConstants.LOG_CURRENT_RENTABILITY, userLoggedIn, rentabilidadActualFinal, idProyecto);
        }


    }

    /**
     * Método para comprobar si el empleado que intenta editar los datos de tiene permiso para hacerlo
     *
     * @param idProyecto el id del proyecto cuya ejecución se quiere editar
     * @return el código del rol con el que el empleado tiene permiso para editar los datos o un -1 si no tiene autorización
     */
    private Integer checkPermissions2SaveData(Integer idProyecto) throws IntranetException {
        EmEmpleados empleadoLogged = empleadosRepository.findByIdCiaEmpleado(SecurityUtils.getCurrentUser().getUid())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) != null) {
            log.info(LogConstants.LOG_EMPLOYEE_OFFER_STATE, userLoggedIn);
            return ROLE_ADMIN.getIdRol();
        } else if (proyecto.getIdCiaRC().equals(empleadoLogged.getIdCiaEmpleado())) {
            log.info(LogConstants.LOG_EMPLOYEE_RC_OFFER_STATE, userLoggedIn);
            return ROLE_RESP_COMERCIAL.getIdRol();
        }
        return -1;
    }

    ///////////////////////////////// Calidad ////////////////////////////////////
    @Override
    public List<CalidadDTO> getCalidadProject(Date fechaInicio, Date fechaFin, List<Integer> idsProjects, List<Integer> idsRT) {

        List<CalidadDTO> results = new ArrayList<>();
        List<PrProyectos> listProjects = proyectoRepository.getProyectosCalidad(fechaInicio, fechaFin, idsProjects, idsRT);

        for (PrProyectos project : listProjects) {
            CalidadDTO proyectoCalidad = new CalidadDTO();

            proyectoCalidad.setCodigo(project.getIdProyecto());
            proyectoCalidad.setNombre(project.getNombre());
            proyectoCalidad.setFechaInicio(this.formatDate(project.getFechaInicio()));
            proyectoCalidad.setFechaFin(this.formatDate(project.getFechaFin()));
            proyectoCalidad.setFechaGarantia(project.getFechaGarantia() != null ? this.formatDate(project.getFechaGarantia()) : null);
            proyectoCalidad.setEstado(project.getEstadoProyecto().getNombre());
            Boolean oferta = proyectoRepository.oferta(proyectoCalidad.getCodigo());
            proyectoCalidad.setOferta(oferta);
            Boolean pedido = proyectoRepository.pedido(proyectoCalidad.getCodigo());
            proyectoCalidad.setPedido(pedido);

            results.add(proyectoCalidad);
        }
        return results;
    }


}
