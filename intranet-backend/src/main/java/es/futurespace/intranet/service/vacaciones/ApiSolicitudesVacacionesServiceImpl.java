package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.repository.vacaciones.ApiSolicitudesVacacionesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;


import java.sql.Date;
import java.util.List;
@Service
public class ApiSolicitudesVacacionesServiceImpl implements ApiSolicitudesVacacionesService{

    @Autowired
    ApiSolicitudesVacacionesRepository apiSolicitudesVacacionesRepository;
    public ResponseEntity<List<VcSolicitudesVacaciones>> getSolicitudesVacaciones () {
        List<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesAll();
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);
    }

    public ResponseEntity<List<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaEmpleado (Integer idCiaEmpleado){
        List<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdCiaEmpleado(idCiaEmpleado);
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);
    }

    public ResponseEntity<VcSolicitudesVacaciones> getSolicitudesVacacionesByIdSolicitudVacaciones (Integer idSolicitudVacaciones){
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
        return new ResponseEntity<>(solicitud, HttpStatus.OK);
    }

    public ResponseEntity<List<VcSolicitudesVacaciones>> getSolicitudesVacacionesByFechaAlta (String fechaAlta){
        Date fechaAltaDate = java.sql.Date.valueOf(fechaAlta);
        List<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByFechaAlta(fechaAltaDate);
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);
    }

    public ResponseEntity<List<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaUsuarioAlta (Integer idCiaUsuarioAlta){
        List<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdCiaUsuarioAlta(idCiaUsuarioAlta);
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);
    }

    public ResponseEntity<List<VcSolicitudesVacaciones>> getSolicitudesVacacionesByFechaModi (String fechaModi){
        Date fechaModiDate = java.sql.Date.valueOf(fechaModi);
        List<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByFechaModi(fechaModiDate);
        System.out.println(solicitudes.size());
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);
    }

    public ResponseEntity<List<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaUsuarioModi (Integer idCiaUsuarioModi){
        List<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdCiaUsuarioModi(idCiaUsuarioModi);
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);
    }

    public ResponseEntity<VcSolicitudesVacaciones> createSolicitudVacaciones (Integer idCiaEmpleado,
                                                                              Integer idEstadoVacaciones,
                                                                              String descripcion,
                                                                              Integer idCiaUsuarioAlta,
                                                                              Integer idCiaUsuarioModi,
                                                                              Integer diasPasadoConsumidos,
                                                                              Integer diasPresenteConsumidos,
                                                                              Integer diasFuturoConsumidos,
                                                                              Integer diasSobreEsfuerzoConsumidos,
                                                                              Integer correoCodError) {
        VcSolicitudesVacaciones solicitud = new VcSolicitudesVacaciones();
        solicitud.setIdCiaEmpleado(idCiaEmpleado);
        solicitud.setIdEstadoVacaciones(idEstadoVacaciones);
        solicitud.setDescripcion(descripcion);
        solicitud.setIdCiaUsuarioAlta(idCiaUsuarioAlta);
        solicitud.setIdCiaUsuarioModi(idCiaUsuarioModi);
        solicitud.setDiasPasadoConsumidos(diasPasadoConsumidos);
        solicitud.setDiasPresenteConsumidos(diasPresenteConsumidos);
        solicitud.setDiasFuturoConsumidos(diasFuturoConsumidos);
        solicitud.setDiasSobreEsfuerzoConsumidos(diasSobreEsfuerzoConsumidos);
        solicitud.setCorreoCodError(correoCodError);

        apiSolicitudesVacacionesRepository.save(solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.CREATED);

    }
    public ResponseEntity<VcSolicitudesVacaciones> updateSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                             Integer idCiaEmpleado,
                                                             Integer idEstadoVacaciones,
                                                             String descripcion,
                                                             Integer idCiaUsuarioAlta,
                                                             Integer idCiaUsuarioModi,
                                                             Integer diasPasadoConsumidos,
                                                             Integer diasPresenteConsumidos,
                                                             Integer diasFuturoConsumidos,
                                                             Integer diasSobreEsfuerzoConsumidos,
                                                             Integer correoCodError) {
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);

        solicitud.setIdCiaEmpleado(idCiaEmpleado);
        solicitud.setIdEstadoVacaciones(idEstadoVacaciones);
        solicitud.setDescripcion(descripcion);
        solicitud.setIdCiaUsuarioAlta(idCiaUsuarioAlta);
        solicitud.setIdCiaUsuarioModi(idCiaUsuarioModi);
        solicitud.setDiasPasadoConsumidos(diasPasadoConsumidos);
        solicitud.setDiasPresenteConsumidos(diasPresenteConsumidos);
        solicitud.setDiasFuturoConsumidos(diasFuturoConsumidos);
        solicitud.setDiasSobreEsfuerzoConsumidos(diasSobreEsfuerzoConsumidos);
        solicitud.setCorreoCodError(correoCodError);

        apiSolicitudesVacacionesRepository.save(solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.OK);
    }

    public ResponseEntity<VcSolicitudesVacaciones> updateIdEstadoVacacionesSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                         Integer idEstadoVacaciones) {

        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);

        solicitud.setIdEstadoVacaciones(idEstadoVacaciones);

        apiSolicitudesVacacionesRepository.save(solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.OK);
        
    }

    public ResponseEntity<VcSolicitudesVacaciones> updateIdCiaEmpleadoSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                    Integer idCiaEmpleado){
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);

        solicitud.setIdCiaEmpleado(idCiaEmpleado);

        apiSolicitudesVacacionesRepository.save(solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.OK);
    }

    public ResponseEntity<VcSolicitudesVacaciones> updateDescripcionSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                  String descripcion){
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);

        solicitud.setDescripcion(descripcion);

        apiSolicitudesVacacionesRepository.save(solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.OK);
    }

    public ResponseEntity<VcSolicitudesVacaciones> updateIdCiaUsuarioAltaSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                       Integer idCiaUsuarioAlta){
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);

        solicitud.setIdCiaUsuarioAlta(idCiaUsuarioAlta);

        apiSolicitudesVacacionesRepository.save(solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.OK);
    }

    public ResponseEntity<VcSolicitudesVacaciones> updateIdCiaUsuarioModiSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                       Integer idCiaUsuarioModi){
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);

        solicitud.setIdCiaUsuarioModi(idCiaUsuarioModi);

        apiSolicitudesVacacionesRepository.save(solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.OK);
    }

    public ResponseEntity<VcSolicitudesVacaciones> updateDiasPasadoConsumidosSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                           Integer diasPasadoConsumidos){
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);

        solicitud.setDiasPasadoConsumidos(diasPasadoConsumidos);

        apiSolicitudesVacacionesRepository.save(solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.OK);
    }

    public ResponseEntity<VcSolicitudesVacaciones> updateDiasPresenteConsumidosSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                             Integer diasPresenteConsumidos){VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);

        solicitud.setDiasPresenteConsumidos(diasPresenteConsumidos);

        apiSolicitudesVacacionesRepository.save(solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.OK);
    }

    public ResponseEntity<VcSolicitudesVacaciones> updateDiasFuturoConsumidosSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                           Integer diasFuturoConsumidos){
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);

        solicitud.setDiasFuturoConsumidos(diasFuturoConsumidos);

        apiSolicitudesVacacionesRepository.save(solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.OK);
    }

    public ResponseEntity<VcSolicitudesVacaciones> updateDiasSobreEsfuerzoConsumidosSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                                  Integer diasSobreEsfuerzoConsumidos){
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);

        solicitud.setDiasSobreEsfuerzoConsumidos(diasSobreEsfuerzoConsumidos);

        apiSolicitudesVacacionesRepository.save(solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.OK);
    }

    public ResponseEntity<VcSolicitudesVacaciones> updateCorreoCodErrorSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                     Integer correoCodError){
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);

        solicitud.setCorreoCodError(correoCodError);

        apiSolicitudesVacacionesRepository.save(solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.OK);
    }
}
