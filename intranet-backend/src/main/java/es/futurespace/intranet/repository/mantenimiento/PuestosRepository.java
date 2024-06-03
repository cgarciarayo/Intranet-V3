package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

import java.util.Date;
import java.util.List;


@Transactional
@Repository
public interface PuestosRepository extends JpaRepository<CtPuestos, Integer> {

    @Query(value = "SELECT p FROM CtPuestos p ORDER BY p.nombre ASC")
    List<CtPuestos> findAll();

    //Query para obtener los puestos activos, aquellos que no están dados de baja
    @Query(value = """
            SELECT p FROM CtPuestos p\
             WHERE (p.fechaBaja is null OR p.fechaBaja > CURRENT_TIMESTAMP) ORDER BY p.nombre ASC\
            """)
    List<CtPuestos> findAllActive();

    @Query(value = "SELECT p FROM CtPuestos p ORDER BY p.nombre ASC")
    List<CtPuestos> findAllPuestos();

    /*@Query(nativeQuery = true, value = "SELECT costeHora FROM CT_PUESTOS_H " +
            "WHERE idPuesto = :id AND costeHora IS NOT NULL AND periodo = :periodo ORDER BY fechaModi DESC LIMIT 1")
    double findHistoricalPuestoByDate(@Param("id") Integer id, @Param("periodo") Integer periodo);*/
    @Query("""
            SELECT pu.costeHora FROM CtPuestos pu \
            WHERE pu.idPuesto = :id AND pu.costeHora IS NOT NULL AND pu.periodo = :periodo ORDER BY pu.fechaModi DESC\
            """)
    List <Double> findHistoricalPuestoByDate(@Param("id") Integer id, @Param("periodo") Integer periodo, Pageable primerElemento);

    boolean existsByNombre(String nombre);

    @Query(value = "SELECT count(p)>0 FROM CtPuestos p where p.fechaBaja IS NULL AND p.nombre = :nombre")
    boolean existsByNombreAndFechaBajaNull(String nombre);

    @Query(value = "SELECT count(p)>0 FROM CtPuestos p where p.fechaBaja IS NOT NULL AND p.nombre = :nombre")
    boolean existsByNombreAndFechaBajaNotNull(String nombre);

    CtPuestos findByNombre(String nombre);

    // Método que actualiza la fecha de baja de un sector y el idCiaUsuarioBaja
    @Modifying
    @Transactional
    @Query(value = """
            UPDATE CtPuestos p SET p.fechaBaja = :fechaBaja, \
            p.idCiaUsuarioBaja = :idCiaUsuarioBaja \
            WHERE p.idPuesto = :idPuesto\
            """)
    void updatePuesto(@Param("idPuesto") Integer idPuesto,

                         @Param("fechaBaja") Date fechaBaja,
                         @Param("idCiaUsuarioBaja") Integer idCiaUsuarioBaja);

}
