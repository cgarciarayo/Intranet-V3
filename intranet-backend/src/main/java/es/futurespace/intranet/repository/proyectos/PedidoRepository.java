package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.proyectos.PrPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface PedidoRepository extends JpaRepository<PrPedido, Integer> {

    @Query(value = "SELECT p FROM PrPedido p WHERE p.idProyecto = :idProyecto AND p.fechaBaja IS NULL")
    List<PrPedido> findActiveByIdPro(@Param("idProyecto") Integer idProyecto);

}
