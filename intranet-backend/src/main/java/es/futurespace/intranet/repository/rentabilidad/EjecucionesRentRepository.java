package es.futurespace.intranet.repository.rentabilidad;

import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

public interface EjecucionesRentRepository extends JpaRepository<RtEjecucionesRent, Integer> {

    /**
     * Método para obtener la lista de ejecuciones de un proyecto
     *
     * @param idProyecto el id del proyecto
     * @return la lista con las ejecuciones para ese proyecto
     */
    @Query(value = "SELECT re FROM RtEjecucionesRent re WHERE re.idProyecto = :idProyecto ")
    List<RtEjecucionesRent> getEjecucionesByIdProyectoRent(@Param("idProyecto") Integer idProyecto);

    @Query( "SELECT ue FROM RtEjecucionesRent ue " +
            "WHERE (ue.fechaAlta >= :fecha OR ue.fechaModi >= :fecha) ")
    Page<RtEjecucionesRent> obtenerEjecucionesCreadasOModificadasDesde(@Param("fecha") Date fecha, Pageable pageable);

}

