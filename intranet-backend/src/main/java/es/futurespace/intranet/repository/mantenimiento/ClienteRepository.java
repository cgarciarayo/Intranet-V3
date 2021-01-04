package es.futurespace.intranet.repository.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CltClientes;
import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.entity.mantenimiento.CtTipoCliente;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface ClienteRepository extends JpaRepository<CltClientes, Integer> {

    CltClientes findByIdCliente(Integer idCliente);
    CltClientes findByNombreLike(String nombre);

    @Query(value = "SELECT c.idCliente FROM CltClientes c")
    List<Long> findAllIdsCliente();

    @Modifying
    @Query(value = "UPDATE CltClientes ct SET " +
            "ct.nombre = :nombre, ct.cif=:cif, ct.direccion=:direccion, ct.localidad=:localidad, " +
            "ct.codigoPostal=:codigoPostal, ct.provincia=:provincia, ct.pais=:pais, " +
            "ct.telefono1=:telefono1, ct.telefono2=:telefono2, ct.fax=:fax, ct.area=:area, ct.web=:web, " +
            "ct.tipoCliente=:idTipoCliente, ct.sector=:idSector, ct.empleadoTAM=:idCiaEmpleadoTAM, " +
            "ct.exCliente=:exCliente, ct.idCiaUsuarioModi=:idCiaUsuarioModi " +
            "WHERE ct.idCliente=:idCliente")
    void updateCliente(@Param("idCliente") Integer idCliente,
                       @Param("nombre") String nombre,
                       @Param("cif") String cif,
                       @Param("direccion") String direccion,
                       @Param("localidad") String localidad,
                       @Param("codigoPostal") String codigoPostal,
                       @Param("provincia") String provincia,
                       @Param("pais") String pais,
                       @Param("telefono1") String telefono1,
                       @Param("telefono2") String telefono2,
                       @Param("fax") String fax,
                       @Param("area") String area,
                       @Param("web") String web,
                       @Param("idTipoCliente") CtTipoCliente idTipoCliente,
                       @Param("idSector") CtSectores idSector,
                       @Param("idCiaEmpleadoTAM") EmEmpleados idCiaEmpleadoTAM,
                       @Param("exCliente") Boolean exCliente,
                       @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);


}
