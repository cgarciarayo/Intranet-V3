package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CoCompania;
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

import jakarta.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface CompaniaRepository extends JpaRepository<CoCompania, Integer> {

    /*******************************************************************************************************
     * Modificación: se han modificado las Query "findCoCompaniaPageable" y "findAllCoCompaniaPageable",   *
     * además, se han añadido dos nuevas --> "getAllCif" y "getAllNames"                                   *
     *******************************************************************************************************/

    /*@Query(value = """
            SELECT co FROM CoCompania co WHERE CAST(co.idCompania as string ) LIKE %:userTextFilter% and \
            co.fechaBaja is null or co.nombre LIKE %:userTextFilter% and co.fechaBaja is null \
            or co.cif LIKE %:userTextFilter% and co.fechaBaja is null or co.sector.nombre LIKE %:userTextFilter% ORDER BY co.nombre ASC\
            """)
    Page<CoCompania> findCoCompaniaPageable(Pageable pageable, @Param("userTextFilter") String userTextFilter);*/
    @Query(value = """
            SELECT co FROM CoCompania co WHERE co.nombre LIKE %:userTextFilter% and co.fechaBaja is null or
                                               co.nombre LIKE %:userTextFilter% and co.fechaBaja is not null or
                                               co.cif LIKE %:userTextFilter% and co.fechaBaja is not null or
                                               co.cif LIKE %:userTextFilter% and co.fechaBaja is null ORDER BY co.nombre ASC
            """)
    Page<CoCompania> findCoCompaniaPageable(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    /**
     * Query que selecciona las compañías con fecha de baja null por el texto que se introduce en el filtro de búsqueda,
     * que puede ser el nombre o el cif de la compañía
     *
     * @param pageable Parámetro que almacena la cantidad de páginas y la cantidad de registros por página
     * @param userTextFilter parámetro que almacena los caracteres introducidos en la barra de búsqueda
     * */
    @Query(value = """
            SELECT co FROM CoCompania co WHERE co.nombre LIKE %:userTextFilter% and co.fechaBaja is null or
                                               co.cif LIKE %:userTextFilter% and co.fechaBaja is null ORDER BY co.nombre ASC
            """)
    Page<CoCompania> findCoCompaniaPageableActive(Pageable pageable, @Param("userTextFilter") String userTextFilter);


    /*@Query(value = """
            SELECT co FROM CoCompania co\
             WHERE CAST(co.idCompania as string ) LIKE %:userTextFilter% or co.nombre LIKE %:userTextFilter% \
            or co.cif LIKE %:userTextFilter% or co.sector.nombre LIKE %:userTextFilter% ORDER BY co.nombre ASC\
            """)
    Page<CoCompania> findAllCoCompaniaPageable(Pageable pageable, @Param("userTextFilter") String userTextFilter);*/
    @Query(value = """
            SELECT co FROM CoCompania co WHERE co.fechaBaja is null ORDER BY co.nombre ASC\
            """)
    Page<CoCompania> findAllCoCompaniaPageable(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = """
            SELECT co FROM CoCompania co ORDER BY co.nombre ASC\
            """)
    Page<CoCompania> findAllCoCompaniaPageableActiveAndNoActive(Pageable pageable);

    @Query(value = """
            SELECT co FROM CoCompania co WHERE co.fechaBaja is null ORDER BY co.nombre ASC\
            """)
    Page<CoCompania> findAllCoCompaniaPageableActive(Pageable pageable);

    @Query("SELECT co FROM CoCompania co WHERE co.nombre=:nombre")
    List<CoCompania> getcompaniaNombre(String nombre);

    @Query("SELECT co FROM CoCompania co WHERE co.cif=:cif")
    List<CoCompania> getcompaniaCif(String cif);

    @Query("SELECT co.nombre FROM CoCompania co WHERE co.fechaBaja is null")
    List<String> getAllNames();

    @Query(value = "SELECT count(c)>0 FROM CoCompania c where c.fechaBaja IS NULL AND c.nombre = :nombre")
    boolean existsByNombreAndFechaBajaNull(String nombre);

    @Query(value = "SELECT count(c)>0 FROM CoCompania c where c.fechaBaja IS NOT NULL AND c.nombre = :nombre")
    boolean existsByNombreAndFechaBajaNotNull(String nombre);

    @Query(value = "SELECT count(c)>0 FROM CoCompania c where c.fechaBaja IS NULL AND c.cif = :cif")
    boolean existsByCifAndFechaBajaNull(String cif);

    @Query(value = "SELECT count(c)>0 FROM CoCompania c where c.fechaBaja IS NOT NULL AND c.cif = :cif")
    boolean existsByCifAndFechaBajaNotNull(String cif);

    @Modifying
    @Query(value = """
            UPDATE CoCompania co SET \
            co.nombre = :nombre, co.cif=:cif, co.direccion=:direccion, co.localidad=:localidad, \
            co.codigoPostal=:codigoPostal, co.provincia=:provincia, co.pais=:pais, \
            co.telefono1=:telefono1, co.telefono2=:telefono2, co.fax=:fax, co.web=:web, \
            co.sector=:idSector,co.fechaModi=:fechaModi,co.idCiaUsuarioAlta=:idCiaUsuarioAlta,co.idCiaUsuarioModi=:idCiaUsuarioModi WHERE co.idCompania=:idCompania\
            """)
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


    //Obtiene un Compañia por su nombre
    CoCompania findByNombreLike(String nombre);

}
