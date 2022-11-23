package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.proyectos.CtTransicionEstadosProyecto;
import es.futurespace.intranet.entity.proyectos.CtTransicionEstadosProyectoPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public interface CtTransicionEstadosProyectoRepository extends JpaRepository<CtTransicionEstadosProyecto, CtTransicionEstadosProyectoPK> {

    @Query(nativeQuery = true, value = "SELECT CT_TRANSICION_ESTADOS_PROYECTO.idSiguienteEstadoProyecto FROM CT_TRANSICION_ESTADOS_PROYECTO " +
            "WHERE CT_TRANSICION_ESTADOS_PROYECTO.idEstadoProyecto = :idEstadoActualProyecto")
    List<Integer> getSiguienteEstadoByEstadoActual(@Param("idEstadoActualProyecto") Integer idEstadoActualProyecto);

}
