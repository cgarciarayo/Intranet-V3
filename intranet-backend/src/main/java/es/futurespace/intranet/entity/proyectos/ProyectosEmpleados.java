package es.futurespace.intranet.entity.proyectos;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.sql.Date;
import java.util.Objects;

@Entity
@Table(name = "CM_PROYECTO_EMPLEADO")
public class ProyectosEmpleados {

    @Id
    @Type(type = "long")
    @Column(name = "ID", length = 11, nullable = false)
    @GeneratedValue(strategy=GenerationType.AUTO)
    private Long id;

    @ManyToOne
    @JoinColumn(name="ID_EMPLEADO", referencedColumnName = "idCiaEmpleado")
    private EmEmpleados empleado;

    @ManyToOne
    @JoinColumn(name = "ID_PROYECTO")
    @Type(type = "integer")
    private Proyecto proyecto;

    @Column(name = "F_INICIO")
    private Date fechaInicio;

    @Column(name = "F_FIN")
    private Date fechaFin;

    @Column(name = "idCiaUsuarioAlta", length = 12, nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "idCiaUsuarioModi", length = 12)
    private Integer idCiaUsuarioModi;

    // Auditing
    //@Temporal(TemporalType.TIMESTAMP)
    @Column(name = "F_ALTA", nullable = false)
    private Date fechaAlta;

    //@Temporal(TemporalType.TIMESTAMP)
    @Column(name = "F_MODI")
    private Date fechaModificacion;

    public ProyectosEmpleados(){
    }

    public ProyectosEmpleados(Long id, EmEmpleados empleado, Proyecto proyecto, Date fechaInicio, Date fechaFin, Integer idCiaUsuarioAlta, Integer idCiaUsuarioModi, Date fechaAlta, Date fechaModificacion) {
        this.id = id;
        this.empleado = empleado;
        this.proyecto = proyecto;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaAlta = fechaAlta;
        this.fechaModificacion = fechaModificacion;
    }

    public ProyectosEmpleados (ProyectosEmpleados proyectosEmpleados){
        this.id = proyectosEmpleados.id;
        this.empleado = proyectosEmpleados.empleado;
        this.proyecto = proyectosEmpleados.proyecto;
        this.fechaInicio = proyectosEmpleados.fechaInicio;
        this.fechaFin = proyectosEmpleados.fechaFin;
        this.idCiaUsuarioAlta = proyectosEmpleados.idCiaUsuarioAlta;
        this.idCiaUsuarioModi = proyectosEmpleados.idCiaUsuarioModi;
        this.fechaAlta = proyectosEmpleados.fechaAlta;
        this.fechaModificacion = proyectosEmpleados.fechaModificacion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EmEmpleados getEmpleado() {
        return empleado;
    }

    public void setEmpleado(EmEmpleados empleado) {
        this.empleado = empleado;
    }

    public Proyecto getProyecto() {
        return proyecto;
    }

    public void setProyecto(Proyecto proyecto) {
        this.proyecto = proyecto;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public long getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public long getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public Date getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(Date fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    @Override
    public String toString() {
        return "ProyectosEmpleados{" +
                "id=" + id +
                ", empleado=" + empleado +
                ", proyecto=" + proyecto +
                ", fechaInicio='" + fechaInicio + '\'' +
                ", fechaFin='" + fechaFin + '\'' +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta='" + idCiaUsuarioAlta + '\'' +
                ", fechaModificacion=" + fechaModificacion +
                ", idCiaUsuarioModi='" + idCiaUsuarioModi + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProyectosEmpleados)) return false;
        ProyectosEmpleados that = (ProyectosEmpleados) o;
        return getIdCiaUsuarioAlta() == that.getIdCiaUsuarioAlta() &&
                getIdCiaUsuarioModi() == that.getIdCiaUsuarioModi() &&
                Objects.equals(getId(), that.getId()) &&
                Objects.equals(getEmpleado(), that.getEmpleado()) &&
                Objects.equals(getProyecto(), that.getProyecto()) &&
                Objects.equals(getFechaInicio(), that.getFechaInicio()) &&
                Objects.equals(getFechaFin(), that.getFechaFin()) &&
                Objects.equals(getFechaAlta(), that.getFechaAlta()) &&
                Objects.equals(getFechaModificacion(), that.getFechaModificacion());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getEmpleado(), getProyecto(), getFechaInicio(), getFechaFin(), getIdCiaUsuarioAlta(), getIdCiaUsuarioModi(), getFechaAlta(), getFechaModificacion());
    }
}
