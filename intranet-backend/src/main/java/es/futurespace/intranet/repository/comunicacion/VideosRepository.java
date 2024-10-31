package es.futurespace.intranet.repository.comunicacion;

import es.futurespace.intranet.entity.comunicacion.CmVideos;
import es.futurespace.intranet.entity.comunicacion.CtTiposVideo;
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
public interface VideosRepository extends JpaRepository<CmVideos, Integer> {

    @Query(value = "SELECT v FROM CmVideos v ORDER BY v.nombre")
    List<CmVideos> findAll();

    /**
     * Obtiene los últimos 10 vídeos subidos desde Comunicación/Vídeos para mostrarlos en la pantalla Home
     * @param idTipoVideo Tipo de video
     * @return lista de videos
     */
    @Query(value = "SELECT v FROM CmVideos v WHERE v.idTipoVideo = :idTipoVideo ORDER BY v.fechaPublicacion DESC")
    List<CmVideos> obtenerVideosHome(@Param("idTipoVideo") Integer idTipoVideo);

    /**
     * Actualiza un video existente
     * @param idVideo idVideo
     * @param nombre nombre
     * @param descripcion descripcion
     * @param url url
     * @param fechaPublicacion fechaPublicacion
     * @param idTipoVideo idTipoVideo
     * @param userUidCia userUidCia
     */
    @Modifying
    @Query(value = """
            UPDATE CmVideos v SET v.nombre = :nombre, v.descripcion = :descripcion, \
            v.url = :url, v.fechaPublicacion = :fechaPublicacion, v.idTipoVideo = :idTipoVideo, v.idCiaUsuarioModi = :userUidCia \
            WHERE v.idVideo = :idVideo \
            """)
    void actualizarVideo(@Param("idVideo") Integer idVideo,
                         @Param("nombre") String nombre,
                         @Param("descripcion") String descripcion,
                         @Param("url") String url,
                         @Param("fechaPublicacion") Date fechaPublicacion,
                         @Param("idTipoVideo") Integer idTipoVideo,
                         @Param("userUidCia") Integer userUidCia);

    /**
     * Obtiene los tipos de video
     * @return lista de tipos de video
     */
    @Query(value = "SELECT v FROM CtTiposVideo v")
    List<CtTiposVideo> obtenerTiposVideo();

    @Query("SELECT CASE WHEN EXISTS (SELECT 1 FROM CmVideos v WHERE v.nombre = :nombre AND v.idVideo <> :id) THEN true ELSE false END")
    boolean existsByNombreNotId(@Param("nombre") String nombre, @Param("id") Integer id);

    @Query("SELECT CASE WHEN EXISTS (SELECT 1 FROM CmVideos v WHERE v.url = :url AND v.idVideo <> :id) THEN true ELSE false END")
    boolean existsByUrlNotId(@Param("url") String url, @Param("id") Integer id);

    boolean existsByNombre(String nombre);

    @Query("SELECT CASE WHEN EXISTS (SELECT 1 FROM CmVideos v WHERE v.url = :url) THEN true ELSE false END")
    boolean existsByUrl(@Param("url") String url);
}
