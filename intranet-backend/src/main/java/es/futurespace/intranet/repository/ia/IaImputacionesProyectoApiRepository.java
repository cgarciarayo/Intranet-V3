package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface IaImputacionesProyectoApiRepository extends JpaRepository<IaImputacionesProyectos, Integer> {

    @Query(value = "SELECT * FROM IA_IMPUTACIONES_PROYECTO", nativeQuery = true)
    Page<IaImputacionesProyectos> findAll(Pageable pageable);


    IaImputacionesProyectos findByIdImputacionProyecto(Integer id);

    List<IaImputacionesProyectos> findByIdCiaUsuarioAlta(Integer id);

    Page<IaImputacionesProyectos> findByIdCiaValidador(Integer id, Pageable pageable);

    Page<IaImputacionesProyectos> findByFechaAltaBetween(Date start, Date end, Pageable pageable);
}
