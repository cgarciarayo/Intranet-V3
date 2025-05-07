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

    @GetMapping("/getSolicitudesVacaciones")
    public ResponseEntity<?> getSolicitudesVacaciones(
            @RequestParam(name = "idSolicitudVacaciones", required = false) Integer idSolicitudVacaciones,
            @RequestParam(name = "idCiaEmpleado", required = false) Integer idCiaEmpleado,
            @RequestParam(name = "fechaAlta", required = false) String fechaAlta,
            @RequestParam(name = "idCiaUsuarioAlta", required = false) Integer idCiaUsuarioAlta,
            @RequestParam(name = "fechaModi", required = false) String fechaModi,
            @RequestParam(name = "idCiaUsuarioModi", required = false) Integer idCiaUsuarioModi
    ) {
        int paramsCount = 0;
        if (idSolicitudVacaciones != null) paramsCount++;
        if (idCiaEmpleado != null) paramsCount++;
        if (fechaAlta != null) paramsCount++;
        if (idCiaUsuarioAlta != null) paramsCount++;
        if (fechaModi != null) paramsCount++;
        if (idCiaUsuarioModi != null) paramsCount++;

        if (paramsCount > 1) {
            return ResponseEntity.badRequest().body("Solo se permite un parámetro de filtro a la vez.");
        }

        if (idSolicitudVacaciones != null) {
            return ResponseEntity.ok(apiSolicitudesVacacionesService.getSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones));
        } else if (idCiaEmpleado != null) {
            return ResponseEntity.ok(apiSolicitudesVacacionesService.getSolicitudesVacacionesByIdCiaEmpleado(idCiaEmpleado));
        } else if (fechaAlta != null) {
            return ResponseEntity.ok(apiSolicitudesVacacionesService.getSolicitudesVacacionesByFechaAlta(fechaAlta));
        } else if (idCiaUsuarioAlta != null) {
            return ResponseEntity.ok(apiSolicitudesVacacionesService.getSolicitudesVacacionesByIdCiaUsuarioAlta(idCiaUsuarioAlta));
        } else if (fechaModi != null) {
            return ResponseEntity.ok(apiSolicitudesVacacionesService.getSolicitudesVacacionesByFechaModi(fechaModi));
        } else if (idCiaUsuarioModi != null) {
            return ResponseEntity.ok(apiSolicitudesVacacionesService.getSolicitudesVacacionesByIdCiaUsuarioModi(idCiaUsuarioModi));
        } else {
            return ResponseEntity.ok(apiSolicitudesVacacionesService.getSolicitudesVacaciones());
        }
    }


    @PostMapping(value = "/createSolicitudVacaciones")
    ResponseEntity<VcSolicitudesVacaciones> createSolicitudVacaciones(
            @RequestParam(name = "idCiaEmpleado") Integer idCiaEmpleado,
              @RequestParam(name = "idEstadoVacaciones") Integer idEstadoVacaciones,
              @RequestParam(name = "descripcion", required = false) String descripcion,
              @RequestParam(name = "idCiaUsuarioAlta") Integer idCiaUsuarioAlta,
              @RequestParam(name = "idCiaUsuarioModi", required = false) Integer idCiaUsuarioModi,
              @RequestParam(name = "diasPasadoConsumidos") Integer diasPasadoConsumidos,
              @RequestParam(name = "diasPresenteConsumidos") Integer diasPresenteConsumidos,
              @RequestParam(name = "diasFuturoConsumidos") Integer diasFuturoConsumidos,
              @RequestParam(name = "diasSobreEsfuerzoConsumidos") Integer diasSobreEsfuerzoConsumidos,
              @RequestParam(name = "correoCodError", required = false) Integer correoCodError) {
        return apiSolicitudesVacacionesService.createSolicitudVacaciones(idCiaEmpleado, idEstadoVacaciones,
                descripcion, idCiaUsuarioAlta, idCiaUsuarioModi, diasPasadoConsumidos, diasPresenteConsumidos,
                diasFuturoConsumidos,diasSobreEsfuerzoConsumidos, correoCodError);
    }


    @PutMapping(value = "updateSolicitudVacaciones")
    ResponseEntity<VcSolicitudesVacaciones> updateSolicitudVacaciones(
            @RequestParam(name = "idSolicitudVacaciones") Integer idSolicitudVacaciones,
            @RequestParam(name = "idCiaEmpleado") Integer idCiaEmpleado,
            @RequestParam(name = "idEstadoVacaciones") Integer idEstadoVacaciones,
            @RequestParam(name = "descripcion", required = false) String descripcion,
            @RequestParam(name = "idCiaUsuarioAlta") Integer idCiaUsuarioAlta,
            @RequestParam(name = "idCiaUsuarioModi", required = false) Integer idCiaUsuarioModi,
            @RequestParam(name = "diasPasadoConsumidos") Integer diasPasadoConsumidos,
            @RequestParam(name = "diasPresenteConsumidos") Integer diasPresenteConsumidos,
            @RequestParam(name = "diasFuturoConsumidos") Integer diasFuturoConsumidos,
            @RequestParam(name = "diasSobreEsfuerzoConsumidos") Integer diasSobreEsfuerzoConsumidos,
            @RequestParam(name = "correoCodError", required = false) Integer correoCodError){
        return apiSolicitudesVacacionesService.updateSolicitudVacaciones(idSolicitudVacaciones,idCiaEmpleado, idEstadoVacaciones,
                descripcion, idCiaUsuarioAlta, idCiaUsuarioModi, diasPasadoConsumidos, diasPresenteConsumidos,
                diasFuturoConsumidos,diasSobreEsfuerzoConsumidos, correoCodError);
    }

    @PutMapping(value = "updateSolicitudVacaciones/idCiaEmpleado")
    ResponseEntity<VcSolicitudesVacaciones> updateIdCiaEmpleadoSolicitudVacaciones(
            @RequestParam(name = "idSolicitudVacaciones") Integer idSolicitudVacaciones,
            @RequestParam(name = "idCiaEmpleado") Integer idCiaEmpleado){
        return apiSolicitudesVacacionesService.updateIdCiaEmpleadoSolicitudVacaciones(idSolicitudVacaciones,idCiaEmpleado);
    }

    @PutMapping(value = "updateSolicitudVacaciones/idEstadoVacaciones")
    ResponseEntity<VcSolicitudesVacaciones> updateIdEstadoVacacionesSolicitudVacaciones(
            @RequestParam(name = "idSolicitudVacaciones") Integer idSolicitudVacaciones,
            @RequestParam(name = "idEstadoVacaciones") Integer idEstadoVacaciones){
        return apiSolicitudesVacacionesService.updateIdEstadoVacacionesSolicitudVacaciones(idSolicitudVacaciones, idEstadoVacaciones);
    }

    @PutMapping(value = "updateSolicitudVacaciones/descripcion")
    ResponseEntity<VcSolicitudesVacaciones> updateDescripcionSolicitudVacaciones(
            @RequestParam(name = "idSolicitudVacaciones") Integer idSolicitudVacaciones,
            @RequestParam(name = "descripcion", required = false) String descripcion){
        return apiSolicitudesVacacionesService.updateDescripcionSolicitudVacaciones(idSolicitudVacaciones, descripcion);
    }

    @PutMapping(value = "updateSolicitudVacaciones/idCiaUsuarioAlta")
    ResponseEntity<VcSolicitudesVacaciones> updateIdCiaUsuarioAltaSolicitudVacaciones(
            @RequestParam(name = "idSolicitudVacaciones") Integer idSolicitudVacaciones,
            @RequestParam(name = "idCiaUsuarioAlta") Integer idCiaUsuarioAlta){
        return apiSolicitudesVacacionesService.updateIdCiaUsuarioAltaSolicitudVacaciones(idSolicitudVacaciones,idCiaUsuarioAlta);
    }

    @PutMapping(value = "updateSolicitudVacaciones/idCiaUsuarioModi")
    ResponseEntity<VcSolicitudesVacaciones> updateIdCiaUsuarioModiSolicitudVacaciones(
            @RequestParam(name = "idSolicitudVacaciones") Integer idSolicitudVacaciones,
            @RequestParam(name = "idCiaUsuarioModi", required = false) Integer idCiaUsuarioModi){
        return apiSolicitudesVacacionesService.updateIdCiaUsuarioModiSolicitudVacaciones(idSolicitudVacaciones, idCiaUsuarioModi);
    }

    @PutMapping(value = "updateSolicitudVacaciones/diasPasadoConsumidos")
    ResponseEntity<VcSolicitudesVacaciones> updateDiasPasadoConsumidosSolicitudVacaciones(
            @RequestParam(name = "idSolicitudVacaciones") Integer idSolicitudVacaciones,
            @RequestParam(name = "diasPasadoConsumidos") Integer diasPasadoConsumidos){
        return apiSolicitudesVacacionesService.updateDiasPasadoConsumidosSolicitudVacaciones(idSolicitudVacaciones, diasPasadoConsumidos);
    }

    @PutMapping(value = "updateSolicitudVacaciones/diasPresenteConsumidos")
    ResponseEntity<VcSolicitudesVacaciones> updateDiasPresenteConsumidosSolicitudVacaciones(
            @RequestParam(name = "idSolicitudVacaciones") Integer idSolicitudVacaciones,
            @RequestParam(name = "diasPresenteConsumidos") Integer diasPresenteConsumidos){
        return apiSolicitudesVacacionesService.updateDiasPresenteConsumidosSolicitudVacaciones(idSolicitudVacaciones, diasPresenteConsumidos);
    }

    @PutMapping(value = "updateSolicitudVacaciones/diasFuturoConsumidos")
    ResponseEntity<VcSolicitudesVacaciones> updateDiasFuturoConsumidosSolicitudVacaciones(
            @RequestParam(name = "idSolicitudVacaciones") Integer idSolicitudVacaciones,
            @RequestParam(name = "diasFuturoConsumidos") Integer diasFuturoConsumidos){
        return apiSolicitudesVacacionesService.updateDiasFuturoConsumidosSolicitudVacaciones(idSolicitudVacaciones, diasFuturoConsumidos);
    }

    @PutMapping(value = "updateSolicitudVacaciones/diasSobreEsfuerzoConsumidos")
    ResponseEntity<VcSolicitudesVacaciones> updateDiasSobreEsfuerzoConsumidosSolicitudVacaciones(
            @RequestParam(name = "idSolicitudVacaciones") Integer idSolicitudVacaciones,
            @RequestParam(name = "diasSobreEsfuerzoConsumidos") Integer diasSobreEsfuerzoConsumidos){
        return apiSolicitudesVacacionesService.updateDiasSobreEsfuerzoConsumidosSolicitudVacaciones(idSolicitudVacaciones, diasSobreEsfuerzoConsumidos);
    }

    @PutMapping(value = "updateSolicitudVacaciones/correoCodError")
    ResponseEntity<VcSolicitudesVacaciones> updateCorreoCodErrorSolicitudVacaciones(
            @RequestParam(name = "idSolicitudVacaciones") Integer idSolicitudVacaciones,
            @RequestParam(name = "correoCodError", required = false) Integer correoCodError){
        return apiSolicitudesVacacionesService.updateCorreoCodErrorSolicitudVacaciones(idSolicitudVacaciones, correoCodError);
    }


}
