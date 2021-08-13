package es.futurespace.intranet.repository.mantenimiento.calendario;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Repository
@Transactional
public interface TiposJornadasRepository extends JpaRepository<CaTiposJornadas, Integer> {

    // Busca los tipos de jornada correspondientes a la oficina y el año de entrada
    @Query("SELECT ca FROM CaTiposJornadas ca " +
            "WHERE ca.periodoAplicacion = :periodoAplicacion " +
            "AND ca.idOficina = :idOficina")
    List<CaTiposJornadas> findByIdOfficeAndYear(@Param("idOficina") Integer idOficina,
                                                @Param("periodoAplicacion") Integer periodoAplicacion);

    // Busca el tipo de jornada correspondientes a la oficina, el año y el nombre de entrada
    @Query("SELECT ca FROM CaTiposJornadas ca " +
            "WHERE ca.periodoAplicacion = :periodoAplicacion " +
            "AND ca.idOficina = :idOficina " +
            "AND ca.nombre LIKE :nombre")
    CaTiposJornadas findWorkdayTypesByIdOfficeYearName(@Param("nombre") String nombre,
                                                       @Param("idOficina") Integer idOficina,
                                                       @Param("periodoAplicacion") Integer periodoAplicacion);
    // Actualiza las horas de un tipo de jornada determinado por su id
    @Modifying
    @Query("UPDATE CaTiposJornadas ca " +
            "SET ca.horas = :horas, ca.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE ca.idTipoJornada = :idTipoJornada ")
    void updateHoursById(@Param("idTipoJornada") Integer idTipoJornada,
                                    @Param("horas") BigDecimal horas,
                                    @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

}
