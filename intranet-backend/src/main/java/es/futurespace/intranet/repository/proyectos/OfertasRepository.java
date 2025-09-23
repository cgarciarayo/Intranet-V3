package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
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
public interface OfertasRepository extends JpaRepository<PrOfertas, Integer> {

    @Query("Select f FROM PrOfertas f WHERE f.idProyecto = :idProyecto AND f.fechaBaja IS NULL")
    List<PrOfertas> findByProyecto(@Param("idProyecto") Integer idProyecto);

    @Query("""
            Select new PrOfertas(f.idOferta, f.idResponsableComercial, f.empleadoResponsableComercial, f.numeroOferta, \
            f.numeroVersion, f.numeroRevision, f.url, f.idEstadoOferta, f.estadoOferta, f.importe, f.autor, f.fechaBaja) FROM PrOfertas f \
            WHERE f.idProyecto = :idProyecto\
            """)
    List<PrOfertas> findByProyectoLimited(@Param("idProyecto") Integer idProyecto);

    @Query("Select o.url FROM PrOfertas o WHERE o.idProyecto = :idProyecto AND o.fechaBaja IS NULL order by o.fechaModi DESC, o.fechaAlta DESC")
    List<String> findLastActiveOffers(@Param("idProyecto") Integer idProyecto);

    @Query("Select o.idOferta FROM PrOfertas  o where  o.idProyecto = :idProyecto AND o.fechaBaja IS NULL order by o.fechaModi DESC, o.fechaAlta DESC")
    List<String> findLastActiveOfferId(@Param("idProyecto") Integer idProyecto);

    /**
     * Obtención de la oferta que no esté dada de baja a partir de el Id del proyecto
     * @param idProyecto identificador del proyecto
     * @return List<String> Devuelve una lista de los nombres de los estados de las ofertas
     */
    @Query("SELECT o.estadoOferta.nombre FROM PrOfertas o WHERE o.idProyecto = :idProyecto AND o.fechaBaja IS NULL ")
    List<String> findEstadoByIdProyecto(@Param("idProyecto") Integer idProyecto);
    @Query("select distinct o.idProyecto from PrOfertas o")
    List<Long> getOfertasProyectoIdOnly();

    // Obtiene una lista de unidades de ejecución creadas o modificadas a partir de una fecha
    @Query("SELECT ue FROM PrOfertas ue " +
            "WHERE ue.fechaAlta >= :fecha OR ue.fechaModi >= :fecha")
    Page<PrOfertas> obtenerOfertasCreadasOModificadasDesde(@Param("fecha") Date fecha, Pageable pageable);



    /**************************************************************************************
     * Modificación: ya no se requiere una copia de seguridad, por lo que se ha cambiado  *
     * la Query de "update" que actualizaba la fecha de baja, por la Query "delete"       *
     * que elimina por completo el documento de la BBDD.                                  *
     **************************************************************************************/
    @Transactional
    @Modifying
    //@Query("update PrOfertas oferta set oferta.fechaBaja=CURRENT_TIMESTAMP where oferta.idOferta=:idOferta")
    @Query("DELETE from PrOfertas oferta where oferta.idOferta=:idOferta")
    void darDeBajaOfertaPorId(@Param("idOferta") Integer idOferta);



    @Transactional
    @Modifying
    @Query("update PrOfertas oferta set oferta.fechaBaja=:fechaBaja where oferta.idOferta=:idOferta")
    void activarOferta(@Param("idOferta") Integer idOferta, @Param("fechaBaja") Date fechaBaja);

    @Transactional
    @Modifying
    @Query(value = """
            UPDATE PrOfertas o SET o.numeroVersion=:numeroVersion, o.numeroRevision=:numeroRevision, o.url=:url, \
            o.idEstadoOferta=:idEstadoOferta, o.idResponsableComercial=:idResponsableComercial, o.autor=:autor, o.idCiaUsuarioModi=:idCiaUsuarioModi WHERE o.idOferta=:idOferta\
            """)
    void editarOferta(@Param("idOferta") Integer idOferta, @Param("numeroVersion") Integer numeroVersion, @Param("numeroRevision") Integer numeroRevision,
                      @Param("url") String url, @Param("idEstadoOferta") Integer idEstadoOferta,
                      @Param("idResponsableComercial") Integer idResponsableComercial, @Param("autor") String autor, @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

}
