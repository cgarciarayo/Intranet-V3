package es.futurespace.intranet.repository.fichajes;

import es.futurespace.intranet.entity.fichajes.AcUsuariosExternos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface GestionTarjetasRepository  extends JpaRepository<AcUsuariosExternos, Integer> {

    //Obtiene una tarjtea de visita por su tarjeta
    AcUsuariosExternos findByTarjetaLike(String tarjeta);

    @Query("SELECT t FROM AcUsuariosExternos t WHERE t.idUsuario = :id")
     AcUsuariosExternos findExternalUserById(@Param("id") Integer id);

    // Obtiene la lista de usuarios externos activos en el momento de la consulta
    @Query("SELECT e FROM AcUsuariosExternos e WHERE e.fechaBaja IS NULL OR e.fechaBaja > CURRENT_DATE")
    List<AcUsuariosExternos> getAllActiveExternalUsers();


}
