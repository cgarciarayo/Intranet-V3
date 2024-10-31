package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajesErroneos;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
@Transactional

public interface AcFichajesErroneosRepository extends JpaRepository<AcFichajesErroneos, Integer> {

    /**
     * Query para obtener todos los fichajes erróneos en un periodo de tiempo determinado.
     *
     * @param fechaInicio fecha con la que se determina el primer día del que se obtendrán los fichajes
     * @param fechaFin    fecha con la que se determina el último día del que se obtendrán los fichajes
     * @return lista con los fichajes erróneos.
     */
    @Query("SELECT ac FROM AcFichajesErroneos ac WHERE ac.horaFichaje BETWEEN :fechaInicio AND :fechaFin ORDER BY ac.horaFichaje ASC")
    List<AcFichajesErroneos> obtenerFichajesErroneosEntreFechas(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin);

    /**
     * Query para obtener el registro del ultimo fichaje
     *
     * @return el objeto AcFichajesErroneos del ultimo registro
     */
    /*@Query(value = "SELECT * FROM AC_FICHAJES_ERRONEOS ORDER BY horaFichaje DESC LIMIT 1", nativeQuery = true)
    AcFichajesErroneos obtenerUltimoFichaje();*/
    @Query("SELECT a FROM AcFichajesErroneos a ORDER BY a.horaFichaje DESC")
    List <AcFichajesErroneos> obtenerUltimoFichaje(Pageable primerElemento);
}
