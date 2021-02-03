package es.futurespace.intranet.controller.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.service.vacaciones.ConsultaVacacionesService;
import es.futurespace.intranet.service.vacaciones.PeticionesVacacionesService;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * REST controller for managing EM_PETICIONES_VACACIONES.
 */
@RestController
@RequestMapping("/api")
public class ConsultaVacacionesController {
    private static final Logger log = FsLogManager.getLogger(ConsultaVacacionesController.class);
    private static final String FINALLY_RESPONSE = "[{}] Response {}";

    @Autowired
    private ConsultaVacacionesService consultaVacacionesService;

    @Autowired
    private EmpleadosService empleadosService;

    @Autowired
    private PeticionesVacacionesService peticionesVacacionesService;


    @Autowired
    private EquiposTrabajoService equiposTrabajoService;


    /**
     *
     * @param periodo Rango de fecha el cual el usuario desea consultar
     * @param idsCiaEmpleados Empleado o lista de empleado que se desea que consultar
     * @param idsCiaManagers Contiene el id del manager en caso de que se desee consutlar por manager
     * @param estadoDevacacionesAbreviado Estado en que se encuentran las vacaciones que se desean consultar  ejemplo: aprovado, pendiente etc
     * @return vacanciones consultadas
     */
    @GetMapping(value = "/consulta/getPeticionesVacaciones",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getPeticionesVacacionesString(@RequestParam String periodo,
                                                                @RequestParam List<Integer> idsCiaEmpleados,
                                                                @RequestParam List<Integer> idsCiaManagers,
                                                                @RequestParam char estadoDevacacionesAbreviado) {

        HttpStatus httpStatus = HttpStatus.OK;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<EmPeticionesVacaciones> peticiones = new ArrayList<>();

        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado
        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.DIRECTOR))) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        String[] fechas = periodo.split(" ");
        if (null == fechas[0] || null == fechas[1])
            return null;
        Date fechaInicio = Date.valueOf(fechas[0]);
        Date fechaFin = Date.valueOf(fechas[1]);
        log.info("Requiest  getPeticionesVacaciones (administrator), by user {}", userLoggedIn);
        try{
            List<Long> idsEstados = consultaVacacionesService.getIdsEstadosDeVacaciones(estadoDevacacionesAbreviado); /* recuperamos los codigos de estado para la contulta */

            if(!idsCiaEmpleados.isEmpty()){  //Si la consulta en en funcion de los empleados
                log.info("Requiest vacations by employees findPeticionesByDateAndByEmployees, by user {}", userLoggedIn);
                peticiones.addAll(peticionesVacacionesService.findPeticionesByDateAndByEmployees(idsCiaEmpleados, fechaInicio, fechaFin, idsEstados,userLoggedIn));

            } else if(!idsCiaManagers.isEmpty()){ //Si se ha seleccionado uno o varios manager  en el filtro

                log.info("Requiest vacations by Mananger findIdsCiaEmpleadoManagerByIdCiaManager, by user {}", userLoggedIn);
                List<Integer> idsCiaEmpleadosaConsultar;
                //Carga empleados de manager a consultar
                idsCiaEmpleadosaConsultar= empleadosService.findIdsCiaEmpleadoManagerByIdCiaManager(idsCiaManagers);

                if(!idsCiaEmpleadosaConsultar.isEmpty()) { //Si los manager tienen empleados asociados
                    log.info("Requiest vacations by Mananger findIdsCiaEmpleadoManagerByIdCiaManager only in case " +
                            "if has ids Cia of Employees, by user {}", userLoggedIn);

                    peticiones.addAll(peticionesVacacionesService.findPeticionesByDateAndByEmployees
                            (idsCiaEmpleadosaConsultar, fechaInicio, fechaFin, idsEstados,userLoggedIn)); //Carga las peticiones de los empleados cargados anteriormente
                }
            }
            else{ //En el caso de no seleccionar ningún filtro, carga los datos de todos los empleados
                peticiones.addAll(peticionesVacacionesService.findAllPeticionesOfAllEmployeesByDate(fechaInicio, fechaFin, idsEstados,userLoggedIn));
            }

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



    /**
     * *********** DIAS DE VACACIONES DE EMPLEADOS DEL MANANGER **********
     * @param periodo RANGO DE FECHAS QUE SE DESEA CONSULTAR
     * @param idsCiaEmpleados Lista de empleados del manager que se desea consultar (solo si ha seleccionado uno o algono)
     * @return retorna un objeto json con los dias de vacaciones
     */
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
