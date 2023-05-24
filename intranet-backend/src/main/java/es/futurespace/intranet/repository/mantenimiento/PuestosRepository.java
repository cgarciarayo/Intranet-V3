package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;


@Transactional
@Repository
public interface PuestosRepository extends JpaRepository<CtPuestos, Integer> {

    @Query(value = "SELECT p FROM CtPuestos p ORDER BY p.nombre ASC")
    List<CtPuestos> findAll();

    //Query para obtener los puestos activos, aquellos que no están dados de baja
    @Query(value = "SELECT p FROM CtPuestos p" +
            " WHERE (p.fechaBaja is null OR p.fechaBaja > CURRENT_TIMESTAMP) ORDER BY p.nombre ASC")
    List<CtPuestos> findAllActive();

    @Query(value = "SELECT p FROM CtPuestos p ORDER BY p.nombre ASC")
    List<CtPuestos> findAllPuestos();

    @Query(nativeQuery = true, value = "SELECT costeHora FROM CT_PUESTOS_H " +
            "WHERE idPuesto = :id AND costeHora IS NOT NULL AND periodo = :periodo ORDER BY fechaModi DESC LIMIT 1")
    double findHistoricalPuestoByDate(@Param("id") Integer id, @Param("periodo") Integer periodo);

    boolean existsByNombre(String nombre);

}
