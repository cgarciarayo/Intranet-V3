package es.futurespace.intranet.entity.vacaciones;

import es.futurespace.intranet.entity.proyectos.PrProyectos;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name="VC_SOLICITUDES_VACACIONES_PROYECTO")
public class VcSolicitudesVacacionesProyecto implements Serializable {

    @Id
    @Column(name = "idSolicitudesVacacionesProyecto", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idSolicitudVacacionesProyecto;

    @Column(name= "idSolicitudesVacaciones")
    private Integer idSolicitudVacaciones;

    @ManyToOne
    @JoinColumn(name = "idSolicitudesVacaciones",
            referencedColumnName = "idSolicitudVacaciones", insertable = false, updatable = false)
    private VcSolicitudesVacaciones solicitudVacaciones;

    @Column(name = "idProyecto")
    private Integer idProyecto;

    @ManyToOne
    @JoinColumn(name = "idProyecto",
            referencedColumnName = "idProyecto", insertable = false, updatable = false)
    private PrProyectos proyecto;

    public Integer getIdSolicitudVacaciones() {
        return idSolicitudVacaciones;
    }

    public void setIdSolicitudVacaciones(Integer idSolicitudVacaciones) {
        this.idSolicitudVacaciones = idSolicitudVacaciones;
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
        return idSolicitudVacacionesProyecto.equals(that.idSolicitudVacacionesProyecto) && solicitudVacaciones.equals(that.solicitudVacaciones) && idSolicitudVacaciones.equals(that.idSolicitudVacaciones) && idProyecto.equals(that.idProyecto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSolicitudVacacionesProyecto, solicitudVacaciones, idSolicitudVacaciones, idProyecto);
    }

    @Override
    public String toString() {
        return "VcSolicitudesVacacionesProyecto{" +
                "idSolicitudVacacionesProyecto=" + idSolicitudVacacionesProyecto +
                ", solicitudVacaciones=" + solicitudVacaciones +
                ", idSolicitudVacaciones=" + idSolicitudVacaciones +
                ", idProyecto=" + idProyecto +
                '}';
    }
}
