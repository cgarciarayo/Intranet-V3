package es.futurespace.intranet.controller.rentabilidad;
import es.futurespace.intranet.dto.rentabilidad.*;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.rentabilidad.EjecucionesService;
import es.futurespace.intranet.service.rentabilidad.EstadosRentabilidadService;
import es.futurespace.intranet.service.rentabilidad.RentabilidadService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import javafx.util.Pair;
import org.apache.logging.log4j.Logger;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.text.ParseException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class RentabilidadController {

    private static final String FINALLY_RESPONSE = "[{}] Response {}";

    private final RentabilidadService rentabilidadService;

    private final EstadosRentabilidadService estadosRentabilidadService;

    private final EjecucionesService ejecucionesService;

    private static final Logger log = FsLogManager.getLogger(RentabilidadController.class);

    public RentabilidadController(RentabilidadService rentabilidadService,
                                  EstadosRentabilidadService estadosRentabilidadService,
                                  EjecucionesService ejecucionesService) {
        this.rentabilidadService = rentabilidadService;
        this.estadosRentabilidadService = estadosRentabilidadService;
        this.ejecucionesService = ejecucionesService;
    }

    /** Consulta Rentabilidad Administracion**/
    @GetMapping(value = "/rentabilidad/proyectos/admin", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>> getByDinamicQuery(@RequestParam Date fechaInicio,
                                                                                                         @RequestParam Date fechaFin,
                                                                                                         @RequestParam(required = false) List<Integer> idsProjects,
                                                                                                         @RequestParam(required = false) List<Integer> idsUnits,
                                                                                                         @RequestParam(required = false) List<Integer> idsRT,
                                                                                                         @RequestParam(required = false) List<Integer> idsRC,
                                                                                                         @RequestParam(required = false) List<Integer> idsCliente) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try{
            Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> list = estadosRentabilidadService.getRentProjectAdmin(fechaInicio,fechaFin, idsProjects,
                    idsUnits, idsRT, idsRC, idsCliente);
            return new ResponseEntity<>(list,httpStatus);

        }catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }

    }

    /** Consulta Rentabilidad Director**/
    @GetMapping(value = "/rentabilidad/proyectos/director", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>> rentByDirector(@RequestParam Date fechaInicio,
                                                                                                         @RequestParam Date fechaFin,
                                                                                                         @RequestParam(required = false) List<Integer> idsProjects,
                                                                                                         @RequestParam(required = false) List<Integer> idsUnits,
                                                                                                         @RequestParam(required = false) List<Integer> idsRT,
                                                                                                         @RequestParam(required = false) List<Integer> idsRC,
                                                                                                         @RequestParam(required = false) List<Integer> idsCliente) throws IntranetException {

      String userLoggedIn = SecurityUtils.getCurrentUserLogin();
      HttpStatus httpStatus = HttpStatus.OK;

      if (userLoggedIn == null) {
        throw new IntranetException(ErroresEnum.UNAUTHORIZED);
      }

      try{
        Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> list = estadosRentabilidadService.getRentDirector(fechaInicio,fechaFin, idsProjects,
                idsUnits, idsRT, idsRC, idsCliente);
        return new ResponseEntity<>(list,httpStatus);

      }catch (Exception e){
        httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        return new ResponseEntity<>(httpStatus);
      }

    }

    /** Consulta Rentabilidad Responsable Comercial**/
    @GetMapping(value = "/rentabilidad/proyectos/rc", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>> rentByRC(@RequestParam Date fechaInicio,
                                                                                                 @RequestParam Date fechaFin,
                                                                                                 @RequestParam Integer idCiaEmpleado,
                                                                                                 @RequestParam(required = false) List<Integer> idsProjects,
                                                                                                 @RequestParam(required = false) List<Integer> idsClientes) throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

            try{
                Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> list = estadosRentabilidadService.getRentRC(fechaInicio,fechaFin, idCiaEmpleado,idsProjects,idsClientes);
                return new ResponseEntity<>(list,httpStatus);
            }catch (Exception e){
                httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
                return new ResponseEntity<>(httpStatus);
            }
        }

    /** Consulta Rentabilidad Responsable Técnico**/
    @GetMapping(value = "/rentabilidad/proyectos/rt", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>> rentByRT(@RequestParam Date fechaInicio,
                                                                                                @RequestParam Date fechaFin,
                                                                                                @RequestParam Integer idCiaEmpleado,
                                                                                                @RequestParam(required = false) List<Integer> idsProjects,
                                                                                                @RequestParam(required = false) List<Integer> idsClientes) throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try{
            Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> list = estadosRentabilidadService.getRentRT(fechaInicio,fechaFin, idCiaEmpleado,idsProjects,idsClientes);
            return new ResponseEntity<>(list,httpStatus);
        }catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
    }

    ///////////////////////////////////////////////Obtener y guardar ejecuciones////////////////////////////////////////
    @Transactional(rollbackFor = Exception.class)
    @GetMapping(value = "/rentabilidad/ejecucionesProyecto",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EjecucionesProyectoDTO> getEjecucionesByIdProyecto(@Param("idProyecto") Integer idProyecto){
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try{
            log.info("[{}] {} - Get ejecuciones", userLogin, RequestMethod.GET);
            checkCurrentUser(userLogin);
            EjecucionesProyectoDTO result = ejecucionesService.getEjecucionesByIdProyecto(idProyecto);
            return ResponseEntity.ok()
                    .body(result);
        }

        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(), e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally{
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    @PostMapping(value = "/rentabilidad/saveEjecucionesProyecto",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> saveEjecuciones(@RequestBody EjecucionesProyectoDTO ejecucionesProyectoDTO, Double valorOferta){
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try{
            log.info("[{}] {} - Post ejecuciones", userLogin, RequestMethod.POST);
            checkCurrentUser(userLogin);
            rentabilidadService.saveEjecucionesAndUpdateRentabilidad(ejecucionesProyectoDTO, valorOferta);
            return ResponseEntity.ok()
                    .body(1);
        }

        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(), e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally{
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    @GetMapping(value = "/rentabilidad/costePuestos",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CostePuestosDTO> getCostePuestos(){
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try{
            log.info("[{}] {} - Get Coste Puestos", userLogin, RequestMethod.GET);
            checkCurrentUser(userLogin);
            CostePuestosDTO result = ejecucionesService.getCostePuestos();
            return ResponseEntity.ok()
                    .body(result);
        }

        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(), e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally{
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    ///////////////////////////////////////Obtener y guardar estados de rentabilidad///////////////////////////////////
    @GetMapping(value = "/rentabilidad/estadosRentabilidad",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EstadoRentabilidadDTO> getEstadosRentabilidadByIdProyecto(@Param("idProyecto") Integer idProyecto){
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try{
            log.info("[{}] {} - Get ejecuciones", userLogin, RequestMethod.GET);
            checkCurrentUser(userLogin);
            EstadoRentabilidadDTO result = estadosRentabilidadService.getEstadosRentabilidadByIdProyecto(idProyecto);
            return ResponseEntity.ok()
                    .body(result);
        }

        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(), e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally{
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    @PostMapping(value = "/rentabilidad/saveEstadosRentabilidad",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> saveEstadosRentabilidad(@RequestBody EstadoRentabilidadDTO estadoRentabilidadDTO){
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try{
            log.info("[{}] {} - Put estados rentabilidad", userLogin, RequestMethod.PUT);
            checkCurrentUser(userLogin);
            rentabilidadService.saveEstadosRentabilidadAndUpdateDistribucionesAndCostes(estadoRentabilidadDTO.getIdProyecto(),
                    estadoRentabilidadDTO.getValorOferta(), estadoRentabilidadDTO.getRentabilidadInicial(),
                    estadoRentabilidadDTO.getRentabilidadMinimaObjetivo());
            return ResponseEntity.ok()
                    .body(1);
        }

        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(), e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally{
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }


    private void checkCurrentUser(String userLogin) throws IntranetException {
        if (userLogin == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }
    }

    ////////////////////////// DISTRIBUCION MENSUAL DE INGRESOS ///////////////////////

    /**Método para la consulta de Rentabilidad - distribución de mensual de ingresos **/
    @GetMapping(value = "/rentabilidad/distribucion",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<DistribucionRentabilidadDTO>> getAllDistribution(@RequestParam Date fechaInicio,
                                                                                @RequestParam Date fechaFin,
                                                                                @RequestParam(required = false) List<Integer> idsProjects,
                                                                                @RequestParam(required = false) List<Integer> idsUnit,
                                                                                @RequestParam(required = false) List<Integer> idsCostumers ) throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try{
            List<DistribucionRentabilidadDTO> results = ejecucionesService.getAllProjectsExecution(fechaInicio,fechaFin,idsProjects,idsUnit,idsCostumers);
            return new ResponseEntity<>(results,httpStatus);
        }

        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }

    }

                                ////////////////////////// CALIDAD ///////////////////////
    /**Método para la consulta calidad  **/
    @GetMapping(value = "/rentabilidad/calidad",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CalidadDTO>> getCalidad(@RequestParam Date fechaInicio,
                                                       @RequestParam Date fechaFin,
                                                       @RequestParam(required = false) List<Integer> idsProjects,
                                                       @RequestParam(required = false) List<Integer> idsRT) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try{
            List<CalidadDTO> results = estadosRentabilidadService.getCalidadProject(fechaInicio,fechaFin,idsProjects,idsRT);
            return new ResponseEntity<>(results,httpStatus);
        }

        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }

    }

    //////////////////////////////////// REST RENTABILIDAD ///////////////////////////////////////////////////////////////////

    /**
     * Rest que se lanza para volcar los datos de las IA's en las horas correspondientes del contenedor de rentabilidad.
     * Ejemplo de petición sin idsProyectos: http://localhost:8080/api/batchIntegracionIAsRentabilidad?fechaInicioRango=2020-08-01&fechaFinRango=2020-09-01
     * Ejemplo de petición con idsProyectos: http://localhost:8080/api/batchIntegracionIAsRentabilidad?fechaInicioRango=2020-08-01&fechaFinRango=2020-09-01&idsProyecto=21,34,56
     */
    //@Scheduled(cron = "${integracion.rentabilidad.ias.semanal}")
    @GetMapping(value = "/batchIntegracionIAsRentabilidad")
    public void integrarIAsRentabilidad(@RequestParam String fechaInicioRango,
                                           @RequestParam String fechaFinRango,
                                           @RequestParam(required = false) List<Integer> idsProyecto) throws ParseException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - integrarIAsRentabilidad", userLoggedIn, RequestMethod.GET);
        ejecucionesService.integrarIAsRentabilidad(fechaInicioRango,fechaFinRango,idsProyecto);
    }

    /**
     * Cron que se lanza semanalmente para actualizar la rentabilidad de los proyectos padre
     */
    @Scheduled(cron = "${integracion.rentabilidad.rentabilidadPadre}")
    public void getProyectosHijosToUpdateProyectoPadre(){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - getProyectosHijosToUpdateProyectoPadre", userLoggedIn, RequestMethod.GET);
        rentabilidadService.getProyectosHijosToUpdateProyectoPadre();
    }



//////////////////////////////////////////////ESTADOS RENTABILIDAD//////////////////////////////////////////////////////
//    @GetMapping(value = "/rentabilidad/getValorOferta",
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<BigDecimal> getValorOferta(Integer idProyecto) throws IntranetException{
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//        validateUser(userLoggedIn);
//        BigDecimal valorOferta = rentabilidadService.getEstadosRentabilidaProyecto(idProyecto, userLoggedIn).getValorOferta();
//        return new ResponseEntity<>(valorOferta, httpStatus);
//    }
//
//    @GetMapping(value = "/rentabilidad/getRentMinimaObjetivo",
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<BigDecimal> getRentMinObjetivo (Integer idPRoyecto) throws IntranetException{
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//        validateUser(userLoggedIn);
//        BigDecimal rentMinObjetivo = rentabilidadService.getEstadosRentabilidaProyecto(idPRoyecto, userLoggedIn).getRentabilidadMinimaObjetivo();
//        return new ResponseEntity<>(rentMinObjetivo, httpStatus);
//    }
//
//    @GetMapping(value = "/rentabilidad/getRentInicial",
//    produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<BigDecimal> getRentInicial (Integer idPRoyecto) throws IntranetException{
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//        validateUser(userLoggedIn);
//        BigDecimal rentInicial = rentabilidadService.getEstadosRentabilidaProyecto(idPRoyecto, userLoggedIn).getRentabilidadInicial();
//        return new ResponseEntity<>(rentInicial, httpStatus);
//    }
//
//    @GetMapping(value = "/rentabilidad/getRentActualFinal",
//    produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<BigDecimal> getRentActualFinal (Integer idPRoyecto) throws IntranetException{
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//        validateUser(userLoggedIn);
//        BigDecimal rentActualfinal = rentabilidadService.getEstadosRentabilidaProyecto(idPRoyecto, userLoggedIn).getRentabilidadActualFinal();
//        return new ResponseEntity<>(rentActualfinal, httpStatus);
//    }
//
//    @GetMapping(value = "/rentabilidad/getRentActualFinal",
//    produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<RtEstadosRentabilidad> getEstadoRentabilidad (Integer idPRoyecto) throws IntranetException{
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//        validateUser(userLoggedIn);
//        RtEstadosRentabilidad estadosRetnabilidad = rentabilidadService.getEstadosRentabilidadProyecto(idPRoyecto, userLoggedIn);
//        return new ResponseEntity<>(estadosRetnabilidad, httpStatus);
//    }


//    @PostMapping(value = "/rentabilidad/updateValorOferta",
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<BigDecimal> updateValorOferta(Integer idProyecto, BigDecimal valorOferta) throws IntranetException{
//       String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//       validateUser(userLoggedIn);
//       try {
//           BigDecimal updatedValorOferta = rentabilidadService.updateValorOferta(idProyecto, valorOferta, userLoggedIn);
//           return new ResponseEntity<>(updatedValorOferta, httpStatus);
//       } catch (IntranetException e){
//           httpStatus  = HttpStatus.BAD_REQUEST;
//           return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
//                   e.getDefaultMessage())).body(null);
//       } catch (Exception e){
//           httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//           return new ResponseEntity<>(httpStatus);
//       } finally {
//           log.info("[{}] Response {}", userLoggedIn, httpStatus);
//       }
//    }
//
//    @PostMapping(value = "/rentabilidad/updateRentMinObjetivo",
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<BigDecimal> updateRentMinObjetivo(Integer idProyecto, BigDecimal rentMinObjetivo) throws IntranetException{
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//        validateUser(userLoggedIn);
//        try {
//            BigDecimal updatedRentMinObjetivo = rentabilidadService.updateRentMinObjetivo(idProyecto, rentMinObjetivo, userLoggedIn);
//            return new ResponseEntity<>(updatedRentMinObjetivo, httpStatus);
//        } catch (IntranetException e){
//            httpStatus  = HttpStatus.BAD_REQUEST;
//            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
//                    e.getDefaultMessage())).body(null);
//        } catch (Exception e){
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        } finally {
//            log.info("[{}] Response {}", userLoggedIn, httpStatus);
//        }
//    }

//    @PostMapping(value = "/rentabilidad/saveEstadoRentablidad",
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List> saveEstadosRentabilidad(RtEstadosRentabilidad estadosRentabilidad, Boolean cambioEstado) throws IntranetException{
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//        validateUser(userLoggedIn);
//        try {
//            List<Mail> savedEstadosRent = rentabilidadService.saveEstadosRentabilidad(estadosRentabilidad, cambioEstado, userLoggedIn);
//            return new ResponseEntity<>(savedEstadosRent, httpStatus);
//        } catch (IntranetException e){
//            httpStatus  = HttpStatus.BAD_REQUEST;
//            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
//                    e.getDefaultMessage())).body(null);
//        } catch (Exception e){
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        } finally {
//            log.info("[{}] Response {}", userLoggedIn, httpStatus);
//        }
//    }


/////////////////////////////////////////////////////////EJECUCIÓN//////////////////////////////////////////////////////

//    @GetMapping(value = "/rentabilidad/getDatosEjecucion",
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List> getDatosEjecuciones(Integer idProyecto) throws IntranetException{
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//        validateUser(userLoggedIn);
//        List<RtEjecuciones> ejecuciones = rentabilidadService.getEjecuciones(idProyecto, userLoggedIn);
//        return new ResponseEntity<>(ejecuciones, httpStatus);
//    }
//
//    @PostMapping(value = "/rentabilidad/updateDatosEjecucion",
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<RtEjecuciones> updateEjecuiones(Integer idProyecto) throws IntranetException{
//        return null;
//    }


////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//
//    /**
//     *  Metodo que devuelve las fechas para la tabla de ejecucion cuando se amplia la fecha fin de proyecto.
//     *  */
//    @RequestMapping(value = "/rentabilidad/periodoFechaFinAmpliada",
//            method= RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List<Object []>> periodoFechaFinAmpliada(@RequestParam String fInicio, @RequestParam String fFin){
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] {} - periodoFechaFinAmpliada", trid, RequestMethod.GET);
//
//        return Optional.ofNullable( rentabilidadService.periodoFechaFinAmpliada(fInicio,fFin))
//                .map(result -> new ResponseEntity<>(
//                        result,
//                        HttpStatus.OK))
//                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
//    }

//    /**
//     *  Metodo que devuelve las fechas para la tabla de ejecucion.
//     *  */
//    @RequestMapping(value = "/rentabilidad/periodo/{idP}",
//            method= RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List<Object []>> getPeriodo(@PathVariable Integer idP){
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] {} - getPeriodo", trid, RequestMethod.GET);
//        return Optional.ofNullable(rentabilidadService.getPeriodo(idP))
//                .map(result -> new ResponseEntity<>(
//                        result,
//                        HttpStatus.OK))
//                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
//    }
//
//    /**
//     * Metodo para obtener el valor oferta disponible  en proyectos padre- hijo cuando se asigna un nuevo padre.
//     * Tambien devuelve si es padre o hijo.
//     * Para actualizar la informacion en el caso de que se asigne un nuevo proyecto padre a un proyecto.
//     * por tanto cambia algo la logica del meotdo anterior ya que aqui no es hijo si el id del padre es disntinto de 0.
//     * */
//    @RequestMapping(value = "/rentabilidad/datosNuevoPadre/{idProyecto}/{idProyectoPadre}",
//            method= RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List<Object>> getDatosAsignarNuevoPadre(@PathVariable Integer idProyecto,@PathVariable Integer idProyectoPadre) {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] {} - getDatosAsignarNuevoPadre", trid, RequestMethod.GET);
//
//        return Optional.ofNullable( estadosRentabilidadService.getDatosAsignarNuevoPadre(idProyecto,idProyectoPadre))
//                .map(result -> new ResponseEntity<>(
//                        result,
//                        HttpStatus.OK))
//                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
//    }
//
//    /**
//     * Metodo para obtener el valor oferta disponible  en proyectos padre- hijo. Tambien devuelve si es padre o hijo.
//     * */
//    @RequestMapping(value = "/rentabilidad/padre/{idProyecto}",
//            method= RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List<Object>> getPadre(@PathVariable Integer idProyecto) {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] {} - getPadre", trid, RequestMethod.GET);
//        return Optional.ofNullable(estadosRentabilidadService.getPadre(idProyecto))
//                .map(result -> new ResponseEntity<>(
//                        result,
//                        HttpStatus.OK))
//                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
//    }

//    /**
//     * Método que devuelve los costes medios por puesto en función de la fecha inicio del proyecto que lo solicita
//     * y la fecha de modificación de los costes, de tal manera que aunque varíe el coste de los puestos, se tenga en cuenta
//     * el coste establecido en cada periodo.
//     * @param idP id del proyecto que solicita información.
//     * @return lista de costes medios por puesto.
//     */
//    @RequestMapping(value = "/rentabilidad/getCosteHora/{idP}",
//            method= RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List<BigDecimal>> getCosteHora(@PathVariable Integer idP){
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] {} - getCosteHora", trid, RequestMethod.GET);
//        return Optional.ofNullable(rentabilidadService.getCosteHora(idP))
//                .map(result -> new ResponseEntity<>(
//                        result,
//                        HttpStatus.OK))
//                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
//    }
//
//
//    /**
//     *  Obtener todos los estados de rentabilidad de todos proyecto (incluido inactivos).
//     * */
//    @RequestMapping(value = "/rentabilidad/getAllEstadosRentabilidadProyectos",
//            method= RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List<RtEstadosRentabilidad>> getAllrentabilidadEstados(){
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] {} - getAllrentabilidadEstados", trid, RequestMethod.GET);
//
//        return Optional.ofNullable(estadosRentabilidadService.getAllrentabilidadEstados())
//                .map(result -> new ResponseEntity<>(
//                        result,
//                        HttpStatus.OK))
//                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
//    }
//
//    /**
//     *  Obtener todos los estados de rentabilidad de los proyectos activos.
//     * */
//    @RequestMapping(value = "/rentabilidad/getActivosEstadosRentabilidadProyectos",
//            method= RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List<RtEstadosRentabilidad>> getActivosrentabilidadEstados(){
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] {} - getActivosrentabilidadEstados", trid, RequestMethod.GET);
//
//        return Optional.ofNullable(estadosRentabilidadService.getActivosrentabilidadEstados())
//                .map(result -> new ResponseEntity<>(
//                        result,
//                        HttpStatus.OK))
//                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
//    }
//
//    /**
//     *  Obtener estado de rentabilidad por id de proyecto.
//     * */
//    @RequestMapping(value = "/rentabilidad/getProyectoEstadosRentabilidad/{idProyecto}",
//            method= RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<RtEstadosRentabilidad> getProyectosRentabilidad(@PathVariable Long idProyecto){
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] {} - getProyectosRentabilidad", trid, RequestMethod.GET);
//
//        return Optional.ofNullable(estadosRentabilidadService.getProyectosRentabilidad(Math.toIntExact(idProyecto)))
//                .map(result -> new ResponseEntity<>(
//                        result,
//                        HttpStatus.OK))
//                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
//    }
//
//    /**
//     * Obtiene los datos de ejecucion de rentabilidad de un proyecto.
//     * */
//    @RequestMapping(value = "/rentabilidad/getProyectoEjecucion/{idP}",
//            method= RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List<RtEjecuciones>> getProyectoEjecucion(@PathVariable long idP){
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] {} - getProyectoEjecucion", trid, RequestMethod.GET);
//        return Optional.ofNullable(ejecucionesService.getProyectoEjecucion(idP))
//                .map(result -> new ResponseEntity<>(
//                        result,
//                        HttpStatus.OK))
//                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
//    }
//
//    /**
//     * Método que devuelve los costes medios por puesto en función de la fecha inicio del proyecto que lo solicita
//     * y la fecha de modificación de los costes, de tal manera que aunque varíe el coste de los puestos, se tenga en cuenta
//     * el coste establecido en cada periodo.
//     * @param idP id del proyecto que solicita información
//     * @return lista de costes medios por puesto
//     */
//    @RequestMapping(value = "/rentabilidad/projectWithAnalysts/{idP}",
//            method= RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<Boolean> projectWithAnalysts(@PathVariable Integer idP){
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] {} - projectWithAnalysts", trid, RequestMethod.GET);
//        return Optional.of(rentabilidadService.projectWithAnalysts(idP))
//                .map(result -> new ResponseEntity<>(
//                        result,
//                        HttpStatus.OK))
//                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
//    }
//
///////////////////////////////////////////TODO///////////////////////////////////////////////////////////////////////////
//////////////////////////////////// REST RENTABILIDAD ///////////////////////////////////////////////////////////////////

//    /**
//     * Rest que se lanza para volcar los datos de las IA's en las horas correspondientes del contenedor de rentabilidad.
//     * Ejemplo de petición sin idsProyectos: http://localhost:8080/api/batchIntegracionIAsRentabilidad?fechaInicioRango=2020-08-01&fechaFinRango=2020-09-01
//     * Ejemplo de petición con idsProyectos: http://localhost:8080/api/batchIntegracionIAsRentabilidad?fechaInicioRango=2020-08-01&fechaFinRango=2020-09-01&idsProyecto=21,34,56
//     */
//    // @Scheduled(cron = "${integracion.rentabilidad.ias}")
//    @RequestMapping(value = "/batchIntegracionIAsRentabilidad", method = RequestMethod.GET)
//    @Transactional(rollbackFor = Exception.class)
//    public void integrarIAsRentabilidad(@RequestParam String fechaInicioRango,
//                                           @RequestParam String fechaFinRango,
//                                           @RequestParam(required = false) List<Integer> idsProyecto) throws ParseException {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] {} - integrarIAsRentabilidad", trid, RequestMethod.GET);
//        ejecucionesService.integrarIAsRentabilidad(fechaInicioRango,fechaFinRango,idsProyecto);
//    }
//
//
//    /**
//     * Rest que se lanza para actualizar la rentabilidad de los proyectos padre
//     *  Ejemplo de petición: http://localhost:8080/api/batchRentabilidadProyectosPadre
//     * */
//    @RequestMapping(value = "/batchRentabilidadProyectosPadre", method = RequestMethod.GET)
//    public void restRentabilidadProyectos(){
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] {} - restRentabilidadProyectos", trid, RequestMethod.GET);
//        rentabilidadService.getProyectosHijosToUpdateProyectoPadre();
//    }

//////////////////////////  CRONS VOLCADO DE DATOS RENTABILIDAD //////////////////////////////////////////////////////////
//    /**
//     * Cron que se lanza cada Jueves para volcar los datos de las IA's en las horas correspondientes del contenedor de rentabilidad
//     */
//    @Transactional(rollbackFor = Exception.class)
//    @Scheduled(cron = "${integracion.rentabilidad.ias.semanal}")
//    public void integrarIAsRentabilidadSemanal() {
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] {} - integrarIAsRentabilidadSemanal", trid, RequestMethod.GET);
//        //ejecucionesService.integrarIAsRentabilidadSemanal();
//    }
//
//    /**
//     * Cron que se lanza semanalmente para actualizar la rentabilidad de los proyectos padre
//     * */
//    @Transactional(rollbackFor = Exception.class)
//    @Scheduled(cron = "${integracion.rentabilidad.rentabilidadPadre}")
//    public void getProyectosHijosToUpdateProyectoPadre(){
//        String trid = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] {} - getProyectosHijosToUpdateProyectoPadre", trid, RequestMethod.GET);
//        rentabilidadService.getProyectosHijosToUpdateProyectoPadre();
//    }

//    /**
//     * Metodo para validar que el usuario persistido no es null
//     * @param userLoggedIn usuario persistido
//     * @throws IntranetException si el usuario persistido es null
//     */
//    public void validateUser(String userLoggedIn) throws IntranetException{
//        if (userLoggedIn == null) {
//            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
//        }
//    }
}
