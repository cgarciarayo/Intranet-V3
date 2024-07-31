package es.futurespace.intranet.repository.comunicacion;

import es.futurespace.intranet.entity.comunicacion.CmNotificaciones;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
@Transactional
public interface NotificacionesRepository extends JpaRepository <CmNotificaciones,Integer> {

    List<CmNotificaciones> findByActivoTrue();


}
