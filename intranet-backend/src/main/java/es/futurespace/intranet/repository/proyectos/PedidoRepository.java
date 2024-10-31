package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.proyectos.PrPedidos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface PedidoRepository extends JpaRepository<PrPedidos, Integer> {

    @Query(value = "SELECT p FROM PrPedidos p WHERE p.idProyecto = :idProyecto AND p.fechaBaja IS NULL")
    List<PrPedidos> findActiveByIdPro(@Param("idProyecto") Integer idProyecto);

    @Query(value = """
            SELECT NEW PrPedidos(p.id, p.uri, p.idProyecto, p.fechaAlta, p.idCiaUsuarioModi, p.empleadoAlta, p.fechaBaja) \
            FROM PrPedidos p WHERE p.idProyecto = :idProyecto AND p.fechaBaja IS NULL\
            """)
    List<PrPedidos> findActiveByIdProLimited(@Param("idProyecto") Integer idProyecto);

    @Query("Select p.uri FROM PrPedidos p WHERE p.idProyecto = :idProyecto AND p.fechaBaja IS NULL order by p.fechaModi DESC, p.fechaAlta DESC")
    List<String> findLastActiveOrders(@Param("idProyecto") Integer idProyecto);
    @Query("Select p.id FROM PrPedidos p WHERE p.idProyecto = :idProyecto AND p.fechaBaja IS NULL order by p.fechaModi DESC, p.fechaAlta DESC")
    List<String> findLastActiveOrderId(@Param("idProyecto") Integer idProyecto);

    @Transactional
    @Modifying
    @Query("UPDATE PrPedidos o SET o.uri=:uri, o.idCiaUsuarioModi=:idCiaUsuarioModi WHERE o.id=:idPedido")
    void editOrder(@Param("idPedido") Integer idPedido, @Param("uri") String uri, @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);



    /**************************************************************************************
     * Modificación: ya no se requiere una copia de seguridad, por lo que se ha cambiado  *
     * la Query de "update" que actualizaba la fecha de baja, por la Query "delete"       *
     * que elimina por completo el documento de la BBDD.                                  *
     **************************************************************************************/
    @Transactional
    @Modifying
    //@Query("UPDATE PrPedidos pedido SET pedido.fechaBaja=:fechaBaja, pedido.idCiaUsuarioBaja=:idCiaUsuarioBaja WHERE pedido.id=:idPedido")
    @Query("DELETE from PrPedidos pedido where pedido.id=:idPedido")
    void bajaOrder(@Param("idPedido") Integer idPedido/*, @Param("fechaBaja") Date fechaBaja, @Param("idCiaUsuarioBaja") Integer idCiaUsuarioBaja*/);



    @Transactional
    @Modifying
    @Query("UPDATE PrPedidos pedido SET pedido.fechaBaja = :fechaBaja, pedido.idCiaUsuarioBaja=:idCiaUsuarioBaja WHERE pedido.id = :idPedido")
    void activeOrder(@Param("idPedido") Integer idPedido, @Param("fechaBaja") Date fechaBaja, @Param("idCiaUsuarioBaja") Integer idCiaUsuarioBaja);


}
