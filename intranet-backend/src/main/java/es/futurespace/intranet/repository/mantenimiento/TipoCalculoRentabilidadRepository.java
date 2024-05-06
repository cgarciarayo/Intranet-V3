package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface TipoCalculoRentabilidadRepository extends JpaRepository<CtTipoCalculoRentabilidad, Integer> {

    CtTipoCalculoRentabilidad findByIdTipoCalculoRent(Integer idTipoCalculoRentabilidad);

    @Query("SELECT tr FROM CtTipoCalculoRentabilidad tr WHERE tr.idTipoCalculoRent > 0 AND tr.prioridad IS NOT NULL")
    List<CtTipoCalculoRentabilidad> findAllExceptNone();

    @Override
    List<CtTipoCalculoRentabilidad> findAll();

    CtTipoCalculoRentabilidad findByDescripcion(String descripcion);

    @Query("SELECT tr FROM CtTipoCalculoRentabilidad tr WHERE tr.puesto.idPuesto = :idPuesto")
    Optional<CtTipoCalculoRentabilidad> findByPuesto(@Param("idPuesto") Integer idPuesto);

    int removeCtTipoCalculoRentabilidadByIdTipoCalculoRent(Integer idTipoCalculoRentabilidad);

    boolean existsByDescripcion(String descripcion);
}