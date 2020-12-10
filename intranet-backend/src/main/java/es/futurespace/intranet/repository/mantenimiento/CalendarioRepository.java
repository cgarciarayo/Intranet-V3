package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CalendarioPK;
import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface CalendarioRepository extends JpaRepository<ClCalendario, CalendarioPK> {

    //List<ClCalendario> findAllByCalendarioPK_IdOficina();

    //List<ClCalendario> findByCalendarioPKIdOficina();

    @Query(value = "SELECT dia FROM ClCalendario dia WHERE dia.calendarioPK.idOficina = 1")
    List<ClCalendario> getDiasMadrid();

    @Query(value = "SELECT dia FROM ClCalendario dia WHERE dia.calendarioPK.idOficina = 2")
    List<ClCalendario> getDiasCuenca();
}
