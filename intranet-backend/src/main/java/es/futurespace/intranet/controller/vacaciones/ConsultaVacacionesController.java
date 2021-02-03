package es.futurespace.intranet.controller.vacaciones;

import es.futurespace.intranet.controller.proyectos.ProyectosEmpleadosResource;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.Proyecto;
import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.PeticionesVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.service.vacaciones.ConsultaVacacionesService;

import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.inject.Inject;
import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

/**
 * REST controller for managing EM_PETICIONES_VACACIONES.
 */
@RestController
@RequestMapping("/api")
public class ConsultaVacacionesController {
    private static final Logger log = FsLogManager.getLogger(PeticionesVacacionesController.class);
    private static final String FINALLY_RESPONSE = "[{}] Response {}";
    private static final String EMPLOYEES = "EmEmpleados";

    /* Constantes de clase */
    private static final String NOMBRE = "nombre";
    private static final String APELLIDO1 = "apellido1";
    private static final String APELLIDO2 = "apellido2";
    private static final String PROYECTOS = "proyectos";
    private static final String FINICIO = "fechaInicio";
    private static final String FFIN = "fechaFin";
    private static final String DESCRIPCION = "descripcion";
    private static final String EMPLEADOS = "empleados";
    private static final String VALORES = "valores";
    private static final String ERRORJSON = "Error al parsear un JSON";
    private static final String CLIENTE = "cliente";
    private static final String NOMBREM = "nombreM";
    private static final String APELLIDO1M = "apellido1M";
    private static final String APELLIDO2M = "apellido2M";
    private static final String ESTADO = "estado";



    @Autowired
    private ConsultaVacacionesService consultaVacacionesService;

    @Autowired
    private EmpleadosService empleadosService;

    //TODO: Borrar al crear el servicio asociado
    @Autowired
    private EmpleadosRepository empleadosRepository;

    @Autowired
    private EquiposTrabajoService equiposTrabajoService;


    /**
     *
     * @param periodo Rango de fecha el cual el usuario desea consultar
     * @param idsCiaEmpleados Empleado o lista de empleado que se desea que consultar
     * @param idsEmpleadosManager Contiene el id del manager en caso de que se desee consutlar por manager
     * @param estadoAbrev Estado en que se encuentran las vacaciones que se desean consultar  ejemplo: aprovado, pendiente etc
     * @return vacanciones consultadas
     */
    @GetMapping(value = "/consulta/getPeticionesVacaciones",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getPeticionesVacacionesString(@RequestParam String periodo,
                                                                @RequestParam List<Integer> idsCiaEmpleados,
                                                                @RequestParam List<Integer> idsEmpleadosManager,
                                                                @RequestParam char estadoAbrev) {
        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado
        HttpStatus httpStatus = HttpStatus.OK;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.DIRECTOR))) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        String[] fechas = periodo.split(" ");
        if (null == fechas[0] || null == fechas[1])
            return null;

        try{
            List<EmPeticionesVacaciones> peticiones = consultaVacacionesService.getPeticionesVacaciones(periodo, idsCiaEmpleados, idsEmpleadosManager, estadoAbrev);
            if (!peticiones.isEmpty()) {
                return new ResponseEntity<>(String.valueOf(consultaVacacionesService.serializaPeticionVacaciones(peticiones, Date.valueOf(fechas[0]), Date.valueOf(fechas[1]))), HttpStatus.OK);
            }

        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
        return null;
    }


    /*********** DIAS DE VACACIONES DE EMPLEADOS **********/
    @GetMapping(value = "/consulta/getDiasVacacionesManager",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getDiasVacacionesManager(@RequestParam String periodo, @RequestParam List<Integer> idsCiaEmpleados){

        HttpStatus httpStatus = HttpStatus.OK;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.MANAGER))) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        log.info("Requiest  getDiasVacacionesManager, by user {}", userLoggedIn);
        String[] fechas = periodo.split(" ");

        Date fechaInicio = Date.valueOf(fechas[0]);
        Date fechaFin = Date.valueOf(fechas[1]);

        if (null == fechaInicio || null == fechaFin)
            return null;

        List<EmEmpleados> empleadosDeManager;
        try {
            if (idsCiaEmpleados == null || idsCiaEmpleados.isEmpty()) {
                List<Integer> idsCiaMangerList = new ArrayList<>();
                idsCiaMangerList.add(SecurityUtils.getCurrentUserUidCia());
                log.info("Requiest  getAllActiveEmployeesOnDateRangeByManager, by user {}", userLoggedIn);
                empleadosDeManager = empleadosService.getAllActiveEmployeesOnDateRangeByManager
                        (Date.valueOf(fechas[0]), Date.valueOf(fechas[1]), idsCiaMangerList);
            } else {
                log.info("Requiest  getAllActiveEmployeesOnDateRangeByIdCIa with a list of idCia, by user {}", userLoggedIn);
                empleadosDeManager = empleadosService.getAllActiveEmployeesOnDateRangeByIdCIa
                        (idsCiaEmpleados, fechaInicio, fechaFin);
            }


            if (!empleadosDeManager.isEmpty()) {
                return new ResponseEntity<>(String.valueOf(consultaVacacionesService.serializaDiasVacacionesManager
                        (empleadosDeManager)), HttpStatus.OK);
            }
        }catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;

            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

            return new ResponseEntity<>(httpStatus);

        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
        return null;
    }
    /* /*********** INFORME DE PL **********/
    @GetMapping(value = "/consulta/getPeticionesVacacionesPL",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getPeticionesVacacionesPLString(@RequestParam String periodo, @RequestParam List<Integer> idsEmpleados,
                                                                  @RequestParam List<Integer> idsProyectos, @RequestParam char estadoAbrev) throws IntranetException {

        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado
        Integer userLoggedIn = SecurityUtils.getCurrentUserUidCia();

        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.JEFE_PROYECTO)) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.VALIDADOR)) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        String[] fechas = periodo.split(" ");

        if (null == fechas[0] || null == fechas[1])
            return null;

        if(idsProyectos.isEmpty()){
            // todos los proyectos de los que soy PL
            idsProyectos = equiposTrabajoService.findByIdEmpleado(userLoggedIn,Date.valueOf(fechas[0]));
            List<PrEquiposTrabajo> pe = equiposTrabajoService.findById(idsProyectos,SecurityUtils.getCurrentUserLogin());

            List<EmPeticionesVacaciones> peticiones = consultaVacacionesService.getPeticionesVacacionesPL(periodo, idsEmpleados, idsProyectos, estadoAbrev);

            if (!peticiones.isEmpty()) {
                return new ResponseEntity<>(String.valueOf(consultaVacacionesService.serializaPeticionVacacionesPL(peticiones, pe, Date.valueOf(fechas[0]), Date.valueOf(fechas[1]))), HttpStatus.OK);
            }

        }
        return null;
    }


    @GetMapping(value = "/consulta/getPeticionesVacacionesManager",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getPeticionesVacacionesManagerString(@RequestParam String periodo, @RequestParam List<Integer> idsEmpleados,
                                                                       @RequestParam char estadoAbrev) {
        Integer userLoggedIn = SecurityUtils.getCurrentUserUidCia();
        String userLoggedInName = SecurityUtils.getCurrentUserLogin();
        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado
        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.MANAGER)) ) {
            log.info("El usuario no esta logeado o no tiene permisos de admin o manager");
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        log.info("peticion a getPeticionesVacacionesManager, por el usuario con cia {}  y nombre {} ", userLoggedIn,userLoggedInName);
        String[] fechas = periodo.split(" ");

        if (null == fechas[0] || null == fechas[1])
            return null;

        List<EmPeticionesVacaciones> peticiones = consultaVacacionesService.getPeticionesVacacionesManager(periodo, idsEmpleados, estadoAbrev);

        if (!peticiones.isEmpty()) {
            return new ResponseEntity<>(String.valueOf(consultaVacacionesService.serializaPeticionVacacionesManager(peticiones, Date.valueOf(fechas[0]), Date.valueOf(fechas[1]))), HttpStatus.OK);
        }
        return null;
    }
    /*funcion que devuelve excel*/

    @GetMapping(value = "/consulta/getPeticionesVacacionesExcel",
            produces = MediaType.APPLICATION_JSON_VALUE)
   // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA + "," + AuthoritiesConstants.DIRECTOR + "')")
    public ModelAndView getPeticionesVacacionesExcel(HttpServletResponse response, @RequestParam String periodo,
                                                     @RequestParam List<Integer> idsEmpleados, @RequestParam List<Integer> idsEmpleadosManager,
                                                     @RequestParam char estadoAbrev) throws IntranetException {

        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado
        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.DIRECTOR))) {
            return null;
        }

        String[] fechas = periodo.split(" ");
        if (null == fechas[0] || null == fechas[1])
            return null;

        List<EmPeticionesVacaciones> peticiones = consultaVacacionesService.getPeticionesVacaciones(periodo, idsEmpleados, idsEmpleadosManager, estadoAbrev);


        response.setHeader("Content-Disposition", "attachment; filename=\"peticionesVacaciones" + fechas[0] + "-" + fechas[1] + ".xlsx\"");
       //return new ModelAndView(peticionesVacacionesExcelView, mapa);
         return consultaVacacionesService.RetornarModelAndView(periodo, peticiones,estadoAbrev);
    }


    @GetMapping(value = "/consulta/getPeticionesVacacionesPLExcel",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getPeticionesVacacionesPLExcel(HttpServletResponse response, @RequestParam String periodo,
                                                       @RequestParam List<Integer> idsEmpleados, @RequestParam List<Integer> idsProyectos,
                                                       @RequestParam char estadoAbrev) {
        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado
        Integer userLoggedIn = SecurityUtils.getCurrentUserUidCia();

        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.JEFE_PROYECTO)) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.VALIDADOR)) {
            return null;
        }

        String[] fechas = periodo.split(" ");
        if (null == fechas[0] || null == fechas[1])
            return null;

        List<EmPeticionesVacaciones> peticiones = consultaVacacionesService.getPeticionesVacacionesPL(periodo, idsEmpleados, idsProyectos, estadoAbrev);


        response.setHeader("Content-Disposition", "attachment; filename=\"peticionesVacaciones" + fechas[0] + "-" + fechas[1] + ".xlsx\"");
        return consultaVacacionesService.RetornarModelAndView(periodo, peticiones,estadoAbrev);

    }

    @RequestMapping(value = "/consulta/getPeticionesVacacionesManagerExcel",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.MANAGER+"')")
    public ModelAndView getPeticionesVacacionesManagerExcel(HttpServletResponse response, @RequestParam String periodo,
                                                            @RequestParam List<Integer> idsEmpleados,
                                                            @RequestParam char estadoAbrev) {
        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado
        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.MANAGER)) ) {
            log.info("El usuario no esta logeado o no tiene permisos de admin o manager");
            return null;
        }

        String[] fechas = periodo.split(" ");
        if (null == fechas[0] || null == fechas[1])
            return null;

        List<EmPeticionesVacaciones> peticiones = consultaVacacionesService.getPeticionesVacacionesManager(periodo, idsEmpleados, estadoAbrev);


        //TODO: Cambiar por el nuevo método del serviceImple de empleados
        List<EmEmpleados> empleados = consultaVacacionesService.getEmpleadosManager(idsEmpleados, Date.valueOf(fechas[0]), Date.valueOf(fechas[1]));


        response.setHeader("Content-Disposition", "attachment; filename=\"peticionesVacaciones" + fechas[0] + "-" + fechas[1] + ".xlsx\"");
        return consultaVacacionesService.RetornarModelAndView(periodo, peticiones,estadoAbrev);
    }


}
