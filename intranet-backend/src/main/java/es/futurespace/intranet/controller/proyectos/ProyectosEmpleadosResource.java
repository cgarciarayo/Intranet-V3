package es.futurespace.intranet.controller.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.Mail;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.mail.MailSender;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.inject.Inject;
import java.sql.Date;
import java.util.List;
import java.util.Optional;


@Controller
@RequestMapping("/api")
@CrossOrigin
public class ProyectosEmpleadosResource {

    private final Logger log = LogManager.getLogger(ProyectosEmpleadosResource.class);
    private final Logger logError = FsLogManager.getErrorLog();

    @Inject
    @Qualifier("smtpMailSender")//Como hay dos clases que implementan esta interface, es necesario nombrar
    private MailSender mailSender;

    @Autowired
    private EquiposTrabajoService equiposTrabajoService;

    @Autowired
    private ProyectoService proyectoService;

    public ProyectosEmpleadosResource() {
    }

    /**
     * Obtener una lista de Empleado asignados al proyecto introducido por parametros
     * @param id - id del proyecto
     * */
    @RequestMapping(value = "/proyectosEmpleados/{id}",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmpleadoPorProyecto(@PathVariable Integer id) throws IntranetException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - getEmpleadoPorProyecto", trid, RequestMethod.GET);

        List<EmEmpleados> empleados = equiposTrabajoService.getEmpleadoPorProyecto(id,trid);
        log.debug("Resultado de buscar el empleado del proyecto: {}", empleados.size());

        return new ResponseEntity<>(empleados, HttpStatus.OK);
    }

    /**
     * Obtener una lista de ids de proyecto de proyectos con empleado asignado
     * */
    @RequestMapping(value = "/empleadosProyectoIdOnly",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Integer>> empleadosProyectoIdOnly() {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - empleadosProyectoIdOnly", trid, RequestMethod.GET);

        List<Integer> proyectos = equiposTrabajoService.empleadosProyectoIdOnly();

        return Optional.ofNullable(proyectos)
                .map(result -> new ResponseEntity<>(
                        result,
                        HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }


    /**
     * GET  /proyectosEmpleados/empleadosNoHanImputadoAlProyecto : Devuelve una lista de empleados asociados al proyecto que no han realizado ninguna impputacion al proyecto que están vinculados
     *
     * @return the ResponseEntity with status 200 (OK) and with body the list Empleado
     */
    @RequestMapping(value = "/proyectosEmpleados/empleadosNoHanImputadoAlProyecto/{idProyecto}",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
        public ResponseEntity<List<EmEmpleados>> getEmpleadosNoHanImputadoAlProyecto (@PathVariable("idProyecto") Integer idProyecto , @RequestParam("periodo") Date fechaInicio, Date fechaFin) throws IntranetException {

        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - getEmpleadosNoHanImputadoAlProyecto", trid, RequestMethod.GET);

        List<EmEmpleados> empDeProyectoSinImputar = equiposTrabajoService.getEmpleadosNoHanImputadoAlProyecto(idProyecto,fechaInicio,fechaFin,trid);

        return new ResponseEntity<>(empDeProyectoSinImputar, HttpStatus.OK);
    }

        /**
         * Metodo para asignar el equipo de trabajo a un proyecto
         * @param equipoTrabajo - equipo de trabajo
         * @param idProyecto - id de proyecto
         * @return correo a enviar
         * @throws IntranetException
         */
        @RequestMapping(value = "/asignarEquipoTrabajo/{equipoTrabajo}/{idProyecto}",
                method = RequestMethod.GET,
                produces = MediaType.APPLICATION_JSON_VALUE)
        @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.DIRECTOR+ "')")
        @Transactional(rollbackFor = Exception.class)
        public ResponseEntity<List<Mail>> asignarEquipoTrabajo(@PathVariable("equipoTrabajo") List<PrEquiposTrabajo> equipoTrabajo, @PathVariable("idProyecto") Integer idProyecto) throws IntranetException {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - asignarEquipoTrabajo", trid, RequestMethod.GET);
        log.debug("Lista de empleados del proyecto {} - {}", idProyecto, equipoTrabajo);

        List<Mail> correos = equiposTrabajoService.asignarEquipoTrabajo(equipoTrabajo,idProyecto,trid);

        return Optional.ofNullable(correos)
                .map(result -> new ResponseEntity<>(
                        result,
                        HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
}



