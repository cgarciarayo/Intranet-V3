package es.futurespace.intranet.repository.fichajes;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;

@Repository
@Transactional
public interface GestionTarjetasRepository  extends JpaRepository {
}
