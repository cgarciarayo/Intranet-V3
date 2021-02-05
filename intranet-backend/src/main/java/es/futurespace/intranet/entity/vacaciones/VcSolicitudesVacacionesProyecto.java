package es.futurespace.intranet.entity.vacaciones;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name="VC_SOLICITUDES_VACACIONES_PROYECTO")
public class VcSolicitudesVacacionesProyecto implements Serializable {

    @Id
    @Column(name = "idSolicitudesVacacionesProyecto", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idSolicitudesVacacionesProyecto;

    @Column(name= "idSolicitudesVacaciones")
    private Integer idSolicitudesVacaciones;

    @Column(name = "idProyecto")
    private Integer idProyecto;

    public Integer getIdSolicitudesVacacionesProyecto() {
        return idSolicitudesVacacionesProyecto;
    }

    public void setIdSolicitudesVacacionesProyecto(Integer idSolicitudesVacacionesProyecto) {
        this.idSolicitudesVacacionesProyecto = idSolicitudesVacacionesProyecto;
    }

    public Integer getIdSolicitudesVacaciones() {
        return idSolicitudesVacaciones;
    }

    public void setIdSolicitudesVacaciones(Integer idSolicitudesVacaciones) {
        this.idSolicitudesVacaciones = idSolicitudesVacaciones;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VcSolicitudesVacacionesProyecto that = (VcSolicitudesVacacionesProyecto) o;
        return Objects.equals(idSolicitudesVacacionesProyecto, that.idSolicitudesVacacionesProyecto) && Objects.equals(idSolicitudesVacaciones, that.idSolicitudesVacaciones) && Objects.equals(idProyecto, that.idProyecto) ;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSolicitudesVacacionesProyecto, idSolicitudesVacaciones, idProyecto);
    }

    @Override
    public String toString() {
        return "VcSolicitudesVacacionesProyecto{" +
                "idSolicitudesVacacionesProyecto=" + idSolicitudesVacacionesProyecto +
                ", idSolicitudesVacaciones=" + idSolicitudesVacaciones +
                ", idProyecto=" + idProyecto + '\'' +
                '}';
    }
}
