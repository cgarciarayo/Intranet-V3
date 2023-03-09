package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;

@Repository
@Transactional
public interface TipoCalculoRentabilidadRepository extends JpaRepository<CtTipoCalculoRentabilidad, Integer> {

    CtTipoCalculoRentabilidad findByIdTipoCalculoRent(Integer idTipoCalculoRentabilidad);

    CtTipoCalculoRentabilidad findByDescripcion(String descripcion);

    int removeCtTipoCalculoRentabilidadByIdTipoCalculoRent(Integer idTipoCalculoRentabilidad);

    boolean existsByDescripcion(String descripcion);
}