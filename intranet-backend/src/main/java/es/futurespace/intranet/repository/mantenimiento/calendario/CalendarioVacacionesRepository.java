package es.futurespace.intranet.repository.mantenimiento.calendario;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Date;

public interface CalendarioVacacionesRepository extends JpaRepository<CaCalendariosVacaciones, Integer> {
    @Modifying
    @Query("UPDATE CaCalendariosVacaciones vc " +
            "SET vc.diasVacaciones = :diasVacaciones, vc.fechaCaducidad = :fechaCaducidad " +
            "WHERE vc.periodoAplicacion = :periodoAplicacion ")
    void updateByYear(@Param("periodoAplicacion") Integer periodoAplicacion,
                      @Param("diasVacaciones") Integer diasVacaciones,
                      @Param("fechaCaducidad") Date fechaCaducidad);

}
