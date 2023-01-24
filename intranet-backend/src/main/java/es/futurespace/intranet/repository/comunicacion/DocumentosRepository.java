package es.futurespace.intranet.repository.comunicacion;

import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface DocumentosRepository extends JpaRepository<CmDocumentos, Integer> {

    // Obtiene el id de la sede a la que pertenece el empleado
    @Query(value = "SELECT o.idOficina FROM CtOficinas o WHERE o.nombre LIKE(:oficina)")
    Integer getIdOficina(@Param("oficina") String oficina);

    /* Obtiene todos los documentos subidos a Comunicación/Documentos teniendo en cuenta
     la sede a la que perteneces el empleado, para mostrarlos en la pantalla Home */
    @Query(value = "SELECT d FROM CmDocumentos d WHERE d.idOficina in (0,:idOficina)" +
            " ORDER BY d.nombre")
    List<CmDocumentos> getAllDocumentsHome(@Param("idOficina") Integer idOficina);

    // Obtiene la url de un documento por oficina y nombre de documento
    @Query(value = "SELECT d.url FROM CmDocumentos d WHERE (d.idOficina = :idOficina AND d.nombre LIKE(:nombre)) ORDER BY d.fechaPublicacion DESC")
    List<String> getUrlByNameAndIdOficina(@Param("idOficina") Integer idOficina, @Param("nombre") String nombre);

    @Modifying
    @Query(value = "UPDATE CmDocumentos d SET d.nombre = :nombre, d.idOficina = :idOficina, d.url = :url," +
            "d.fechaPublicacion = :fechaPublicacion, d.idCiaUsuarioModi = :idCiaEmpleado " +
            "WHERE d.idDocumento = :idDocumento ")
    void updateDocument(@Param("idDocumento") Integer idDocumento,
                        @Param("nombre") String nombre,
                        @Param("idOficina") Integer idOficina,
                        @Param("url") String url,
                        @Param("fechaPublicacion") Date fechaPublicacion,
                        @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Modifying
    @Query(value = "DELETE FROM CmDocumentos d WHERE d.idDocumento = :idDocumento")
    void deleteDocumentByID(@Param("idDocumento") Integer idDocumento);
}