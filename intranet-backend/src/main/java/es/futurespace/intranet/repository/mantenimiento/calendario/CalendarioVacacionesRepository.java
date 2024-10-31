package es.futurespace.intranet.repository.mantenimiento.calendario;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;
import java.sql.Date;

@Transactional
public interface CalendarioVacacionesRepository extends JpaRepository<CaCalendariosVacaciones, Integer> {

    @Modifying
    @Query("""
            UPDATE CaCalendariosVacaciones vc \
            SET vc.diasVacaciones = :diasVacaciones \
            WHERE vc.periodoAplicacion = :periodoAplicacion \
            """)
    void updateVacationDaysByYear(@Param("periodoAplicacion") Integer periodoAplicacion,
                                  @Param("diasVacaciones") Integer diasVacaciones);

    @Modifying
    @Query("""
            UPDATE CaCalendariosVacaciones vc \
            SET vc.fechaCaducidad = :fechaCaducidad \
            WHERE vc.periodoAplicacion = :periodoAplicacion \
            """)
    void updateExpirationDateByYear(@Param("periodoAplicacion") Integer periodoAplicacion,
                                    @Param("fechaCaducidad") Date fechaCaducidad);


    @Query(value = "SELECT c.fechaCaducidad FROM CaCalendariosVacaciones c WHERE c.periodoAplicacion = :periodoAplicacion")
    Date getFechaCaducidadVacaciones(@Param("periodoAplicacion") Integer periodoAplicacion);
    @Modifying
    @Query("DELETE FROM CaCalendariosVacaciones ca WHERE ca.periodoAplicacion = :periodoAplicacion")
    void deleteCalendariosVacacionesPorAnio(@Param("periodoAplicacion") Integer periodoAplicacion);




    @Query("""
            SELECT ca FROM CaCalendariosVacaciones ca \
            WHERE ca.periodoAplicacion = :periodoAplicacion\
            """)
    CaCalendariosVacaciones getCalendariosVacacionesPorAnio(@Param("periodoAplicacion") Integer periodoAplicacion);

}
