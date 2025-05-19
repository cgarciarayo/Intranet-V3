package es.futurespace.intranet.controller.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
import es.futurespace.intranet.exception.IntranetException;

import es.futurespace.intranet.service.vacaciones.SolicitudesVacacionesProyectosService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController // Indica que esta clase es un controlador REST
@RequestMapping(ApiConstants.API_PATH)
@Slf4j
public class SolicitudesVacacionesProyectosController {

    @Autowired
    SolicitudesVacacionesProyectosService solicitudesVacacionesProyectosService;

    @GetMapping("/SolicitudVacacionesProyectos/all")
    @ResponseBody
    public Page<VcSolicitudesVacacionesProyecto> getAllsvp(Pageable pageable) throws IntranetException {
        return solicitudesVacacionesProyectosService.findAll(pageable);

    }


    @GetMapping("/SolicitudVacacionesProyectos/id/{id}")
    @ResponseBody
    public ResponseEntity<?>getByIdsvp(@PathVariable Integer id /*, @RequestParam Integer userLogged*/) throws IntranetException {
        log.info("Recuperando la informacion");

        try {

            return ResponseEntity.ok(solicitudesVacacionesProyectosService.findSVPById(id));
        } catch (Exception e) {
            log.info("Recuperando la informacion ", e.getMessage());
            return ResponseEntity.notFound().build();
        }

    }


    @GetMapping("/SolicitudVacacionesProyectos/IdSolicitudVacaciones/{id_vacaciones}")
    @ResponseBody
    public ResponseEntity<?>getByIdSolicitudVacacionessvp(@PathVariable Integer id_vacaciones /*, @RequestParam Integer userLogged*/) throws IntranetException {
        log.info("Recuperando la informacion");

        try {

            return ResponseEntity.ok(solicitudesVacacionesProyectosService.findByIdSolicitudVacaciones(id_vacaciones));
        } catch (Exception e) {
            log.info("Recuperando la informacion ", e.getMessage());
            return ResponseEntity.notFound().build();
        }

    }



    @GetMapping("/SolicitudVacacionesProyectos/IdProyecto/{id_proyecto}")
    @ResponseBody
    public ResponseEntity<?>getByIdProyectosvp(@PathVariable Integer id_proyecto /*, @RequestParam Integer userLogged*/) throws IntranetException {
        log.info("Recuperando la informacion");

        try {

            return ResponseEntity.ok(solicitudesVacacionesProyectosService.findByIdProyecto(id_proyecto));
        } catch (Exception e) {
            log.info("Recuperando la informacion ", e.getMessage());
            return ResponseEntity.notFound().build();
        }

    }


    @GetMapping("/SolicitudVacacionesProyectos/fechaModi/{f_modi}")
    @ResponseBody
    public ResponseEntity<?>getByFechModisvp(@PathVariable ("f_modi")  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate f_modi ) throws IntranetException {
        log.info("Recuperando la informacion");

        try {
            return ResponseEntity.ok(solicitudesVacacionesProyectosService.findFechaModi(f_modi));
        } catch (Exception e) {
            log.info("Recuperando la informacion ", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }


    @PostMapping("/SolicitudVacacionesProyectos/addsvp")
    public ResponseEntity<?>addsvp(@Valid @RequestBody VcSolicitudesVacacionesProyecto svp)  throws IntranetException {
        log.info("Agregando la informacion");

        try {
            return ResponseEntity.ok(solicitudesVacacionesProyectosService.addsvp(svp));
        } catch (Exception e) {
            log.info("Recuperando la informacion ", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }



    @PutMapping("/SolicitudVacacionesProyectos/updatesvp/{id_svp}")
    public ResponseEntity<?>updatesvp(@PathVariable Integer id_svp ,  @Valid @RequestBody VcSolicitudesVacacionesProyecto svp)  throws IntranetException {
        log.info("Agregando la informacion");

        try {

            return ResponseEntity.ok(solicitudesVacacionesProyectosService.updatesvp(id_svp , svp));
        } catch (Exception e) {
            log.info("Recuperando la informacion ", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }







}
