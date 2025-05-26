package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Repository
public interface ApiCtEstadosOfertaRepository extends JpaRepository<CtEstadosOferta, Integer> {
    /*
    Busca todos los registros de la tabla CT_ESTADOS_OFERTA
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select eo from CtEstadosOferta eo")
    Page<CtEstadosOferta> getAllCtEstadosOferta(Pageable pageable);

    /*
    Busca un registro de la tabla CT_ESTADOS_OFERTA por su id
    @param idEstadoOferta
    @return: El registro pedido
    */
    @Query(value = "Select eo from CtEstadosOferta eo where eo.idEstadoOferta = :idEstadoOferta")
    CtEstadosOferta getCtEstadosOfertaByIdEstadoOferta(int idEstadoOferta);

    /*
    Busca un registro de la tabla CT_ESTADOS_OFERTA por su nombre
    @param nombre
    @return: El registro pedido
    */
    @Query(value = "Select eo from CtEstadosOferta eo where eo.nombre = :nombre")
    CtEstadosOferta getCtEstadosOfertaByNombre(String nombre);

    /*
    Busca todos los registros de la tabla CT_ESTADOS_OFERTA con una fechaAlta
    @param fechaAlta
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select eo from CtEstadosOferta eo where FUNCTION('DATE', eo.fechaAlta) = :fechaAlta")
    Page<CtEstadosOferta> getCtEstadosOfertaByFechaAlta(Date fechaAlta, Pageable pageable);

    /*
    Busca todos los registros de la tabla CT_ESTADOS_OFERTA con una fechaAlta
    @param fechaAlta
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select eo from CtEstadosOferta eo where eo.idCiaUsuarioAlta = :idCiaUsuarioAlta")
    Page<CtEstadosOferta> getCtEstadosOfertaByIdCiaUsuarioAlta(int idCiaUsuarioAlta, Pageable pageable);

    /*
    Busca todos los registros de la tabla CT_ESTADOS_OFERTA con una fechaModi
    @param fechaModi
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select eo from CtEstadosOferta eo where FUNCTION('DATE', eo.fechaModi) = :fechaModi")
    Page<CtEstadosOferta> getCtEstadosOfertaByFechaModi(Date fechaModi, Pageable pageable);

    /*
    Busca todos los registros de la tabla CT_ESTADOS_OFERTA a partir de una fechaModi
    @param fechaModi
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select eo from CtEstadosOferta eo where FUNCTION('DATE', eo.fechaModi) >= :fechaModi")
    Page<CtEstadosOferta> getCtEstadosOfertaSinceFechaModi(Date fechaModi, Pageable pageable);

    /*
    Busca todos los registros de la tabla CT_ESTADOS_OFERTA con una fechaModi
    @param fechaModi
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select eo from CtEstadosOferta eo where eo.idCiaUsuarioModi = :idCiaUsuarioModi")
    Page<CtEstadosOferta> getCtEstadosOfertaByIdCiaUsuarioModi(int idCiaUsuarioModi, Pageable pageable);

    /*
    Busca todos los registros de la tabla CT_ESTADOS_OFERTA con una fechaBaja
    @param fechaBaja
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select eo from CtEstadosOferta eo where FUNCTION('DATE', eo.fechaBaja) = :fechaBaja")
    Page<CtEstadosOferta> getCtEstadosOfertaByFechaBaja(Date fechaBaja, Pageable pageable);

    /*
    Busca todos los registros de la tabla CT_ESTADOS_OFERTA con una fechaBaja
    @param fechaBaja
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select eo from CtEstadosOferta eo where eo.idCiaUsuarioBaja = :idCiaUsuarioBaja")
    Page<CtEstadosOferta> getCtEstadosOfertaByIdCiaUsuarioBaja(int idCiaUsuarioBaja, Pageable pageable);

    /*
    Busca todos los ids de empleados de la tabla EM_EMPLEADOS
    @return: Lista con los ids de los empleados
    */
    @Query(value = "Select em.idCiaEmpleado from EmEmpleados em")
    List<Integer> getIdsEmpleados();

    /*
    Busca todos los ids de estados oferta de la tabla CT_ESTADOS_OFERTA
    @return: Lista con los ids de los estados oferta
    */
    @Query(value = "Select eo.idEstadoOferta from CtEstadosOferta eo")
    List<Integer> getIdsEstadosOferta();
}
