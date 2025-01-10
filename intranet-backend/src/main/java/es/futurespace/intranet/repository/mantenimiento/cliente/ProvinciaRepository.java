package es.futurespace.intranet.repository.mantenimiento.cliente;

import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface ProvinciaRepository extends JpaRepository<CtProvincias, Integer> {

    /**
     * Devuelve una lista con todos los países ordenados alfabéticamente
     */
    @Query(value = "SELECT pv FROM CtProvincias pv ORDER BY pv.nombre")
    List<CtProvincias> getAllProvinciasOrderByName();

    /**
     * Devuelve el nombre de una provincia según su id
     */
    @Query(value = "SELECT pv.nombre FROM CtProvincias pv WHERE pv.idProvincia = :idProvincia")
    String getNombreProvinciaByIdProvincia(@Param("idProvincia") Integer idProvincia);
}
