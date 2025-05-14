package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.dto.vacaciones.ApiSolicitudesVacacionesDTO;
import es.futurespace.intranet.dto.vacaciones.SolicitudesVacacionesDTO;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.vacaciones.ApiSolicitudesVacacionesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.List;
@Service
public class ApiSolicitudesVacacionesServiceImpl implements ApiSolicitudesVacacionesService {

    @Autowired
    ApiSolicitudesVacacionesRepository apiSolicitudesVacacionesRepository;

    /*
    Lanza una IntranetException en caso de no existir el idSolicitudVacaciones
    @param idSolicitudVacaciones
    @throws: IntrantetException con mensaje de error
    */
    private void throwIdSolicitudVacacionesException(Integer idSolicitudVacaciones) throws IntranetException {
        List<Integer> idsSolicitudesVacaciones = apiSolicitudesVacacionesRepository.getIdsSolicitudesVacaciones();
        if (!idsSolicitudesVacaciones.contains(idSolicitudVacaciones)) {
            throw new IntranetException("El idSolicitudVacaciones no existe");
        }
    }

    /*
    Lanza una IntranetException en caso de no existir el idCiaEmpleado
    @param idCiaEmpleado
    @param nombre: Sirve para personalizar el mensaje de error con el nombre del idCia que no existe
    @throws: IntrantetException con mensaje de error
    */
    private void throwIdCiaEmpleadoException(Integer idCiaEmpleado, String nombre) throws IntranetException {
        List<Integer> idsCiaEmpleado = apiSolicitudesVacacionesRepository.getIdsEmpleados();
        if (!idsCiaEmpleado.contains(idCiaEmpleado)) {
            throw new IntranetException("El " + nombre + " no existe");
        }
    }

    /*
    Lanza una IntranetException en caso de no existir el idEstadoVacaciones
    @param idEstadoVacaciones
    @throws: IntrantetException con mensaje de error
    */
    private void throwIdEstadoVacacionesException(Integer idEstadoVacaciones) throws IntranetException {
        List<Integer> idsEstadoVacaciones = apiSolicitudesVacacionesRepository.getIdsEstadoVacaciones();
        if (!idsEstadoVacaciones.contains(idEstadoVacaciones)) {
            throw new IntranetException("El idEstadoVacaciones no existe");
        }
    }

    /*
    Actualiza los diferentes campos de una solicitud de vacaciones y la guarda en la tabla VC_SOLICITUDES_VACACIONES
    @param idCiaEmpleado
    @param idEstadoVacaciones
    @param descripcion (OPCIONAL)
    @param idCiaUsuarioAlta
    @param idCiaUsuarioModi (OPCIONAL)
    @param diasPasadoConsumidos
    @param diasPresenteConsumidos
    @param diasFuturoConsumidos
    @param diasSobreEsfuerzoConsumidos
    @param correoCodError
    */
    private void setContenidoSolicitud(Integer idCiaEmpleado, Integer idEstadoVacaciones, String descripcion, Integer idCiaUsuarioAlta, Integer idCiaUsuarioModi, Integer diasPasadoConsumidos, Integer diasPresenteConsumidos, Integer diasFuturoConsumidos, Integer diasSobreEsfuerzoConsumidos, Integer correoCodError, VcSolicitudesVacaciones solicitud) {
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
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    */
    public ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacaciones(Integer pageNumber, Integer pageSize) {

        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesAll(pageable);
        if (solicitudes.getContent().isEmpty()) {
            return new ResponseEntity<>(solicitudes, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);


    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idCiaEmpleado
    @param idCiaEmpleado
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaEmpleado(Integer idCiaEmpleado,
                                                                                                 Integer pageNumber,
                                                                                                 Integer pageSize)
            throws IntranetException {
        throwIdCiaEmpleadoException(idCiaEmpleado, "idCiaEmpleado");
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdCiaEmpleado(idCiaEmpleado, pageable);
        if (solicitudes.getContent().isEmpty()) {
            return new ResponseEntity<>(solicitudes, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);


    }

    /*
    Busca una solicitud vacaciones por su id
    @param idSolicitudVacaciones
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<VcSolicitudesVacaciones> getSolicitudesVacacionesByIdSolicitudVacaciones(Integer idSolicitudVacaciones) throws IntranetException {
        throwIdSolicitudVacacionesException(idSolicitudVacaciones);
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
        return new ResponseEntity<>(solicitud, HttpStatus.OK);


    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con una fechaAlta
    @param fechaAlta
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByFechaAlta(String fechaAlta,
                                                                                             Integer pageNumber,
                                                                                             Integer pageSize) {

        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Date fechaAltaDate = java.sql.Date.valueOf(fechaAlta);
        Page<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByFechaAlta(fechaAltaDate, pageable);
        if (solicitudes.getContent().isEmpty()) {
            return new ResponseEntity<>(solicitudes, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);

    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idCiaUsuarioAlta
    @param idCiaUsuarioAlta
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaUsuarioAlta(Integer idCiaUsuarioAlta,
                                                                                                    Integer pageNumber,
                                                                                                    Integer pageSize) throws IntranetException {
        throwIdCiaEmpleadoException(idCiaUsuarioAlta, "idCiaUsuarioAlta");
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdCiaUsuarioAlta(idCiaUsuarioAlta, pageable);
        if (solicitudes.getContent().isEmpty()) {
            return new ResponseEntity<>(solicitudes, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);


    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con una fechaModi
    @param fechaModi
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByFechaModi(String fechaModi,
                                                                                             Integer pageNumber,
                                                                                             Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Date fechaModiDate = java.sql.Date.valueOf(fechaModi);
        Page<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByFechaModi(fechaModiDate, pageable);
        if (solicitudes.getContent().isEmpty()) {
            return new ResponseEntity<>(solicitudes, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);


    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con una idCiaUsuarioModi
    @param idCiaUsuarioModi
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaUsuarioModi(Integer idCiaUsuarioModi,
                                                                                                    Integer pageNumber,
                                                                                                    Integer pageSize) throws IntranetException {

        throwIdCiaEmpleadoException(idCiaUsuarioModi, "idCiaUsuarioModi");
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdCiaUsuarioModi(idCiaUsuarioModi, pageable);
        if (solicitudes.getContent().isEmpty()) {
            return new ResponseEntity<>(solicitudes, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);


    }

    /*
    Crea un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param solicitudDTO: DTo de la solicitud de vacaciones a crear
    @return: la solicitud creada
    @throws: IntrantetException con mensaje de error
    */

    public ResponseEntity<VcSolicitudesVacaciones> createSolicitudVacaciones(
            ApiSolicitudesVacacionesDTO solicitudDTO) throws IntranetException {
        VcSolicitudesVacaciones solicitud = new VcSolicitudesVacaciones();
        if (solicitudDTO.getIdCiaEmpleado() != null) {
            throwIdCiaEmpleadoException(solicitudDTO.getIdCiaEmpleado(), "idCiaEmpleado");
            solicitud.setIdCiaEmpleado(solicitudDTO.getIdCiaEmpleado());
        }
        if (solicitudDTO.getIdEstadoVacaciones() != null) {
            throwIdEstadoVacacionesException(solicitudDTO.getIdEstadoVacaciones());
            solicitud.setIdEstadoVacaciones(solicitudDTO.getIdEstadoVacaciones());
        }
        if (solicitudDTO.getDescripcion() != null) {
            solicitud.setDescripcion(solicitudDTO.getDescripcion());
        }
        if (solicitudDTO.getFechaAlta() != null) {
            solicitud.setFechaAlta(solicitudDTO.getFechaAlta());
        }
        if (solicitudDTO.getIdCiaUsuarioAlta() != null) {
            throwIdCiaEmpleadoException(solicitudDTO.getIdCiaUsuarioAlta(), "idCiaUsuarioAlta");
            solicitud.setIdCiaUsuarioAlta(solicitudDTO.getIdCiaUsuarioAlta());
        }
        if (solicitudDTO.getFechaModi() != null) {
            solicitud.setFechaModi(solicitudDTO.getFechaModi());
        }
        if (solicitudDTO.getIdCiaUsuarioModi() != null) {
            throwIdCiaEmpleadoException(solicitudDTO.getIdCiaUsuarioModi(), "idCiaUsuarioModi");
            solicitud.setIdCiaUsuarioModi(solicitudDTO.getIdCiaUsuarioModi());
        }
        if (solicitudDTO.getDiasPasadoConsumidos() != null) {
            solicitud.setDiasPasadoConsumidos(solicitudDTO.getDiasPasadoConsumidos());
        }
        if (solicitudDTO.getDiasPresenteConsumidos() != null) {
            solicitud.setDiasPresenteConsumidos(solicitudDTO.getDiasPresenteConsumidos());
        }
        if (solicitudDTO.getDiasFuturoConsumidos() != null) {
            solicitud.setDiasFuturoConsumidos(solicitudDTO.getDiasFuturoConsumidos());
        }
        if (solicitudDTO.getDiasSobreEsfuerzoConsumidos() != null) {
            solicitud.setDiasSobreEsfuerzoConsumidos(solicitudDTO.getDiasSobreEsfuerzoConsumidos());
        }
        if (solicitudDTO.getCorreoCodError() != null) {
            solicitud.setCorreoCodError(solicitudDTO.getCorreoCodError());
        }

        apiSolicitudesVacacionesRepository.save(solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.CREATED);
    }
//

    /*
    Actualiza un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param idSolicitudVacaciones
    @param solicitudDTO: DTO de la solicitud de vacaciones a actualizar
    @return: la solicitud actualizada
    @throws: IntrantetException con mensaje de error
    */

    public ResponseEntity<VcSolicitudesVacaciones> updateSolicitudVacaciones(Integer idSolicitudVacaciones,
                                                                             ApiSolicitudesVacacionesDTO solicitudDTO) throws IntranetException {
        throwIdSolicitudVacacionesException(idSolicitudVacaciones);
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);

        if (solicitudDTO.getIdCiaEmpleado() != null) {
            throwIdCiaEmpleadoException(solicitudDTO.getIdCiaEmpleado(), "idCiaEmpleado");
            solicitud.setIdCiaEmpleado(solicitudDTO.getIdCiaEmpleado());
        }
        if (solicitudDTO.getIdEstadoVacaciones() != null) {
            throwIdEstadoVacacionesException(solicitudDTO.getIdEstadoVacaciones());
            solicitud.setIdEstadoVacaciones(solicitudDTO.getIdEstadoVacaciones());
        }
        if (solicitudDTO.getDescripcion() != null) {
            solicitud.setDescripcion(solicitudDTO.getDescripcion());
        }
        if (solicitudDTO.getFechaAlta() != null) {
            solicitud.setFechaAlta(solicitudDTO.getFechaAlta());
        }
        if (solicitudDTO.getIdCiaUsuarioAlta() != null) {
            throwIdCiaEmpleadoException(solicitudDTO.getIdCiaUsuarioAlta(), "idCiaUsuarioAlta");
            solicitud.setIdCiaUsuarioAlta(solicitudDTO.getIdCiaUsuarioAlta());
        }
        if (solicitudDTO.getFechaModi() != null) {
            solicitud.setFechaModi(solicitudDTO.getFechaModi());
        }
        if (solicitudDTO.getIdCiaUsuarioModi() != null) {
            throwIdCiaEmpleadoException(solicitudDTO.getIdCiaUsuarioModi(), "idCiaUsuarioModi");
            solicitud.setIdCiaUsuarioModi(solicitudDTO.getIdCiaUsuarioModi());
        }
        if (solicitudDTO.getDiasPasadoConsumidos() != null) {
            solicitud.setDiasPasadoConsumidos(solicitudDTO.getDiasPasadoConsumidos());
        }
        if (solicitudDTO.getDiasPresenteConsumidos() != null) {
            solicitud.setDiasPresenteConsumidos(solicitudDTO.getDiasPresenteConsumidos());
        }
        if (solicitudDTO.getDiasFuturoConsumidos() != null) {
            solicitud.setDiasFuturoConsumidos(solicitudDTO.getDiasFuturoConsumidos());
        }
        if (solicitudDTO.getDiasSobreEsfuerzoConsumidos() != null) {
            solicitud.setDiasSobreEsfuerzoConsumidos(solicitudDTO.getDiasSobreEsfuerzoConsumidos());
        }
        if (solicitudDTO.getCorreoCodError() != null) {
            solicitud.setCorreoCodError(solicitudDTO.getCorreoCodError());
        }

        apiSolicitudesVacacionesRepository.save(solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.OK);


    }

}