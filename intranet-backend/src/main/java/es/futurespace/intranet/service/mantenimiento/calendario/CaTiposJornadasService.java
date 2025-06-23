package es.futurespace.intranet.service.mantenimiento.calendario;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.Map;

public interface CaTiposJornadasService {

    /**
     * Obtiene una lista paginada de todos los tipos de jornada.
     * @param pageable Objeto Pageable con información de paginación (número de página, tamaño, ordenación).
     * @return Un objeto Page que contiene la lista de tipos de jornada y la información de paginación.
     */
    Page<CaTiposJornadas> getAllTiposJornadas(Pageable pageable);

    /**
     * Obtiene una lista paginada de tipos de jornada filtrados por el ID de la compañía del usuario de alta y la fecha de alta.
     * @param idCiaUsuarioAlta ID de la compañía del usuario que dio de alta la jornada.
     * @param fechaAlta Fecha de alta de la jornada.
     * @param pageable Objeto Pageable con información de paginación.
     * @return Un objeto Page que contiene la lista de tipos de jornada filtrados y la información de paginación.
     */
    Page<CaTiposJornadas> findByIdCiaUsuarioAltaAndFechaAltaBetween(
            Integer idCiaUsuarioAlta,
            Date fechaInicio,
            Date fechaFin,
            Pageable pageable);

    Page<CaTiposJornadas> findByFechaModiGreaterThanEqual(Date fechaModi, Pageable pageable);

    /**
     * Actualiza parcialmente un tipo de jornada existente.
     * @param idTipoJornada El ID del tipo de jornada a actualizar.
     * @param updates Un mapa con los campos a actualizar y sus nuevos valores.
     * @return El tipo de jornada actualizado.
     * @throws java.util.NoSuchElementException Si no se encuentra el tipo de jornada con el ID especificado.
     * @throws IllegalArgumentException Si algún valor en el mapa no es del tipo esperado.
     */
    CaTiposJornadas patchTipoJornada(Integer idTipoJornada, Map<String, Object> updates);

    /**
     * Obtiene una lista paginada de tipos de jornada filtrados por el periodo de aplicación.
     * @param periodoAplicacion El valor del periodo de aplicación a buscar.
     * @param pageable Objeto Pageable con información de paginación.
     * @return Un objeto Page que contiene la lista de tipos de jornada filtrados.
     */
    Page<CaTiposJornadas> findByPeriodoAplicacion(Integer periodoAplicacion, Pageable pageable);

    /**
     * Crea un nuevo tipo de jornada en la base de datos.
     * Los campos de auditoría (fechaAlta) serán establecidos por el servicio.
     * @param nuevoTipoJornada El objeto CaTiposJornadas con los datos a crear.
     * @return El tipo de jornada recién creado, con su ID autogenerado y campos de auditoría.
     */
    CaTiposJornadas createTipoJornada(CaTiposJornadas nuevoTipoJornada);

}
