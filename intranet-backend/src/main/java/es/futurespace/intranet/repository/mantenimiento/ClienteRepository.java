package es.futurespace.intranet.repository.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    public Cliente findByDescripcionLike(@Param("Descripcion") String descripcion);

    public Cliente findByCifLike(@Param("Cif") String cif);

    @Query(value = "SELECT p FROM Cliente p " +
            "WHERE p.id LIKE CONCAT('%',:query,'%') " +
            "OR LOWER(p.descripcion) LIKE LOWER(CONCAT('%',:query,'%'))")
    public Page<Cliente> search(@Param("query") String query, @Param("pageable") Pageable pageable);

    @Query(value = "SELECT c.id FROM Cliente c")
    public List<Long> findAllIdsCliente();

    @Query(value = "SELECT c FROM Cliente c WHERE c.empleadoTAM.id = :idTAM")
    public List<Cliente> findAllClienteByTAM(@Param("idTAM") long idTAM);

    @Query(nativeQuery = true, value = "SELECT * FROM PR_CLIENTES WHERE ID_CLIENTE IN (SELECT ID_CLIENTE FROM PR_PROYECTOS WHERE ID_SECCION in (SELECT idUnidadEjecucion FROM CT_UNIDADES_EJECUCION WHERE idCiaPM = :idPM))")
    public Set<Cliente> findAllClienteByPM(@Param("idPM") long idPM);




}
