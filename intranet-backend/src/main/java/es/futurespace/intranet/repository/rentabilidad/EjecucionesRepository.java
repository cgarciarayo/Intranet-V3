package es.futurespace.intranet.repository.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface EjecucionesRepository extends JpaRepository<RtEjecuciones, Integer> {


    /**
     * Método para obtener un registro de ejecuciones por su id
     * @param idEjecucion el id del registro
     * @return un objeto RtEjecuciones
     */
    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.idEjecucion = :idEjecucion ")
    RtEjecuciones getEjecucionById(@Param("idEjecucion") int idEjecucion);

    /**
     * Método para obtener la lista de ejecuciones de un proyecto
     * @param idProyecto el id del proyecto
     * @return la lista con las ejecuciones para ese proyecto
     */
    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto ")
    List<RtEjecuciones> getEjecucionesByIdProyecto(@Param("idProyecto") int idProyecto);



}
