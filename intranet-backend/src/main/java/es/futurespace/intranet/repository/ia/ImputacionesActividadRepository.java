package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesActividad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public interface ImputacionesActividadRepository extends JpaRepository<IaImputacionesActividad, Integer> {

    @Query(value = "SELECT count(ia) FROM IaImputacionesActividad ia WHERE ia.idProyecto = :idProyecto " +
            "AND ia.empleado.idPuesto IN :puestosAnalysts")
    boolean areAnalystsInProject(@Param("puestosAnalysts") List<Integer> puestosAnalysts, @Param("idProyecto") Integer idProyecto);

}
