package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.entity.mantenimiento.CtTiposCliente;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface ClienteRepository extends JpaRepository<ClClientes, Integer> {

    //Obtiene un Cliente por su id
    ClClientes findByIdCliente(Integer idCliente);

    //Obtiene un Cliente por su nombre
    ClClientes findByNombreLike(String nombre);

    //Devuelve la lista de clientes con paginación dependiendo del parámetro
    // que se introduzca en el filtro de búsqueda
    @Query(value = "SELECT * FROM CL_CLIENTES cl LEFT OUTER JOIN CT_TIPOS_CLIENTE ct ON cl.idTipoCliente = ct.idTipoCliente " +
                   "LEFT OUTER JOIN CT_SECTORES s ON cl.idSector= s.idSector WHERE CAST(cl.idCliente as CHAR) LIKE %:userTextFilter% " +
                   "or cl.nombre LIKE %:userTextFilter% or cl.cif LIKE %:userTextFilter%  or ct.nombre LIKE %:userTextFilter% " +
                   "or s.nombre LIKE %:userTextFilter%", nativeQuery = true)
    Page<ClClientes> findClientesPageable(Pageable pageable, @Param("userTextFilter") String userTextFilter);


    //Devuelve una lista con los idClente
    @Query(value = "SELECT cl.idCliente FROM ClClientes cl")
    List<Integer> findAllIdsCliente();

    //Actualiza los datos de un cliente
    @Modifying
    @Query(value = "UPDATE ClClientes ct SET " +
            "ct.nombre = :nombre, ct.cif=:cif, ct.direccion=:direccion, ct.localidad=:localidad, " +
            "ct.codigoPostal=:codigoPostal, ct.provincia=:provincia, ct.pais=:pais, " +
            "ct.telefono1=:telefono1, ct.telefono2=:telefono2, ct.fax=:fax, ct.web=:web, " +
            "ct.tipoCliente=:idTipoCliente, ct.sector=:idSector, ct.empleadoTAM=:idCiaEmpleadoTamSdm, " +
            "ct.exCliente=:exCliente, ct.idCiaUsuarioModi=:idCiaUsuarioModi " +
            "WHERE ct.idCliente=:idCliente")
    void updateCliente(@Param("idCliente") Integer idCliente,
                       @Param("nombre") String nombre,
                       @Param("cif") String cif,
                       @Param("direccion") String direccion,
                       @Param("localidad") String localidad,
                       @Param("codigoPostal") String codigoPostal,
                       @Param("provincia") CtProvincias provincia,
                       @Param("pais") CtPaises pais,
                       @Param("telefono1") String telefono1,
                       @Param("telefono2") String telefono2,
                       @Param("fax") String fax,
                       @Param("web") String web,
                       @Param("idTipoCliente") CtTiposCliente idTipoCliente,
                       @Param("idSector") CtSectores idSector,
                       @Param("idCiaEmpleadoTamSdm") EmEmpleados idCiaEmpleadoTamSdm,
                       @Param("exCliente") Boolean exCliente,
                       @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    //Devuelve una lista de idCliente si pertenecen a la lista de idsCliente
    @Query(value = "SELECT c.idCliente FROM ClClientes c WHERE c.idCliente IN(:idsCliente)")
    List<Integer> getNumberValidClients(@Param("idsCliente") List<Integer> idsCliente);

    //Devuelve una lista de idCliente si pertenecen a la lista de idsCliente a través del idCiaEmpleadoTamSdm
    @Query(value = "SELECT c.idCliente FROM ClClientes c WHERE c.idCliente IN(:idsCliente)" +
            "AND c.idCiaEmpleadoTamSdm =:idCiaEmpleadoTamSdm")
    List<Integer> getNumberValidClientsfromTAM(@Param("idsCliente") List<Integer> idsCliente,
                                               @Param("idCiaEmpleadoTamSdm") Integer idCiaEmpleadoTamSdm) ;

}
