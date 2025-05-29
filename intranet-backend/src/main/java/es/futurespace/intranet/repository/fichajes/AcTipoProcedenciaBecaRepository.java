package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcTipoProcedencia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AcTipoProcedenciaBecaRepository extends JpaRepository<AcTipoProcedencia, Integer> {
    // Métodos de repositorio específicos para AcTipoProcedencia si fueran necesarios
}