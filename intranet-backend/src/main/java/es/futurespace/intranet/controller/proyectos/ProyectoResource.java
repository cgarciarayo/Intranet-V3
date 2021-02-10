package es.futurespace.intranet.controller.proyectos;

import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import es.futurespace.intranet.utils.logging.FsLogManager;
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
import java.util.*;


@Controller
@RequestMapping("/api")
@CrossOrigin
public class ProyectoResource {
    private final Logger log = FsLogManager.getLogger(ProyectoResource.class);
    public static final String LOGED_USER_ERROR = "El usuario logeado no tiene un e-mail asociado";

    @Autowired
    private ProyectoService proyectoService;

    public ProyectoResource() {
    }


    /**
     * POST  /proyectos/saveall :
     * Metodo que se utiliza para guardar la informacion del panel de alta/edicion de proyectos de la intranet
     * @param request contains the proyecto´s information
     * @return responseEntity
     */
    @RequestMapping(value = "/proyectos/saveall",
                method = RequestMethod.POST,
                produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ROLE_ADMIN, ROLE_RESP_COMERCIAL, ROLE_JEFE_PROYECTO, ROLE_DIRECTOR, ROLE_ADMINIQA')")
    @Transactional (rollbackFor = Exception.class)
    public ResponseEntity<String> saveAllProyecto(HttpServletRequest request) throws Exception{
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - saveAllProyecto", trid, RequestMethod.GET);
        ResponseEntity<String> prueba=null;
        //return proyectoService.saveAllProyecto(request);
        return prueba;
    }


    /** Este metodo se utiliza para devolver al front informacion de los proyectos Padre-Hijo (Como puede ser fechas o IDs)
     * @param proyecto -  proyecto a consultar
     * @return responseEntity del estado
     */
    @RequestMapping(value = "/proyectos/ComprobarInfoProyectoFamily", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ROLE_ADMIN, ROLE_JEFE_PROYECTO, ROLE_DIRECTOR, ROLE_MANAGER, ROLE_RESP_COMERCIAL')")
    public ResponseEntity<String> getProjectFamilyInfo(@RequestBody PrProyectos proyecto) throws JSONException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - getProjectFamilyInfo", trid, RequestMethod.GET);

        //JSONObject json = proyectoService.getProjectFamilyInfo(proyecto);
        JSONObject json =null;
        return new ResponseEntity<>(json.toString(), HttpStatus.OK) ;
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
    public ResponseEntity<List<Integer>> getSiguienteEstadoProyecto(@PathVariable("estadoActualProyecto") Integer estadoActualProyecto) {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - getSiguienteEstadoProyecto", trid, RequestMethod.GET);

       // List<Integer> siguientesEstados = proyectoService.getSiguienteEstadoByEstadoActual(estadoActualProyecto);
        List<Integer> siguientesEstados=null;
        return new ResponseEntity<>(siguientesEstados, HttpStatus.OK);
    }

    /**
     * Metodo que devuelve los datos del contenedor de Alta/Edicion
     * */
    @RequestMapping(value = "/proyecto/getPanelProyectoDTO",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
//    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')")
    public ResponseEntity<PanelProyectoDTO> getPanelProyectoDTO(@RequestParam Integer idProyecto) throws Exception {

        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - getPanelProyectoDTO", trid, RequestMethod.GET);

        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        if (empleado == null) {
            log.debug(LOGED_USER_ERROR);
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        //PanelProyectoDTO panelProyectoDTO = proyectoService.createDTOEditPanelProyeto(idProyecto);
        PanelProyectoDTO panelProyectoDTO=null;
        return new ResponseEntity<>(panelProyectoDTO, HttpStatus.OK);
    }


}
