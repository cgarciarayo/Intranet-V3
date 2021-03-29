package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcVacacionesDatosGenerales;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface VcVacacionesDatosGeneralesRepository extends JpaRepository<VcVacacionesDatosGenerales, Integer> {

    @Query("SELECT vc.fechaCaducidad FROM VcVacacionesDatosGenerales vc " +
            "WHERE vc.idVacacionesAdmin = (SELECT MAX(vc.idVacacionesAdmin) FROM VcVacacionesDatosGenerales vc)")
    java.sql.Date getActiveExpirationDate();
}
