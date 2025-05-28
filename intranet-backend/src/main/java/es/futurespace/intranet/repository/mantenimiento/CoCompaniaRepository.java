package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CoCompania;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface CoCompaniaRepository extends JpaRepository<CoCompania, Integer> {
    //FindAllCompanias
    Page<CoCompania> findAll(Pageable pageable);

    //GET por idCompania
    CoCompania findByIdCompania(Integer id);

    //GET por nombre igual o parcial
    Page<CoCompania> findByNombreStartingWithIgnoreCase(String nombre, Pageable pageable);

    //GET por cif
    CoCompania findByCif(String cif);

    //GET por codigo postal parcial o igual
    Page<CoCompania> findByCodigoPostalStartingWith(String codigoPostal, Pageable pageable);

    //GET por idCiaEmpleado, fecha alta y fecha baja null por defecto
    Page<CoCompania> findByIdCiaUsuarioAltaAndFechaAltaGreaterThanEqualAndFechaBajaIsNull(
            Integer idCiaUsuarioAlta, Date fechaAlta, Pageable pageable
    );

    //GET por idCiaEmpleado, fecha alta y fecha baja null por defecto
    Page<CoCompania> findByIdCiaUsuarioAltaAndFechaAltaGreaterThanEqualAndFechaBaja(
            Integer idCiaUsuarioAlta, Date fechaAlta, Date fechaBaja, Pageable pageable
    );

    //GET por fecha modi mayor o igual que, no se usa porque siempre es null fechaModi
    //Page<CoCompania> findByFechaModiGreaterThanEqual(Date fechaModi, Pageable pageable);

}
