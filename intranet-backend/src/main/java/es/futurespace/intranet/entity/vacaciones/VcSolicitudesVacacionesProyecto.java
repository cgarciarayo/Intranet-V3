package es.futurespace.intranet.entity.vacaciones;

import es.futurespace.intranet.entity.proyectos.PrProyectos;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name="VC_SOLICITUDES_VACACIONES_PROYECTO")
public class VcSolicitudesVacacionesProyecto implements Serializable {

    @Id
    @Column(name = "idSolicitudVacacionesProyecto", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idSolicitudVacacionesProyecto;

    @Column(name= "idSolicitudVacaciones")
    private Integer idSolicitudVacaciones;

    @ManyToOne
    @JoinColumn(name = "idSolicitudVacaciones",
            referencedColumnName = "idSolicitudVacaciones", insertable = false, updatable = false)
    private VcSolicitudesVacaciones solicitudVacaciones;

    @Column(name = "idProyecto")
    private Integer idProyecto;

    @ManyToOne
    @JoinColumn(name = "idProyecto",
            referencedColumnName = "idProyecto", insertable = false, updatable = false)
    private PrProyectos proyecto;

    @Column(name= "idEstadoVacaciones")
    private Integer idEstadoVacaciones;

    @ManyToOne
    @JoinColumn(name = "idEstadoVacaciones",
            referencedColumnName = "idEstadoVacaciones", insertable = false, updatable = false)
    private CtEstadosVacaciones estadoVacaciones;


    public Integer getIdSolicitudVacacionesProyecto() {
        return idSolicitudVacacionesProyecto;
    }

    public void setIdSolicitudVacacionesProyecto(Integer idSolicitudVacacionesProyecto) {
        this.idSolicitudVacacionesProyecto = idSolicitudVacacionesProyecto;
    }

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

    public Integer getIdEstadoVacaciones() {
        return idEstadoVacaciones;
    }

    public void setIdEstadoVacaciones(Integer idEstadoVacaciones) {
        this.idEstadoVacaciones = idEstadoVacaciones;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VcSolicitudesVacacionesProyecto that = (VcSolicitudesVacacionesProyecto) o;
        return idSolicitudVacacionesProyecto.equals(that.idSolicitudVacacionesProyecto) && idSolicitudVacaciones.equals(that.idSolicitudVacaciones) && Objects.equals(solicitudVacaciones, that.solicitudVacaciones) && idProyecto.equals(that.idProyecto) && Objects.equals(proyecto, that.proyecto) && Objects.equals(idEstadoVacaciones, that.idEstadoVacaciones) && Objects.equals(estadoVacaciones, that.estadoVacaciones);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSolicitudVacacionesProyecto, idSolicitudVacaciones, solicitudVacaciones, idProyecto, proyecto, idEstadoVacaciones, idEstadoVacaciones);
    }

    @Override
    public String toString() {
        return "VcSolicitudesVacacionesProyecto{" +
                "idSolicitudVacacionesProyecto=" + idSolicitudVacacionesProyecto +
                ", idSolicitudVacaciones=" + idSolicitudVacaciones +
                ", solicitudVacaciones=" + solicitudVacaciones +
                ", idProyecto=" + idProyecto +
                ", proyecto=" + proyecto +
                ", idEstadoVacaciones=" + idEstadoVacaciones +
                ", estadoVacaciones=" + estadoVacaciones +
                '}';
    }
}
