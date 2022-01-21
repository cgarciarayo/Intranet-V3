package es.futurespace.intranet.controller.ia;

import es.futurespace.intranet.entity.ia.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.ia.CtEstadosImputacionesService;
import es.futurespace.intranet.service.ia.IaPeriodoImputacionesService;
import es.futurespace.intranet.service.ia.ImputacionesActividadService;
import es.futurespace.intranet.utils.HeaderUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.sql.Date;
import java.util.List;

@Controller
@RequestMapping("/api")
public class ImputacionesActividadController {

    private static final Logger log = LogManager.getLogger(ImputacionesActividadController.class);
    private static final String FINALLY_RESPONSE = "[{}] Response {}";
    private static final String ENTITY_NAME_IMPUTACIONES = "IA_IMPUTACIONES_ACTIVIDAD";

    @Autowired
    private ImputacionesActividadService imputacionesActividadService;

    @Autowired
    private CtEstadosImputacionesService ctEstadosImputacionesService;

    @Autowired
    private IaPeriodoImputacionesService iaPeriodoImputacionesService;


    @GetMapping(value = "/ia/informes-productividad",produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Object>> prueba (@RequestParam Date fechaInicio,
                                                                              @RequestParam Date fechaFin,
                                                                              @RequestParam (required=false)
                                                                                          List<Integer> idsCiaEmpleados,
                                                                              @RequestParam (required=false)
                                                                                          List<Integer> idsProyectos,
                                                                              @RequestParam (required=false)
                                                                                          List<Integer> idsUnidadesEjecucion,
                                                                              @RequestParam boolean conActividad,
                                                                              @RequestParam (required=false)
                                                                                          List<Integer> idsTiposActividad)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} - get productivity report on date range: {}/{}. With Activity:{} ",
                userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), conActividad);

        try{
            List<Object> informes = imputacionesActividadService.getProductivityReportOnDateRange
                    (fechaInicio, fechaFin, idsCiaEmpleados, idsProyectos, idsUnidadesEjecucion,conActividad,
                    idsTiposActividad);
            return new ResponseEntity<>(informes, httpStatus);

        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * GET  /ia/consultas/manager
     * Devuelve las imputaciones de los empleados para que sean consultadas por un manager
     * @param idEmpleadoList lista con los empleados de los que se desea obtener información
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin fecha de fin de la consulta
     * @param idProyectoList lista con los proyectos sobre los que se desea realizar la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     * @return
     *  - ResponseEntity con status 200 (OK) y body List<IaImputacionesActividad>
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @GetMapping(value = "/ia/consultas/manager",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<IaImputacionesProyectos>> getActivityAllocationRequestQueryManager(@RequestParam (required=false) List<Integer> idEmpleadoList,
                                                                                                  @RequestParam java.sql.Date fechaInicio,
                                                                                                  @RequestParam java.sql.Date fechaFin,
                                                                                                  @RequestParam (required=false) List<Integer> idProyectoList,
                                                                                                  @RequestParam (required=false) List<Integer> idUnidadEjecucionList){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus= HttpStatus.OK;

        try{
            log.info("[{}] {} - Get activity allocation request query manager", userLoggedIn, RequestMethod.GET);

            checkCurrentUser(userLoggedIn);

            List<IaImputacionesProyectos> result = imputacionesActividadService.getActivityAllocationRequestQueryManager(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList);

            return ResponseEntity.ok().headers(HeaderUtil.createAlert(ENTITY_NAME_IMPUTACIONES)).body(result);
        }
        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////  CHECKS  //////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    private void checkCurrentUser(String userLogin) throws IntranetException {
        if (userLogin == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }
    }

    /** Consulta IAs empleado **/
    @GetMapping(value = "/ia/informes-empleado",produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<IaImputacionesActividad>> getIaEmployee(@RequestParam Integer idCiaEmpleado,
                                                @RequestParam Date fechaInicio,
                                                @RequestParam Date fechaFin,
                                                @RequestParam (required=false)
                                                        List<Integer> idsProyectos,
                                                @RequestParam (required=false)
                                                        List<Integer> idsUnidadesEjecucion) throws IntranetException{


        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try{
            List<IaImputacionesActividad> ias = imputacionesActividadService.getIaEmployee(idCiaEmpleado,fechaInicio, fechaFin, idsProyectos, idsUnidadesEjecucion);
           return new ResponseEntity<>(ias,httpStatus);
        }catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }



    /** Consulta Estado IAs **/
    @GetMapping(value = "/ia/getEstados",produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<CtEstadosImputaciones>>  getEstados() throws IntranetException{


        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try{
            List<CtEstadosImputaciones> estados = ctEstadosImputacionesService.getAll();
            return new ResponseEntity<>(estados, httpStatus);
        }catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
    /** Consulta IAs empleado con estado **/
    @GetMapping(value = "/ia/IAempleadosEstado",produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<IaPeriodoImputaciones>> getIaEstados(@RequestParam java.sql.Date fechaInicio,
                                                             @RequestParam java.sql.Date fechaFin,
                                                             @RequestParam List<Integer> estadosIAs) throws IntranetException{


        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        Integer idCiaEmpleado = empleadoLogeado.getIdCiaEmpleado();
        HttpStatus httpStatus = HttpStatus.OK;

        if (empleadoLogeado == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try{
            List<IaPeriodoImputaciones> ias = iaPeriodoImputacionesService.getData(idCiaEmpleado,fechaInicio, fechaFin, estadosIAs);
            //List<IaPeriodoImputaciones> ias = iaPeriodoImputacionesService.getAll();
            return new ResponseEntity<>(ias,httpStatus);
        }catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, empleadoLogeado, httpStatus);
        }

    }


    /**
     /** Consulta IAs empleado con estado **/
    @GetMapping(value = "/ia/AllIAempleadosEstado",produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<IaPeriodoImputaciones>> getAllIaEstados(@RequestParam List<Integer> estadosIAs) throws IntranetException{


        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        Integer idCiaEmpleado = empleadoLogeado.getIdCiaEmpleado();
        HttpStatus httpStatus = HttpStatus.OK;

        if (empleadoLogeado == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try{
            List<IaPeriodoImputaciones> ias = iaPeriodoImputacionesService.getDataWithOutDates(idCiaEmpleado,estadosIAs);
            //List<IaPeriodoImputaciones> ias = iaPeriodoImputacionesService.getAll();
            return new ResponseEntity<>(ias,httpStatus);
        }catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, empleadoLogeado, httpStatus);
        }

    }






}
