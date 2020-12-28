package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface CalendarioRepository extends JpaRepository<ClCalendario, Integer> {

    @Query(value = "SELECT dia FROM ClCalendario dia WHERE dia.idOficina = 1 AND " +
            "(dia.nombre= 'Jornada Normal' " +
            "OR dia.nombre= 'Jornada Reducida' " +
            "OR dia.nombre= 'Jornada Intensiva')")
    List<ClCalendario> getJornadasMadrid();

    @Query(value = "SELECT dia FROM ClCalendario dia WHERE dia.idOficina = 1 AND " +
            "(dia.nombre= 'Dia Future' " +
            "OR dia.nombre= 'Dia Festivo' " +
            "OR dia.nombre= 'Caducidad')")
    List<ClCalendario> getDiasMadrid();

    @Query(value = "SELECT dia FROM ClCalendario dia WHERE dia.idOficina = 2 AND " +
            "(dia.nombre= 'Jornada Normal' " +
            "OR dia.nombre= 'Jornada Reducida' " +
            "OR dia.nombre= 'Jornada Intensiva')")
    List<ClCalendario> getJornadasCuenca();

    @Query(value = "SELECT dia FROM ClCalendario dia WHERE dia.idOficina = 2 AND " +
            "(dia.nombre= 'Dia Future' " +
            "OR dia.nombre= 'Dia Festivo' " +
            "OR dia.nombre= 'Caducidad')")
    List<ClCalendario> getDiasCuenca();

    @Modifying
    @Transactional
    @Query(value = "UPDATE ClCalendario cl SET cl.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE cl.idCalendario = :idCalendario ")
    void updateDia(@Param("idCalendario")Integer idCalendario,
                   @Param("idCiaUsuarioModi")Integer idCiaUsuarioModi);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM ClCalendario cl WHERE cl.idCalendario = :idCalendario ")
    void deleteDia(@Param("idCalendario")Integer idCalendario);
}
