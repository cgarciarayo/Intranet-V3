package es.futurespace.intranet.repository.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.RtEjecucionesRentApiDTO;
import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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
    Page<RtEjecucionesRent> findByIdProyecto(Integer id, Pageable page);

    //Por id de rentabilidad
    Page<RtEjecucionesRent> findByIdTipoCalculoRentabilidad(Pageable pageable,Integer id);

    //Por id de usuario alta
    Page<RtEjecucionesRent> findByIdCiaUsuarioAlta(Integer id, Pageable page);

    //Por id de usuario alta
    Page<RtEjecucionesRent> findByIdCiaUsuarioModi(Integer id, Pageable page);

    //Por fecha de alta e id de usuario alta
    @Query("SELECT rt FROM RtEjecucionesRent rt WHERE rt.fechaAlta >=:inicio AND rt.idCiaUsuarioAlta = :idCiaUsuarioAlta")
    Page<RtEjecucionesRent> findByFechaAltaAndIdAlta(@Param("inicio")Date inicio, @Param("idCiaUsuarioAlta") Integer idCiaUsuarioAlta, Pageable page);

    //Por fecha de modi e id de usuario modi
    @Query("SELECT rt FROM RtEjecucionesRent rt WHERE rt.fechaModi >=:inicio AND rt.idCiaUsuarioModi = :idCiaUsuarioModi")
    Page<RtEjecucionesRent> findByFechaModiAndIdModi(@Param("inicio")Date inicio, @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi, Pageable page);

    //Por fecha de alta
    @Query("SELECT rt FROM RtEjecucionesRent rt WHERE rt.fechaAlta >=:inicio AND rt.fechaAlta <=:fin")
    Page<RtEjecucionesRent> findByFechaAltaAnioMesDia(@Param("inicio")Date inicio, @Param("fin") Date fin, Pageable page);

    //Por fecha de modi
    @Query("SELECT rt FROM RtEjecucionesRent rt WHERE rt.fechaModi >=:inicio AND rt.fechaModi <=:fin")
    Page<RtEjecucionesRent> findByFechaModiAnioMesDia(@Param("inicio")Date inicio, @Param("fin") Date fin, Pageable page);

    //Posterior fecha de alta
    @Query("SELECT rt FROM RtEjecucionesRent rt WHERE rt.fechaAlta >=:fecha")
    Page <RtEjecucionesRent> findByFechaAltaPosterior(@Param("fecha")Date fecha, Pageable page);

    //Previo fecha de alta
    @Query("SELECT rt FROM RtEjecucionesRent rt WHERE rt.fechaAlta <=:fecha")
    Page<RtEjecucionesRent> findByFechaAltaPrevia(@Param("fecha")Date fecha, Pageable page);

    //Posterior fecha de modi
    @Query("SELECT rt FROM RtEjecucionesRent rt WHERE rt.fechaModi >=:fecha")
    Page<RtEjecucionesRent> findByFechaModiPosterior(@Param("fecha")Date fecha, Pageable page);

    //Previo fecha de mod
    @Query("SELECT rt FROM RtEjecucionesRent rt WHERE rt.fechaModi <=:fecha")
    Page<RtEjecucionesRent> findByFechaModiPrevia(@Param("fecha")Date fecha, Pageable page);

    //---ESCRITURA
    @Transactional
    @Modifying
    @Query("UPDATE RtEjecucionesRent rt SET rt.idProyecto = :#{#ejecucion.idProyecto}, rt.idTipoCalculoRentabilidad = :#{#ejecucion.idTipoCalculoRentabilidad}, rt.valor = :#{#ejecucion.valor}, rt.mes = :#{#ejecucion.mes}, rt.idCiaUsuarioModi = :idModi, rt.fechaModi = :fechaModi " +
            "WHERE rt.idCiaUsuarioAlta = :id AND rt.fechaAlta >= :fecha")
    int updateByIdAndFecha(@Param("idModi") Integer idModi, @Param("fechaModi") Date fechaModi, @Param("id") Integer id, @Param("fecha") Date fecha, @Param("ejecucion") RtEjecucionesRentApiDTO ejecucion);
}
