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
}
