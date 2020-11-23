package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface EstadoOfertaRepository extends JpaRepository<CtEstadosOferta, Integer>{

    /* Devuelve una lista con los estados de oferta activos (fechaBaja != null)*/
    @Query(value="SELECT td FROM CtEstadosOferta td WHERE td.fechaBaja is null ORDER BY nombre ASC")
    List<CtEstadosOferta> findAllFilterActives();


}
