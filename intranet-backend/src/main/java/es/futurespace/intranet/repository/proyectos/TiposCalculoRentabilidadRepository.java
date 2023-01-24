package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TiposCalculoRentabilidadRepository extends JpaRepository<CtTipoCalculoRentabilidad, Integer> {
}
