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

    public ResponseEntity<VcSolicitudesVacaciones> createSolicitudVacaciones (Integer idCiaEmpleado,
                                                                              Integer idEstadoVacaciones,
                                                                              String descripcion,
                                                                              Date fechaAlta,
                                                                              Integer idCiaUsuarioAlta,
                                                                              Date fechaModi,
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
        solicitud.setFechaAlta(fechaAlta);
        solicitud.setIdCiaUsuarioAlta(idCiaUsuarioAlta);
        solicitud.setFechaModi(fechaModi);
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
                                                             Date fechaAlta,
                                                             Integer idCiaUsuarioAlta,
                                                             Date fechaModi,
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
//        solicitud.setFechaAlta(fechaAlta);
        solicitud.setIdCiaUsuarioAlta(idCiaUsuarioAlta);
//        solicitud.setFechaModi(fechaModi);
        solicitud.setIdCiaUsuarioModi(idCiaUsuarioModi);
        solicitud.setDiasPasadoConsumidos(diasPasadoConsumidos);
        solicitud.setDiasPresenteConsumidos(diasPresenteConsumidos);
        solicitud.setDiasFuturoConsumidos(diasFuturoConsumidos);
        solicitud.setDiasSobreEsfuerzoConsumidos(diasSobreEsfuerzoConsumidos);
        solicitud.setCorreoCodError(correoCodError);

        apiSolicitudesVacacionesRepository.save(solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.OK);
    }
}
