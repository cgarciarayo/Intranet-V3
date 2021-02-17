package es.futurespace.intranet.repository.rentabilidad;
import es.futurespace.intranet.entity.proyectos.RtOfertas;
import es.futurespace.intranet.entity.proyectos.RtOfertasPk;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface RtOfertasRepository extends JpaRepository<RtOfertas, RtOfertasPk> {
//
//    @Query(value = "SELECT count(r) > 0 FROM RtOfertas r " +
//            "WHERE r.rtOfertasPk.idProyecto = :idProyecto AND r.rtOfertasPk.idTipoCal = :idTipocal AND r.rtOfertasPk.mes = :fMes")
//    boolean rentOfertaByIds(@Param("idProyecto") int idProyecto,@Param("idTipocal") int idTipocal, @Param("fMes") Date fMes);
//
//    @Modifying
//    @Query(nativeQuery = true, value = "INSERT INTO RT_OFERTAS (RT_OFERTAS.idProyecto, RT_OFERTAS.idTipoCal, RT_OFERTAS.mes, RT_OFERTAS.valor, RT_OFERTAS.idUsuarioAlta) " +
//            "VALUE (:idProyecto, :idTipocal, :fMes, :valor, :idUsualta)")
//    void save(@Param("idProyecto") int idProyecto, @Param("idTipocal") int idTipocal, @Param("fMes") Date fMes, @Param("valor") BigDecimal valor, @Param("idUsualta") int idUsualta);
//
//    @Modifying
//    @Query(value = "UPDATE RtOfertas r SET r.rtOfertasPk.idProyecto = :idProyecto, r.rtOfertasPk.idTipoCal = :idTipocal, r.rtOfertasPk.mes = :fMes, r.valor = :valor, r.idUsumodi = :idUsumodi WHERE r.rtOfertasPk.idProyecto = :idProyecto AND r.rtOfertasPk.idTipoCal = :idTipocal AND r.rtOfertasPk.mes = :fMes")
//    void update(@Param("idProyecto") int idProyecto, @Param("idTipocal") int idTipocal, @Param("fMes") Date fMes, @Param("valor") BigDecimal valor, @Param("idUsumodi") int idUsumodi);
//
//    //Obtener lso datos para enviar a FRONT
//    @Query(value = "SELECT o.rtOfertasPk.idTipoCal, o.rtOfertasPk.mes, o.valor FROM RtOfertas o " +
//            "WHERE o.rtOfertasPk.idProyecto = :idProyecto")
//    List<RtEjecuciones> findAllById(@Param("idProyecto") int idProyecto);
//
//    @Query(value = "SELECT o FROM RtOfertas o " +
//            "WHERE o.rtOfertasPk.idProyecto = :idProyecto")
//    List<RtOfertas> findById(@Param("idProyecto") int idProyecto);
//
//    @Query(value = "SELECT o FROM RtOfertas o " +
//            "WHERE o.proyecto.idProyectoPadre = :idPadre")
//    List<RtOfertas> getDatosHijos(@Param("idPadre") long idPadre);
//
//    @Query(value = "SELECT r.valor  " +
//            "FROM RtOfertas r " +
//            "WHERE r.rtOfertasPk.idProyecto = :idProyecto " +
//            "AND r.rtOfertasPk.idTipoCal = :idTipocal " +
//            "AND r.rtOfertasPk.mes = :mes")
//    BigDecimal findValorByPK(@Param("idProyecto") int idProyecto, @Param("idTipocal") int idTipocal, @Param("mes") Date mes);

}
