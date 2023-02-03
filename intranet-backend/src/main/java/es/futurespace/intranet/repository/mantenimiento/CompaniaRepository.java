package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CoCompania;
import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface CompaniaRepository extends JpaRepository<CoCompania, Integer> {


    //Devuelve la lista de compañia con paginación dependiendo del parámetro que se introduce en el filtro de búsqueda y fecha de baja es nula.
    /*
    @Query(value = "SELECT * FROM CO_COMPANIA co LEFT OUTER JOIN CT_SECTORES s ON co.idSector = s.idSector" +
            " WHERE CAST(co.idCompania as CHAR) LIKE %:userTextFilter% is null or co.nombre LIKE %:userTextFilter% " +
            "or co.cif LIKE %:userTextFilter% or s.nombre LIKE %:userTextFilter%", nativeQuery = true)
    Page<CoCompania> findCoCompaniaPageable(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    */
    @Query(value = "SELECT * FROM CO_COMPANIA co LEFT OUTER JOIN CT_SECTORES s ON co.idSector = s.idSector" +
            " WHERE CAST(co.idCompania as CHAR) LIKE %:userTextFilter% and co.fechaBaja is null or co.nombre LIKE %:userTextFilter% and co.fechaBaja is null " +
            "or co.cif LIKE %:userTextFilter% and co.fechaBaja is null or s.nombre LIKE %:userTextFilter%", nativeQuery = true)
    Page<CoCompania> findCoCompaniaPageable(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT * FROM CO_COMPANIA co LEFT OUTER JOIN CT_SECTORES s ON co.idSector = s.idSector" +
            " WHERE CAST(co.idCompania as CHAR) LIKE %:userTextFilter% or co.nombre LIKE %:userTextFilter% " +
            "or co.cif LIKE %:userTextFilter% or s.nombre LIKE %:userTextFilter%", nativeQuery = true)
    Page<CoCompania> findCoCompaniaAllPageable(Pageable pageable, @Param("userTextFilter") String userTextFilter);


    //Actualiza los datos de un cliente
    @Modifying
    @Query(value = "UPDATE CoCompania co SET " +
            "co.nombre = :nombre, co.cif=:cif, co.direccion=:direccion, co.localidad=:localidad, " +
            "co.codigoPostal=:codigoPostal, co.provincia=:provincia, co.pais=:pais, " +
            "co.telefono1=:telefono1, co.telefono2=:telefono2, co.fax=:fax, co.web=:web, " +
            "co.sector=:idSector,co.fechaModi=:fechaModi,co.idCiaUsuarioAlta=:idCiaUsuarioAlta,co.idCiaUsuarioModi=:idCiaUsuarioModi WHERE co.idCompania=:idCompania")
    void updateCompania(@Param("idCompania") Integer idCompania,
                        @Param("nombre") String nombre,
                        @Param("cif") String cif,
                        @Param("direccion") String direccion,
                        @Param("localidad") String localidad,
                        @Param("codigoPostal") String codigoPostal,
                        @Param("provincia") CtProvincias provincia,
                        @Param("pais") CtPaises pais,
                        @Param("telefono1") String telefono1,
                        @Param("fax") String fax,
                        @Param("telefono2") String telefono2,
                        @Param("web") String web,
                        @Param("idSector") CtSectores idSector,
                        @Param("fechaModi") Date fechaModi,
                        @Param("idCiaUsuarioAlta") Integer idCiaUsuarioAlta,
                        @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Query(value = "SELECT co.idCompania FROM CoCompania co  WHERE nombre=:nombre")
    Integer findIdByNombre(String nombre);

    //Obtiene un Compañia por su nombre
    CoCompania findByNombreLike(String nombre);

    //Obtiene un Compañia por su CIF
    CoCompania findByCif(String cif);

    //Obtiene una compañia por su id
    CoCompania findByIdCompania(Integer idCompania);
}