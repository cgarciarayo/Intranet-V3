package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface TipoDesarrolloRepository extends JpaRepository<CtTiposDesarrollo, Integer>{

    /* Devuelve una lista con los tipos de desarrollo activos (fechaBaja != null)*/
    @Query(value="SELECT td FROM CtTiposDesarrollo td WHERE td.fechaBaja is null ORDER BY nombre ASC")
    List<CtTiposDesarrollo> findAllFilterActives();


}
