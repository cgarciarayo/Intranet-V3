package es.futurespace.intranet.controller.vacaciones;


import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.service.vacaciones.ApiSolicitudesVacacionesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiSolicitudesVacacionesController {
    @Autowired
    private ApiSolicitudesVacacionesService apiSolicitudesVacacionesService;

    @GetMapping(value = "/getSolicitudesVacaciones")
    ResponseEntity<List<VcSolicitudesVacaciones>> getSolicitudesVacaciones() {
        return apiSolicitudesVacacionesService.getSolicitudesVacaciones();
    }

    @GetMapping(value = "/getSolicitudesVacacionesByIdCiaEmpleado")
    ResponseEntity<List<VcSolicitudesVacaciones>> getSolicitudesVacaciones(@RequestParam(name = "idCiaEmpleado") Integer idCiaEmpleado) {
        return apiSolicitudesVacacionesService.getSolicitudesVacacionesByIdCiaEmpleado(idCiaEmpleado);
    }

    @PostMapping(value = "/createSolicitudVacaciones")
    ResponseEntity<VcSolicitudesVacaciones> createSolicitudVacaciones(
            @RequestParam(name = "idCiaEmpleado") Integer idCiaEmpleado,
              @RequestParam(name = "idEstadoVacaciones") Integer idEstadoVacaciones,
              @RequestParam(name = "descripcion", required = false) String descripcion,
              @RequestParam(name = "fechaAlta") Date fechaAlta,
              @RequestParam(name = "idCiaUsuarioAlta") Integer idCiaUsuarioAlta,
              @RequestParam(name = "fechaModi", required = false) Date fechaModi,
              @RequestParam(name = "idCiaUsuarioModi", required = false) Integer idCiaUsuarioModi,
              @RequestParam(name = "diasPasadoConsumidos") Integer diasPasadoConsumidos,
              @RequestParam(name = "diasPresenteConsumidos") Integer diasPresenteConsumidos,
              @RequestParam(name = "diasFuturoConsumidos") Integer diasFuturoConsumidos,
              @RequestParam(name = "diasSobreEsfuerzoConsumidos") Integer diasSobreEsfuerzoConsumidos,
              @RequestParam(name = "correoCodError", required = false) Integer correoCodError) {
        return apiSolicitudesVacacionesService.createSolicitudVacaciones(idCiaEmpleado, idEstadoVacaciones,descripcion,
                fechaAlta,idCiaUsuarioAlta,fechaModi, idCiaUsuarioModi, diasPasadoConsumidos, diasPresenteConsumidos,
                diasFuturoConsumidos,diasSobreEsfuerzoConsumidos, correoCodError);
    }


    @PutMapping(value = "updateSolicitudVacaciones")
    ResponseEntity<VcSolicitudesVacaciones> updateSolicitudVacaciones(
            @RequestParam(name = "idSolicitudVacaciones") Integer idSolicitudVacaciones,
            @RequestParam(name = "idCiaEmpleado") Integer idCiaEmpleado,
            @RequestParam(name = "idEstadoVacaciones") Integer idEstadoVacaciones,
            @RequestParam(name = "descripcion", required = false) String descripcion,
            @RequestParam(name = "fechaAlta") Date fechaAlta,
            @RequestParam(name = "idCiaUsuarioAlta") Integer idCiaUsuarioAlta,
            @RequestParam(name = "fechaModi", required = false) Date fechaModi,
            @RequestParam(name = "idCiaUsuarioModi", required = false) Integer idCiaUsuarioModi,
            @RequestParam(name = "diasPasadoConsumidos") Integer diasPasadoConsumidos,
            @RequestParam(name = "diasPresenteConsumidos") Integer diasPresenteConsumidos,
            @RequestParam(name = "diasFuturoConsumidos") Integer diasFuturoConsumidos,
            @RequestParam(name = "diasSobreEsfuerzoConsumidos") Integer diasSobreEsfuerzoConsumidos,
            @RequestParam(name = "correoCodError", required = false) Integer correoCodError){
        return apiSolicitudesVacacionesService.updateSolicitudVacaciones(idSolicitudVacaciones,idCiaEmpleado, idEstadoVacaciones,descripcion,
                fechaAlta,idCiaUsuarioAlta,fechaModi, idCiaUsuarioModi, diasPasadoConsumidos, diasPresenteConsumidos,
                diasFuturoConsumidos,diasSobreEsfuerzoConsumidos, correoCodError);
    }
}
