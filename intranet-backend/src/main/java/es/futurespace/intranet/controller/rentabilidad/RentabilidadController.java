package es.futurespace.intranet.controller.rentabilidad;

import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.dto.rentabilidad.*;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidadRent;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.PuestosHistoricoService;
import es.futurespace.intranet.service.mantenimiento.PuestosService;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import es.futurespace.intranet.service.rentabilidad.EjecucionesService;
import es.futurespace.intranet.service.rentabilidad.EstadosRentabilidadService;
import es.futurespace.intranet.service.rentabilidad.RentabilidadService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Pair;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class RentabilidadController {

    private final RentabilidadService rentabilidadService;

    private final EstadosRentabilidadService estadosRentabilidadService;

    private final EjecucionesService ejecucionesService;

    private final ProyectoService proyectoService;

    private final PuestosService puestosService;

    private final PuestosHistoricoService puestosHistoricoService;

    public RentabilidadController(RentabilidadService rentabilidadService,
                                  EstadosRentabilidadService estadosRentabilidadService,
                                  EjecucionesService ejecucionesService, ProyectoService proyectoService,
                                  PuestosService puestosService, PuestosHistoricoService puestosHistoricoService) {
        this.rentabilidadService = rentabilidadService;
        this.estadosRentabilidadService = estadosRentabilidadService;
        this.ejecucionesService = ejecucionesService;
        this.proyectoService = proyectoService;
        this.puestosService = puestosService;
        this.puestosHistoricoService = puestosHistoricoService;
    }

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
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>> getByDinamicQuery(@PathVariable String originView,
                                                                                                                @RequestParam Date fechaInicio,
                                                                                                                @RequestParam Date fechaFin,
                                                                                                                @RequestParam(required = false) Integer idCiaEmpleado,
                                                                                                                @RequestParam(required = false) List<Integer> idsProjects,
                                                                                                                @RequestParam(required = false) List<Integer> idsUnits,
                                                                                                                @RequestParam(required = false) List<Integer> idsRT,
                                                                                                                @RequestParam(required = false) List<Integer> idsRC,
                                                                                                                @RequestParam(required = false) List<Integer> idsCliente,
                                                                                                                @RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> list = estadosRentabilidadService.getRentProject(originView, fechaInicio, fechaFin, idCiaEmpleado, idsProjects,
                    idsUnits, idsRT, idsRC, idsCliente);
            return new ResponseEntity<>(list, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que devuelve el ModelAndView del Excel de las consultas de rentabilidad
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
    @PostMapping(value = ApiConstants.RENTABILIDADCONTROLLER_EXPORTARPROYECTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getExcelRentabilidad(@PathVariable String originView,
                                             @RequestParam Date fechaInicio,
                                             @RequestParam Date fechaFin,
                                             @RequestParam(required = false) Integer idCiaEmpleado,
                                             @RequestParam(required = false) List<Integer> idsProjects,
                                             @RequestParam(required = false) List<Integer> idsUnits,
                                             @RequestParam(required = false) List<Integer> idsRT,
                                             @RequestParam(required = false) List<Integer> idsRC,
                                             @RequestParam(required = false) List<Integer> idsCliente,
                                             HttpServletResponse response,
                                             @RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_EXCELRENTABILIDADQUERY, userLoggedIn, RequestMethod.POST);
            return estadosRentabilidadService.exportConsultaRent(originView, fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsUnits,
                    idsRT, idsRC, idsCliente, response);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Consulta para exportar a excel la consulta de calidad proyecto
     **/
    @PostMapping(value = ApiConstants.RENTABILIDADCONTROLLER_EXPORTARPROYECTOSCALIDAD_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getExcelCalidadProyecto(@RequestParam Date fechaInicio,
                                                @RequestParam Date fechaFin,
                                                @RequestParam List<Integer> idsProjects,
                                                @RequestParam List<Integer> idsRT,
                                                @RequestParam List<String> rtNames,
                                                @RequestParam List<String> proNames,
                                                HttpServletResponse response,
                                                @RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_EXCELRENTABILIDADQUERYQUALITY, userLoggedIn, RequestMethod.POST);
            return estadosRentabilidadService.exportConsultaCalidad(fechaInicio, fechaFin, idsProjects, idsRT, rtNames, proNames, response);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    ///////////////////////////////////////////////Obtener y guardar ejecuciones////////////////////////////////////////
    @Transactional(rollbackFor = Exception.class)
    @GetMapping(value = ApiConstants.VALOR_OFERTA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public RtEstadosRentabilidad getValorOferta(@PathVariable Integer idProyecto, @RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        RtEstadosRentabilidad estados = rentabilidadService.obtenerValorDeOferta(idProyecto);

        return estados;
    }

    @Transactional(rollbackFor = Exception.class)
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectoRentabilidadDTO> obtenerRentabilidadProyecto(@PathVariable Integer idProyecto,@RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_RENTABILIDAD_PROYECTO,userLoggedIn,RequestMethod.GET,idProyecto);
            return ResponseEntity.ok(rentabilidadService.obtenerRentabilidad(idProyecto));
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    /**
     * Mëtodo GET que obtiene la rentabilidad para la pestaña planning de un proyecto.
     */
    @Transactional(rollbackFor = Exception.class)
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_PLANNING_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectoRentabilidadDTO> obtenerRentabilidadProyectoPlanning(@PathVariable Integer idProyecto,@RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_RENTABILIDAD_PROYECTO,userLoggedIn,RequestMethod.GET,idProyecto);
            return ResponseEntity.ok(rentabilidadService.obtenerRentabilidadPlanning(idProyecto));
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    @Transactional(rollbackFor = Exception.class)
    @PutMapping(value = ApiConstants.RENTABILIDADCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectoRentabilidadDTO> actualizarRentabilidadProyecto(@PathVariable Integer idProyecto,
                                                                                  @RequestBody ProyectoRentabilidadDTO rentabilidad,
                                                                                  @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_UPDATE_RENTABILIDAD_PROYECTO ,userLoggedIn,RequestMethod.PUT,idProyecto);
            return ResponseEntity.ok(rentabilidadService.actualizarRentabilidad(idProyecto, rentabilidad));
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    /**
     * Método PUT que actualiza la planning de un proyecto.
     */
    @Transactional(rollbackFor = Exception.class)
    @PutMapping(value = ApiConstants.RENTABILIDADCONTROLLER_PLANNING_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectoRentabilidadDTO> actualizarPlanningProyecto(@PathVariable Integer idProyecto,
                                                                              @RequestBody ProyectoRentabilidadDTO rentabilidad,
                                                                              @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_UPDATE_RENTABILIDAD_PROYECTO ,userLoggedIn,RequestMethod.PUT,idProyecto);
            return ResponseEntity.ok(rentabilidadService.actualizarPlanning(idProyecto, rentabilidad));
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERCOSTEHORA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Double> obtenerCosteHoraPuesto(@PathVariable Integer idProyecto, @PathVariable Integer idPuesto,@RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        ProyectosDTO proyecto = proyectoService.getProyectoDTO(idProyecto, userLoggedIn);
        Date fecha = proyecto.getProyecto().getFechaArranqueProyecto() != null ? proyecto.getProyecto().getFechaArranqueProyecto() :
                proyecto.getProyecto().getFechaInicio();
        Double costeHora = puestosHistoricoService.obtenerCosteHora(idPuesto, fecha);
        return new ResponseEntity<>(costeHora, HttpStatus.OK);
    }

    /**
     * Método que devuelve los datos de ejecución de un proyecto
     *
     * @param idProyecto id del proyecto
     */
    @Transactional(rollbackFor = Exception.class)
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENEREJECUCIONPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ProyectoEjecucionDTO>> getEjecucionesByIdProyecto(@PathVariable Integer idProyecto) {

        return ResponseEntity.ok(ejecucionesService.getEjecucionesByIdProyecto(idProyecto));
    }

    ////////////////////////// DISTRIBUCION MENSUAL DE INGRESOS ///////////////////////

    /**
     * Método para la consulta de Rentabilidad - distribución de mensual de ingresos
     **/
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERDISTRIBUCION_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<DistribucionRentabilidadDTO>> getAllDistribution(@RequestParam Date fechaInicio,
                                                                                @RequestParam Date fechaFin,
                                                                                @RequestParam(required = false) List<Integer> idsProjects,
                                                                                @RequestParam(required = false) List<Integer> idsUnit,
                                                                                @RequestParam(required = false) List<Integer> idsCostumers,
                                                                                @RequestParam Boolean filterActive,
                                                                                @RequestParam String rolEmpleado,
                                                                                @RequestParam Integer userLogged) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        List<DistribucionRentabilidadDTO> results = ejecucionesService.getAllProjectsExecution(fechaInicio, fechaFin, idsProjects, idsUnit, idsCostumers, filterActive, rolEmpleado);
        return new ResponseEntity<>(results, HttpStatus.OK);
    }

    /**
     * Metodo que devuelve el ModelAndView del Excel de la consulta de Rentabilidad - distribución de mensual de ingresos
     *
     * @param fechaInicio  fecha de inicio de la consulta
     * @param fechaFin     fecha de fin de la consulta
     * @param idsProjects  ids de los proyectos sobre los que se quiere hacer la consulta
     * @param idsUnit      ids de las unidades de ejecución sobre las que se quiere hacer la consulta
     * @param idsCostumers ids de los clientes sobre las que se quiere hacer la consulta
     * @param filterActive variable que indica si el filtro "ver activas" está activado (true) o desactivado (false)
     * @param rolEmpleado  variable establecida desde el front para distinguir desde que sección del menú lateral se
     *                     realiza la consulta
     * @param response     El response entity
     * @param userLogged   id usuario logado
     *
     * @return The modelAndView of the Excel
     */
    @PostMapping(value = ApiConstants.RENTABILIDADCONTROLLER_EXPORTARDISTRIBUCION_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getAllDistributionExcel(@RequestParam Date fechaInicio,
                                                @RequestParam Date fechaFin,
                                                @RequestParam(required = false) List<Integer> idsProjects,
                                                @RequestParam(required = false) List<Integer> idsUnit,
                                                @RequestParam(required = false) List<Integer> idsCostumers,
                                                @RequestParam Boolean filterActive,
                                                @RequestParam String rolEmpleado,
                                                HttpServletResponse response,
                                                @RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_RENTMENSUALINCOMESDISTRIBUTIONEXCEL, userLoggedIn, RequestMethod.POST);
            return estadosRentabilidadService.getMensualIncomesDistributionExcel(fechaInicio, fechaFin, idsProjects,
                                                                idsUnit, idsCostumers, response, rolEmpleado, filterActive);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    ////////////////////////// CALIDAD ///////////////////////

    /**
     * Método para la consulta calidad
     **/
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERCALIDAD_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CalidadDTO>> getCalidad(@RequestParam Date fechaInicio,
                                                       @RequestParam Date fechaFin,
                                                       @RequestParam(required = false) List<Integer> idsProjects,
                                                       @RequestParam(required = false) List<Integer> idsRT,
                                                       @RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        List<CalidadDTO> results = estadosRentabilidadService.getCalidadProject(fechaInicio, fechaFin, idsProjects, idsRT);
        return new ResponseEntity<>(results, HttpStatus.OK);
    }
    ////////////////////////// Rentabilidad ///////////////////////

    /**
     * Método para la consulta de Proyectos con Rentabilidad
     **/
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERPROYECTOSRENTABILIDAD,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public boolean getRentProjectRtRc(@RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        return estadosRentabilidadService.getRentProjectRtRc();
    }

    @GetMapping(value = "/getEstadosRentabilidadCreadosOModificados/{fecha}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<RtEstadosRentabilidadRent> getEstadosRentabilidadCreadosOModificadosDesde(
            @PathVariable("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.util.Date fecha,
            Pageable pageable) {
        return estadosRentabilidadService.obtenerEstadosRentabilidadEjCreadosOModificadosDesde(fecha, pageable);
    }

    //Api para la busqueda por fecha de modif o alta en tabla RT_EJECUCIONES_RENT
    @GetMapping(value = "/getEjecucionesCreadasOModificadas/{fecha}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<RtEjecucionesRent> getEjecucionesCreadasOModificadas(
            @PathVariable("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.util.Date fecha,
            Pageable pageable) {
        return ejecucionesService.obtenerEjecucionesCreadasOModificadasDesde(fecha, pageable);
    }
}
