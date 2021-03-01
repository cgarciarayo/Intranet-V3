package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface CalendarioRepository extends JpaRepository<ClCalendario, Integer> {

    //Devuelve todas las jornadas del calendario
    @Query(value = "SELECT dias FROM ClCalendario dias WHERE dias.nombre= 'Jornada Normal'" +
            "OR dias.nombre= 'Jornada Reducida'" +
            "OR dias.nombre= 'Jornada Intensiva'")
    List<ClCalendario> getAllDias();

    //Devuelve todas las jornadas de la oficina Madrid(1)
    @Query(value = "SELECT dia FROM ClCalendario dia WHERE dia.idOficina = 1 AND " +
            "(dia.nombre= 'Jornada Normal' " +
            "OR dia.nombre= 'Jornada Reducida' " +
            "OR dia.nombre= 'Jornada Intensiva')")
    List<ClCalendario> getJornadasMadrid();

    //Devuelve todos los dias de la oficina Madrid(1)
    @Query(value = "SELECT dia FROM ClCalendario dia WHERE dia.idOficina = 1 AND " +
            "(dia.nombre= 'Dia Future' " +
            "OR dia.nombre= 'Dia Festivo' " +
            "OR dia.nombre= 'Caducidad')")
    List<ClCalendario> getDiasMadrid();

    //Devuelve todas las jornadas de la oficina Cuenca(2)
    @Query(value = "SELECT dia FROM ClCalendario dia WHERE dia.idOficina = 2 AND " +
            "(dia.nombre= 'Jornada Normal' " +
            "OR dia.nombre= 'Jornada Reducida' " +
            "OR dia.nombre= 'Jornada Intensiva')")
    List<ClCalendario> getJornadasCuenca();

    //Devuelve todos los dias de la oficina Cuenca(2)
    @Query(value = "SELECT dia FROM ClCalendario dia WHERE dia.idOficina = 2 AND " +
            "(dia.nombre= 'Dia Future' " +
            "OR dia.nombre= 'Dia Festivo' " +
            "OR dia.nombre= 'Caducidad')")
    List<ClCalendario> getDiasCuenca();

    //Devuelve los id de las jornadas en un intervalo
    @Query(value = "SELECT jornada.idCalendario FROM ClCalendario jornada WHERE " +
            "jornada.fechaInicio >= :fechaInicio AND jornada.fechaFin <= :fechaFin AND jornada.idOficina = :idOficina " +
            "AND (jornada.nombre = 'Jornada Normal' " +
            "OR jornada.nombre= 'Jornada Reducida' " +
            "OR jornada.nombre= 'Jornada Intensiva')")
    List<Integer> getIdsJornadasEnIntervalo(@Param("fechaInicio")Date fechaInicio,
                                            @Param("fechaFin")Date fechaFin,
                                            @Param("idOficina")Integer idOficina);

    @Modifying
    @Transactional
    @Query(value = "UPDATE ClCalendario cl SET " +
            "cl.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE cl.idCalendario = :idCalendario ")
    void updateDia(@Param("idCalendario")Integer idCalendario,
                   @Param("idCiaUsuarioModi")Integer idCiaUsuarioModi);

    @Modifying
    @Transactional
    @Query(value = "UPDATE ClCalendario cl SET " +
            "cl.fechaInicio = :fechaInicio, cl.fechaFin = :fechaFin, " +
            "cl.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE cl.idCalendario = :idCalendario ")
    void updateJornada(@Param("idCalendario")Integer idCalendario,
                       @Param("fechaInicio")Date fechaInicio,
                       @Param("fechaFin")Date fechaFin,
                       @Param("idCiaUsuarioModi")Integer idCiaUsuarioModi);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM ClCalendario cl WHERE cl.idCalendario = :idCalendario ")
    void deleteDia(@Param("idCalendario")Integer idCalendario);

    @Query(value = "SELECT count(c) FROM ClCalendario c " +
            " WHERE c.idOficina=:procedencia AND ((:fechaInicio BETWEEN c.fechaInicio AND c.fechaFin) " +
            " OR (:fechaFin BETWEEN c.fechaInicio AND c.fechaFin) " +
            " OR ((c.fechaInicio BETWEEN :fechaInicio AND :fechaFin) AND (c.fechaFin BETWEEN :fechaInicio AND :fechaFin)) ) " +
            " AND c.nombre like 'Dia Future%'")
    Integer countDiasEnUnIntervalo(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin,
                                   @Param("procedencia")Integer procedencia);

    @Query(value = "SELECT c.numeroHoras from ClCalendario c " +
            "WHERE (:fecha between c.fechaInicio AND c.fechaFin) AND (c.idOficina = :idOficina)" +
            "AND c.nombre like 'Jornada%' ")
    BigDecimal HorasCalculadasProcedencia(@Param("fecha")java.sql.Date fecha, @Param("idOficina") Integer idOficina);


    @Query(value = "SELECT c.fechaInicio FROM ClCalendario c " +
            "WHERE c.nombre LIKE 'Caducidad' AND c.idOficina = :idOficina")
    java.sql.Date getFechaCaducidad(@Param("idOficina") Integer idOficina);
}
