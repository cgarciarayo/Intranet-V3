package es.futurespace.intranet.service.vacaciones;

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
public class ApiSolicitudesVacacionesServiceImpl implements ApiSolicitudesVacacionesService{

    @Autowired
    ApiSolicitudesVacacionesRepository apiSolicitudesVacacionesRepository;

    private void throwIdSolicitudVacacionesException(Integer idSolicitudVacaciones) throws IntranetException {
        List<Integer> idsSolicitudesVacaciones = apiSolicitudesVacacionesRepository.getIdsSolicitudesVacaciones();
        if (!idsSolicitudesVacaciones.contains(idSolicitudVacaciones)) {
            throw new IntranetException("El idSolicitudVacaciones no existe");
        }
    }

    private void throwIdCiaEmpleadoException(Integer idCiaEmpleado, String nombre) throws IntranetException {
        List<Integer> idsCiaEmpleado = apiSolicitudesVacacionesRepository.getIdsEmpleados();
        if (!idsCiaEmpleado.contains(idCiaEmpleado)){
            throw new IntranetException("El " + nombre + " no existe");
        }
    }

    private void throwIdEstadoVacacionesException(Integer idEstadoVacaciones) throws IntranetException {
        List<Integer> idsEstadoVacaciones = apiSolicitudesVacacionesRepository.getIdsEstadoVacaciones();
        if (!idsEstadoVacaciones.contains(idEstadoVacaciones)){
            throw new IntranetException("El idEstadoVacaciones no existe");
        }
    }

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

    public ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacaciones (Integer pageNumber, Integer pageSize) {

        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesAll(pageable);
        if (solicitudes.getContent().isEmpty()){
            return new ResponseEntity<>(solicitudes,HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);


    }

    public ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaEmpleado (Integer idCiaEmpleado,
                                                                                                  Integer pageNumber,
                                                                                                  Integer pageSize)
    throws IntranetException {
        throwIdCiaEmpleadoException(idCiaEmpleado, "idCiaEmpleado");
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdCiaEmpleado(idCiaEmpleado,pageable);
        if (solicitudes.getContent().isEmpty()){
            return new ResponseEntity<>(solicitudes,HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);



    }

    public ResponseEntity<VcSolicitudesVacaciones> getSolicitudesVacacionesByIdSolicitudVacaciones (Integer idSolicitudVacaciones) throws IntranetException {
        throwIdSolicitudVacacionesException(idSolicitudVacaciones);
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
        return new ResponseEntity<>(solicitud, HttpStatus.OK);


    }

    public ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByFechaAlta (String fechaAlta,
                                                                                              Integer pageNumber,
                                                                                              Integer pageSize){

        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Date fechaAltaDate = java.sql.Date.valueOf(fechaAlta);
        Page<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByFechaAlta(fechaAltaDate,pageable);
        if (solicitudes.getContent().isEmpty()){
            return new ResponseEntity<>(solicitudes,HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);

    }

    public ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaUsuarioAlta (Integer idCiaUsuarioAlta,
                                                                                                     Integer pageNumber,
                                                                                                     Integer pageSize) throws IntranetException {
        throwIdCiaEmpleadoException(idCiaUsuarioAlta, "idCiaUsuarioAlta");
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdCiaUsuarioAlta(idCiaUsuarioAlta,pageable);
        if (solicitudes.getContent().isEmpty()){
            return new ResponseEntity<>(solicitudes,HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);


    }

    public ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByFechaModi (String fechaModi,
                                                                                              Integer pageNumber,
                                                                                              Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Date fechaModiDate = java.sql.Date.valueOf(fechaModi);
        Page<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByFechaModi(fechaModiDate,pageable);
        if (solicitudes.getContent().isEmpty()){
            return new ResponseEntity<>(solicitudes,HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);


    }

    public ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacacionesByIdCiaUsuarioModi (Integer idCiaUsuarioModi,
                                                                                                     Integer pageNumber,
                                                                                                     Integer pageSize) throws IntranetException {

        throwIdCiaEmpleadoException(idCiaUsuarioModi, "idCiaUsuarioModi");
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdCiaUsuarioModi(idCiaUsuarioModi,pageable);
        if (solicitudes.getContent().isEmpty()){
            return new ResponseEntity<>(solicitudes,HttpStatus.NO_CONTENT);
        }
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
                                                                              Integer correoCodError) throws IntranetException {

        throwIdCiaEmpleadoException(idCiaEmpleado,"idCiaEmpleado");
        throwIdCiaEmpleadoException(idCiaUsuarioAlta,"idCiaUsuarioAlta");
        throwIdCiaEmpleadoException(idCiaUsuarioModi,"idCiaUsuarioModi");
        throwIdEstadoVacacionesException(idEstadoVacaciones);

        VcSolicitudesVacaciones solicitud = new VcSolicitudesVacaciones();
        setContenidoSolicitud(idCiaEmpleado, idEstadoVacaciones, descripcion, idCiaUsuarioAlta, idCiaUsuarioModi, diasPasadoConsumidos, diasPresenteConsumidos, diasFuturoConsumidos, diasSobreEsfuerzoConsumidos, correoCodError, solicitud);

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
                                                             Integer correoCodError) throws IntranetException {

        throwIdCiaEmpleadoException(idCiaEmpleado,"idCiaEmpleado");
        throwIdCiaEmpleadoException(idCiaUsuarioAlta,"idCiaUsuarioAlta");
        throwIdCiaEmpleadoException(idCiaUsuarioModi,"idCiaUsuarioModi");
        throwIdEstadoVacacionesException(idEstadoVacaciones);
        throwIdSolicitudVacacionesException(idSolicitudVacaciones);

        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);

        setContenidoSolicitud(idCiaEmpleado, idEstadoVacaciones, descripcion, idCiaUsuarioAlta, idCiaUsuarioModi, diasPasadoConsumidos, diasPresenteConsumidos, diasFuturoConsumidos, diasSobreEsfuerzoConsumidos, correoCodError, solicitud);

        return new ResponseEntity<>(solicitud, HttpStatus.OK);


    }

    public ResponseEntity<VcSolicitudesVacaciones> updateIdEstadoVacacionesSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                         Integer idEstadoVacaciones) throws IntranetException {
        throwIdSolicitudVacacionesException(idSolicitudVacaciones);
        throwIdEstadoVacacionesException(idEstadoVacaciones);
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
        solicitud.setIdEstadoVacaciones(idEstadoVacaciones);
        apiSolicitudesVacacionesRepository.save(solicitud);
        return new ResponseEntity<>(solicitud, HttpStatus.OK);



        
    }

    public ResponseEntity<VcSolicitudesVacaciones> updateIdCiaEmpleadoSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                    Integer idCiaEmpleado) throws IntranetException {

        throwIdSolicitudVacacionesException(idSolicitudVacaciones);
        throwIdCiaEmpleadoException(idCiaEmpleado, "idCiaEmpleado");
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
        solicitud.setIdCiaEmpleado(idCiaEmpleado);
        apiSolicitudesVacacionesRepository.save(solicitud);
        return new ResponseEntity<>(solicitud, HttpStatus.OK);


    }

    public ResponseEntity<VcSolicitudesVacaciones> updateDescripcionSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                  String descripcion){
        try {
            VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
            solicitud.setDescripcion(descripcion);
            apiSolicitudesVacacionesRepository.save(solicitud);
            return new ResponseEntity<>(solicitud, HttpStatus.OK);
        }
        catch(Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

    }

    public ResponseEntity<VcSolicitudesVacaciones> updateIdCiaUsuarioAltaSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                       Integer idCiaUsuarioAlta) throws IntranetException {

        throwIdSolicitudVacacionesException(idSolicitudVacaciones);
        throwIdCiaEmpleadoException(idCiaUsuarioAlta, "idCiaUsuarioAlta");
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
        solicitud.setIdCiaUsuarioAlta(idCiaUsuarioAlta);
        apiSolicitudesVacacionesRepository.save(solicitud);
        return new ResponseEntity<>(solicitud, HttpStatus.OK);


    }


    public ResponseEntity<VcSolicitudesVacaciones> updateIdCiaUsuarioModiSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                       Integer idCiaUsuarioModi) throws IntranetException {

        throwIdSolicitudVacacionesException(idSolicitudVacaciones);
        throwIdCiaEmpleadoException(idCiaUsuarioModi, "idCiaUsuarioModi");
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
        solicitud.setIdCiaUsuarioModi(idCiaUsuarioModi);
        apiSolicitudesVacacionesRepository.save(solicitud);
        return new ResponseEntity<>(solicitud, HttpStatus.OK);

    }

    public ResponseEntity<VcSolicitudesVacaciones> updateDiasPasadoConsumidosSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                           Integer diasPasadoConsumidos){
        try {
            VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
            solicitud.setDiasPasadoConsumidos(diasPasadoConsumidos);
            apiSolicitudesVacacionesRepository.save(solicitud);
            return new ResponseEntity<>(solicitud, HttpStatus.OK);
        }
        catch(Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

    }

    public ResponseEntity<VcSolicitudesVacaciones> updateDiasPresenteConsumidosSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                             Integer diasPresenteConsumidos){
        try {
            VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
            solicitud.setDiasPresenteConsumidos(diasPresenteConsumidos);
            apiSolicitudesVacacionesRepository.save(solicitud);
            return new ResponseEntity<>(solicitud, HttpStatus.OK);
        }
        catch(Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }


    }

    public ResponseEntity<VcSolicitudesVacaciones> updateDiasFuturoConsumidosSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                           Integer diasFuturoConsumidos){
        try {
            VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
            solicitud.setDiasFuturoConsumidos(diasFuturoConsumidos);
            apiSolicitudesVacacionesRepository.save(solicitud);
            return new ResponseEntity<>(solicitud, HttpStatus.OK);
        }
        catch(Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

    }

    public ResponseEntity<VcSolicitudesVacaciones> updateDiasSobreEsfuerzoConsumidosSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                                  Integer diasSobreEsfuerzoConsumidos){
        try {
            VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
            solicitud.setDiasSobreEsfuerzoConsumidos(diasSobreEsfuerzoConsumidos);
            apiSolicitudesVacacionesRepository.save(solicitud);
            return new ResponseEntity<>(solicitud, HttpStatus.OK);
        }
        catch(Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

    }

    public ResponseEntity<VcSolicitudesVacaciones> updateCorreoCodErrorSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                     Integer correoCodError){
        try {
            VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
            solicitud.setCorreoCodError(correoCodError);
            apiSolicitudesVacacionesRepository.save(solicitud);
            return new ResponseEntity<>(solicitud, HttpStatus.OK);
        }
        catch(Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

    }
}
