package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface EstadoOfertaRepository extends JpaRepository<CtEstadosOferta, Integer> {

    /* Devuelve una lista con los estados de oferta activos (fechaBaja != null)*/
    @Query(value = "SELECT td FROM CtEstadosOferta td WHERE td.fechaBaja is null and td.idCiaUsuarioBaja is null ORDER BY td.nombre ASC")
    List<CtEstadosOferta> findAllFilterActives();

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtEstadosOferta ct SET ct.nombre = :nombre, " + "ct.idCiaUsuarioModi = :idCiaUsuarioModi " + "WHERE ct.idEstadoOferta = :idEstadoOferta")
    void updateEstadoOferta(@Param("idEstadoOferta") Integer idEstadoOferta, @Param("nombre") String nombre, @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtEstadosOferta ct SET ct.fechaBaja = null, ct.idCiaUsuarioBaja= null where ct.idEstadoOferta = :idEstadoOferta")
    void recreateProject(@Param("idEstadoOferta") Integer idEstadoOferta);


    @Modifying
    @Transactional
    @Query(value = "UPDATE CtEstadosOferta ct SET ct.fechaBaja = :fechaBaja, " + "ct.idCiaUsuarioBaja = :idCiaUsuarioBaja " + "WHERE ct.idEstadoOferta = :idEstadoOferta")
    void dischargeEstadoOferta(@Param("idEstadoOferta") Integer idEstadoOferta, @Param("fechaBaja") Date fechaBaja, @Param("idCiaUsuarioBaja") Integer idCiaUsuarioBaja);


    CtEstadosOferta findCtEstadosOfertaByNombre(String nombre);


    CtEstadosOferta findByIdEstadoOferta(Integer idEstadoOferta);


    CtEstadosOferta save(CtEstadosOferta estadosOferta);
}
