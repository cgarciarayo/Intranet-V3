package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;


@Transactional
@Repository
public interface PuestosRepository extends JpaRepository<CtPuestos, Integer> {

    //Query para obtener los puestos activos, aquellos que no están dados de baja
    @Query(value = "SELECT p FROM CtPuestos p" +
            " WHERE (p.fechaBaja is null OR p.fechaBaja > CURRENT_TIMESTAMP) ORDER BY p.nombre ASC")
    List<CtPuestos> findAllActive();

    @Query(nativeQuery = true, value = "SELECT *  FROM CT_PUESTOS_H " +
            "WHERE idPuesto = :id AND costeHora IS NOT NULL AND fechaModi >= :fInicioProyecto ORDER BY fechaModi ASC LIMIT 1")
    Optional<CtPuestos> findHistoricalPuestoByDate(@Param("id") Integer id, @Param("fInicioProyecto") Date fInicioProyecto);

    @Query(nativeQuery = true, value = "SELECT CT_PUESTOS_H.costeHora  FROM CT_PUESTOS_H " +
            "WHERE idPuesto = :id AND CT_PUESTOS_H.costeHora IS NOT NULL AND fechaModi >= :fInicioProyecto ORDER BY fechaModi ASC LIMIT 1")
    BigDecimal costeHoraBycategoriaHistorico(@Param("fInicioProyecto") Date fInicioProyecto, @Param("id") Integer id);

    @Query("SELECT ct.costeHora FROM CtPuestos ct WHERE ct.idPuesto = :id")
    BigDecimal costeHoraByCategoria(@Param("id") Integer id);

    boolean existsByNombre(String nombre);

}
