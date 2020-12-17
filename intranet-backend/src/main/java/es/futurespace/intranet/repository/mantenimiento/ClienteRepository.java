package es.futurespace.intranet.repository.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtClientes;
import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.entity.mantenimiento.CtTipoCliente;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Set;

@Repository
@Transactional
public interface ClienteRepository extends JpaRepository<CtClientes, Integer> {
/*
    public CtClientes findByDescripcionLike(@Param("Descripcion") String descripcion);

    public CtClientes findByCifLike(@Param("Cif") String cif);

    @Query(value = "SELECT p FROM CtClientes p " +
            "WHERE p.idCliente LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(p.nombre) LIKE LOWER(CONCAT('%',:query,'%'))")
    public Page<CtClientes> search(@Param("query") String query, @Param("pageable") Pageable pageable);

    @Query(value = "SELECT c.idCliente FROM CtClientes c")
    public List<Long> findAllIdsCliente();

    @Query(value = "SELECT c FROM CtClientes c WHERE c.empleadoTAM.id = :idTAM")
    public List<CtClientes> findAllClienteByTAM(@Param("idTAM") long idTAM);

    @Query(nativeQuery = true, value = "SELECT * FROM PR_CLIENTES WHERE ID_CLIENTE IN (SELECT ID_CLIENTE FROM PR_PROYECTOS WHERE ID_SECCION in (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM = :idPM))")
    public Set<CtClientes> findAllClienteByPM(@Param("idPM") long idPM);

*/
    CtClientes findByIdCliente(Integer idCliente);
    CtClientes findByNombreLike(String nombre);

    @Query(value = "SELECT c.idCliente FROM CtClientes c")
    List<Long> findAllIdsCliente();
//
//    @Modifying
//    @Query(value = "UPDATE CtClientes ct SET " +
//            "ct.nombre = :nombre, ct.cif=:cif, ct.direccion=:direccion, ct.localidad=:localidad, " +
//            "ct.codigoPostal=:codigoPostal, ct.provincia=:provincia, ct.pais=:pais, " +
//            "ct.telefono1=:telefono1, ct.telefono2=:telefono2, ct.fax=:fax, ct.area=:area, ct.web=:web, " +
//            "ct.idTipoCliente=:idTipoCliente, ct.idSector=:idSector, ct.idCiaEmpleadoTAM=:idCiaEmpleadoTAM, " +
//            "ct.exCliente=:exCliente, ct.idCiaUsuarioModi=:idCiaUsuarioModi " +
//            "WHERE ct.idCliente=:idCliente")
//    void updateCliente(@Param("idCliente") Integer idCliente,
//                       @Param("nombre") String nombre,
//                       @Param("cif") String cif,
//                       @Param("direccion") String direccion,
//                       @Param("localidad") String localidad,
//                       @Param("codigoPostal") String codigoPostal,
//                       @Param("provincia") String provincia,
//                       @Param("pais") String pais,
//                       @Param("telefono1") String telefono1,
//                       @Param("telefono2") String telefono2,
//                       @Param("fax") String fax,
//                       @Param("area") String area,
//                       @Param("web") String web,
//                       @Param("idTipoCliente") CtTipoCliente idTipoCliente,
//                       @Param("idSector") CtSectores idSector,
//                       @Param("idCiaEmpleadoTAM") EmEmpleados idCiaEmpleadoTAM,
//                       @Param("exCliente") Boolean exCliente,
//                       @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);
}
