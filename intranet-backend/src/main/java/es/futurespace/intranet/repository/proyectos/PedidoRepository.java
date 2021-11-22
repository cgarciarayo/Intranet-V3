package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.proyectos.PrPedidos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface PedidoRepository extends JpaRepository<PrPedidos, Integer> {

    @Query(value = "SELECT p FROM PrPedidos p WHERE p.idProyecto = :idProyecto AND p.fechaBaja IS NULL")
    List<PrPedidos> findActiveByIdPro(@Param("idProyecto") Integer idProyecto);

}
