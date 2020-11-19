package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;

@Repository
@Transactional
public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {

  Empleado findByIdEmpleadoCia(Integer idEmpleadoCia);

  @Query("SELECT e FROM Empleado e WHERE e.email = :email AND (e.fechaBajaCia is null OR e.fechaBajaCia >= CURDATE())")
  Empleado findByEmailAndActive(@Param("email") String email);

}
