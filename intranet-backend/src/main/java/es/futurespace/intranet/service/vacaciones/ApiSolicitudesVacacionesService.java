package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;

import java.sql.Date;
import java.util.List;

public interface ApiSolicitudesVacacionesService {
    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacaciones (Integer pageNumber, Integer pageSize);

    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaEmpleado (Integer idCiaEmpleado,
                                                                                           Integer pageNumber,
                                                                                           Integer pageSize);

    ResponseEntity<VcSolicitudesVacaciones> getSolicitudesVacacionesByIdSolicitudVacaciones (Integer idSolicitudVacaciones);

    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByFechaAlta (String fechaAlta,
                                                                                       Integer pageNumber,
                                                                                       Integer pageSize);

    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaUsuarioAlta (Integer idCiaUsuarioAlta,
                                                                                              Integer pageNumber,
                                                                                              Integer pageSize);

    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByFechaModi (String fechaModi,
                                                                                       Integer pageNumber,
                                                                                       Integer pageSize);

    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaUsuarioModi (Integer idCiaUsuarioModi,
                                                                                              Integer pageNumber,
                                                                                              Integer pageSize);

    ResponseEntity<VcSolicitudesVacaciones> createSolicitudVacaciones (Integer idCiaEmpleado,
                                                                       Integer idEstadoVacaciones,
                                                                       String descripcion,
                                                                       Integer idCiaUsuarioAlta,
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
                                                      Integer idCiaUsuarioAlta,
                                                      Integer idCiaUsuarioModi,
                                                      Integer diasPasadoConsumidos,
                                                      Integer diasPresenteConsumidos,
                                                      Integer diasFuturoConsumidos,
                                                      Integer diasSobreEsfuerzoConsumidos,
                                                      Integer correoCodError);

    ResponseEntity<VcSolicitudesVacaciones> updateIdEstadoVacacionesSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                       Integer idEstadoVacaciones);

    ResponseEntity<VcSolicitudesVacaciones> updateIdCiaEmpleadoSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                         Integer idCiaEmpleado);

    ResponseEntity<VcSolicitudesVacaciones> updateDescripcionSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                    String descripcion);

    ResponseEntity<VcSolicitudesVacaciones> updateIdCiaUsuarioAltaSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                    Integer idCiaUsuarioAlta);

    ResponseEntity<VcSolicitudesVacaciones> updateIdCiaUsuarioModiSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                    Integer idCiaUsuarioModi);

    ResponseEntity<VcSolicitudesVacaciones> updateDiasPasadoConsumidosSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                         Integer diasPasadoConsumidos);

    ResponseEntity<VcSolicitudesVacaciones> updateDiasPresenteConsumidosSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                           Integer diasPresenteConsumidos);

    ResponseEntity<VcSolicitudesVacaciones> updateDiasFuturoConsumidosSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                           Integer diasFuturoConsumidos);

    ResponseEntity<VcSolicitudesVacaciones> updateDiasSobreEsfuerzoConsumidosSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                           Integer diasSobreEsfuerzoConsumidos);

    ResponseEntity<VcSolicitudesVacaciones> updateCorreoCodErrorSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                           Integer correoCodError);
}
