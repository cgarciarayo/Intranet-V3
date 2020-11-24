package es.futurespace.intranet.entity.comunicacion;

import es.futurespace.intranet.entity.oficinas.CtOficinas;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name="CM_DOCUMENTOS")

public class CmDocumentos {

    @Id
    @Column(name = "idDocumento", length = 5, nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idDocumento;

    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "idOficina", length = 2, nullable = false)
    private Integer idOficina;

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

    @ManyToOne
    @JoinColumn(name= "idOficina", nullable = false,
            referencedColumnName = "idOficina", insertable = false, updatable = false)
    private CtOficinas oficinas;

    public Integer getIdDocumento() {
        return idDocumento;
    }

    public void setIdDocumento(Integer idDocumento) {
        this.idDocumento = idDocumento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getIdOficina() {
        return idOficina;
    }

    public void setIdOficina(Integer idOficina) {
        this.idOficina = idOficina;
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

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public Date getFechaModi() {
        return fechaModi;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public CtOficinas getOficinas() {
        return oficinas;
    }

    public void setOficinas(CtOficinas oficinas) {
        this.oficinas = oficinas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CmDocumentos that = (CmDocumentos) o;
        return Objects.equals(idDocumento, that.idDocumento) &&
                Objects.equals(nombre, that.nombre) &&
                Objects.equals(idOficina, that.idOficina) &&
                Objects.equals(url, that.url) &&
                Objects.equals(fechaPublicacion, that.fechaPublicacion) &&
                Objects.equals(fechaAlta, that.fechaAlta) &&
                Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) &&
                Objects.equals(fechaModi, that.fechaModi) &&
                Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi) &&
                Objects.equals(oficinas, that.oficinas);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idDocumento, nombre, idOficina, url, fechaPublicacion, fechaAlta, idCiaUsuarioAlta,
                fechaModi, idCiaUsuarioModi, oficinas);
    }

    @Override
    public String toString() {
        return "CmDocumentos{" +
                "idDocumento=" + idDocumento +
                ", nombre='" + nombre + '\'' +
                ", idOficina=" + idOficina +
                ", url='" + url + '\'' +
                ", fechaPublicacion=" + fechaPublicacion +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", oficinas=" + oficinas +
                '}';
    }
}
