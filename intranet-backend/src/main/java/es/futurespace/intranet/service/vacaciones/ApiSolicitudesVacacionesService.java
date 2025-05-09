package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;

import java.sql.Date;
import java.util.List;

public interface ApiSolicitudesVacacionesService {
    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacaciones (Integer pageNumber, Integer pageSize);

    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaEmpleado (Integer idCiaEmpleado,
                                                                                           Integer pageNumber,
                                                                                           Integer pageSize)
                                                                                            throws IntranetException;

    ResponseEntity<VcSolicitudesVacaciones> getSolicitudesVacacionesByIdSolicitudVacaciones (Integer idSolicitudVacaciones) throws IntranetException;

    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByFechaAlta (String fechaAlta,
                                                                                       Integer pageNumber,
                                                                                       Integer pageSize);

    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaUsuarioAlta (Integer idCiaUsuarioAlta,
                                                                                              Integer pageNumber,
                                                                                              Integer pageSize) throws IntranetException;

    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByFechaModi (String fechaModi,
                                                                                       Integer pageNumber,
                                                                                       Integer pageSize);

    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaUsuarioModi (Integer idCiaUsuarioModi,
                                                                                              Integer pageNumber,
                                                                                              Integer pageSize) throws IntranetException;

    ResponseEntity<VcSolicitudesVacaciones> createSolicitudVacaciones (Integer idCiaEmpleado,
                                                                       Integer idEstadoVacaciones,
                                                                       String descripcion,
                                                                       Integer idCiaUsuarioAlta,
                                                                       Integer idCiaUsuarioModi,
                                                                       Integer diasPasadoConsumidos,
                                                                       Integer diasPresenteConsumidos,
                                                                       Integer diasFuturoConsumidos,
                                                                       Integer diasSobreEsfuerzoConsumidos,
                                                                       Integer correoCodError) throws IntranetException;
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
                                                      Integer correoCodError) throws IntranetException;

    ResponseEntity<VcSolicitudesVacaciones> updateIdEstadoVacacionesSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                       Integer idEstadoVacaciones) throws IntranetException;

    ResponseEntity<VcSolicitudesVacaciones> updateIdCiaEmpleadoSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                         Integer idCiaEmpleado) throws IntranetException;

    ResponseEntity<VcSolicitudesVacaciones> updateDescripcionSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                    String descripcion);

    ResponseEntity<VcSolicitudesVacaciones> updateIdCiaUsuarioAltaSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                    Integer idCiaUsuarioAlta) throws IntranetException;

    ResponseEntity<VcSolicitudesVacaciones> updateIdCiaUsuarioModiSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                    Integer idCiaUsuarioModi) throws IntranetException;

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
