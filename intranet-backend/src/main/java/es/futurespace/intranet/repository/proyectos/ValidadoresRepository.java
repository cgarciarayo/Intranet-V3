package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.proyectos.EmpleadosProyectoId;
import es.futurespace.intranet.entity.proyectos.Validadores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Optional;


@Repository
@Transactional
public interface ValidadoresRepository extends JpaRepository<Validadores, Long> {

	Validadores findByEpid(EmpleadosProyectoId epid);

    @Query("SELECT ep.epid.proyecto.id FROM Validadores ep WHERE ep.epid.empleado.id = :id")
    List<Long> findProyectosByIdValidador(@Param("id") Long id);

	@Query("SELECT ep.epid.proyecto.id FROM Validadores ep WHERE ep.epid.empleado.id = :id")
	Optional <List<Long>> findProyectosByIdValidadorOptional(@Param("id") Long id);

	@Query("SELECT DISTINCT ep.epid.empleado.id FROM Validadores ep")
	List<Long> getIdValidadores();

	@Query("SELECT ep FROM Validadores ep WHERE ep.epid.proyecto.id = :id")
	List<Validadores> findByIdProyecto(@Param("id") Long id);

	@Query("SELECT ep FROM Validadores ep WHERE ep.epid.empleado.id = :id")
	List<Validadores> findByIdValidador(@Param("id") Long id);

	@Query("SELECT ep FROM Validadores ep WHERE ep.epid.proyecto.id = :id")
	Validadores findValidadorById(@Param("id") Long id);
}
