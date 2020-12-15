package es.futurespace.intranet.repository.mantenimiento;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface EmpleadosPorManagerRepository {

//        @Query("SELECT DISTINCT er.emRolesPK.idEmpleadoCia FROM EmRoles er"
//                + " WHERE er.emRolesPK.rol = 'ROLE_MANAGER' AND er.emRolesPK.rol<>''"
//                + " ORDER BY er.emRolesPK.idEmpleadoCia ")
//        List<Integer> findIdEmpleadosManager();

}
