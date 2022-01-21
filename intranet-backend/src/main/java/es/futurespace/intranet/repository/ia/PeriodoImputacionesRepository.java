package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import org.springframework.boot.autoconfigure.data.web.SpringDataWebProperties;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface PeriodoImputacionesRepository extends JpaRepository<IaPeriodoImputaciones, Integer> {

    /**
     * Query para obtener las imputaciones de un periodo determinado
     * @param idCiaEmpleado id del empleado a obtener
     * @param fechaInicio fecha con la que se determina el primer día
     * @param fechaFin fecha con la que se determina el último día
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado" +
            " AND ia.fechaInicio = :fechaInicio AND ia.fechaFin = :fechaFin ORDER BY ia.idPeriodoImputacion DESC")
    List<IaPeriodoImputaciones> getImputedProjectsIdsOnDateRangeByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                          @Param("fechaInicio") Date fechaInicio,
                                                                          @Param("fechaFin")Date fechaFin);

    /**
     * Query para actualizar el estado de la IA
     * @param idPeriodoImputaciones id del periodo a modificar
     * @param idEstadoImputacion estado nuevo
     * @return Número de registros actualizados
     */
    @Modifying
    @Query(value = "UPDATE IaPeriodoImputaciones ia SET ia.idEstadoImputacion = :idEstadoImputacion WHERE" +
            " ia.idPeriodoImputacion = :idPeriodoImputaciones")
    Integer updateIdEstado(@Param("idPeriodoImputaciones") Integer idPeriodoImputaciones,
                                                            @Param("idEstadoImputacion") Integer idEstadoImputacion);
}
