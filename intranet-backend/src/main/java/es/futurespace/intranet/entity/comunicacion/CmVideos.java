package es.futurespace.intranet.entity.comunicacion;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name="CM_VIDEOS")

public class CmVideos {

    @Id
    @Column(name = "idVideo", length = 5, nullable = false)
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer idVideo;

    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "descripcion", length = 200, nullable = false)
    private String descripcion;

    @Column(name = "portada", length = 100, nullable = false)
    private boolean portada;

    @Column(name = "url", length = 200, nullable = false)
    private String url;

    @Column(name = "fechaPublicacion", nullable = false)
    private java.sql.Date fechaPublicacion;

    @Column(name = "fechaAlta")
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", length = 4, nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 4)
    private Integer idCiaUsuarioModi;

    public Integer getIdVideo() {
        return idVideo;
    }

    public void setIdVideo(Integer idVideo) {
        this.idVideo = idVideo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public boolean isPortada() {
        return portada;
    }

    public void setPortada(boolean portada) {
        this.portada = portada;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public java.sql.Date getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(java.sql.Date fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public Date getFechaModi() {
        return fechaModi;
    }

    public void setFechaModi(Date fechaModi) {
        this.fechaModi = fechaModi;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CmVideos videos = (CmVideos) o;
        return portada == videos.portada &&
                Objects.equals(idVideo, videos.idVideo) &&
                Objects.equals(nombre, videos.nombre) &&
                Objects.equals(descripcion, videos.descripcion) &&
                Objects.equals(url, videos.url) &&
                Objects.equals(fechaPublicacion, videos.fechaPublicacion) &&
                Objects.equals(fechaAlta, videos.fechaAlta) &&
                Objects.equals(idCiaUsuarioAlta, videos.idCiaUsuarioAlta) &&
                Objects.equals(fechaModi, videos.fechaModi) &&
                Objects.equals(idCiaUsuarioModi, videos.idCiaUsuarioModi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idVideo, nombre, descripcion, portada, url, fechaPublicacion, fechaAlta, idCiaUsuarioAlta,
                fechaModi, idCiaUsuarioModi);
    }

    @Override
    public String toString() {
        return "CmVideos{" +
                "idVideo=" + idVideo +
                ", nombre='" + nombre + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", portada=" + portada +
                ", url='" + url + '\'' +
                ", fechaPublicacion=" + fechaPublicacion +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                '}';
    }
}
