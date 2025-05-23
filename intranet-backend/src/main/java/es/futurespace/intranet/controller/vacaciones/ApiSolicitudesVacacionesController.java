package es.futurespace.intranet.controller.vacaciones;


import es.futurespace.intranet.dto.vacaciones.ApiSolicitudesVacacionesDTO;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.vacaciones.ApiSolicitudesVacacionesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.util.List;

@RestController
@RequestMapping("/api/vc/solicitudes-vacaciones")
public class ApiSolicitudesVacacionesController {
    @Autowired
    private ApiSolicitudesVacacionesService apiSolicitudesVacacionesService;

    /*
    Busca registros en la tabla VC_SOLICITUDES_VACACIONES
    @param idSolicitudVacaciones (OPCIONAL): Si se desea buscar una solicitud concreta
    @param idCiaEmpleado (OPCIONAL): Si se desean buscar las solicitudes por idCiaEmpleado
    @param fechaAlta (OPCIONAL): Si se desean buscar las solicitudes de una fechaAlta concreta
    @param idCiaUsuarioAlta (OPCIONAL): Si se desean buscar las solicitudes por idCiaUsuarioAlta
    @param fechaModi (OPCIONAL): Si se desean buscar las solicitudes de una fechaModi concreta
    @param idCiaUsuarioModi (OPCIONAL): Si se desean buscar las solicitudes por idCiaUsuarioModi
    @param pageNumber (OPCIONAL): Número de página
    @param pageSize (OPCIONAL): Tamaño de página
    Para buscar una solicitud de vacaciones por su id NO se debe especificar pageNumber y pageSize
    Si se especifica solo pageNumber y pageSize se hace un select all
    @return: la solicitud pedida
    @throws: IntrantetException con mensaje de error
    */
    @GetMapping("/getSolicitudesVacaciones")
    public ResponseEntity<?> getSolicitudesVacaciones(
            @RequestParam(name = "idSolicitudVacaciones", required = false) Integer idSolicitudVacaciones,
            @RequestParam(name = "idCiaEmpleado", required = false) Integer idCiaEmpleado,
            @RequestParam(name = "fechaAlta", required = false) String fechaAlta,
            @RequestParam(name = "idCiaUsuarioAlta", required = false) Integer idCiaUsuarioAlta,
            @RequestParam(name = "fechaModi", required = false) String fechaModi,
            @RequestParam(name = "idCiaUsuarioModi", required = false) Integer idCiaUsuarioModi,
            @RequestParam(name = "pageNumber", required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", required = false) Integer pageSize
    ) throws IntranetException {
        int paramsCount = 0;
        if (idSolicitudVacaciones != null) paramsCount++;
        if (idCiaEmpleado != null) paramsCount++;
        if (fechaAlta != null) paramsCount++;
        if (idCiaUsuarioAlta != null) paramsCount++;
        if (fechaModi != null) paramsCount++;
        if (idCiaUsuarioModi != null) paramsCount++;

        if (paramsCount > 1) {
            throw new IntranetException("Solo se permite un parámetro de filtro a la vez.");
        }

        if (idSolicitudVacaciones != null && pageNumber == null && pageSize == null) {
            return apiSolicitudesVacacionesService.getSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
        } else if (idCiaEmpleado != null) {
            return apiSolicitudesVacacionesService.getSolicitudesVacacionesByIdCiaEmpleado(idCiaEmpleado, pageNumber, pageSize);
        } else if (fechaAlta != null) {
            return apiSolicitudesVacacionesService.getSolicitudesVacacionesByFechaAlta(fechaAlta, pageNumber, pageSize);
        } else if (idCiaUsuarioAlta != null) {
            return apiSolicitudesVacacionesService.getSolicitudesVacacionesByIdCiaUsuarioAlta(idCiaUsuarioAlta, pageNumber, pageSize);
        } else if (fechaModi != null) {
            return apiSolicitudesVacacionesService.getSolicitudesVacacionesByFechaModi(fechaModi, pageNumber, pageSize);
        } else if (idCiaUsuarioModi != null) {
            return apiSolicitudesVacacionesService.getSolicitudesVacacionesByIdCiaUsuarioModi(idCiaUsuarioModi, pageNumber, pageSize);
        } else if (paramsCount == 0) {
            return apiSolicitudesVacacionesService.getSolicitudesVacaciones(pageNumber, pageSize);
        } else {
            throw new IntranetException("Consulta no valida");
        }
    }

    /*
    Crea un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param solicitudDTO: DTO de la solicitud de vacaciones a crear
    @return: la solicitud creada
    @throws: IntrantetException con mensaje de error
    */

    @PostMapping(value = "/createSolicitudVacaciones")
    ResponseEntity<VcSolicitudesVacaciones> createSolicitudVacaciones(
            @RequestBody ApiSolicitudesVacacionesDTO solicitudDTO) throws IntranetException {
        return apiSolicitudesVacacionesService.createSolicitudVacaciones(solicitudDTO);
    }

    /*
    Actualiza un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param idSolicitudVacaciones
    @param solicitudDTO: DTO de la solicitud de vacaciones a actualizar
    @return: la solicitud actualizada
    @throws: IntrantetException con mensaje de error
    */

    @PatchMapping("updateSolicitudVacaciones/{idSolicitudVacaciones}")
    public ResponseEntity<VcSolicitudesVacaciones> updateSolicitudVacaciones(
            @PathVariable Integer idSolicitudVacaciones,
            @RequestBody ApiSolicitudesVacacionesDTO solicitudDTO)
            throws IntranetException{
        return apiSolicitudesVacacionesService.updateSolicitudVacaciones(idSolicitudVacaciones, solicitudDTO);
    }

    /*
    Actualiza todos los registros en la tabla VC_SOLICITUDES_VACACIONES que tengan el mismo idCiaEmpleado y la misma fechaModi
    @param idCiaEmpleado
    @param fechaModi
    @param solicitudDTO: DTO de la solicitud de vacaciones a actualizar
    @return: la solicitud actualizada
    @throws: IntrantetException con mensaje de error
    */
    @PatchMapping("updateSolicitudVacaciones")
    public ResponseEntity<List<VcSolicitudesVacaciones>> updateSolicitudVacacionesByIdCiaEmpleadoAndFechaModi(
            @RequestParam(name = "idCiaEmpleado") Integer idCiaEmpleado,
            @RequestParam(name = "fechaModi") String fechaModi,
            @RequestBody ApiSolicitudesVacacionesDTO solicitudDTO)
            throws IntranetException{
        return apiSolicitudesVacacionesService.updateSolicitudVacacionesByIdCiaEmpleadoAndFechaModi(idCiaEmpleado, fechaModi, solicitudDTO);
    }

}
