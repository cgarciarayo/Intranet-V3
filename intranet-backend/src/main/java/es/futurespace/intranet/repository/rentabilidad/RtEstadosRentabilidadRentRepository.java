package es.futurespace.intranet.repository.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidadRent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RtEstadosRentabilidadRentRepository extends JpaRepository<RtEstadosRentabilidadRent, Integer> {

    @Query(value = "SELECT r from RtEstadosRentabilidadRent r where r.idProyecto = :idProyecto")
    RtEstadosRentabilidadRent getEstadosRentabilidadByIDProyectoRent(@Param("idProyecto") Integer idProyecto);

}

