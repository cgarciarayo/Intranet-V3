package es.futurespace.intranet.controller.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesActividad;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.ia.ImputacionesActividadService;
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
    private static final String ENTITY_NAME_IMPUTACIONES = "EM_IMPUTACIONES_HORAS";

    @Autowired
    private ImputacionesActividadService imputacionesActividadService;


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
     * GET  /vacaciones/consulta/consultaVacacionesManager
     * Devuelve las solicitudes de los empleados para que sean consultadas por un manager
     * @param idEmpleadosList lista con los empleados de los que se desea obtener información
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin fecha de fin de la consulta
     * @param estado valor del estado a consultar de la consulta
     * @return
     *  - ResponseEntity con status 201 (Created) y body Pair<EmEmpleado, VcPeriodosVacaciones>,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */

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

}
