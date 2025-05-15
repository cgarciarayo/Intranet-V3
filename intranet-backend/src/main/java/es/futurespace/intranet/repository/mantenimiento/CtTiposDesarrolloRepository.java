package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface CtTiposDesarrolloRepository extends JpaRepository<CtTiposDesarrollo, Integer> {

    //Obtener todos los datos paginados
    Page<CtTiposDesarrollo> findAll(Pageable pageable);

    //Obtener por id del campo clave
    CtTiposDesarrollo findByIdTipoDesarrollo(Integer id);

    //Obtener por fechaALta
    Page<CtTiposDesarrollo> findByFechaAltaBetween(Date inicio, Date fin, Pageable pageable);

    //Obtener por IdCiaUsuarioAlta
    Page<CtTiposDesarrollo> findByIdCiaUsuarioAlta(Integer id, Pageable pageable);

    //Obtener por idCiaEmpleado, fechaInicio y fechaBaja
    Page<CtTiposDesarrollo> findByIdCiaUsuarioAltaAndFechaAltaBetween(Integer idCiaUsuarioAlta, Date fechaInicio, Date fechaFin, Pageable pageable);

    //Obtener por fechaModi
    Page<CtTiposDesarrollo> findByFechaModiGreaterThanEqual(Date fechaModi, Pageable pageable);

    //Obtener por idUsuario y fechaModi
    CtTiposDesarrollo findByFechaModiBetweenAndIdCiaUsuarioAlta(Date inicio, Date fin, Integer idCiaUsuarioAlta);
}
