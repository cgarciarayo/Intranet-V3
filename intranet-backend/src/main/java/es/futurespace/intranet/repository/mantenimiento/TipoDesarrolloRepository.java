package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface TipoDesarrolloRepository extends JpaRepository<CtTiposDesarrollo, Integer> {

    /* Devuelve una lista con los tipos de desarrollo activos (fechaBaja != null)*/
    @Query(value = "SELECT td FROM CtTiposDesarrollo td WHERE td.fechaBaja is null ORDER BY td.nombre ASC")
    List<CtTiposDesarrollo> findAllFilterActives();

    Optional<CtTiposDesarrollo> findByNombre(String nombre);

    boolean existsByNombre(String nombre);

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtTiposDesarrollo ct SET ct.nombre = :nombre, " +
            "ct.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE ct.idTipoDesarrollo = :idTipoDesarrollo")
    void updateTipoDesarrollo(@Param("idTipoDesarrollo") Integer idTipoDesarrollo,
                              @Param("nombre") String nombre,
                              @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtTiposDesarrollo ct SET ct.fechaBaja = :fechaBaja, " +
            "ct.idCiaUsuarioBaja = :idCiaUsuarioBaja " +
            "WHERE ct.idTipoDesarrollo = :idTipoDesarrollo")
    void dischargeTipoDesarrollo(@Param("idTipoDesarrollo") Integer idTipoDesarrollo,
                                 @Param("fechaBaja") Date fechaBaja,
                                 @Param("idCiaUsuarioBaja") Integer idCiaUsuarioBaja);

}
