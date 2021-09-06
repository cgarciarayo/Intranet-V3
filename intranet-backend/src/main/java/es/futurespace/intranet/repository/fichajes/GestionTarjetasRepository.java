package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.entity.fichajes.AcUsuariosExternos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface GestionTarjetasRepository  extends JpaRepository<AcTarjetas, Integer> {

    //Obtiene una tarjtea de visita por su tarjeta
    AcTarjetas findByTarjetaLike(String tarjeta);

    @Query("SELECT t FROM AcTarjetas t WHERE t.idUsuario = :id")
    AcTarjetas findGestCardById(@Param("id") Integer id);

    // Obtiene la lista de usuarios externos activos en el momento de la consulta
    @Query("SELECT t FROM AcTarjetas t WHERE (t.idUsuario IS NOT NULL) AND (t.fechaBaja IS NULL OR t.fechaBaja > CURRENT_DATE)")
    List<AcTarjetas> getAllActiveGestCards();

    @Query("SELECT t FROM AcTarjetas t WHERE (t.idCiaEmpleado IS NOT NULL) AND (t.fechaBaja IS NULL OR t.fechaBaja > CURRENT_DATE)")
    List<AcTarjetas> getAllActiveEmployeeCards();





}
