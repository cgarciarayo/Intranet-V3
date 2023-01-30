package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;


@Transactional
@Repository
public interface PuestosRepository extends JpaRepository<CtPuestos, Integer> {

    //Query para obtener los puestos activos, aquellos que no están dados de baja
    @Query(value = "SELECT p FROM CtPuestos p" +
            " WHERE (p.fechaBaja is null OR p.fechaBaja > CURRENT_TIMESTAMP) ORDER BY p.nombre ASC")
    List<CtPuestos> findAllActive();

    //Query para actualizar un puesto seleccionándolo por id
    @Modifying
    @Query(value = "UPDATE CtPuestos ct SET ct.nombre = :nombre," +
            " ct.idCiaUsuarioModi=:idCiaUsuarioModi," +
            " ct.conRentabilidad=:conRentabilidad," +
            " ct.costeHora=:costeHora" +
            " WHERE ct.idPuesto = :idPuesto")
    void updatePuestos(@Param("idPuesto") Integer idPuesto,
                       @Param("nombre") String nombre,
                       @Param("conRentabilidad") Boolean conRentabilidad,
                       @Param("costeHora") BigDecimal costeHora,
                       @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Query(nativeQuery = true, value = "SELECT CT_PUESTOS_H.costeHora  FROM CT_PUESTOS_H " +
            "WHERE idPuesto = :id AND CT_PUESTOS_H.costeHora IS NOT NULL AND fechaModi >= :fInicioProyecto ORDER BY fechaModi ASC LIMIT 1")
    BigDecimal costeHoraBycategoriaHistorico(@Param("fInicioProyecto") java.util.Date fInicioProyecto, @Param("id") Integer id);

    @Query("SELECT ct.costeHora FROM CtPuestos ct WHERE ct.idPuesto = :id")
    BigDecimal costeHoraByCategoria(@Param("id") Integer id);

    boolean existsByNombre(String nombre);

}
