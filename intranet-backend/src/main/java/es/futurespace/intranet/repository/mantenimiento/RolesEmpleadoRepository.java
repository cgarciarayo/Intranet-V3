package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmRolesEmpleado;
import es.futurespace.intranet.utils.constants.EmpleadoConstants;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;

/**
 * Esta clase es el repository de EmRoles que sirve de interfaz para realizar operaciones con la base de datos y la tabla
 * EM_ROLES_EMPLEADO
 */
@Repository
@Transactional
public interface RolesEmpleadoRepository extends JpaRepository<EmRolesEmpleado, Integer> {

    @Modifying
    @Query(value = "DELETE FROM EmRolesEmpleado er WHERE er.idRol = :idRol AND er.idCiaEmpleado = :idCiaEmpleado")
    void deleteEmRolesEmpleadoByIdRolAndIdCiaEmpleado(@Param("idRol") Integer idRol, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    List<EmRolesEmpleado> findByIdRolAndIdCiaEmpleado(Integer idRol, Integer idCiaEmpleado);

    @Query(value = """
            SELECT er.idRol FROM EmRolesEmpleado er \
            WHERE er.idCiaEmpleado = :idCiaEmpleado\
            """)
    List<Integer> findIdRolesByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "SELECT er.idCiaEmpleado FROM EmRolesEmpleado er WHERE er.idRol = "+ EmpleadoConstants.ROL_JEFE_PROYECTO +"")
    List<Integer> findIdCiaRtsByRol();

    @Query(value = "SELECT er.idCiaEmpleado FROM EmRolesEmpleado er WHERE er.idRol = "+EmpleadoConstants.ROL_RESP_COMERCIAL +"")
    List<Integer> findIdCiaRcsByRol();

    @Query(value ="SELECT COUNT(er) from EmRolesEmpleado er WHERE er.idCiaEmpleado = :idCiaEmpleado and er.idRol = 1")
    Integer isAdmin(@Param("idCiaEmpleado")Integer idCiaEmpleado);

    /**
     * Query que recupera una lista de los nombre de los roles que tiene un empleado.
     * @param idCiaEmpleado id del empleado.
     **/
    @Query(value = """
                    SELECT ro.nombre FROM EmRolesEmpleado re JOIN CtRoles ro ON re.idRol = ro.idRol \
                    WHERE re.idCiaEmpleado = :idCiaEmpleado\
                    """)
    List<String> findNombreRolesByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

}
