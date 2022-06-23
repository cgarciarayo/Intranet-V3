package es.futurespace.intranet.repository.mantenimiento.cliente;

import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface ProvinciaRepository extends JpaRepository<CtProvincias, Integer> {

    /** Devuelve una lista con todos los países ordenados alfabéticamente */
    @Query(value = "SELECT pv FROM CtProvincias pv ORDER BY pv.nombre" )
    List<CtProvincias> getAllProvinciasOrderByName();
}
