package es.futurespace.intranet.repository.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtClientes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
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
@Query(value = "SELECT c.id FROM CtClientes c")
public List<Long> findAllIdsCliente();

}
