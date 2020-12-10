package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface PeticionesVacacionesRepository extends JpaRepository<EmPeticionesVacaciones, Integer> {

    @Query(value = "SELECT peticiones FROM EmPeticionesVacaciones peticiones WHERE peticiones.empleado.idEmpleadoCia = :idEmpleadoCia")
    List<EmPeticionesVacaciones> findPeticionesVacacionesAñoEnCurso(@Param("idEmpleadoCia") Integer idEmpleadoCia);
}
