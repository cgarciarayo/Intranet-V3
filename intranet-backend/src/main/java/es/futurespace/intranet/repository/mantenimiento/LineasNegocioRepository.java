package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface LineasNegocioRepository extends JpaRepository<CtLineasNegocio, Integer> {

    @Query(value = "SELECT p FROM CtLineasNegocio p WHERE p.idUnidadEjecucion = :unidadEjecucion")
    List<CtLineasNegocio> findAllByIdUnidadEjecucion(@Param("unidadEjecucion") Integer unidadEjecucion);

}