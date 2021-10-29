package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface AcHorasTotalesRepository extends JpaRepository<AcFichajesHorasTotales, Integer> {


    @Query( "SELECT ac FROM AcFichajesHorasTotales ac WHERE ac.fechaJornada BETWEEN :fechaInicio AND :fechaFin AND ac.idCiaEmpleado = :idCiaEmpleado")
    List<AcFichajesHorasTotales> getHorasTotalesByFechasAndIdCiaEmpleado(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idCiaEmpleado") int idCiaEmpleado);

}
