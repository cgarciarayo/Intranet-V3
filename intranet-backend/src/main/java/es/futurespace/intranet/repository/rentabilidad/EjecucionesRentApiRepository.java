package es.futurespace.intranet.repository.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

public interface EjecucionesRentApiRepository extends JpaRepository<RtEjecucionesRent, Integer> {

    //---LECTURA

    //All con páginas
    Page<RtEjecucionesRent> findAll(Pageable pageable);

    //Por id de ejecución
    RtEjecucionesRent findByIdEjecucion(Integer id);

    //Por id de proyecto
    List<RtEjecucionesRent> findByIdProyecto(Integer id);

    //Por id de rentabilidad
    Page<RtEjecucionesRent> findByIdTipoCalculoRentabilidad(Pageable pageable,Integer id);

    //Por id de usuario alta
    List<RtEjecucionesRent> findByIdCiaUsuarioAlta(Integer id);

    //Por id de usuario alta
    List<RtEjecucionesRent> findByIdCiaUsuarioModi(Integer id);

    //Por fecha de alta
    @Query("SELECT rt FROM RtEjecucionesRent rt WHERE rt.fechaAlta >=:inicio AND rt.fechaAlta <=:fin")
    List<RtEjecucionesRent> findByFechaAltaAnioMesDia(@Param("inicio")Date inicio, @Param("fin") Date fin);

    //Por fecha de modi
    @Query("SELECT rt FROM RtEjecucionesRent rt WHERE rt.fechaModi >=:inicio AND rt.fechaModi <=:fin")
    List<RtEjecucionesRent> findByFechaModiAnioMesDia(@Param("inicio")Date inicio, @Param("fin") Date fin);

    //Posterior fecha de alta
    @Query("SELECT rt FROM RtEjecucionesRent rt WHERE rt.fechaAlta >=:fecha")
    List<RtEjecucionesRent> findByFechaAltaPosterior(@Param("fecha")Date fecha);

    //Previo fecha de alta
    @Query("SELECT rt FROM RtEjecucionesRent rt WHERE rt.fechaAlta <=:fecha")
    List<RtEjecucionesRent> findByFechaAltaPrevia(@Param("fecha")Date fecha);

    //Posterior fecha de modi
    @Query("SELECT rt FROM RtEjecucionesRent rt WHERE rt.fechaModi >=:fecha")
    List<RtEjecucionesRent> findByFechaModiPosterior(@Param("fecha")Date fecha);

    //Previo fecha de mod
    @Query("SELECT rt FROM RtEjecucionesRent rt WHERE rt.fechaModi <=:fecha")
    List<RtEjecucionesRent> findByFechaModiPrevia(@Param("fecha")Date fecha);

    //---ESCRITURA
}
