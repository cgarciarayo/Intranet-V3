package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajesExternos;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface AcFichajesExternosRepository extends JpaRepository<AcFichajesExternos, Integer> {

    /**
     * Query para obtener el registro del ultimo fichaje
     *
     * @return el objeto AcFichajesExternos del ultimo registro
     */
    /*@Query(value = "SELECT * FROM AC_FICHAJES_EXTERNOS ORDER BY horaFichaje DESC LIMIT 1", nativeQuery = true)
    AcFichajesExternos obtenerUltimoFichaje();*/
    @Query("SELECT a FROM AcFichajesExternos a ORDER BY a.horaFichaje DESC")
    List <AcFichajesExternos> obtenerUltimoFichaje(Pageable primerElemento);
}
