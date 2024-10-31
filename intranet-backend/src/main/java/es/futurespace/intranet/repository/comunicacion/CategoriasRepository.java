package es.futurespace.intranet.repository.comunicacion;

import es.futurespace.intranet.entity.comunicacion.CmCategorias;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public interface CategoriasRepository extends JpaRepository<CmCategorias,Integer> {

}
