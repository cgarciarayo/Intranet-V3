package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.dto.vacaciones.ApiSolicitudesVacacionesDTO;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;

import java.sql.Date;
import java.util.List;

public interface ApiSolicitudesVacacionesService {
    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacaciones(Integer pageNumber, Integer pageSize);

    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaEmpleado(Integer idCiaEmpleado,
                                                                                          Integer pageNumber,
                                                                                          Integer pageSize)
            throws IntranetException;

    ResponseEntity<VcSolicitudesVacaciones> getSolicitudesVacacionesByIdSolicitudVacaciones(Integer idSolicitudVacaciones) throws IntranetException;

    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByFechaAlta(String fechaAlta,
                                                                                      Integer pageNumber,
                                                                                      Integer pageSize);

    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaUsuarioAlta(Integer idCiaUsuarioAlta,
                                                                                             Integer pageNumber,
                                                                                             Integer pageSize) throws IntranetException;

    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByFechaModi(String fechaModi,
                                                                                      Integer pageNumber,
                                                                                      Integer pageSize);

    ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaUsuarioModi(Integer idCiaUsuarioModi,
                                                                                             Integer pageNumber,
                                                                                             Integer pageSize) throws IntranetException;

    ResponseEntity<VcSolicitudesVacaciones> createSolicitudVacaciones(ApiSolicitudesVacacionesDTO solicitudDTO) throws IntranetException;

    ResponseEntity<VcSolicitudesVacaciones> updateSolicitudVacaciones(Integer idSolicitudVacaciones,
                                                                      ApiSolicitudesVacacionesDTO solicitudDTO) throws IntranetException;

    ResponseEntity<List<VcSolicitudesVacaciones>> updateSolicitudVacacionesByIdCiaEmpleadoAndFechaModi(Integer idCiaEmpleado,
                                                                      String fechaModi,
                                                                      ApiSolicitudesVacacionesDTO solicitudDTO) throws IntranetException;

}
