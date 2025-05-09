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
        if (!idsCiaEmpleado.contains(idCiaEmpleado)){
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
        if (!idsEstadoVacaciones.contains(idEstadoVacaciones)){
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
    public ResponseEntity<Page<VcSolicitudesVacaciones>> getSolicitudesVacaciones (Integer pageNumber, Integer pageSize) {

        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<VcSolicitudesVacaciones> solicitudes = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesAll(pageable);
        if (solicitudes.getContent().isEmpty()){
            return new ResponseEntity<>(solicitudes,HttpStatus.NO_CONTENT);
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

    /*
    Busca todos una solicitud vacaciones por su id
    @param idSolicitudVacaciones
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<VcSolicitudesVacaciones> getSolicitudesVacacionesByIdSolicitudVacaciones (Integer idSolicitudVacaciones) throws IntranetException {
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

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idCiaUsuarioAlta
    @param idCiaUsuarioAlta
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @throws: IntrantetException con mensaje de error
    */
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

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con una fechaModi
    @param fechaModi
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @throws: IntrantetException con mensaje de error
    */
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

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con una idCiaUsuarioModi
    @param idCiaUsuarioModi
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @throws: IntrantetException con mensaje de error
    */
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


    /*
    Actualiza un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param idSolicitudVacaciones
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
    Si se especifica solo un parametro opcional, actualiza ese parametro
    Para actualizar mas de un parametro se deben especificar todos los parametros
    @return: la solicitud actualizada
    @throws: IntrantetException con mensaje de error
    */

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

    /*
    Actualiza el idEstadoVacaciones de un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param idSolicitudVacaciones
    @param idEstadoVacaciones
    @return: la solicitud actualizada
    @throws: IntrantetException con mensaje de error
    */

    public ResponseEntity<VcSolicitudesVacaciones> updateIdEstadoVacacionesSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                         Integer idEstadoVacaciones) throws IntranetException {
        throwIdSolicitudVacacionesException(idSolicitudVacaciones);
        throwIdEstadoVacacionesException(idEstadoVacaciones);
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
        solicitud.setIdEstadoVacaciones(idEstadoVacaciones);
        apiSolicitudesVacacionesRepository.save(solicitud);
        return new ResponseEntity<>(solicitud, HttpStatus.OK);



        
    }

    /*
    Actualiza el idCiaEmpleado de un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param idSolicitudVacaciones
    @param idCiaEmpleado
    @return: la solicitud actualizada
    @throws: IntrantetException con mensaje de error
    */

    public ResponseEntity<VcSolicitudesVacaciones> updateIdCiaEmpleadoSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                    Integer idCiaEmpleado) throws IntranetException {

        throwIdSolicitudVacacionesException(idSolicitudVacaciones);
        throwIdCiaEmpleadoException(idCiaEmpleado, "idCiaEmpleado");
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
        solicitud.setIdCiaEmpleado(idCiaEmpleado);
        apiSolicitudesVacacionesRepository.save(solicitud);
        return new ResponseEntity<>(solicitud, HttpStatus.OK);


    }

    /*
    Actualiza la descripcion de un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param idSolicitudVacaciones
    @param descripcion
    @return: la solicitud actualizada
    @throws: IntrantetException con mensaje de error
    */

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

    /*
    Actualiza el idCiaUsuarioAlta de un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param idSolicitudVacaciones
    @param idCiaUsuarioAlta
    @return: la solicitud actualizada
    @throws: IntrantetException con mensaje de error
    */

    public ResponseEntity<VcSolicitudesVacaciones> updateIdCiaUsuarioAltaSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                       Integer idCiaUsuarioAlta) throws IntranetException {

        throwIdSolicitudVacacionesException(idSolicitudVacaciones);
        throwIdCiaEmpleadoException(idCiaUsuarioAlta, "idCiaUsuarioAlta");
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
        solicitud.setIdCiaUsuarioAlta(idCiaUsuarioAlta);
        apiSolicitudesVacacionesRepository.save(solicitud);
        return new ResponseEntity<>(solicitud, HttpStatus.OK);


    }

    /*
    Actualiza el idCiaUsuarioModi de un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param idSolicitudVacaciones
    @param idCiaUsuarioModi
    @return: la solicitud actualizada
    @throws: IntrantetException con mensaje de error
    */

    public ResponseEntity<VcSolicitudesVacaciones> updateIdCiaUsuarioModiSolicitudVacaciones (Integer idSolicitudVacaciones,
                                                                                       Integer idCiaUsuarioModi) throws IntranetException {

        throwIdSolicitudVacacionesException(idSolicitudVacaciones);
        throwIdCiaEmpleadoException(idCiaUsuarioModi, "idCiaUsuarioModi");
        VcSolicitudesVacaciones solicitud = apiSolicitudesVacacionesRepository.getVcSolicitudesVacacionesByIdSolicitudVacaciones(idSolicitudVacaciones);
        solicitud.setIdCiaUsuarioModi(idCiaUsuarioModi);
        apiSolicitudesVacacionesRepository.save(solicitud);
        return new ResponseEntity<>(solicitud, HttpStatus.OK);

    }

    /*
    Actualiza el diasPasadoConsumidos de un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param idSolicitudVacaciones
    @param diasPasadoConsumidos
    @return: la solicitud actualizada
    @throws: IntrantetException con mensaje de error
    */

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

    /*
    Actualiza el diasPresenteConsumidos de un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param idSolicitudVacaciones
    @param diasPresenteConsumidos
    @return: la solicitud actualizada
    @throws: IntrantetException con mensaje de error
    */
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

    /*
    Actualiza el diasFuturoConsumidos de un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param idSolicitudVacaciones
    @param diasFuturoConsumidos
    @return: la solicitud actualizada
    @throws: IntrantetException con mensaje de error
    */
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

    /*
    Actualiza el diasSobreEsfuerzoConsumidos de un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param idSolicitudVacaciones
    @param diasSobreEsfuerzoConsumidos
    @return: la solicitud actualizada
    @throws: IntrantetException con mensaje de error
    */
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

    /*
    Actualiza el correoCodError de un registro en la tabla VC_SOLICITUDES_VACACIONES
    @param idSolicitudVacaciones
    @param correoCodError
    @return: la solicitud actualizada
    @throws: IntrantetException con mensaje de error
    */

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
