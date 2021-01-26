package es.futurespace.intranet.controller.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.Proyecto;
import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.PeticionesVacacionesRepository;
import es.futurespace.intranet.utils.vacaciones.PeticionesVacacionesExcelView;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.vacaciones.ConsultaVacacionesService;

import es.futurespace.intranet.utils.AuthoritiesConstants;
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

    @Inject
    PeticionesVacacionesExcelView peticionesVacacionesExcelView;



    @GetMapping(value = "/consulta/getPeticionesVacaciones",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getPeticionesVacacionesString(@RequestParam String periodo,
                                                                @RequestParam List<Integer> idsEmpleados,
                                                                @RequestParam List<Integer> idsEmpleadosManager,
                                                                @RequestParam char estadoAbrev) {
        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado
        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.DIRECTOR))) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        String[] fechas = periodo.split(" ");
        if (null == fechas[0] || null == fechas[1])
            return null;

        List<EmPeticionesVacaciones> peticiones = consultaVacacionesService.getPeticionesVacaciones(periodo, idsEmpleados, idsEmpleadosManager, estadoAbrev);

        if (!peticiones.isEmpty()) {
            return new ResponseEntity<>(String.valueOf(consultaVacacionesService.serializaPeticionVacaciones(peticiones, Date.valueOf(fechas[0]), Date.valueOf(fechas[1]))), HttpStatus.OK);
        }
        return null;
    }

    /*funcion que devuelve excel*/
   /*
    @RequestMapping(value = "/consulta/getPeticionesVacacionesExcel",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
   // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA + "," + AuthoritiesConstants.DIRECTOR + "')")
    public ModelAndView getPeticionesVacacionesExcel(HttpServletResponse response, @RequestParam String periodo,
                                                     @RequestParam List<Integer> idsEmpleados, @RequestParam List<Integer> idsEmpleadosManager,
                                                     @RequestParam char estadoAbrev) {

        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado
        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.DIRECTOR))) {
            return null;
        }

        String[] fechas = periodo.split(" ");
        if (null == fechas[0] || null == fechas[1])
            return null;

        List<EmPeticionesVacaciones> peticiones = consultaVacacionesService.getPeticionesVacaciones(periodo, idsEmpleados, idsEmpleadosManager, estadoAbrev);

        Map<String, Object> mapa = new HashMap<>();

        mapa.put(FINICIO, Date.valueOf(fechas[0]));
        mapa.put(FFIN, Date.valueOf(fechas[1]));
        mapa.put(ESTADO, estadoAbrev);
        mapa.put(VALORES, peticiones);

        response.setHeader("Content-Disposition", "attachment; filename=\"peticionesVacaciones" + fechas[0] + "-" + fechas[1] + ".xlsx\"");
       // return new ModelAndView(peticionesVacacionesExcelView, mapa);
         return consultaVacacionesService.RetornarModelAndView(peticiones);
    }*/

   /* /*********** INFORME DE PL **********/
  /*  @RequestMapping(value = "/consulta/getPeticionesVacacionesPL",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getPeticionesVacacionesPLString(@RequestParam String periodo, @RequestParam List<Integer> idsEmpleados,
                                                                  @RequestParam List<Long> idsProyectos, @RequestParam char estadoAbrev) {

        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado

        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.DIRECTOR))) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        String[] fechas = periodo.split(" ");

        if (null == fechas[0] || null == fechas[1])
            return null;

        if(idsProyectos.isEmpty()){
            // todos los proyectos de los que soy PL
            idsProyectos = proyectoRepository.findIdsProyectosJefeProyecto(empleadoRepository.findByEmailAndActive(user.getEmail()).getId(),Date.valueOf(fechas[0]));
            List<ProyectosEmpleados> pe = proyectosEmpleadosRepository.pePorIdProy(idsProyectos);
            List<PeticionesVacaciones> peticiones = getPeticionesVacacionesPL(periodo, idsEmpleados, idsProyectos, estadoAbrev);

            if (!peticiones.isEmpty()) {
                return new ResponseEntity<>(String.valueOf(serializaPeticionVacacionesPL(peticiones, pe, Date.valueOf(fechas[0]), Date.valueOf(fechas[1]))), HttpStatus.OK);
            }

        }
        return null;
    }*/

}
