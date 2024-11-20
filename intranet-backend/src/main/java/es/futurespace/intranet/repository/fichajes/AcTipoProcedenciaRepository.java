package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcTipoProcedencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AcTipoProcedenciaRepository extends JpaRepository<AcTipoProcedencia, Integer> {
    AcTipoProcedencia findByIdProcedencia(Integer idProcedencia);
}

