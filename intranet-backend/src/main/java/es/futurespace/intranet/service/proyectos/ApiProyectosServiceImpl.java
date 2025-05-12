package es.futurespace.intranet.service.proyectos;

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

@Service
public class ApiProyectosServiceImpl implements ApiProyectosService{

    @Autowired
    ApiProyectosRepository apiProyectosRepository;


    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES
    @param pageNumber: Número de página
    @param pageSize: Tamaño de página
    */
    public ResponseEntity<Page<PrProyectos>> getSolicitudesVacaciones (Integer pageNumber, Integer pageSize) {

        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectos(pageable);
        if (proyectos.getContent().isEmpty()){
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
    public ResponseEntity<PrProyectos> getProyectoById (Integer idProyecto) {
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdProyectoPadre (Integer idProyectoPadre,
                                                                              Integer pageNumber,
                                                                              Integer pageSize) {

        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdProyectoPadre(idProyectoPadre,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdUnidadEjecucion(Integer idUnidadEjecucion, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdUnidadEjecucion(idUnidadEjecucion,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdLineasNegocio(Integer idLineasNegocio, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdLineasNegocio(idLineasNegocio,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByFechaInicio (String fechaInicio, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Date fechaInicioDate = java.sql.Date.valueOf(fechaInicio);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByFechaInicio(fechaInicioDate,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByFechaFin (String fechaFin, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Date fechaFinDate = java.sql.Date.valueOf(fechaFin);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByFechaFin(fechaFinDate,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByFechaGarantia(String fechaGarantia, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Date fechaGarantiaDate = java.sql.Date.valueOf(fechaGarantia);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByFechaGarantia(fechaGarantiaDate,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdCiaRT(Integer idCiaRT, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdCiaRT(idCiaRT,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdCiaSegundoRT (Integer idCiaSegundoRT, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdCiaSegundoRT(idCiaSegundoRT,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdCiaRC (Integer idCiaRC, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdCiaRC(idCiaRC,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdEstadoProyecto (Integer idEstadoProyecto, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdEstadoProyecto(idEstadoProyecto,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdTipoProyecto (Integer idTipoProyecto, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdTipoProyecto(idTipoProyecto,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdTipoDesarrollo (Integer idTipoDesarrollo, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdTipoDesarrollo(idTipoDesarrollo,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdCliente (Integer idCliente, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdCliente(idCliente,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByLugar (String lugar, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByLugar(lugar,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdTipoGestorDocumental (Integer idTipoGestorDocumental, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdTipoGestorDocumental(idTipoGestorDocumental,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByFechaAlta (String fechaAlta, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Date fechaAltaDate = java.sql.Date.valueOf(fechaAlta);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByFechaAlta(fechaAltaDate,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdCiaUsuarioAlta (Integer idCiaUsuarioAlta, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdCiaUsuarioAlta(idCiaUsuarioAlta,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByFechaModi (String fechaModi, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Date fechaModiDate = java.sql.Date.valueOf(fechaModi);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByFechaModi(fechaModiDate,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdCiaUsuarioModi (Integer idCiaUsuarioModi, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdCiaUsuarioModi(idCiaUsuarioModi,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByIdCompania (Integer idCompania, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByIdCompania(idCompania,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByFechaArranqueProyecto (String fechaArranqueProyecto, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Date fechaArranqueDate = java.sql.Date.valueOf(fechaArranqueProyecto);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByFechaArranqueProyecto(fechaArranqueDate,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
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
    public ResponseEntity<Page<PrProyectos>> getProyectosByFechaBaja (String fechaBaja, Integer pageNumber, Integer pageSize){
        Pageable pageable = PageRequest.of(pageNumber,pageSize);
        Date fechaBajaDate = java.sql.Date.valueOf(fechaBaja);
        Page<PrProyectos> proyectos = apiProyectosRepository.getAllPrProyectosByFechaBaja(fechaBajaDate,pageable);
        if (proyectos.getContent().isEmpty()){
            return new ResponseEntity<>(proyectos,HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(proyectos, HttpStatus.OK);
    }


}
