package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtValores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Transactional
public interface ValoresRepository extends JpaRepository<CtValores, Integer> {

    @Query("SELECT ct.valor from CtValores ct where ct.idValor = :idValores")
    int findCtValoresValueById(@Param("idValores") Integer idValores);

    Optional<CtValores> findByClaveAndTipo(String clave, Integer tipo);

    boolean existsByClave(String clave);
}
