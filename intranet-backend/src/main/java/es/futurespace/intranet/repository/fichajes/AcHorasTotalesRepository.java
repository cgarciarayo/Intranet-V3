package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotalesPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

public interface AcHorasTotalesRepository extends JpaRepository<AcFichajesHorasTotales, Integer> {


    @Query( "SELECT ac FROM AcFichajesHorasTotales ac WHERE ac.fechaJornada BETWEEN :fechaInicio AND :fechaFin AND ac.idCiaEmpleado = :idCiaEmpleado")
    List<AcFichajesHorasTotales> getHorasTotalesByFechasAndIdCiaEmpleado(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idCiaEmpleado") int idCiaEmpleado);

}
