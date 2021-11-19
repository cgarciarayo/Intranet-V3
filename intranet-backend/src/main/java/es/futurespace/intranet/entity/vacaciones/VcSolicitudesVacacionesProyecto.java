package es.futurespace.intranet.entity.vacaciones;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name="VC_SOLICITUDES_VACACIONES_PROYECTO")
public class VcSolicitudesVacacionesProyecto{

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

    @Column(name = "fechaAlta")
    private java.util.Date fechaAlta;

    @Type(type = "integer")
    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    @Type(type = "integer")
    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;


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

    public VcSolicitudesVacaciones getSolicitudVacaciones() {
        return solicitudVacaciones;
    }

    public void setSolicitudVacaciones(VcSolicitudesVacaciones solicitudVacaciones) {
        this.solicitudVacaciones = solicitudVacaciones;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public PrProyectos getProyecto() {
        return proyecto;
    }

    public void setProyecto(PrProyectos proyecto) {
        this.proyecto = proyecto;
    }

    public Integer getIdEstadoVacaciones() {
        return idEstadoVacaciones;
    }

    public void setIdEstadoVacaciones(Integer idEstadoVacaciones) {
        this.idEstadoVacaciones = idEstadoVacaciones;
    }

    public CtEstadosVacaciones getEstadoVacaciones() {
        return estadoVacaciones;
    }

    public void setEstadoVacaciones(CtEstadosVacaciones estadoVacaciones) {
        this.estadoVacaciones = estadoVacaciones;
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
        VcSolicitudesVacacionesProyecto that = (VcSolicitudesVacacionesProyecto) o;
        return Objects.equals(getIdSolicitudVacacionesProyecto(), that.getIdSolicitudVacacionesProyecto()) && Objects.equals(getIdSolicitudVacaciones(), that.getIdSolicitudVacaciones()) && Objects.equals(getSolicitudVacaciones(), that.getSolicitudVacaciones()) && Objects.equals(getIdProyecto(), that.getIdProyecto()) && Objects.equals(getProyecto(), that.getProyecto()) && Objects.equals(getIdEstadoVacaciones(), that.getIdEstadoVacaciones()) && Objects.equals(getEstadoVacaciones(), that.getEstadoVacaciones()) && Objects.equals(getFechaAlta(), that.getFechaAlta()) && Objects.equals(getIdCiaUsuarioAlta(), that.getIdCiaUsuarioAlta()) && Objects.equals(getFechaModi(), that.getFechaModi()) && Objects.equals(getIdCiaUsuarioModi(), that.getIdCiaUsuarioModi());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdSolicitudVacacionesProyecto(), getIdSolicitudVacaciones(), getSolicitudVacaciones(), getIdProyecto(), getProyecto(), getIdEstadoVacaciones(), getEstadoVacaciones(), getFechaAlta(), getIdCiaUsuarioAlta(), getFechaModi(), getIdCiaUsuarioModi());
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
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                '}';
    }
}
