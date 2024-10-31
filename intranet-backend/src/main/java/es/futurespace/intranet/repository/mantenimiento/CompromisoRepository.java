package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

@Repository
@Transactional
public interface CompromisoRepository extends JpaRepository<CtCompromisos, Integer> {


    @Query(value = """
            SELECT p FROM CtCompromisos p where (p.fechaBaja is null OR p.fechaBaja > current_date) AND \
            p.idCiaUsuarioBaja is null AND p.nombre like %:userTextFilter% ORDER BY p.nombre ASC\
            """)
    Page<CtCompromisos> getCompromisosActivos(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT p FROM CtCompromisos p where p.nombre like %:userTextFilter% ORDER BY p.nombre ASC")
    Page<CtCompromisos> getCompromisos(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE CtCompromisos ct SET ct.nombre = :nombre,\
             ct.idCiaUsuarioModi = :idCiaUsuarioModi\
             WHERE ct.idCompromiso = :idCompromiso\
            """)
    void updateCompromisos(@Param("idCompromiso") Integer idCompromiso,
                           @Param("nombre") String nombre,
                           @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    CtCompromisos findCtCompromisosByNombre(String nombre);
}
