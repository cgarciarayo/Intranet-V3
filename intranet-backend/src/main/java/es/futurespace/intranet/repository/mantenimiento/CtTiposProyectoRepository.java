package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;

@Repository

public interface CtTiposProyectoRepository extends JpaRepository<CtTiposProyecto, Integer> {

    Page<CtTiposProyecto> findByFechaBajaIsNull(Pageable pageable);

    // --- Búsqueda por Nombre (para validación de unicidad) ---
    boolean existsByNombre(String nombre);

    // Busca por nombre, excluyendo un ID específico (para validación en update/patch)
    @Query("SELECT count(tp) > 0 FROM CtTiposProyecto tp WHERE tp.nombre = :nombre And tp.idTipoProyecto != :idTipoProyecto")
    boolean existsByNombreAndIdNot(@Param("nombre") String nombre, @Param("idTipoProyecto") Integer idTipoProyecto);


    Page<CtTiposProyecto> findByIdCiaUsuarioAlta(Integer idCiaUsuarioAlta, Pageable pageable);

    Page<CtTiposProyecto> findByIdCiaUsuarioModi(Integer idCiaUsuarioModi, Pageable pageable);

    Page<CtTiposProyecto> findByIdCiaUsuarioBaja(Integer idCiaUsuarioBaja, Pageable pageable);

    Page<CtTiposProyecto> findByFechaAlta(Date fechaAlta, Pageable pageable);

    @Query("SELECT ia FROM CtTiposProyecto ia WHERE ia.fechaModi > :fecha ORDER BY ia.fechaModi DESC")
    Page<CtTiposProyecto> findByFechaModiAfterQuery(@Param("fecha") java.util.Date fecha, Pageable pageable);


    @Query("SELECT ia FROM CtTiposProyecto ia WHERE ia.fechaModi BETWEEN :fechaInicio AND :fechaFin ORDER BY ia.fechaModi DESC")
    Page<CtTiposProyecto> findByFechaModiBetweenQuery(@Param("fechaInicio") java.util.Date fechaInicio, @Param("fechaFin") java.util.Date fechaFin, Pageable pageable);


}
