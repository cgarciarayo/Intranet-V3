package es.futurespace.intranet.repository.mantenimiento.calendario;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface CalendarioRepository extends JpaRepository<CaCalendarios, Integer> {


    @Query("""
            SELECT ca FROM CaCalendarios ca \
            WHERE ca.tipoJornada.periodoAplicacion = :periodo \
            AND ca.tipoJornada.idOficina = :idOficina\
            """)
    List<CaCalendarios> findCalendarByIdOfficeAndYear(@Param("idOficina") Integer idOficina, @Param("periodo") Integer periodo);

    @Modifying
    @Query("""
            UPDATE CaCalendarios ca \
            SET ca.idTipoDia = :idTipoDia, ca.idTipoJornada = :idTipoJornada, ca.idCiaUsuarioModi = :idCiaUsuarioModi \
            WHERE ca.fechaCalendario = :fechaCalendario\
            """)
    void updateByDate(@Param("fechaCalendario") Date fechaCalendario,
                      @Param("idTipoDia") Integer idTipoDia,
                      @Param("idTipoJornada") Integer idTipoJornada,
                      @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);
    @Modifying
    @Query(value = "DELETE FROM CaCalendarios ca WHERE ca.fechaCalendario = :fechaCalendario AND ca.idTipoDia = :idTipoDia")
    void deleteByDateAndIdTipoDia(@Param("fechaCalendario") Date fechaCalendario,
                      @Param("idTipoDia") Integer idTipoDia);

    @Modifying
    @Query(value = "DELETE FROM CaCalendarios ca WHERE ca.fechaCalendario = :fechaCalendario AND ca.idTipoJornada = :idTipoJornada")
    void deleteByDateAndIdTipoJornada(@Param("fechaCalendario") Date fechaCalendario,
                                  @Param("idTipoJornada") Integer idTipoJornada);

    @Query("""
            SELECT COUNT (ca) FROM CaCalendarios ca WHERE ca.idTipoDia IS NULL\
             AND (ca.fechaCalendario BETWEEN :fechaInicio AND :fechaFin)\
            """)
    Integer findWorkingDaysBetweenDates(@Param("fechaInicio") java.sql.Date fechaInicio,
                                        @Param("fechaFin") java.sql.Date fechaFin);

    @Query("SELECT ca.tipoJornada.horas FROM CaCalendarios ca WHERE (ca.fechaCalendario between :fechaInicio and :fechaFin)")
    List<Float> findWorkingHoursBetweenDates(@Param("fechaInicio") java.sql.Date fechaInicio,
                                             @Param("fechaFin") java.sql.Date fechaFin);

    /**
     * Este método devuelve los calendarios de una oficina dentro de un rango de fechas
     **/
    @Query(value = """
            SELECT ca FROM CaCalendarios ca WHERE ca.tipoJornada.idOficina = :idOficina AND \
            ca.fechaCalendario BETWEEN :fechaInicio AND :fechaFin\
            """)
    List<CaCalendarios> getCalendarsByOfficeAndPeriod(@Param("idOficina") Integer idOficina, @Param("fechaInicio") Date fechaInicio,
                                                      @Param("fechaFin") Date fechaFin);


    @Query(value = """
            SELECT ca FROM CaCalendarios ca WHERE ca.tipoJornada.idOficina = :idOficina AND \
            ca.fechaCalendario =:fechaCalendario\
            """)
    CaCalendarios findCalendarByOfficeAndDate(@Param("idOficina") Integer idOficina,
                                              @Param("fechaCalendario") Date fechaCalendario);


    @Query(value = """
            SELECT ca FROM CaCalendarios ca WHERE ca.tipoJornada.idOficina = :idOficina AND \
            ca.fechaCalendario =:fechaCalendario\
            """)
    List<CaCalendarios> findCalendarListByOfficeAndDate(@Param("idOficina") Integer idOficina,
                                              @Param("fechaCalendario") Date fechaCalendario);

    List<CaCalendarios> findCaCalendariosByFechaCalendarioAndIdTipoJornada(
            @Param("fechaCalendario") Date fechaCalendario,
            @Param("idTipoJornada") Integer idTipoJornada
    );

    List<CaCalendarios> findCaCalendariosByFechaCalendarioAndIdTipoDia(
            @Param("fechaCalendario") Date fechaCalendario,
            @Param("idTipoDia") Integer idTipoDia
    );

    @Query("""
       SELECT ca.fechaCalendario
       FROM CaCalendarios ca
       WHERE ca.tipoJornada.idOficina = :idOficina
         AND ca.idTipoDia IS NULL
         AND ca.fechaCalendario BETWEEN :fechaInicio AND :fechaFin
       ORDER BY ca.fechaCalendario
       """)
    List<java.sql.Date> findWorkdaysBetweenDatesByOffice(@Param("fechaInicio") java.sql.Date fechaInicio,
                                                         @Param("fechaFin") java.sql.Date fechaFin,
                                                         @Param("idOficina") Integer idOficina);
}
