package es.futurespace.intranet.repository.comunicacion;

import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.transaction.Transactional;
import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface DocumentosRepository extends JpaRepository<CmDocumentos, Integer> {

    @Query(value = "SELECT d FROM CmDocumentos d ORDER BY d.nombre")
    List<CmDocumentos> findAll();

    /* Obtiene todos los documentos subidos a Comunicación/Documentos teniendo en cuenta
     la sede a la que perteneces el empleado, para mostrarlos en la pantalla Home */
    @Query(value = """
            SELECT d FROM CmDocumentos d WHERE d.idOficina in (0,:idOficina)\
             ORDER BY d.nombre\
            """)
    List<CmDocumentos> getAllDocumentsHome(@Param("idOficina") Integer idOficina);

    // Obtiene la url de un documento por oficina y nombre de documento
    @Query(value = "SELECT d.url FROM CmDocumentos d WHERE (d.idOficina = :idOficina AND d.nombre LIKE(:nombre))")
    List<String> getUrlByNameAndIdOficina(@Param("idOficina") Integer idOficina, @Param("nombre") String nombre);

    // Obtiene los idOficina de un documento por el nombre recibido como parámetro.
    // Si hay varios registros, añadirá a la lista el idOficina de cada uno de los registros.
    @Query(value = "SELECT d.idOficina FROM CmDocumentos d WHERE (d.nombre LIKE(:nombre))")
    List<Integer> getIdsByName(@Param("nombre") String nombre);

    @Modifying
    @Query(value = """
            UPDATE CmDocumentos d SET d.nombre = :nombre, d.idOficina = :idOficina, d.url = :url,\
            d.fechaPublicacion = :fechaPublicacion, d.idCiaUsuarioModi = :idCiaEmpleado \
            WHERE d.idDocumento = :idDocumento \
            """)
    void updateDocument(@Param("idDocumento") Integer idDocumento,
                        @Param("nombre") String nombre,
                        @Param("idOficina") Integer idOficina,
                        @Param("url") String url,
                        @Param("fechaPublicacion") Date fechaPublicacion,
                        @Param("idCiaEmpleado") Integer idCiaEmpleado);

}