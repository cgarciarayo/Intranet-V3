package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import jakarta.transaction.Transactional;

import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface UnidadEjecucionRepository extends JpaRepository<CtUnidadesEjecucion, Integer> {

    @Override
    @NonNull
    @Query("SELECT p FROM CtUnidadesEjecucion p ORDER BY p.nombre ASC")
    List<CtUnidadesEjecucion> findAll();

    // Busca una Unidad de Ejecución por nombre y que no esté dada de baja
    @Query("SELECT p FROM CtUnidadesEjecucion p WHERE (p.fechaBaja IS NULL OR p.fechaBaja > CURRENT_TIMESTAMP) AND p.nombre LIKE %:userTextFilter% ORDER BY p.nombre ASC")
    Page<CtUnidadesEjecucion> getUnidadesEjecucionActivas(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query("SELECT p FROM CtUnidadesEjecucion p WHERE p.nombre LIKE %:userTextFilter% ORDER BY p.nombre ASC")
    Page<CtUnidadesEjecucion> getTodasLasUnidadesEjecucion(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    // Devuelve una lista con las unidades de ejecución activas
    @Query("SELECT p FROM CtUnidadesEjecucion p WHERE (p.fechaBaja IS NULL OR p.fechaBaja > CURRENT_TIMESTAMP) ORDER BY p.nombre ASC")
    List<CtUnidadesEjecucion> searchActives();

    // Obtiene los ID de las unidades de ejecución
    @Query("SELECT p.idUnidadEjecucion FROM CtUnidadesEjecucion p ORDER BY p.nombre ASC")
    List<Integer> searchIdUnidadesEjecucion();

    // Obtiene una lista de unidades de ejecución activas para un rango de fechas
    @Query("SELECT ue FROM CtUnidadesEjecucion ue WHERE ue.fechaAlta <= :fechaFin AND (ue.fechaBaja IS NULL OR (ue.fechaBaja BETWEEN :fechaInicio AND :fechaFin))")
    List<CtUnidadesEjecucion> getAllActiveExecutionUnitsOnDateRange(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin);

    // Devuelve una lista con los ID de las unidades de ejecución asignadas al director
    @Query("SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue WHERE ue.idCiaDirector = :idCiaDirector")
    List<Integer> findIdUnidadEjecucionByIdCiaDirector(@Param("idCiaDirector") Integer idCiaDirector);

    // Obtiene una lista de unidades de ejecución creadas o modificadas a partir de una fecha
    @Query("""
        SELECT ue
        FROM CtUnidadesEjecucion ue
        WHERE ue.fechaAlta >= :fecha
           OR ue.fechaModi >= :fecha
    """)
    List<CtUnidadesEjecucion> obtenerUnidadesEjecucionCreadasOModificadasDesde(@Param("fecha") Date fecha);

    boolean existsByNombre(String nombre);
}