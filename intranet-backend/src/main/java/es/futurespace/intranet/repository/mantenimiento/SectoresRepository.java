package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface SectoresRepository extends JpaRepository<CtSectores, Integer> {

    @Query(value = """
            SELECT s FROM CtSectores s where s.fechaBaja IS NULL or s.fechaBaja < current_date AND \
            s.idCiaUsuarioBaja is NULL order by s.idSector\
            """)
    List<CtSectores> findAllActive();

    // Método que actualiza el nombre de un sector y el idCiaUsuarioModi
    @Modifying
    @Transactional
    @Query(value = """
            UPDATE CtSectores ct SET ct.nombre = :nombre, \
            ct.idCiaUsuarioModi = :idCiaUsuarioModi \
            WHERE ct.idSector = :idSector\
            """)
    void updateSector(@Param("idSector") Integer idSector,
                      @Param("nombre") String nombre,
                      @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    // Método que actualiza la fecha de baja de un sector y el idCiaUsuarioBaja
    @Modifying
    @Transactional
    @Query(value = """
            UPDATE CtSectores ct SET ct.fechaBaja = :fechaBaja, \
            ct.idCiaUsuarioBaja = :idCiaUsuarioBaja \
            WHERE ct.idSector = :idSector\
            """)
    void dischargeSector(@Param("idSector") Integer idSector,
                         @Param("fechaBaja") Date fechaBaja,
                         @Param("idCiaUsuarioBaja") Integer idCiaUsuarioBaja);

    boolean existsByNombre(String nombre);

    @Query(value = """
            SELECT count(s)>0 FROM CtSectores s where s.fechaBaja IS NULL AND s.nombre = :nombre """)
    boolean existsByNombreAndFechaBajaNull(String nombre);

    @Query(value = """
            SELECT count(s)>0 FROM CtSectores s where s.fechaBaja IS NOT NULL AND s.nombre = :nombre """)
    boolean existsByNombreAndFechaBajaNotNull(String nombre);

    CtSectores findByNombre(String nombre);

    @Query("SELECT count(s) > 0 FROM CtSectores s WHERE s.nombre = :nombre AND s.idSector != :idSector AND (s.fechaBaja IS NULL OR s.fechaBaja > CURRENT_DATE)")
    boolean existsByNombreAndDifferentId(@Param("nombre") String nombre, @Param("idSector") Integer idSector);
}