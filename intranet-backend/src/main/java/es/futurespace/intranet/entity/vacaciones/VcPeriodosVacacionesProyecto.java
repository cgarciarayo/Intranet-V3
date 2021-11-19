package es.futurespace.intranet.entity.vacaciones;

import es.futurespace.intranet.entity.proyectos.PrProyectos;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Deprecated
@Entity
@Table(name="VC_PERIODOS_VACACIONES_PROYECTO")
public class VcPeriodosVacacionesProyecto implements Serializable {

    @Id
    @Column(name = "idPeriodoVacacionesProyecto", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idPeriodoVacacionesProyecto;

    @Column(name= "idPeriodoVacaciones")
    private Integer idPeriodoVacaciones;

    @ManyToOne
    @JoinColumn(name = "idPeriodoVacaciones",
            referencedColumnName = "idPeriodoVacaciones", insertable = false, updatable = false)
    private VcPeriodosVacaciones periodoVacaciones;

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

    public Integer getIdPeriodoVacacionesProyecto() {
        return idPeriodoVacacionesProyecto;
    }

    public void setIdPeriodoVacacionesProyecto(Integer idPeriodoVacacionesProyecto) {
        this.idPeriodoVacacionesProyecto = idPeriodoVacacionesProyecto;
    }

    public Integer getIdPeriodoVacaciones() {
        return idPeriodoVacaciones;
    }

    public void setIdPeriodoVacaciones(Integer idPeriodoVacaciones) {
        this.idPeriodoVacaciones = idPeriodoVacaciones;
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
        VcPeriodosVacacionesProyecto that = (VcPeriodosVacacionesProyecto) o;
        return idPeriodoVacacionesProyecto.equals(that.idPeriodoVacacionesProyecto) && idPeriodoVacaciones.equals(that.idPeriodoVacaciones) && Objects.equals(periodoVacaciones, that.periodoVacaciones) && idProyecto.equals(that.idProyecto) && Objects.equals(proyecto, that.proyecto) && Objects.equals(idEstadoVacaciones, that.idEstadoVacaciones) && Objects.equals(estadoVacaciones, that.estadoVacaciones);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPeriodoVacacionesProyecto, idPeriodoVacaciones, periodoVacaciones, idProyecto, proyecto, idEstadoVacaciones, idEstadoVacaciones);
    }

    @Override
    public String toString() {
        return "VcPeriodosVacacionesProyecto{" +
                "idPeriodoVacacionesProyecto=" + idPeriodoVacacionesProyecto +
                ", idPeriodoVacaciones=" + idPeriodoVacaciones +
                ", periodoVacaciones=" + periodoVacaciones +
                ", idProyecto=" + idProyecto +
                ", proyecto=" + proyecto +
                ", idEstadoVacaciones=" + idEstadoVacaciones +
                ", estadoVacaciones=" + estadoVacaciones +
                '}';
    }
}
