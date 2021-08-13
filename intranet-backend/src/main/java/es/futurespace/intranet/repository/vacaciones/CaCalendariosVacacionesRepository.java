package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.vacaciones.CaCalendariosVacaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Date;

public interface CaCalendariosVacacionesRepository extends JpaRepository<CaCalendariosVacaciones, Integer> {

    @Query("SELECT vc.fechaCaducidad FROM CaCalendariosVacaciones vc " +
            "WHERE vc.idCalendarioVacaciones = (SELECT MAX(vc.idCalendarioVacaciones) FROM CaCalendariosVacaciones vc)")
    java.sql.Date getActiveExpirationDate();

    @Query("SELECT vc FROM CaCalendariosVacaciones vc " +
            "WHERE CONCAT(vc.fechaCaducidad,'') LIKE %:year% ")
    CaCalendariosVacaciones findByYear(@Param("year") Integer year);

    @Modifying
    @Query("UPDATE CaCalendariosVacaciones vc " +
            "SET vc.diasVacaciones = :diasVacaciones, vc.fechaCaducidad = :fechaCaducidad " +
            "WHERE vc.idCalendarioVacaciones = :idVacacionesDatosGenerales ")
    void updateById(@Param("idVacacionesDatosGenerales") Integer idVacacionesDatosGenerales,
                         @Param("diasVacaciones") Integer diasVacaciones,
                         @Param("fechaCaducidad") Date fechaCaducidad);

}
