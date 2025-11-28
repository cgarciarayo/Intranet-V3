package es.futurespace.intranet.controller.proyectos;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.dto.EmpleadoEquipoDTO;
import es.futurespace.intranet.dto.SelectorProyectosDTO;
import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.dto.proyectos.SolicitudListaProyectosDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.service.proyectos.GestionProyectosService;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import es.futurespace.intranet.utils.PaginationUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;

import java.math.BigDecimal;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class ProyectosController {

    private final ProyectoService proyectoService;
    private final GestionProyectosService gestionProyectosService;
    private final EquiposTrabajoService equiposTrabajoService;

    @Value("${project.teamWork.days.edition}")
    private String numDaysToEditTeamWork;

    public ProyectosController(ProyectoService proyectoService, GestionProyectosService gestionProyectosService, EquiposTrabajoService equiposTrabajoService) {
        this.proyectoService = proyectoService;
        this.gestionProyectosService = gestionProyectosService;
        this.equiposTrabajoService = equiposTrabajoService;
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectosDTO> getProyectoDTO(@PathVariable Integer idProyecto,@RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_PROYECTO, userLoggedIn, RequestMethod.GET, idProyecto);
            return new ResponseEntity<>(proyectoService.getProyectoDTO(idProyecto, userLoggedIn), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }



    @GetMapping(value = ApiConstants.PROYECTOEQUIPOCONTROLLER_OBTENER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrEquiposTrabajo>> getEquipoDeTrabajoProyecto(@PathVariable Integer idProyecto,@RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_PROYECTO, userLoggedIn, RequestMethod.GET, idProyecto);
            return new ResponseEntity<>(proyectoService.getEquipoDeTrabajoProyecto(idProyecto), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERDATOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrProyectos> getProyectoInfoIA(@PathVariable Integer idProyecto,@RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_PROYECTO, userLoggedIn, RequestMethod.GET, idProyecto);
            return new ResponseEntity<>(proyectoService.getProyectoInfoIA(idProyecto, userLoggedIn), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PutMapping(value = ApiConstants.PROYECTOCONTROLLER_ACTUALIZAR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectosDTO> updateProyectoDTO(@PathVariable Integer idProyecto, @RequestBody ProyectosDTO proyectosDTO,@RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_UPDATE_PROYECTO, userLoggedIn, RequestMethod.PUT, idProyecto);
            log.debug(LogConstants.LOG_DEBUG_UPDATE_PROYECTO, userLoggedIn, RequestMethod.PUT, proyectosDTO);

            ProyectosDTO proyectoDTO = proyectoService.updateProyectoDTO(idProyecto, proyectosDTO);

            return new ResponseEntity<>(proyectoDTO, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que retorna las fechas de la primera y la última imputación de un Proyecto.
     * @param idProyecto
     * @param userLogged
     * @return
     * @throws IntranetException
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_COMPROBARIMPUTACIONES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<java.util.Date>> comprobarImputacionesProyecto(@PathVariable Integer idProyecto, @RequestParam Integer userLogged) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            return new ResponseEntity<>(proyectoService.comprobarImputacionesProyecto(idProyecto), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que retorna la fecha de inicio y de fin de la Planning de un Proyecto.
     * @param idProyecto
     * @param userLogged
     * @return
     * @throws IntranetException
     */
    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_COMPROBARMESESPLANNING_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<java.util.Date>> comprobarRangoMesesPlanning(@PathVariable Integer idProyecto, @RequestParam Integer userLogged) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            return new ResponseEntity<>(proyectoService.comprobarMesesPlanning(idProyecto), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = "/comprobarValoresPlanning/{idProyecto}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public boolean comprobarValoresPlanning(@PathVariable Integer idProyecto, @RequestParam Date fechaInicio, @RequestParam Date fechaFin)throws IntranetException{

        try{
            return proyectoService.comprobarValoresPlanning(idProyecto, fechaInicio, fechaFin);
        }catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = "/comprobarValoresEjecuciones/{idProyecto}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public boolean comprobarValoresEjecuciones(@PathVariable Integer idProyecto, @RequestParam Date fechaInicio, @RequestParam Date fechaFin)throws IntranetException{

        try{
            return proyectoService.comprobarValoresEjecuciones(idProyecto, fechaInicio, fechaFin);
        }catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PostMapping(value = "/eliminarValoresPlanningFueraFecha/{idProyecto}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public void eliminarRegistrosPlanningFueraFecha(@PathVariable Integer idProyecto, @RequestParam Date fechaInicio, @RequestParam Date fechaFin, @RequestParam Integer userLogged) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try{
            proyectoService.eliminarRegistrosPlanningFueraFecha(idProyecto, fechaInicio, fechaFin);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PutMapping(value = ApiConstants.PROYECTOCONTROLLER_ACTUALIZARVARIOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)

    public ResponseEntity<List<ProyectosDTO>> updateProyectosDTOs(@RequestBody List<ProyectosDTO> proyectosDTOList,@RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_UPDATE_PROYECTOS, userLoggedIn, RequestMethod.PUT, proyectosDTOList.size());
            return new ResponseEntity<>(proyectoService.updateProyectosDTO(proyectosDTOList), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PutMapping(value = "/proyecto/updateFechaBaja",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<PrProyectos> updateFechaBaja(@RequestBody Integer idProyecto,@RequestParam Integer userLogged) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try{
            return new ResponseEntity<>(proyectoService.updateFechaBaja(idProyecto), HttpStatus.OK);
        }catch(IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PutMapping(value = "/proyecto/borrarFechaBaja",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<PrProyectos> borrarFechaBaja(@RequestBody Integer idProyecto,@RequestParam Integer userLogged) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try{
            return new ResponseEntity<>(proyectoService.borrarFechaBaja(idProyecto), HttpStatus.OK);
        }catch(IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = "/idProjectByName/{nombre}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Integer> getIdProjectByName(@PathVariable String nombre,@RequestParam Integer userLogged) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        nombre=nombre.trim();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            System.out.println("Proyecto Service Back: " + proyectoService.getIdProjectByName(nombre));
            return new ResponseEntity<>(proyectoService.getIdProjectByName(nombre), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    @PostMapping(value = "/proyecto/create-and-migrate",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectosDTO> createProjectAndMigrateHours(@RequestBody ProyectosDTO proyectosDTO, @RequestParam Boolean pasarActividad, @RequestParam Boolean migrarImputaciones, @RequestParam Integer userLogged) throws IntranetException, MessagingException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_CREATE_PROYECTO, userLoggedIn, RequestMethod.POST, proyectosDTO.getProyecto().getNombre());
            return new ResponseEntity<>(proyectoService.createProyectoDTO(proyectosDTO, pasarActividad, migrarImputaciones), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Endpoint para el guardado previo necesario para conseguir el idProyecto para las pestañas de
     * Planning y Seguimiento.
     * @param proyectosDTO
     * @param pasarActividad
     * @param migrarImputaciones
     * @return
     * @throws IntranetException
     * @throws MessagingException
     */
    @PostMapping(value = "/proyecto/transparentSave",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public Integer transparentSave (@RequestBody ProyectosDTO proyectosDTO, @RequestParam Boolean pasarActividad, @RequestParam Boolean migrarImputaciones) throws IntranetException, MessagingException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_CREATE_PROYECTO, userLoggedIn, RequestMethod.POST, proyectosDTO.getProyecto().getNombre());
        return proyectoService.transparentSave(proyectosDTO, pasarActividad, migrarImputaciones);
    }

    @GetMapping(value = "/comprobarFechaImputaciones21/",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public boolean comprobarFechaImputaciones21(Date fechaInicio, Date fechaFin, Integer idProyectoPadre) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        return proyectoService.comprobarFechaImputaciones21(fechaInicio, fechaFin, idProyectoPadre);
    }

    @GetMapping(value = "/comprobarNombre/",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public boolean comprobarNombre(String nombre) throws IntranetException{
        return proyectoService.comprobarNombre(nombre);
    }

    @GetMapping(value = "/comprobarSumaOferta/",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public boolean comprobarSumaOferta(Integer idProyectoPadre, Integer idProyecto, BigDecimal valorOferta) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        return proyectoService.comprobarSumaOferta(idProyectoPadre, idProyecto, valorOferta);
    }

    /**
     * Método para borrar una entrada en la tabla PR_PROYECTOS para el caso de estar
     * dando de alta un nuevo proyecto y pulsar en Cancelar o Volver, para que no
     * se cree el proyecto.
     * @param
     * @param
     * @param userLogged
     * @throws IntranetException
     */
    @PostMapping(value = ApiConstants.PROYECTOCONTROLLER_BORRAR_PROYECTO_BOTONES_VOLVER_CANCELAR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public void deleteProyectoVolverCancelar(@PathVariable Integer idProyecto, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            proyectoService.deleteProyectoVolverCancelar(idProyecto);

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_INCORPORARPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<IaImputacionesProyectos>> getProyectoPadreActividadDesarrollo(Integer idProyectoPadre, @RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        List<IaImputacionesProyectos> ias = proyectoService.pasarActividadDesarrolloProyectoHijo(idProyectoPadre);
        return new ResponseEntity<>(ias, HttpStatus.OK);
    }

    @PostMapping(value = ApiConstants.PROYECTOCONTROLLER_CREARPROYECTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ProyectosDTO>> createProyectosDTO(@RequestBody List<ProyectosDTO> proyectosDTOList, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_CREATE_PROYECTO, userLoggedIn, RequestMethod.POST, proyectosDTOList.size());
            return new ResponseEntity<>(proyectoService.createProyectosDTO(proyectosDTOList), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERPROYECTOSPAG_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<GestionProyectosDTO>> getProyectosPageableGestionProyectos(
            Pageable pageable, SolicitudListaProyectosDTO solicitudListaProyectosDTO, String vistaOrigen, @RequestParam Integer userLogged)
            throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            solicitudListaProyectosDTO.setPageable(pageable);
            Page<GestionProyectosDTO> listaGestionProyectosDTO = gestionProyectosService.getGestionProyectosDTO(
                    solicitudListaProyectosDTO, vistaOrigen);

            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(listaGestionProyectosDTO, PrProyectos.class.getName());
            return new ResponseEntity<>(listaGestionProyectosDTO, headers, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(GestionProyectosDTO.class, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERPROYECTOSPADRE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrProyectos>> getParentProjectsOfProjects(
            @Param("fromActiveProjects") boolean fromActiveProjects, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_PARENT_PROYECTS_OF_PARENTS, userLoggedIn, RequestMethod.GET, fromActiveProjects);
            List<PrProyectos> proyectosList = gestionProyectosService.getParentProjectsOfProjectsByCurrentUser(
                    fromActiveProjects);
            return new ResponseEntity<>(proyectosList, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERTODOSPROYECTOSACTIVOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getAllActiveProjects(@RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        log.info(LogConstants.LOG_GET_ALLPROYECTOSACTIVOS, SecurityUtils.getCurrentUserLogin());
        return new ResponseEntity<>(gestionProyectosService.getAllActiveProjects(), HttpStatus.OK);
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERSELECTORPROYECTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<SelectorProyectosDTO>> getProjectsSelectorPageable(Pageable page,
                                                                                  @RequestParam(required = false, defaultValue = "") String userTextFilter,
                                                                                  @RequestParam Boolean activos,
                                                                                  @RequestParam(required = false) String originView,
                                                                                  @RequestParam(required = false) Integer idCiaEmpleado,
                                                                                  @RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        return ResponseEntity.ok(gestionProyectosService.getSelectorProjectsPageable(page, userTextFilter, activos, originView, idCiaEmpleado));
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERVALIDADORES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmpleadosCanBeValidators(@RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_EMPLEADOSVALIDADORES, userLoggedIn, RequestMethod.GET);
            return new ResponseEntity<>(proyectoService.getEmpleadosCanBeValidators(), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERPROYECTOSHIJO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrProyectos>> getHijos(@PathVariable Integer idProyecto, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_PROYECTOHIJO, userLoggedIn, RequestMethod.GET, idProyecto);
            return new ResponseEntity<>(proyectoService.getHijos(idProyecto), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PostMapping(value = ApiConstants.PROYECTOCONTROLLER_EXPORTARPROYECTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaExcel(SolicitudListaProyectosDTO solicitudListaProyectosDTO, HttpServletResponse response, String vistaOrigen, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_CONSULTAS_EXCEL, userLoggedIn, RequestMethod.POST, vistaOrigen);
            ModelAndView modelAndView = gestionProyectosService.getProyectosExcelView(solicitudListaProyectosDTO, response, vistaOrigen);
            modelAndView.setStatus(HttpStatus.OK);
            return modelAndView;
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PostMapping(value = ApiConstants.PROYECTOCONTROLLER_EXPORTAREQUIPOTRABAJO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getExportarEquipoTrabajoExcel(@RequestBody List<Object> equipoTrabajoJson, HttpServletResponse response, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        List<EmpleadoEquipoDTO> equipoTrabajo = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        for (Object empleadoEquipoTrabajo : equipoTrabajoJson) {
            equipoTrabajo.add(mapper.convertValue(empleadoEquipoTrabajo, EmpleadoEquipoDTO.class));
        }

        try {
            ModelAndView modelAndView = equiposTrabajoService.getEquipoTrabajoExcel(equipoTrabajo, response);
            modelAndView.setStatus(HttpStatus.OK);

            return modelAndView;

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSBRT_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Integer>> getProjectsIdsByIdRT(@RequestParam Integer idCiaRT, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_PROYECTOIDCIART, userLoggedIn, RequestMethod.GET, idCiaRT);
            return new ResponseEntity<>(proyectoService.getProjectsIdsByIdRT(idCiaRT), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSUE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getProjectsByIdsUE(@RequestParam List<Integer> idsUE, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_PROYECTOBYIDSUE, userLoggedIn, idsUE);
            return new ResponseEntity<>(proyectoService.getAllProjectsByIdsUE(idsUE), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRT_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getProjectsByIdRT(@RequestParam Integer idCiaRT, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_PROYECTOBYIDCIART, userLoggedIn, idCiaRT);
            return new ResponseEntity<>(proyectoService.getAllProjectsByIdRT(idCiaRT), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSRC_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getProjectsByIdRC(@RequestParam Integer idCiaRC, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_PROYECTOBYIDCIARC, userLoggedIn, idCiaRC);
            return new ResponseEntity<>(proyectoService.getAllProjectsByIdRC(idCiaRC), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSVALIDADOR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getProjectsByIdValidador(@RequestParam Integer idCiaValidador, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_PROYECTOBYIDCIAVALIDADOR, userLoggedIn, idCiaValidador);
            List<SelectorProyectosDTO> p = proyectoService.getAllProjectsByIdValidador(idCiaValidador);
            return new ResponseEntity<>(p, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERLISTAPROYECTOSMANAGER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SelectorProyectosDTO>> getProjectsByIdManager(@RequestParam Integer idCiaManager, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_PROYECTOBYIDCIAMANAGER, userLoggedIn, idCiaManager);
            List<SelectorProyectosDTO> p = proyectoService.getAllProjectsByIdManager(idCiaManager);
            return new ResponseEntity<>(p, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERIDTODOSEMPLEADOSPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Integer>> getAllEmployeesIdsByProjects(@RequestParam List<Integer> projectsIds, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_EMPLEADOs_BYPROYECT, userLoggedIn, RequestMethod.GET, projectsIds);
            List<Integer> empleadosIds = proyectoService.getAllEmployeesIdsByProjectsIds(projectsIds);
            return new ResponseEntity<>(empleadosIds, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.PROYECTOCONTROLLER_OBTENERNUMDAYS_EQUIPOTRABAJO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getNumDaysToEditTeamWork() throws IntranetException {
        return new ResponseEntity<>(numDaysToEditTeamWork, HttpStatus.OK);
    }

    /**
     * Método que elimina un empleado del equipo de trabajo de un proyecto.
     * @param idCiaEmpleado
     * @throws IntranetException
     */
    @PostMapping(value = ApiConstants.PROYECTOCONTROLLER_BORRAREMPLEADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public void deleteEmployeeOfWorkteam( @RequestParam(required = false) Integer idCiaEmpleado,
                                          @PathVariable Integer idProyecto, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            proyectoService.deleteEmployeeOfWorkteam(idCiaEmpleado, idProyecto);

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para editar un empleado del equipo de trabajo de un proyecto.
     * @param idCiaEmpleado
     * @param fechaInicioOld
     * @param fechaFinOld
     * @param fechaInicioNew
     * @param fechaFinNew
     * @param dedicationPorcentageEdit
     * @param idProyecto
     * @throws IntranetException
     */
    @PostMapping(value = ApiConstants.PROYECTOCONTROLLER_EDITAREMPLEADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public void editEmployeeOfWorkteam( @RequestParam(required = false) Integer idCiaEmpleado,
                                        @RequestParam(required = false) Date fechaInicioOld,
                                        @RequestParam(required = false) Date fechaFinOld,
                                        @RequestParam(required = false) Date fechaInicioNew,
                                        @RequestParam(required = false) Date fechaFinNew,
                                        @RequestParam(required = false) Integer dedicationPorcentageEdit,
                                        @PathVariable Integer idProyecto,
                                        @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            proyectoService.editEmployeeOfWorkteam(idCiaEmpleado, fechaInicioOld, fechaFinOld,
                    fechaInicioNew, fechaFinNew, dedicationPorcentageEdit, idProyecto);

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Mëtodo que vuelve a guardar el equipo de trabajo original del proyecto al cancelar la edición.
     * @param equipoTrabajo
     * @param idProyecto
     * @throws IntranetException
     */
    /*
            Este código se deja comentado para evitar el borrado del equipo
            de trabajo al cancelar o salir del Proyect, ya que estaba
            generando registros nuevos en BBDD e impedía llevar un registro histórico (27/11/2025)

    @PostMapping(value = ApiConstants.PROYECTOCONTROLLER_CANCELEMPLEADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public void cancelWorkTeam( @RequestBody List<Object> equipoTrabajo,
                                @RequestParam Integer idProyecto,
                                @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {

            List<EmpleadoEquipoDTO> equipo = new ArrayList<>();
            ObjectMapper mapper = new ObjectMapper();

            for (Object empleadoEquipoTrabajo : equipoTrabajo) {
                equipo.add(mapper.convertValue(empleadoEquipoTrabajo, EmpleadoEquipoDTO.class));
            }

            proyectoService.cancelEquipoTrabajo(equipo, idProyecto);

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }*/

    /**
     * Método que da de baja un validador modificando su "fechaFin" a la fecha actual.
     * @param idCiaEmpleado
     * @param idProyecto
     * @throws IntranetException
     * @throws ParseException
     */
    @PostMapping(value = ApiConstants.PROYECTOCONTROLLER_DELETEVALIDATOR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public void deletevalidador(@RequestParam(required = false) Integer idCiaEmpleado,
                                @RequestParam(required = false) Integer idProyecto,
                                @RequestParam Integer userLogged) throws IntranetException, ParseException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {

            proyectoService.deletevalidador(idCiaEmpleado, idProyecto);

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que vuelve a dar de alta un validador ("fechaFin" a Null) en el caso de no guardar los cambios desde el front al editar un proyecto.
     * @param validadores
     * @param idProyecto
     * @throws IntranetException
     */
    @PostMapping(value = ApiConstants.PROYECTOCONTROLLER_ADDVALIDADOR_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public void addValidador( @RequestBody List<Integer> validadores,
                              @RequestParam Integer idProyecto,
                              @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {

            proyectoService.addValidador(validadores, idProyecto);

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping(value = "/getTamSdmCliente",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public boolean getTamSdmCliente(@RequestParam Integer idProyecto, @RequestParam Integer userLogged) throws IntranetException{
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        return proyectoService.getTamSdmCliente(idProyecto, userLogged);
    }

    @GetMapping(value = "/tamEntradaProyectos",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public boolean tamEntradaProyectos(@RequestParam Integer idCliente, @RequestParam Integer userLogged) throws IntranetException{
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        return proyectoService.tamEntradaProyectos(idCliente, userLogged);
    }


}