package es.futurespace.intranet.repository.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtCostesHoraRent;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Transactional
@Repository
public interface RtCostesHoraRentRepository extends JpaRepository<RtCostesHoraRent, Integer> {

    /**
     * Consulta para mostrar el coste/hora referente a un puesto para el año de creación de un proyecto.
     * @param id
     * @param proyectoFechaInicio
     * @return
     */
    @Query("SELECT pu FROM RtCostesHoraRent pu WHERE pu.idPuesto = :id AND " +
            "YEAR(pu.fechaInicio) = YEAR(:proyectoFechaInicio) ORDER BY pu.fechaInicio DESC")
    List <RtCostesHoraRent> findCosteHoraPuesto(@Param("id") Integer id, @Param("proyectoFechaInicio") Date proyectoFechaInicio);
}
