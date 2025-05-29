package es.futurespace.intranet.repository.fichajes;


import es.futurespace.intranet.entity.fichajes.AcFichajesErroneos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;

@Repository
public interface AcFichajesErroneosDataverseRepository extends JpaRepository<AcFichajesErroneos, Integer> {

    /**
     * Busca fichajes erróneos por idUsuario, con paginación.
     * @param idUsuario ID del usuario.
     * @param pageable Información de paginación y ordenación.
     * @return Página de fichajes erróneos.
     */
    Page<AcFichajesErroneos> findByIdUsuario(Integer idUsuario, Pageable pageable);

    /**
     * Busca fichajes erróneos por el ID del tipo de fichaje (a través de la relación).
     * @param tipoFichajeId El ID de AcTipoFichaje.
     * @param pageable Información de paginación y ordenación.
     * @return Página de fichajes erróneos.
     */
    Page<AcFichajesErroneos> findByAcTipoFichaje_TipoFichaje(Integer tipoFichajeId, Pageable pageable);

    /**
     * Busca fichajes erróneos por tarjeta (coincidencia exacta), con paginación.
     * @param tarjeta Número de tarjeta.
     * @param pageable Información de paginación y ordenación.
     * @return Página de fichajes erróneos.
     */
    Page<AcFichajesErroneos> findByTarjeta(String tarjeta, Pageable pageable);

    /**
     * Busca fichajes erróneos por el ID del tipo de procedencia (a través de la relación).
     * @param tipoProcedenciaId El ID de AcTipoProcedencia.
     * @param pageable Información de paginación y ordenación.
     * @return Página de fichajes erróneos.
     */
    Page<AcFichajesErroneos> findByAcTipoProcedencia_IdProcedencia(Integer tipoProcedenciaId, Pageable pageable);

    /**
     * Busca fichajes erróneos por horaFichaje (entre dos fechas/horas), con paginación.
     * @param horaInicio La fecha/hora de inicio del rango.
     * @param horaFin La fecha/hora de fin del rango.
     * @param pageable Información de paginación y ordenación.
     * @return Página de fichajes erróneos.
     */
    Page<AcFichajesErroneos> findByHoraFichajeBetween(Date horaInicio, Date horaFin, Pageable pageable);

    /**
     * Busca fichajes erróneos por horaFichaje (después de una fecha/hora), con paginación.
     * @param hora La fecha/hora límite.
     * @param pageable Información de paginación y ordenación.
     * @return Página de fichajes erróneos.
     */
    Page<AcFichajesErroneos> findByHoraFichajeAfter(Date hora, Pageable pageable);

    /**
     * Busca fichajes erróneos por horaFichaje (antes de una fecha/hora), con paginación.
     * @param hora La fecha/hora límite.
     * @param pageable Información de paginación y ordenación.
     * @return Página de fichajes erróneos.
     */
    Page<AcFichajesErroneos> findByHoraFichajeBefore(Date hora, Pageable pageable);

}
