package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmRoles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

/**
 * Esta clase es el repository de EmRoles que sirve de interfaz para realizar operaciones con la base de datos y la tabla
 * EM_ROLES
 */
@Repository
@Transactional
public interface RolesRepository extends JpaRepository<EmRoles, Integer> {

  @Query("SELECT DISTINCT er.emRolesPK.idEmpleadoCia FROM EmRoles er"
          + " WHERE er.emRolesPK.rol != 'ROLE_USER' AND er.emRolesPK.rol<>''"
          + " ORDER BY er.emRolesPK.idEmpleadoCia ")
  List<Integer> findIdEmpleadosNotUser();


}
