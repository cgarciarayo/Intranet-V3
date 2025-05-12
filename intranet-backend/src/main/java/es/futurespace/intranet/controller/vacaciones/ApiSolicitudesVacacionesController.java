package es.futurespace.intranet.controller.vacaciones;


import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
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
        } else {
            return apiSolicitudesVacacionesService.getSolicitudesVacaciones(pageNumber, pageSize);
        }
    }

    /*
    Crea un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param idCiaEmpleado
    @param idEstadoVacaciones
    @param descripcion
    @param idCiaUsuarioAlta
    @param idCiaUsuarioModi
    @param diasPasadoConsumidos
    @param diasPresenteConsumidos
    @param diasFuturoConsumidos
    @param diasSobreEsfuerzoConsumidos
    @param correoCodError
    @return: la solicitud pedida
    @throws: IntrantetException con mensaje de error
    */

    @PostMapping(value = "/createSolicitudVacaciones")
    ResponseEntity<VcSolicitudesVacaciones> createSolicitudVacaciones(
            @RequestParam(name = "idCiaEmpleado") Integer idCiaEmpleado,
              @RequestParam(name = "idEstadoVacaciones") Integer idEstadoVacaciones,
              @RequestParam(name = "descripcion") String descripcion,
              @RequestParam(name = "idCiaUsuarioAlta") Integer idCiaUsuarioAlta,
              @RequestParam(name = "idCiaUsuarioModi") Integer idCiaUsuarioModi,
              @RequestParam(name = "diasPasadoConsumidos") Integer diasPasadoConsumidos,
              @RequestParam(name = "diasPresenteConsumidos") Integer diasPresenteConsumidos,
              @RequestParam(name = "diasFuturoConsumidos") Integer diasFuturoConsumidos,
              @RequestParam(name = "diasSobreEsfuerzoConsumidos") Integer diasSobreEsfuerzoConsumidos,
              @RequestParam(name = "correoCodError") Integer correoCodError) throws IntranetException {
        return apiSolicitudesVacacionesService.createSolicitudVacaciones(idCiaEmpleado, idEstadoVacaciones,
                descripcion, idCiaUsuarioAlta, idCiaUsuarioModi, diasPasadoConsumidos, diasPresenteConsumidos,
                diasFuturoConsumidos,diasSobreEsfuerzoConsumidos, correoCodError);
    }

    /*
    Actualiza un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param idSolicitudVacaciones
    @param idCiaEmpleado (OPCIONAL)
    @param idEstadoVacaciones (OPCIONAL)
    @param descripcion (OPCIONAL)
    @param idCiaUsuarioAlta (OPCIONAL)
    @param idCiaUsuarioModi (OPCIONAL)
    @param diasPasadoConsumidos (OPCIONAL)
    @param diasPresenteConsumidos (OPCIONAL)
    @param diasFuturoConsumidos (OPCIONAL)
    @param diasSobreEsfuerzoConsumidos (OPCIONAL)
    @param correoCodError (OPCIONAL)
    Si se especifica solo un parametro opcional, actualiza ese parametro
    Para actualizar mas de un parametro se deben especificar todos los parametros
    @return: la solicitud actualizada
    @throws: IntrantetException con mensaje de error
    */

    @PutMapping("updateSolicitudVacaciones")
    public ResponseEntity<?> updateSolicitudVacaciones(
            @RequestParam(name = "idSolicitudVacaciones") Integer idSolicitudVacaciones,
            @RequestParam(name = "idCiaEmpleado", required = false) Integer idCiaEmpleado,
            @RequestParam(name = "idEstadoVacaciones", required = false) Integer idEstadoVacaciones,
            @RequestParam(name = "descripcion", required = false) String descripcion,
            @RequestParam(name = "idCiaUsuarioAlta", required = false) Integer idCiaUsuarioAlta,
            @RequestParam(name = "idCiaUsuarioModi", required = false) Integer idCiaUsuarioModi,
            @RequestParam(name = "diasPasadoConsumidos", required = false) Integer diasPasadoConsumidos,
            @RequestParam(name = "diasPresenteConsumidos", required = false) Integer diasPresenteConsumidos,
            @RequestParam(name = "diasFuturoConsumidos", required = false) Integer diasFuturoConsumidos,
            @RequestParam(name = "diasSobreEsfuerzoConsumidos", required = false) Integer diasSobreEsfuerzoConsumidos,
            @RequestParam(name = "correoCodError", required = false) Integer correoCodError
    ) throws IntranetException {
        int paramsCount = 0;
        if (idSolicitudVacaciones != null) paramsCount++;
        if (idCiaEmpleado != null) paramsCount++;
        if (idEstadoVacaciones != null) paramsCount++;
        if (descripcion != null) paramsCount++;
        if (idCiaUsuarioAlta != null) paramsCount++;
        if (idCiaUsuarioModi != null) paramsCount++;
        if (diasPasadoConsumidos != null) paramsCount++;
        if (diasPresenteConsumidos != null) paramsCount++;
        if (diasFuturoConsumidos != null) paramsCount++;
        if (diasSobreEsfuerzoConsumidos != null) paramsCount++;
        if (correoCodError != null) paramsCount++;

        if (paramsCount == 11) {
            return apiSolicitudesVacacionesService.updateSolicitudVacaciones(idSolicitudVacaciones,idCiaEmpleado, idEstadoVacaciones,
                    descripcion, idCiaUsuarioAlta, idCiaUsuarioModi, diasPasadoConsumidos, diasPresenteConsumidos,
                    diasFuturoConsumidos,diasSobreEsfuerzoConsumidos, correoCodError);
        } else if (paramsCount == 2) {
            if (idCiaEmpleado != null) {
                return apiSolicitudesVacacionesService.updateIdCiaEmpleadoSolicitudVacaciones(idSolicitudVacaciones,idCiaEmpleado);
            }
            else if (idEstadoVacaciones != null) {
                return apiSolicitudesVacacionesService.updateIdEstadoVacacionesSolicitudVacaciones(idSolicitudVacaciones, idEstadoVacaciones);
            }
            else if (descripcion != null) {
                return apiSolicitudesVacacionesService.updateDescripcionSolicitudVacaciones(idSolicitudVacaciones, descripcion);
            }
            else if (idCiaUsuarioAlta != null) {
                return apiSolicitudesVacacionesService.updateIdCiaUsuarioAltaSolicitudVacaciones(idSolicitudVacaciones,idCiaUsuarioAlta);
            }
            else if (idCiaUsuarioModi != null) {
                return apiSolicitudesVacacionesService.updateIdCiaUsuarioModiSolicitudVacaciones(idSolicitudVacaciones, idCiaUsuarioModi);
            }
            else if (diasPasadoConsumidos != null) {
                return apiSolicitudesVacacionesService.updateDiasPasadoConsumidosSolicitudVacaciones(idSolicitudVacaciones, diasPasadoConsumidos);
            }
            else if (diasPresenteConsumidos != null) {
                return apiSolicitudesVacacionesService.updateDiasPresenteConsumidosSolicitudVacaciones(idSolicitudVacaciones, diasPresenteConsumidos);
            }
            else if (diasFuturoConsumidos != null) {
                return apiSolicitudesVacacionesService.updateDiasFuturoConsumidosSolicitudVacaciones(idSolicitudVacaciones, diasFuturoConsumidos);
            }
            else if (diasSobreEsfuerzoConsumidos != null) {
                return apiSolicitudesVacacionesService.updateDiasSobreEsfuerzoConsumidosSolicitudVacaciones(idSolicitudVacaciones, diasSobreEsfuerzoConsumidos);
            }
            else if (correoCodError != null) {
                return apiSolicitudesVacacionesService.updateCorreoCodErrorSolicitudVacaciones(idSolicitudVacaciones, correoCodError);
            }
        }
        throw new IntranetException("Número incorrecto de argumentos");
    }


}
