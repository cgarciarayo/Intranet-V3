package es.futurespace.intranet.repository.oficinas;

import es.futurespace.intranet.entity.oficinas.CtOficinas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface OficinasRepository extends JpaRepository<CtOficinas, Integer> {

    @Query(value = "SELECT o FROM CtOficinas o WHERE o.idOficina NOT IN (0)")
    List<CtOficinas> getEmployeesOffices();

    @Query(value = "SELECT p FROM CtOficinas p WHERE p.idOficina = :idOficina")
    CtOficinas findOfficeById(@Param("idOficina") Integer idOficina);
}
