package es.futurespace.intranet.repository.oficinas;

import es.futurespace.intranet.entity.oficinas.CtOficinas;
import es.futurespace.intranet.utils.constants.Constants;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface OficinasRepository extends JpaRepository<CtOficinas, Integer> {

    @Query(value = "SELECT o FROM CtOficinas o WHERE o.idOficina NOT IN (" + Constants.ID_OFICINA_0 + ")")
    List<CtOficinas> getEmployeesOffices();

}
