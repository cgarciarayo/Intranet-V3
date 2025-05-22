package es.futurespace.intranet.controller.proyectos;

import es.futurespace.intranet.dto.proyectos.ApiPrPoyectosDTO;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.proyectos.ApiProyectosService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pr/proyectos")
public class ApiProyectosController {
    @Autowired
    private ApiProyectosService apiProyectosService;

    /*
    Busca registros en la tabla PR_PROYECTOS
    @param idProyecto (OPCIONAL): Si se desea buscar un proyecto concreto por su idProyecto
    @param idProyectoPadre (OPCIONAL): Si se desean buscar los proyectos por idProyectoPadre
    @param idUnidadEjecucion (OPCIONAL): Si se desean buscar los proyectos por idUnidadEjecucion
    @param idLineasNegocio (OPCIONAL): Si se desean buscar los proyectos por idLineasNegocio
    @param fechaInicio (OPCIONAL): Si se desean buscar los proyectos por fechaInicio
    @param fechaFin (OPCIONAL): Si se desean buscar los proyectos por fechaFin
    @param fechaGarantia (OPCIONAL): Si se desean buscar los proyectos por fechaGarantia
    @param idCiaRT (OPCIONAL): Si se desean buscar los proyectos por idCiaRT
    @param idCiaSegundoRT (OPCIONAL): Si se desean buscar los proyectos por idCiaSegundoRT
    @param idCiaRC (OPCIONAL): Si se desean buscar los proyectos por idCiaRC
    @param idEstadoProyecto (OPCIONAL): Si se desean buscar los proyectos por idEstadoProyecto
    @param idTipoProyecto (OPCIONAL): Si se desean buscar los proyectos por idTipoProyecto
    @param idTipoDesarrollo (OPCIONAL): Si se desean buscar los proyectos por idTipoDesarrollo
    @param idCliente(OPCIONAL): Si se desean buscar los proyectos por idCliente
    @param lugar(OPCIONAL): Si se desean buscar los proyectos por idCliente
    @param idTipoGestorDocumental(OPCIONAL): Si se desean buscar los proyectos por idTipoGestorDocumental
    @param fechaAlta (OPCIONAL): Si se desean buscar los proyectos de una fechaAlta
    @param idCiaUsuarioAlta (OPCIONAL): Si se desean buscar los proyectos por idCiaUsuarioAlta
    @param fechaModi (OPCIONAL): Si se desean buscar los proyectos de una fechaModi
    @param fechaModiGE (OPCIONAL): Si se desean buscar los proyectos de una fechaModiGE
    @param idCiaUsuarioModi (OPCIONAL): Si se desean buscar los proyectos por idCiaUsuarioModi
    @param idCompania (OPCIONAL): Si se desean buscar los proyectos por idCompania
    @param fechaArranqueProyecto (OPCIONAL): Si se desean buscar los proyectos de una fechaArranqueProyecto
    @param fechaBaja (OPCIONAL): Si se desean buscar los proyectos por fechaBaja
    @param pageNumber(OPCIONAL): Número de página
    @param pageSize(OPCIONAL): Tamaño de página

    Para buscar un proyecto por su id NO se debe especificar pageNumber y pageSize
    Si se especifica solo pageNumber y pageSize se hace un select all

    @return: la solicitud pedida
    @throws: IntrantetException con mensaje de error
    */
    @GetMapping("/getProyectos")
    public ResponseEntity<?> getSolicitudesVacaciones(
            @RequestParam(name = "idProyecto", required = false) Integer idProyecto,
            @RequestParam(name = "idProyectoPadre", required = false) Integer idProyectoPadre,
            @RequestParam(name = "idUnidadEjecucion", required = false) Integer idUnidadEjecucion,
            @RequestParam(name = "idLineasNegocio", required = false) Integer idLineasNegocio,
            @RequestParam(name = "fechaInicio", required = false) String fechaInicio,
            @RequestParam(name = "fechaFin", required = false) String fechaFin,
            @RequestParam(name = "fechaGarantia", required = false) String fechaGarantia,
            @RequestParam(name = "idCiaRT", required = false) Integer idCiaRT,
            @RequestParam(name = "idCiaSegundoRT", required = false) Integer idCiaSegundoRT,
            @RequestParam(name = "idCiaRC", required = false) Integer idCiaRC,
            @RequestParam(name = "idEstadoProyecto", required = false) Integer idEstadoProyecto,
            @RequestParam(name = "idTipoProyecto", required = false) Integer idTipoProyecto,
            @RequestParam(name = "idTipoDesarrollo", required = false) Integer idTipoDesarrollo,
            @RequestParam(name = "idCliente", required = false) Integer idCliente,
            @RequestParam(name = "lugar", required = false) String lugar,
            @RequestParam(name = "idTipoGestorDocumental", required = false) Integer idTipoGestorDocumental,
            @RequestParam(name = "fechaAlta", required = false) String fechaAlta,
            @RequestParam(name = "idCiaUsuarioAlta", required = false) Integer idCiaUsuarioAlta,
            @RequestParam(name = "fechaModi", required = false) String fechaModi,
            @RequestParam(name = "fechaModiGE", required = false) String fechaModiGE,
            @RequestParam(name = "idCiaUsuarioModi", required = false) Integer idCiaUsuarioModi,
            @RequestParam(name = "idCompania", required = false) Integer idCompania,
            @RequestParam(name = "fechaArranqueProyecto", required = false) String fechaArranqueProyecto,
            @RequestParam(name = "fechaBaja", required = false) String fechaBaja,
            @RequestParam(name = "pageNumber", required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", required = false) Integer pageSize
    ) throws IntranetException {

        int paramsCount = 0;
        if (idProyecto != null) paramsCount++;
        if (idProyectoPadre != null) paramsCount++;
        if (idUnidadEjecucion != null) paramsCount++;
        if (idLineasNegocio != null) paramsCount++;
        if (fechaInicio != null) paramsCount++;
        if (fechaFin != null) paramsCount++;
        if (fechaGarantia != null) paramsCount++;
        if (idCiaRT != null) paramsCount++;
        if (idCiaSegundoRT != null) paramsCount++;
        if (idCiaRC != null) paramsCount++;
        if (idEstadoProyecto != null) paramsCount++;
        if (idTipoProyecto != null) paramsCount++;
        if (idTipoDesarrollo != null) paramsCount++;
        if (idCliente != null) paramsCount++;
        if (lugar != null) paramsCount++;
        if (idTipoGestorDocumental != null) paramsCount++;
        if (fechaAlta != null) paramsCount++;
        if (idCiaUsuarioAlta != null) paramsCount++;
        if (fechaModi != null) paramsCount++;
        if (fechaModiGE != null) paramsCount++;
        if (idCiaUsuarioModi != null) paramsCount++;
        if (idCompania != null) paramsCount++;
        if (fechaArranqueProyecto != null) paramsCount++;
        if (fechaBaja != null) paramsCount++;

        System.out.println(paramsCount);
        if (paramsCount > 1) {

            throw new IntranetException("Solo se permite un parámetro de filtro a la vez.");
        }

        if (idProyecto != null && pageNumber == null && pageSize == null) {
            return apiProyectosService.getProyectoById(idProyecto);
        } else if (idProyectoPadre != null) {
            return apiProyectosService.getProyectosByIdProyectoPadre(idProyectoPadre, pageNumber, pageSize);
        } else if (idUnidadEjecucion != null) {
            return apiProyectosService.getProyectosByIdUnidadEjecucion(idUnidadEjecucion, pageNumber, pageSize);
        } else if (idLineasNegocio != null) {
            return apiProyectosService.getProyectosByIdLineasNegocio(idLineasNegocio, pageNumber, pageSize);
        } else if (fechaInicio != null) {
            return apiProyectosService.getProyectosByFechaInicio(fechaInicio, pageNumber, pageSize);
        } else if (fechaFin != null) {
            return apiProyectosService.getProyectosByFechaFin(fechaFin, pageNumber, pageSize);
        } else if (fechaGarantia != null) {
            return apiProyectosService.getProyectosByFechaGarantia(fechaGarantia, pageNumber, pageSize);
        } else if (idCiaRT != null) {
            return apiProyectosService.getProyectosByIdCiaRT(idCiaRT, pageNumber, pageSize);
        } else if (idCiaSegundoRT != null) {
            return apiProyectosService.getProyectosByIdCiaSegundoRT(idCiaSegundoRT, pageNumber, pageSize);
        } else if (idCiaRC != null) {
            return apiProyectosService.getProyectosByIdCiaRC(idCiaRC, pageNumber, pageSize);
        } else if (idEstadoProyecto != null) {
            return apiProyectosService.getProyectosByIdEstadoProyecto(idEstadoProyecto, pageNumber, pageSize);
        } else if (idTipoProyecto != null) {
            return apiProyectosService.getProyectosByIdTipoProyecto(idTipoProyecto, pageNumber, pageSize);
        } else if (idTipoDesarrollo != null) {
            return apiProyectosService.getProyectosByIdTipoDesarrollo(idTipoDesarrollo, pageNumber, pageSize);
        } else if (idCliente != null) {
            return apiProyectosService.getProyectosByIdCliente(idCliente, pageNumber, pageSize);
        } else if (lugar != null) {
            return apiProyectosService.getProyectosByLugar(lugar, pageNumber, pageSize);
        } else if (idTipoGestorDocumental != null) {
            return apiProyectosService.getProyectosByIdTipoGestorDocumental(idTipoGestorDocumental, pageNumber, pageSize);
        } else if (fechaAlta != null) {
            return apiProyectosService.getProyectosByFechaAlta(fechaAlta, pageNumber, pageSize);
        } else if (idCiaUsuarioAlta != null) {
            return apiProyectosService.getProyectosByIdCiaUsuarioAlta(idCiaUsuarioAlta, pageNumber, pageSize);
        } else if (fechaModi != null) {
            return apiProyectosService.getProyectosByFechaModi(fechaModi, pageNumber, pageSize);
        } else if (fechaModiGE != null) {
            return apiProyectosService.getProyectosByFechaModiGE(fechaModiGE, pageNumber, pageSize);
        } else if (idCiaUsuarioModi != null) {
            return apiProyectosService.getProyectosByIdCiaUsuarioModi(idCiaUsuarioModi, pageNumber, pageSize);
        } else if (idCompania != null) {
            return apiProyectosService.getProyectosByIdCompania(idCompania, pageNumber, pageSize);
        } else if (fechaArranqueProyecto != null) {
            return apiProyectosService.getProyectosByFechaArranqueProyecto(fechaArranqueProyecto, pageNumber, pageSize);
        } else if (fechaBaja != null) {
            return apiProyectosService.getProyectosByFechaBaja(fechaBaja, pageNumber, pageSize);
        } else if (paramsCount == 0) {
            return apiProyectosService.getProyectos(pageNumber,pageSize);
        } else {
            throw new IntranetException("Consulta no válida");
        }
    }

    /*
    Crea un registro en la tabla PR_PROYECTOS
    @param proyectoDTO: DTO de la solicitud de vacaciones a crear
    @return: el proyecto creado
    @throws: IntrantetException con mensaje de error
    */
    @PostMapping(value = "/createProyecto")
    ResponseEntity<PrProyectos> createProyecto(@RequestBody ApiPrPoyectosDTO proyectoDTO) throws IntranetException {
        return apiProyectosService.createProyecto(proyectoDTO);
    }

    /*
    Actualiza un registro en la tabla PR_PROYECTOS
    @param proyectoDTO: DTO de la solicitud de vacaciones a actualizar
    @return: el proyecto actualizado
    @throws: IntrantetException con mensaje de error
    */
    @PatchMapping(value = "/updateProyecto/{idProyecto}")
    ResponseEntity<PrProyectos> patchProyecto(
            @PathVariable Integer idProyecto,
            @RequestBody ApiPrPoyectosDTO proyectoDTO) throws IntranetException {
        return apiProyectosService.patchProyecto(idProyecto, proyectoDTO);
    }

}
