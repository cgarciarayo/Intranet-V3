package es.futurespace.intranet.repository.mantenimiento;

import javax.transaction.Transactional;

import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Transactional
public interface TipoProyectoRepository extends JpaRepository<CtTiposProyecto, Integer>{

    @Query(value="SELECT tp FROM CtTiposProyecto tp WHERE tp.nombre like :Nombre and tp.fechaBaja is null")
    public CtTiposProyecto findByNombreLike(@Param("Nombre") String descripcion);

    @Query("SELECT tp FROM CtTiposProyecto tp WHERE tp.fechaBaja IS NULL")
    public List<CtTiposProyecto> findAllWhereFechaBajaIsNull();

    // Method that will return the project types in asc order
    public List<CtTiposProyecto> findByOrderByNombreAsc();


}
