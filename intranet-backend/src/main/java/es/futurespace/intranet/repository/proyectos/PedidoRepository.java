package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.proyectos.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @Query(value = "SELECT p from Pedido p where p.proyecto.id = :idPro and p.fBaja is null")
    List<Pedido> findActiveByIdPro(@Param("idPro") Long idPro);

    @Query("SELECT p.proyecto.id FROM Pedido p")
    public List<Long> findIdsProyectos();

    @Query(value = "SELECT distinct p.proyecto.id from Pedido p where p.fBaja is null")
    List<Long> tienePedidos();

    @Query(value = "SELECT p.url from Pedido p where p.proyecto.id = :idPro and p.fBaja is null")
    List<String> findUrlsByIdPro(@Param("idPro") Integer idPro);
}
