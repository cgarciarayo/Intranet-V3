package es.futurespace.intranet.repository.mantenimiento.calendario;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Repository
@Transactional
public interface TiposJornadasRepository extends JpaRepository<CaTiposJornadas, Integer> {

    // Busca los tipos de jornada correspondientes a la oficina y el año de entrada
    @Query("""
            SELECT ca FROM CaTiposJornadas ca \
            WHERE ca.periodoAplicacion = :periodoAplicacion \
            AND ca.idOficina = :idOficina\
            """)
    List<CaTiposJornadas> findByIdOfficeAndYear(@Param("idOficina") Integer idOficina,
                                                @Param("periodoAplicacion") Integer periodoAplicacion);

    // Busca el año mas reciente correspondiente a la oficina
    @Query("SELECT MAX(c.periodoAplicacion) FROM CaTiposJornadas c where c.idOficina = :idOficina")
    Integer getPeriodoAplicacion(@Param("idOficina") Integer idOficina);

    // Actualiza las horas de un tipo de jornada determinado por su id
    @Modifying
    @Query("""
            UPDATE CaTiposJornadas ca \
            SET ca.horas = :horas, ca.idCiaUsuarioModi = :idCiaUsuarioModi \
            WHERE ca.idTipoJornada = :idTipoJornada \
            """)
    void updateHoursById(@Param("idTipoJornada") Integer idTipoJornada,
                         @Param("horas") BigDecimal horas,
                         @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    //Activa los tipos de jornadas por idOficina y el periodo de aplicacion
    @Modifying
    @Query("""
            UPDATE CaTiposJornadas ca \
            SET ca.activo = true \
            WHERE ca.idOficina = :idOficina \
            AND ca.periodoAplicacion = :periodoAplicacion \
            """)
    void updateActivarTiposJornadasByIdOficinaAndPeriodoAplicacion(@Param("idOficina") Integer idOficina, @Param("periodoAplicacion") Integer periodoAplicacion);

    //Desactiva los tipos de jornadas por idOficina y el periodo de aplicacion
    @Modifying
    @Query("""
            UPDATE CaTiposJornadas ca \
            SET ca.activo = false \
            WHERE ca.idOficina = :idOficina \
            AND ca.periodoAplicacion = :periodoAplicacion \
            """)
    void updateDesactivarTiposJornadasByIdOficinaAndPeriodoAplicacion(@Param("idOficina") Integer idOficina, @Param("periodoAplicacion") Integer periodoAplicacion);


    CaTiposJornadas findByIdOficinaAndPeriodoAplicacionAndNombre(@Param("idOficina") Integer idOficina,
                                                                 @Param("periodoAplicacion") Integer periodoAplicacion,
                                                                 @Param("nombre") String nombre);

}
