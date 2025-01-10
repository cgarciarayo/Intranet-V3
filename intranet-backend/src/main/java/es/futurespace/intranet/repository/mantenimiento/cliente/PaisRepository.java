package es.futurespace.intranet.repository.mantenimiento.cliente;


import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface PaisRepository extends JpaRepository<CtPaises, Integer> {

    /**
     * Devuelve una lista con todos los países ordenados alfabéticamente
     */
    @Query(value = "SELECT ps FROM CtPaises ps ORDER BY ps.nombre")
    List<CtPaises> getAllPaisesOrderByName();

    /**
     * Devuelve el nombre de un país según su id
     */
    @Query(value = "SELECT ps.nombre FROM CtPaises ps WHERE ps.idPais = :idPais")
    String getNombrePaisByIdPais(@Param("idPais") Integer idPais);
}
