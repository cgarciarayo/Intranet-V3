package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO;
import es.futurespace.intranet.dto.proyectos.CompaniaDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.mantenimiento.CoCompania;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface CompaniaRepository extends JpaRepository<CoCompania, Integer> {


    //Devuelve la lista de compañia con paginación dependiendo del parámetro que se introduce en el filtro de búsqueda
    @Query(value = "SELECT * FROM CO_COMPANIA co LEFT OUTER JOIN CT_SECTORES s ON co.idSector = s.idSector" +
            " WHERE CAST(co.idCompania as CHAR) LIKE %:userTextFilter% or co.nombre LIKE %:userTextFilter% " +
            "or co.cif LIKE %:userTextFilter% or s.nombre LIKE %:userTextFilter%", nativeQuery = true)
    Page<CoCompania> findCoCompaniaPageable(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    //Obtiene un Compañia por su nombre
    CoCompania findByNombreLike(String nombre);

    //Obtiene un Compañia por su CIF
    CoCompania findByCif(String cif);

    //Obtiene una compañia por su id
    CoCompania findByIdCompania(Integer idCompania);


}
