package es.futurespace.intranet.entity.comunicacion;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Table(name= "CT_TIPOS_VIDEO")
public class CtTiposVideo {
    @Id
    @Column(name = "idTipoVideo", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idTipoVideo;

    @Type(type = "string")
    @Column(name = "nombre", length = 50, nullable = false)
    private String nombre;

    /**
     * Constructor por defecto
     */
    public CtTiposVideo(){}

    public Integer getIdTipoVideo() {
        return idTipoVideo;
    }

    public void setIdTipoVideo(Integer idTipoVideo) {
        this.idTipoVideo = idTipoVideo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return "CtTiposVideo{" +
                "idTipoVideo=" + idTipoVideo +
                ", nombre='" + nombre + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CtTiposVideo that = (CtTiposVideo) o;
        return Objects.equals(idTipoVideo, that.idTipoVideo) && Objects.equals(nombre, that.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idTipoVideo, nombre);
    }
}
