package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.ClClientes_beca;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface Cliente_becaRepository extends JpaRepository<ClClientes_beca, Integer> {
    //Todos los clientes
    List<ClClientes_beca> findByNombreIsNotNull();

    //Todos los clientes pero pageable
    Page<ClClientes_beca> findAll(Pageable pageable);

    //Clientes desde la fecha modi determinada
    Page<ClClientes_beca> findByFechaAltaGreaterThanEqualOrFechaModiGreaterThanEqual(LocalDateTime fechaAlta, LocalDateTime fechaModi, Pageable pageable);


    //Por fecha
    @Query("SELECT cl FROM ClClientes_beca cl WHERE cl.fechaAlta >= :inicio AND cl.fechaAlta < :fin")
    List<ClClientes_beca> findByFecha(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    //Por localidad
    List<ClClientes_beca> findByLocalidad(String Localidad);

    //Por provincia
    List<ClClientes_beca> findByProvincia(Optional<CtProvincias> provincia);

    //Por codigoPostal
    List<ClClientes_beca> findByCodigoPostal(String codigoPostal);

    //Por pais
    List<ClClientes_beca> findByPais(Optional<CtPaises> pais);

    //Por nombre
    List<ClClientes_beca> findByNombreLike(String nombre);

    //Por idCliente
    ClClientes_beca findByIdCliente(Integer idCliente);

    //Por telefono1
    List<ClClientes_beca> findByTelefono1Like(String telefono);

}
