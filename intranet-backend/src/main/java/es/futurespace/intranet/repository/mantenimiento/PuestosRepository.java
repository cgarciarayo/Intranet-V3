package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

import java.util.List;


@Transactional
@Repository
public interface PuestosRepository extends JpaRepository<CtPuestos, Integer> {

    @Override
    @NonNull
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
}
