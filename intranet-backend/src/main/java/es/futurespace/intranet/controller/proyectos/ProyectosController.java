package es.futurespace.intranet.controller.proyectos;

import es.futurespace.intranet.controller.mantenimiento.EmpleadosController;
import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.*;


@Controller
@RequestMapping("/api")
@CrossOrigin
public class ProyectosController {

    private final Logger log = FsLogManager.getLogger(ProyectosController.class);
    public static final String LOGED_USER_ERROR = "El usuario logeado no tiene un e-mail asociado";
    private static final String LOG_INFO = "[{}] {} -";
    private static final String FINALLY_RESPONSE = "[{}] Response {}";

    @Autowired
    private ProyectoService proyectoService;

    /**
     * POST  /proyectos/saveall :
     * Metodo que se utiliza para guardar la informacion del panel de alta/edicion de proyectos de la intranet
     * @param request contains the proyecto´s information
     * @return responseEntity
     */
    @PostMapping(value = "/proyectos/saveall",
                produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> saveAllProyecto(HttpServletRequest request) throws Exception{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        if(userLoggedIn==null){
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} - Save Project",
                userLoggedIn, RequestMethod.GET);

        try{
            String proyectoGuardado= proyectoService.saveAllProyecto(request,userLoggedIn);
            return new ResponseEntity<>(proyectoGuardado,httpStatus);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }


    /** Este metodo se utiliza para devolver al front informacion de los proyectos Padre-Hijo (Como puede ser fechas o IDs)
     * @param proyecto -  proyecto a consultar
     * @return responseEntity del estado
     */
    @PostMapping(value = "/proyectos/ComprobarInfoProyectoFamily",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getProjectFamilyInfo(@RequestBody PrProyectos proyecto) throws JSONException, IntranetException {
        String userLogin = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        if(userLogin==null){
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} - Get Project Info",
                userLogin, RequestMethod.POST);
        try{
        JSONObject json = proyectoService.getProjectFamilyInfo(proyecto,userLogin);
            return ResponseEntity.created(new URI("/proyectos/ComprobarInfoProyectoFamily/" + proyecto.getIdProyecto()))
                    .headers(HeaderUtil.createEntityCreationAlert("Project Info",json.toString()))
                    .body(json.toString());

        } catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;

            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);

        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

            return new ResponseEntity<>(httpStatus);

        } finally{
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * Devuelve los siguientes estados que puede tener un proyecto pasandole el estado actual
     * @param estadoActualProyecto
     * @return ResponseEntity<List<Integer>>
     */
    @RequestMapping(value = "/proyectos/getSiguientesEstadosProyecto/{estadoActualProyecto}",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<Integer>> getSiguienteEstadoProyecto(@PathVariable("estadoActualProyecto") Integer estadoActualProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try{
            log.info("[{}] {} - getSiguienteEstadoProyecto", userLoggedIn, RequestMethod.GET);
            List<Integer> siguientesEstados = proyectoService.getSiguienteEstadoByEstadoActual(estadoActualProyecto,userLoggedIn);
            return ResponseEntity.created(new URI("/proyectos/getSiguientesEstadosProyecto/" + estadoActualProyecto))
                    .headers(HeaderUtil.createEntityCreationAlert("Siguientes estados",siguientesEstados.toString()))
                    .body(siguientesEstados);

        } catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;

            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);

        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

            return new ResponseEntity<>(httpStatus);

        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Metodo que devuelve los datos del contenedor de Alta/Edicion
     * */
    @GetMapping(value = "/proyecto/getPanelProyectoDTO",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<PanelProyectoDTO> getPanelProyectoDTO(@RequestParam Integer idProyecto) throws Exception {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try{
            log.info("[{}] {} - getPanelProyectoDTO", userLoggedIn, RequestMethod.GET);
            PanelProyectoDTO panelProyectoDTO = proyectoService.createDTOEditPanelProyeto(idProyecto,userLoggedIn);
            return new ResponseEntity<>(panelProyectoDTO, HttpStatus.OK);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }


}
