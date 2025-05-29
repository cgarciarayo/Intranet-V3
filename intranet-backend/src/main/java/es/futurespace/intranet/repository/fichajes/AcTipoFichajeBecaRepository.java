package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcTipoFichaje;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AcTipoFichajeBecaRepository extends JpaRepository<AcTipoFichaje, Integer> {
    // Métodos de repositorio específicos para AcTipoFichaje si fueran necesarios
}