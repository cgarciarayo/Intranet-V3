package es.futurespace.intranet.repository.migracion;

import es.futurespace.intranet.entity.proyectos.PrOfertas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * Repositorio utilizado para la migración de la tabla PR_OFERTAS al dataverso
 */
@Repository
public interface OfertaMigracionRepository extends JpaRepository<PrOfertas, Integer> {
    List<PrOfertas> findByFechaModiAfterAndFechaAltaAfter(Date fechaModi, Date fechaAlta);

    List<PrOfertas> findByFechaModiAfter(Date fechaModi);

    List<PrOfertas> findByFechaAltaAfter(Date fechaAlta);

    List<PrOfertas> findByIdProyecto(Integer idProyecto);

    List<PrOfertas> findByFechaAltaAndIdCiaUsuarioAlta(Date fechaAlta, Integer idCiaUsuarioAlta);

    List<PrOfertas> findByFechaModiAndIdCiaUsuarioModi(Date fechaModi, Integer idCiaUsuarioModi);

    List<PrOfertas> findByIdResponsableComercial(Integer idResponsable);
}
