package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;

import java.sql.Date;
import java.util.List;

public interface ApiSolicitudesVacacionesService {
    ResponseEntity<List<VcSolicitudesVacaciones>> getSolicitudesVacaciones ();

    ResponseEntity<List<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaEmpleado (Integer idCiaEmpleado);

    ResponseEntity<VcSolicitudesVacaciones> createSolicitudVacaciones (Integer idCiaEmpleado,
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
                                                                       Integer correoCodError);
    ResponseEntity<VcSolicitudesVacaciones> updateSolicitudVacaciones (Integer idSolicitudVacaciones,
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
                                                      Integer correoCodError);
}
