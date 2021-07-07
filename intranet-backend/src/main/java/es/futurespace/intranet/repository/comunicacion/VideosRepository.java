package es.futurespace.intranet.repository.comunicacion;

import es.futurespace.intranet.entity.comunicacion.CmVideos;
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
public interface VideosRepository extends JpaRepository<CmVideos, Integer> {

    // Obtiene los últimos 10 vídeos subidos desde Comunicación/Vídeos para mostrarlos en la pantalla Home
    @Query(value = "SELECT * FROM CM_VIDEOS WHERE portada is false ORDER BY fechaPublicacion DESC limit 10", nativeQuery = true)
    List<CmVideos> getAllVideosHome();

    // Obtiene el video con la opción de portada marcada
    @Query(value = "SELECT v FROM CmVideos v WHERE v.portada=true")
    List<CmVideos> getHomeCoverVideo();

    // Actualiza un vídeo existente
    @Modifying
    @Query(value = "UPDATE CmVideos v SET v.nombre = :nombre, v.descripcion = :descripcion, v.portada = :portada, " +
            "v.url = :url, v.fechaPublicacion = :fechaPublicacion, v.idCiaUsuarioModi = :userUidCia " +
            "WHERE v.idVideo = :idVideo ")
    void updateVideo(@Param("idVideo") Integer idVideo,
                     @Param("nombre") String nombre,
                     @Param("descripcion") String descripcion,
                     @Param("portada") Boolean portada,
                     @Param("url") String url,
                     @Param("fechaPublicacion") Date fechaPublicacion,
                     @Param("userUidCia") Integer userUidCia);

    // Obtiene el id del vídeo que está en portada actualmente
    @Query(value = "SELECt v.idVideo FROM CmVideos v WHERE v.portada = true")
    Integer getIdCoverVideo();

    // Cambia a false el campo portada del vídeo actual antes de poner el nuevo en la portada de la home
    @Modifying
    @Query(value = "UPDATE CM_VIDEOS SET portada = false, idCiaUsuarioModi = :userUidCia " +
            "WHERE idVideo IN (SELECT idVideo FROM (SELECT idVideo FROM CM_VIDEOS WHERE portada = true) AS TABLE_AUX)",
            nativeQuery = true)
    void updateBeforeChangeCoverVideo (@Param("userUidCia") Integer userUidCia);
}
