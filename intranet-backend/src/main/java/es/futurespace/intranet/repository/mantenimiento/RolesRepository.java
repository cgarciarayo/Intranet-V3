package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmRolesEmpleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

/**
 * Esta clase es el repository de EmRoles que sirve de interfaz para realizar operaciones con la base de datos y la tabla
 * EM_ROLES_EMPLEADO
 */
@Repository
@Transactional
public interface RolesRepository extends JpaRepository<EmRolesEmpleado, Integer> {

  @Query("SELECT DISTINCT er.idCiaEmpleado FROM EmRolesEmpleado er"
          + " WHERE er.idRol != 8 "
          + " ORDER BY er.idCiaEmpleado ")
  List<Integer> findIdEmpleadosNotUser();


}
