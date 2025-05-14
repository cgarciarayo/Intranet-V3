package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.ApiPrPoyectosDTO;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.proyectos.ApiProyectosRepository;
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
public class ApiProyectosServiceImpl implements ApiProyectosService {

    @Autowired
    ApiProyectosRepository apiProyectosRepository;

    /*
    Lanza una IntranetException en caso de no existir el idCiaEmpleado
    @param idCiaEmpleado
    @param nombre: Sirve para personalizar el mensaje de error con el nombre del idCia que no existe
    @throws: IntrantetException con mensaje de error
    */
    private void throwIdCiaEmpleadoException(Integer idCiaEmpleado, String nombre) throws IntranetException {
        List<Integer> idsCiaEmpleado = apiProyectosRepository.getIdsEmpleados();
        if (!idsCiaEmpleado.contains(idCiaEmpleado)){
            throw new IntranetException("El " + nombre + " no existe");
        }
    }

    /*
    Lanza una IntranetException en caso de no existir el idProyecto
    @param idProyecto
    @param nombre: Sirve para personalizar el mensaje de error con el nombre del idProyecto que no existe
    @throws: IntrantetException con mensaje de error
    */
    private void throwIdProyectoException(Integer idProyecto, String nombre) throws IntranetException {
        List<Integer> idsProyecto = apiProyectosRepository.getIdsProyectos();
        if (!idsProyecto.contains(idProyecto)){
            throw new IntranetException("El " + nombre + " no existe");
        }
    }

    /*
    Lanza una IntranetException en caso de no existir el idUnidadEjecucion
    @param idUnidadEjecucion
    @param nombre: Sirve para personalizar el mensaje de error con el nombre del idUnidadEjecucion que no existe
    @throws: IntrantetException con mensaje de error
    */
    private void throwIdUnidadEjecucionException(Integer idUnidadEjecucion) throws IntranetException {
        List<Integer> idsUnidadesEjecucion = apiProyectosRepository.getIdsUnidadesEjecucion();
        if (!idsUnidadesEjecucion.contains(idUnidadEjecucion)){
            throw new IntranetException("La unidad de ejecucion no existe");
        }
    }

    /*
    Lanza una IntranetException en caso de no existir el idLineasNegocio
    @param idLineasNegocio
    @param nombre: Sirve para personalizar el mensaje de error con el nombre del idLineasNegocio que no existe
    @throws: IntrantetException con mensaje de error
    */
    private void throwIdLineasNegocioException(Integer idLineasNegocio) throws IntranetException {
        List<Integer> idsLineasNegocio = apiProyectosRepository.getIdsLineasNegocio();
        if (!idsLineasNegocio.contains(idLineasNegocio)){
            throw new IntranetException("La linea de negocio no existe");
        }
    }

    /*
    Lanza una IntranetException en caso de no existir el idEstadoProyecto
    @param idEstadoProyecto
    @param nombre: Sirve para personalizar el mensaje de error con el nombre del idEstadoProyecto que no existe
    @throws: IntrantetException con mensaje de error
    */
    private void throwIdEstadoProyectoException(Integer idEstadoProyecto) throws IntranetException {
        List<Integer> idsEstadosProyecto = apiProyectosRepository.getIdsEstadosProyecto();
        if (!idsEstadosProyecto.contains(idEstadoProyecto)){
            throw new IntranetException("El estado proyecto no existe");
        }
    }

    /*
    Lanza una IntranetException en caso de no existir el idTipoProyecto
    @param idTipoProyecto
    @param nombre: Sirve para personalizar el mensaje de error con el nombre del idTipoProyecto que no existe
    @throws: IntrantetException con mensaje de error
    */
    private void throwIdTipoProyectoException(Integer idTipoProyecto) throws IntranetException {
        List<Integer> idsTiposProyecto = apiProyectosRepository.getIdsTiposProyecto();
        if (!idsTiposProyecto.contains(idTipoProyecto)){
            throw new IntranetException("El tipo proyecto no existe");
        }
    }

    /*
    Lanza una IntranetException en caso de no existir el idTipoDesarrollo
    @param idTipoDesarrollo
    @param nombre: Sirve para personalizar el mensaje de error con el nombre del idTipoDesarrollo que no existe
    @throws: IntrantetException con mensaje de error
    */
    private void throwIdTipoDesarrolloException(Integer idTipoDesarrollo) throws IntranetException {
        List<Integer> idsTiposDesarrollo = apiProyectosRepository.getIdsTiposDesarrollo();
        if (!idsTiposDesarrollo.contains(idTipoDesarrollo)){
            throw new IntranetException("El tipo desarrollo no existe");
        }
    }

    /*
    Lanza una IntranetException en caso de no existir el idCliente
    @param idCliente
    @param nombre: Sirve para personalizar el mensaje de error con el nombre del idCliente que no existe
    @throws: IntrantetException con mensaje de error
    */
    private void throwIdClienteException(Integer idCliente) throws IntranetException {
        List<Integer> idsClientes = apiProyectosRepository.getIdsClientes();
        if (!idsClientes.contains(idCliente)){
            throw new IntranetException("El cliente no existe");
        }
    }

    /*
    Lanza una IntranetException en caso de no existir el idTipoGestorDocumental
    @param idTipoGestorDocumental
    @param nombre: Sirve para personalizar el mensaje de error con el nombre del idTipoGestorDocumental que no existe
    @throws: IntrantetException con mensaje de error
    */
    private void throwIdTipoGestorDocumentalException(Integer idTipoGestorDocumental) throws IntranetException {
        List<Integer> idsTiposGestorDocumental = apiProyectosRepository.getIdsTiposGestorDocumental();
        if (!idsTiposGestorDocumental.contains(idTipoGestorDocumental)){
            throw new IntranetException("El tipo gestor documental no existe");
        }
    }

    /*
    Lanza una IntranetException en caso de no existir el idCompania
    @param idCompania
    @param nombre: Sirve para personalizar el mensaje de error con el nombre del idCompania que no existe
    @throws: IntrantetException con mensaje de error
    */
    private void throwIdCompaniaException(Integer idCompania) throws IntranetException {
        List<Integer> idsCompania = apiProyectosRepository.getIdsCompania();
        if (!idsCompania.contains(idCompania)){
            throw new IntranetException("El idCompania no existe");
        }
    }
    

    /*
    Hace set de todos los campos de un registro en la tabla PR_PROYECTOS y los guarda
    @param proyectoDTO: DTO con los datos a actualizar
    @param proyecto: proyecto a actualizar
    */


    private void setContenidoProyecto(ApiPrPoyectosDTO proyectoDTO, PrProyectos proyecto) throws IntranetException {
        if (proyectoDTO.getNombre() != null) {
            proyecto.setNombre(proyectoDTO.getNombre());
        }
        if (proyectoDTO.getIdProyectoPadre() != null) {
            throwIdProyectoException(proyectoDTO.getIdProyectoPadre(), "idProyectoPadre");
            proyecto.setIdProyectoPadre(proyectoDTO.getIdProyectoPadre());
        }
        if (proyectoDTO.getIdUnidadEjecucion() != null) {
            throwIdUnidadEjecucionException(proyectoDTO.getIdUnidadEjecucion());
            proyecto.setIdUnidadEjecucion(proyectoDTO.getIdUnidadEjecucion());
        }
        if (proyectoDTO.getIdLineasNegocio() != null) {
            throwIdLineasNegocioException(proyectoDTO.getIdLineasNegocio());
            proyecto.setIdLineasNegocio(proyectoDTO.getIdLineasNegocio());
        }
        if (proyectoDTO.getFechaInicio() != null) {
            proyecto.setFechaInicio(proyectoDTO.getFechaInicio());
        }
        if (proyectoDTO.getFechaFin() != null) {
            proyecto.setFechaFin(proyectoDTO.getFechaFin());
        }
        if (proyectoDTO.getFechaGarantia() != null) {
            proyecto.setFechaGarantia(proyectoDTO.getFechaGarantia());
        }
        if (proyectoDTO.getIdCiaRT() != null) {
            throwIdCiaEmpleadoException(proyectoDTO.getIdCiaRT(), "idCiaRT");
            proyecto.setIdCiaRT(proyectoDTO.getIdCiaRT());
        }
        if (proyectoDTO.getIdCiaSegundoRT() != null) {
            throwIdCiaEmpleadoException(proyectoDTO.getIdCiaSegundoRT(), "idCiaSegundoRT");
            proyecto.setIdCiaSegundoRT(proyectoDTO.getIdCiaSegundoRT());
        }
        if (proyectoDTO.getIdCiaRC() != null) {
            throwIdCiaEmpleadoException(proyectoDTO.getIdCiaRC(), "idCiaRC");
            proyecto.setIdCiaRC(proyectoDTO.getIdCiaRC());
        }
        if (proyectoDTO.getIdEstadoProyecto() != null) {
            throwIdEstadoProyectoException(proyectoDTO.getIdEstadoProyecto());
            proyecto.setIdEstadoProyecto(proyectoDTO.getIdEstadoProyecto());
        }
        if (proyectoDTO.getIdTipoProyecto() != null) {
            throwIdTipoProyectoException(proyectoDTO.getIdTipoProyecto());
            proyecto.setIdTipoProyecto(proyectoDTO.getIdTipoProyecto());
        }
        if (proyectoDTO.getIdTipoDesarrollo() != null) {
            throwIdTipoDesarrolloException(proyectoDTO.getIdTipoDesarrollo());
            proyecto.setIdTipoDesarrollo(proyectoDTO.getIdTipoDesarrollo());
        }
        if (proyectoDTO.getIdCliente() != null) {
            throwIdClienteException(proyectoDTO.getIdCliente());
            proyecto.setIdCliente(proyectoDTO.getIdCliente());
        }
        if (proyectoDTO.getLugar() != null) {
            proyecto.setLugar(proyectoDTO.getLugar());
        }
        if (proyectoDTO.getIdTipoGestorDocumental() != null) {
            throwIdTipoGestorDocumentalException(proyectoDTO.getIdTipoGestorDocumental());
            proyecto.setIdTipoGestorDocumental(proyectoDTO.getIdTipoGestorDocumental());
        }
        if (proyectoDTO.getObservaciones() != null) {
            proyecto.setObservaciones(proyectoDTO.getObservaciones());
        }
        if (proyectoDTO.getFechaAlta() != null) {
            proyecto.setFechaAlta(proyectoDTO.getFechaAlta());
        }
        if (proyectoDTO.getIdCiaUsuarioAlta() != null) {
            throwIdCiaEmpleadoException(proyectoDTO.getIdCiaUsuarioAlta(), "idCiaUsuarioAlta");
            proyecto.setIdCiaUsuarioAlta(proyectoDTO.getIdCiaUsuarioAlta());
        }
        if (proyectoDTO.getFechaModi() != null) {
            proyecto.setFechaModi(proyectoDTO.getFechaModi());
        }
        if (proyectoDTO.getIdCiaUsuarioModi() != null) {
            throwIdCiaEmpleadoException(proyectoDTO.getIdCiaUsuarioModi(), "idCiaUsuarioModi");
            proyecto.setIdCiaUsuarioModi(proyectoDTO.getIdCiaUsuarioModi());
        }
        if (proyectoDTO.getIdCompania() != null) {
            throwIdCompaniaException(proyectoDTO.getIdCompania());
            proyecto.setIdCompania(proyectoDTO.getIdCompania());
        }
        if (proyectoDTO.getFechaArranqueProyecto() != null) {
            proyecto.setFechaArranqueProyecto(proyectoDTO.getFechaArranqueProyecto());
        }
        if (proyectoDTO.getFechaBaja() != null) {
            proyecto.setFechaBaja(proyectoDTO.getFechaBaja());
        }
        apiProyectosRepository.save(proyecto);
    }


    /*
    Busca todos los registros de la tabla PR_PROYECTOS
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    */
    public ResponseEntity<Page<PrProyectos>> getProyectos(Integer pageNumber, Integer pageSize) {

        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectos(pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca un proyecto por su id
    @param idProyecto
    @return registro de PrProyecto con su id
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<PrProyectos> getProyectoById(Integer idProyecto) throws IntranetException {
        throwIdProyectoException(idProyecto, "idProyecto");
        PrProyectos proyecto = apiProyectosRepository.getPrProyectosByIdProyecto(idProyecto);
        return new ResponseEntity<>(proyecto, HttpStatus.OK);


    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idProyectoPadre
    @param idProyectoPadre
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdProyectoPadre(Integer idProyectoPadre,
                                                                           Integer pageNumber,
                                                                           Integer pageSize) throws IntranetException {
        throwIdProyectoException(idProyectoPadre, "idProyectoPadre");
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdProyectoPadre(idProyectoPadre, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idUnidadEjecucion
    @param idUnidadEjecucion
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdUnidadEjecucion(Integer idUnidadEjecucion, Integer pageNumber, Integer pageSize) throws IntranetException {
        throwIdUnidadEjecucionException(idUnidadEjecucion);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdUnidadEjecucion(idUnidadEjecucion, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idLineasNegocio
    @param idLineasNegocio
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdLineasNegocio(Integer idLineasNegocio, Integer pageNumber, Integer pageSize) throws IntranetException {
        throwIdLineasNegocioException(idLineasNegocio);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdLineasNegocio(idLineasNegocio, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un fechaInicio
    @param fechaInicio
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByFechaInicio(String fechaInicio, Integer pageNumber, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Date fechaInicioDate = java.sql.Date.valueOf(fechaInicio);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByFechaInicio(fechaInicioDate, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un fechaFin
    @param fechaFin
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByFechaFin(String fechaFin, Integer pageNumber, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Date fechaFinDate = java.sql.Date.valueOf(fechaFin);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByFechaFin(fechaFinDate, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un fechaGarantia
    @param fechaGarantia
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByFechaGarantia(String fechaGarantia, Integer pageNumber, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Date fechaGarantiaDate = java.sql.Date.valueOf(fechaGarantia);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByFechaGarantia(fechaGarantiaDate, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idCiaRT
    @param idCiaRT
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdCiaRT(Integer idCiaRT, Integer pageNumber, Integer pageSize) throws IntranetException {
        throwIdCiaEmpleadoException(idCiaRT, "idCiaRT");
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdCiaRT(idCiaRT, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idCiaSegundoRT
    @param idCiaSegundoRT
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdCiaSegundoRT(Integer idCiaSegundoRT, Integer pageNumber, Integer pageSize) throws IntranetException {
        throwIdCiaEmpleadoException(idCiaSegundoRT, "idCiaSegundoRT");
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdCiaSegundoRT(idCiaSegundoRT, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idCiaRC
    @param idCiaRC
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdCiaRC(Integer idCiaRC, Integer pageNumber, Integer pageSize) throws IntranetException {
        throwIdCiaEmpleadoException(idCiaRC, "idCiaRC");
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdCiaRC(idCiaRC, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idEstadoProyecto
    @param idEstadoProyecto
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdEstadoProyecto(Integer idEstadoProyecto, Integer pageNumber, Integer pageSize) throws IntranetException {
        throwIdEstadoProyectoException(idEstadoProyecto);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdEstadoProyecto(idEstadoProyecto, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idTipoProyecto
    @param idTipoProyecto
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdTipoProyecto(Integer idTipoProyecto, Integer pageNumber, Integer pageSize) throws IntranetException {
        throwIdTipoProyectoException(idTipoProyecto);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdTipoProyecto(idTipoProyecto, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idTipoDesarrollo
    @param idTipoDesarrollo
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdTipoDesarrollo(Integer idTipoDesarrollo, Integer pageNumber, Integer pageSize) throws IntranetException {
        throwIdTipoDesarrolloException(idTipoDesarrollo);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdTipoDesarrollo(idTipoDesarrollo, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idCliente
    @param idCliente
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdCliente(Integer idCliente, Integer pageNumber, Integer pageSize) throws IntranetException {
        throwIdClienteException(idCliente);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdCliente(idCliente, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un lugar
    @param lugar
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByLugar(String lugar, Integer pageNumber, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByLugar(lugar, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idTipoGestorDocumental
    @param idTipoGestorDocumental
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdTipoGestorDocumental(Integer idTipoGestorDocumental, Integer pageNumber, Integer pageSize) throws IntranetException {
        throwIdTipoGestorDocumentalException(idTipoGestorDocumental);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdTipoGestorDocumental(idTipoGestorDocumental, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un fechaAlta
    @param fechaAlta
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByFechaAlta(String fechaAlta, Integer pageNumber, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Date fechaAltaDate = java.sql.Date.valueOf(fechaAlta);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByFechaAlta(fechaAltaDate, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idCiaUsuarioAlta
    @param idCiaUsuarioAlta
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdCiaUsuarioAlta(Integer idCiaUsuarioAlta, Integer pageNumber, Integer pageSize) throws IntranetException {
        throwIdCiaEmpleadoException(idCiaUsuarioAlta,"idCiaUsuarioAlta");
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdCiaUsuarioAlta(idCiaUsuarioAlta, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un fechaModi
    @param fechaModi
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByFechaModi(String fechaModi, Integer pageNumber, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Date fechaModiDate = java.sql.Date.valueOf(fechaModi);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByFechaModi(fechaModiDate, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idCiaUsuarioModi
    @param idCiaUsuarioModi
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdCiaUsuarioModi(Integer idCiaUsuarioModi, Integer pageNumber, Integer pageSize) throws IntranetException {
        throwIdCiaEmpleadoException(idCiaUsuarioModi,"idCiaUsuarioModi");
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdCiaUsuarioModi(idCiaUsuarioModi, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idCompania
    @param idCompania
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdCompania(Integer idCompania, Integer pageNumber, Integer pageSize) throws IntranetException {
        throwIdCompaniaException(idCompania);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdCompania(idCompania, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un fechaArranqueProyecto
    @param fechaArranqueProyecto
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByFechaArranqueProyecto(String fechaArranqueProyecto, Integer pageNumber, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Date fechaArranqueDate = java.sql.Date.valueOf(fechaArranqueProyecto);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByFechaArranqueProyecto(fechaArranqueDate, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un fechaBaja
    @param fechaBaja
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByFechaBaja(String fechaBaja, Integer pageNumber, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Date fechaBajaDate = java.sql.Date.valueOf(fechaBaja);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByFechaBaja(fechaBajaDate, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un fechaModiGE
    @param fechaModiGE
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    @return lista paginada de PrProyecto con el idProyectoPadre
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<Page<PrProyectos>> getProyectosByFechaModiGE (String fechaModiGE, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Date fechaModiGEDate = java.sql.Date.valueOf(fechaModiGE);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByFechaModiGE(fechaModiGEDate, pageable);
        if (proyectos.getContent().isEmpty()) {
            return new ResponseEntity<>(proyectos, HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }

    /*
    Crea un registro en la tabla PR_PROYECTOS
    @param proyectoDTO: DTO de la solicitud de vacaciones a crear
    @return: el proyecto creado
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<PrProyectos> createProyecto(ApiPrPoyectosDTO proyectoDTO) throws IntranetException {
        PrProyectos proyecto = new PrProyectos();

        setContenidoProyecto(proyectoDTO, proyecto);

        return new ResponseEntity<>(proyecto, HttpStatus.CREATED);
    }

    /*
    Actualiza un registro en la tabla PR_PROYECTOS
    @param proyectoDTO: DTO de la solicitud de vacaciones a actualizar
    @return: el proyecto actualizado
    @throws: IntrantetException con mensaje de error
    */
    public ResponseEntity<PrProyectos> patchProyecto(Integer idProyecto, ApiPrPoyectosDTO proyectoDTO) throws IntranetException {
        throwIdProyectoException(idProyecto,"idProyecto");
        PrProyectos proyecto = apiProyectosRepository.getPrProyectosByIdProyecto(idProyecto);

        setContenidoProyecto(proyectoDTO, proyecto);

        return new ResponseEntity<>(proyecto, HttpStatus.OK);
    }

}