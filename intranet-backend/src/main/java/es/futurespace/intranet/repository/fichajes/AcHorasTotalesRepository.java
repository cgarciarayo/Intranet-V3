package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import jakarta.persistence.Tuple;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface AcHorasTotalesRepository extends JpaRepository<AcFichajesHorasTotales, Integer> {

    /**
     * Obtiene las horas totales por rango de fechas y empleado
     * @param fechaInicio fecha de inicio
     * @param fechaFin fecha de fin
     * @param idCiaEmpleado id del empleado
     * @return lista de horas totales
     */
    @Query("SELECT ac FROM AcFichajesHorasTotales ac WHERE ac.fechaJornada BETWEEN :fechaInicio AND :fechaFin AND ac.idCiaEmpleado = :idCiaEmpleado")
    List<AcFichajesHorasTotales> obtenerHorasTotalesPorFechasIdCiaEmpleado(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idCiaEmpleado") int idCiaEmpleado);

    @Query("SELECT f.fechaJornada, f.tiempoTotal " +
           "FROM AcFichajesHorasTotales f " +
           "WHERE f.idCiaEmpleado = :idCiaEmpleado " +
           "AND f.fechaJornada BETWEEN :fechaInicio AND :fechaFin " +
           "ORDER BY f.fechaJornada")
    List<Object[]> findHorasTotalesSemana(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                          @Param("fechaInicio") java.sql.Date fechaInicio,
                                          @Param("fechaFin") java.sql.Date fechaFin);

    /**
     * Devuelve, si existe, el registro de horas totales de un empleado para un día concreto.
     * Usamos DATE(fechaJornada) para ignorar la hora y comparar solo por fecha.
     */
    @Query(value = """
        SELECT * 
        FROM INTRANET_V3.AC_FICHAJES_HORAS_TOTALES
        WHERE idCiaEmpleado = :idCiaEmpleado
          AND DATE(fechaJornada) = :fecha
        LIMIT 1
        """,
            nativeQuery = true)
    Optional<AcFichajesHorasTotales> findByIdCiaEmpleadoAndFechaJornada(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("fecha") java.sql.Date fecha
    );
    /**
     * Obtiene si hay campos en el historico
     */
    @Query(value = """
        SELECT fechaJornada, tiempoTotal FROM AC_FICHAJES_HORAS_TOTALES_H
        WHERE idCiaEmpleado = :idEmpleado AND fechaJornada BETWEEN :inicio AND :fin
        AND tiempototal IS NOT NULL;
    """, nativeQuery = true)
    List<Tuple> obtenerRegistroHistrico(@Param("idEmpleado") Integer idEmpleado,
                                        @Param("inicio") Date inicio,
                                        @Param("fin") Date fin);

    @Query(value = """
      SELECT DATE(fechaJornada) AS dia, descansoManual AS descansoManual
      FROM INTRANET_V3.AC_FICHAJES_HORAS_TOTALES
      WHERE idCiaEmpleado = :idCiaEmpleado
        AND DATE(fechaJornada) BETWEEN :fechaInicio AND :fechaFin
      ORDER BY DATE(fechaJornada)
    """, nativeQuery = true)
    List<Object[]> findDescansosManualesSemana(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                               @Param("fechaInicio") java.sql.Date fechaInicio,
                                               @Param("fechaFin") java.sql.Date fechaFin);


    @Query("""
    SELECT a.fechaJornada, a.descansoObservaciones
    FROM AcFichajesHorasTotales a
    WHERE a.idCiaEmpleado = :idCiaEmpleado
      AND a.fechaJornada BETWEEN :fechaInicio AND :fechaFin
      AND a.descansoObservaciones IS NOT NULL
      AND a.descansoObservaciones <> ''
""")
    List<Tuple> obtenerDescansoObservacionesPorEmpleadoYRango(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                              @Param("fechaInicio") Date fechaInicio,
                                                              @Param("fechaFin") Date fechaFin);
}
