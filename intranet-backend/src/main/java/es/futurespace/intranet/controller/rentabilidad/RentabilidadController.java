package es.futurespace.intranet.controller.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.*;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.rentabilidad.EjecucionesService;
import es.futurespace.intranet.service.rentabilidad.EstadosRentabilidadService;
import es.futurespace.intranet.service.rentabilidad.RentabilidadService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.text.ParseException;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class RentabilidadController {

    private final RentabilidadService rentabilidadService;

    private final EstadosRentabilidadService estadosRentabilidadService;

    private final EjecucionesService ejecucionesService;

    @Autowired
    public RentabilidadController(RentabilidadService rentabilidadService,
                                  EstadosRentabilidadService estadosRentabilidadService,
                                  EjecucionesService ejecucionesService) {
        this.rentabilidadService = rentabilidadService;
        this.estadosRentabilidadService = estadosRentabilidadService;
        this.ejecucionesService = ejecucionesService;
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') OR hasRole('" + AuthoritiesConstants.RESPONSABLE_COMERCIAL + "')" +
            " OR hasRole('" + AuthoritiesConstants.PROJECT_LEADER + "') OR hasRole('" + AuthoritiesConstants.DIRECTOR + "')")
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>> getByDinamicQuery(@PathVariable String originView,
                                                                                                                @RequestParam Date fechaInicio,
                                                                                                                @RequestParam Date fechaFin,
                                                                                                                @RequestParam(required = false) Integer idCiaEmpleado,
                                                                                                                @RequestParam(required = false) List<Integer> idsProjects,
                                                                                                                @RequestParam(required = false) List<Integer> idsUnits,
                                                                                                                @RequestParam(required = false) List<Integer> idsRT,
                                                                                                                @RequestParam(required = false) List<Integer> idsRC,
                                                                                                                @RequestParam(required = false) List<Integer> idsCliente) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> list = estadosRentabilidadService.getRentProject(originView, fechaInicio, fechaFin, idCiaEmpleado, idsProjects,
                    idsUnits, idsRT, idsRC, idsCliente);
            return new ResponseEntity<>(list, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        }
    }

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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') OR hasRole('" + AuthoritiesConstants.RESPONSABLE_COMERCIAL + "')" +
            " OR hasRole('" + AuthoritiesConstants.PROJECT_LEADER + "') OR hasRole('" + AuthoritiesConstants.DIRECTOR + "')")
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
                                             HttpServletResponse response) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_EXCELRENTABILIDADQUERY, userLoggedIn, RequestMethod.POST);
            return estadosRentabilidadService.exportConsultaRent(originView, fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsUnits,
                    idsRT, idsRC, idsCliente, response);
        } catch (IntranetException e) {
            log.error(e);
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
                                                HttpServletResponse response) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_EXCELRENTABILIDADQUERYQUALITY, userLoggedIn, RequestMethod.POST);
            return estadosRentabilidadService.exportConsultaCalidad(fechaInicio, fechaFin, idsProjects, idsRT, rtNames, proNames, response);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        }
    }

    ///////////////////////////////////////////////Obtener y guardar ejecuciones////////////////////////////////////////

    /**
     * Método que devuelve los datos de ejecución de un proyecto
     *
     * @param idProyecto id del proyecto
     */
    @Transactional(rollbackFor = Exception.class)
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENEREJECUCIONPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EjecucionesProyectoDTO> getEjecucionesByIdProyecto(@Param("idProyecto") Integer idProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_EJECUCIONES, userLoggedIn, RequestMethod.GET);
            EjecucionesProyectoDTO result = ejecucionesService.getEjecucionesByIdProyecto(idProyecto);
            return ResponseEntity.ok().body(result);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        }
    }

    /**
     * Método para eliminar ejecuciones de un proyecto
     */

    @DeleteMapping(value = ApiConstants.RENTABILIDADCONTROLLER_BORRAREJECUCION_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deleteEjecution(@RequestParam List<Date> meses, Integer idProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_DELETE_FECHADEEJECUCION, userLoggedIn, getClass().getSimpleName(),
                    RequestMethod.DELETE, idProyecto);
            rentabilidadService.deleteEjecution(meses, idProyecto);
            return ResponseEntity.ok().build();
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        }
    }

    /**
     * Método que guarda los datos de ejecución de un proyecto
     *
     * @param ejecucionesProyectoDTO datos de ejecución a guardar
     * @param valorOferta            valor de oferta del proyecto
     */
    @PostMapping(value = ApiConstants.RENTABILIDADCONTROLLER_GUARDAREJECUCION_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> saveEjecuciones(@RequestBody EjecucionesProyectoDTO ejecucionesProyectoDTO, Double valorOferta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_CREATE_EJECUCION, userLoggedIn, RequestMethod.POST);
            rentabilidadService.saveEjecucionesAndUpdateRentabilidad(ejecucionesProyectoDTO, valorOferta);
            return ResponseEntity.ok().body(1);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        }
    }

    /**
     * Método que devuelve el coste por hora de cada puesto
     */
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERCOSTEPUESTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CostePuestosDTO> getCostePuestos() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        log.info(LogConstants.LOG_GET_COSTEPUESTO, userLoggedIn, RequestMethod.GET);
        CostePuestosDTO result = ejecucionesService.getCostePuestos();
        return ResponseEntity.ok().body(result);
    }

    ///////////////////////////////////////Obtener y guardar estados de rentabilidad///////////////////////////////////

    /**
     * Método que devuelve los estados de rentabilidad de un proyecto
     *
     * @param idProyecto id del proyecto
     */
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERESTADOSRENTABILIDAD_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EstadoRentabilidadDTO> getEstadosRentabilidadByIdProyecto(@Param("idProyecto") Integer idProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_EJECUCIONES, userLoggedIn, RequestMethod.GET);
            EstadoRentabilidadDTO result = estadosRentabilidadService.getEstadosRentabilidadByIdProyecto(idProyecto);
            return ResponseEntity.ok().body(result);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        }
    }

    /**
     * Método que guarda los estados de rentabilidad de un proyecto
     *
     * @param estadoRentabilidadDTO estados de rentabilidad a guardar
     */
    @PostMapping(value = ApiConstants.RENTABILIDADCONTROLLER_GUARDARESTADOSRENTABILIDAD_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> saveEstadosRentabilidad(@RequestBody EstadoRentabilidadDTO estadoRentabilidadDTO) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_UPDATE_ESTADOSRENTABILIDAD, userLoggedIn, RequestMethod.PUT);
            rentabilidadService.saveEstadosRentabilidadAndUpdateDistribucionesAndCostes(estadoRentabilidadDTO.getIdProyecto(),
                    estadoRentabilidadDTO.getValorOferta(), estadoRentabilidadDTO.getRentabilidadInicial(),
                    estadoRentabilidadDTO.getRentabilidadMinimaObjetivo());
            return ResponseEntity.ok().body(1);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        }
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
                                                                                @RequestParam(required = false) List<Integer> idsCostumers) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        List<DistribucionRentabilidadDTO> results = ejecucionesService.getAllProjectsExecution(fechaInicio, fechaFin, idsProjects, idsUnit, idsCostumers);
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
     * @param response     El response entity
     * @return The modelAndView of the Excel
     */
    @PostMapping(value = ApiConstants.RENTABILIDADCONTROLLER_EXPORTARDISTRIBUCION_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getAllDistributionExcel(@RequestParam Date fechaInicio,
                                                @RequestParam Date fechaFin,
                                                @RequestParam(required = false) List<Integer> idsProjects,
                                                @RequestParam(required = false) List<Integer> idsUnit,
                                                @RequestParam(required = false) List<Integer> idsCostumers,
                                                HttpServletResponse response) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_RENTMENSUALINCOMESDISTRIBUTIONEXCEL, userLoggedIn, RequestMethod.POST);
            return estadosRentabilidadService.getMensualIncomesDistributionExcel(fechaInicio, fechaFin, idsProjects, idsUnit, idsCostumers, response);
        } catch (IntranetException e) {
            log.error(e);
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
                                                       @RequestParam(required = false) List<Integer> idsRT) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        List<CalidadDTO> results = estadosRentabilidadService.getCalidadProject(fechaInicio, fechaFin, idsProjects, idsRT);
        return new ResponseEntity<>(results, HttpStatus.OK);
    }

    //////////////////////////////////// REST RENTABILIDAD ///////////////////////////////////////////////////////////////////

    /**
     * Rest que se lanza para volcar los datos de las IA's en las horas correspondientes del contenedor de rentabilidad.
     * Ejemplo de petición sin idsProyectos: <a href="http://localhost:8080/api/batchIntegracionIAsRentabilidad?fechaInicioRango=2020-08-01&fechaFinRango=2020-09-01">...</a>
     * Ejemplo de petición con idsProyectos: <a href="http://localhost:8080/api/batchIntegracionIAsRentabilidad?fechaInicioRango=2020-08-01&fechaFinRango=2020-09-01&idsProyecto=21,34,56">...</a>
     */
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERINTEGRACIONIA_PATH)
    public void integrarIAsRentabilidad(@RequestParam String fechaInicioRango,
                                        @RequestParam String fechaFinRango,
                                        @RequestParam(required = false) List<Integer> idsProyecto) throws ParseException, IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_GET_INTEGRARIASRENTABILIDAD, userLoggedIn, RequestMethod.GET);
        ejecucionesService.integrarIAsRentabilidad(fechaInicioRango, fechaFinRango, idsProyecto);
    }

    /**
     * Cron que se lanza semanalmente para iniciar el volcado de IAs en Rentabilidad
     */
    @Scheduled(cron = "${integracion.rentabilidad.ias.semanal}")
    public void integrarIAsRentabilidadCron() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_GET_INTEGRARIASRENTABILIDADCRON, userLoggedIn, RequestMethod.GET);
        ejecucionesService.integrarIAsRentabilidadCron();
    }

    /**
     * Cron que se lanza semanalmente para actualizar la rentabilidad de los proyectos padre
     */
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_BATCHPROYECTOSPADRE_PATH)
    public void actualizarRentabilidadProyectosPadre() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_UPDATE_RENTABILIDADPROYECTOSPADRE, userLoggedIn, RequestMethod.GET);
        rentabilidadService.getProyectosHijosToUpdateProyectoPadre();
    }

    /**
     * Cron que se lanza semanalmente para actualizar la rentabilidad de los proyectos padre
     */
    @Scheduled(cron = "${integracion.rentabilidad.rentabilidadPadre}")
    public void actualizarRentabilidadProyectosPadreCron() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_UPDATE_RENTABILIDADPROYECTOSPADRECRON, userLoggedIn, RequestMethod.GET);
        rentabilidadService.getProyectosHijosToUpdateProyectoPadre();
    }
}
