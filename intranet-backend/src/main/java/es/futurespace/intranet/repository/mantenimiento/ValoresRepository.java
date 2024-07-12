package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.entity.mantenimiento.CtValores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Transactional
public interface ValoresRepository extends JpaRepository<CtValores, Integer> {

    @Query("SELECT ct.valor from CtValores ct where ct.idValor = :idValores")
    int findCtValoresValueById(@Param("idValores") Integer idValores);

    Optional<CtValores> findByClaveAndTipo(String clave, Integer tipo);

    boolean existsByClave(String clave);

    /**
     * Query para buscar únicamente los valores que esten activos.
     * @return List<CtValores>
     */
    @Query(value = """
            SELECT ct FROM CtValores ct where ct.fechaBaja IS NULL AND \
            ct.idCiaUsuarioBaja is NULL\
            """)
    List<CtValores> findAllActive();

    /**
     * Query para buscar todos los valores pertenecientes a una clave.
     * @param clave
     * @return
     */
    @Query("SELECT ct FROM CtValores ct WHERE ct.clave = :clave")
    List<CtValores> findValoresByClave(@Param("clave") String clave);

}
