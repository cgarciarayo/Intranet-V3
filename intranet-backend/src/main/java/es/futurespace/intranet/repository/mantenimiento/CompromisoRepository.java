package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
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
public interface CompromisoRepository extends JpaRepository<CtCompromisos, Integer> {


    @Query(value = "SELECT p FROM CtCompromisos p where p.fechaBaja is null OR p.fechaBaja > current_date and " +
            "p.idCiaUsuarioBaja is null ORDER BY p.nombre ASC")
    List<CtCompromisos> searchActives();

    @Modifying
    @Transactional
    @Query(value = "UPDATE CtCompromisos ct SET ct.nombre = :nombre," +
            " ct.idCiaUsuarioModi = :idCiaUsuarioModi" +
            " WHERE ct.idCompromiso = :idCompromiso")
    void updateCompromisos(@Param("idCompromiso") Integer idCompromiso,
                           @Param("nombre") String nombre,
                           @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);



    CtCompromisos findCtCompromisosByNombre(String nombre);
}
