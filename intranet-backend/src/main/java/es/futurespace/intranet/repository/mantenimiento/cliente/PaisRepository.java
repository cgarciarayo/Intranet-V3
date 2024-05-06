package es.futurespace.intranet.repository.mantenimiento.cliente;


import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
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
}
