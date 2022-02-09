package es.futurespace.intranet.repository.solicitudes;

import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface SolicitudesSobreesfuerzo extends JpaRepository<EmDiasSobreesfuerzo, Integer> {

    /** Consulta todas las solicitudes con el estado especificado **/
    @Query(value = "SELECT ss from EmDiasSobreesfuerzo ss where ss.idEstado = :idEstado")
    List<EmDiasSobreesfuerzo> getSolicitudesSobreesfuerzoByIdEstado(@Param("idEstado") Integer idEstado);



}
