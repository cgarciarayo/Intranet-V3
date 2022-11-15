package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "CT_ESTADOS_PROYECTO")
public class CtEstadosProyecto {

    @Id
    @Type(type = "integer")
    @Column(name = "idEstadoProyecto", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstadoProyecto;

    @Type(type = "string")
    @Column(name = "nombre", length = 50)
    private String nombre;

     @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaAlta")
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaBaja")
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;

    public CtEstadosProyecto() { }

    public CtEstadosProyecto(Integer idEstadoProyecto, String nombre, Date fechaAlta, Integer idCiaUsuarioAlta,
                             Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja, Integer idCiaUsuarioBaja) {
        super();
        this.idEstadoProyecto = idEstadoProyecto;
        this.nombre = nombre;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaBaja = fechaBaja;
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }

    public CtEstadosProyecto(String nombre, Date fechaAlta, Integer idCiaUsuarioAlta,
                      Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja, Integer idCiaUsuarioBaja) {
        super();
        this.nombre = nombre;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaBaja = fechaBaja;
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }

    public CtEstadosProyecto(CtEstadosProyecto ctEstadosProyecto) {
        this.idEstadoProyecto = ctEstadosProyecto.idEstadoProyecto;
        this.nombre = ctEstadosProyecto.nombre;
        this.fechaAlta = ctEstadosProyecto.fechaAlta;
        this.idCiaUsuarioAlta = ctEstadosProyecto.idCiaUsuarioAlta;
        this.fechaModi = ctEstadosProyecto.fechaModi;
        this.idCiaUsuarioModi = ctEstadosProyecto.idCiaUsuarioModi;
        this.fechaBaja = ctEstadosProyecto.fechaBaja;
        this.idCiaUsuarioBaja = ctEstadosProyecto.idCiaUsuarioBaja;
    }

    public CtEstadosProyecto(Integer idEstadoProyecto, String nombre){
        this.idEstadoProyecto = idEstadoProyecto;
        this.nombre = nombre;
    }


    public Integer getIdEstadoProyecto() {
        return idEstadoProyecto;
    }
    public void setIdEstadoProyecto(Integer idEstadoProyecto) {
        this.idEstadoProyecto = idEstadoProyecto;
    }

    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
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

    public Date getFechaBaja() {
        return fechaBaja;
    }

    public Integer getIdCiaUsuarioBaja() {
        return idCiaUsuarioBaja;
    }
    public void setIdCiaUsuarioBaja(Integer idCiaUsuarioBaja) {
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CtEstadosProyecto)) return false;
        CtEstadosProyecto that = (CtEstadosProyecto) o;
        return getIdEstadoProyecto().equals(that.getIdEstadoProyecto()) &&
                getNombre().equals(that.getNombre()) &&
                Objects.equals(getFechaAlta(), that.getFechaAlta()) &&
                getIdCiaUsuarioAlta().equals(that.getIdCiaUsuarioAlta()) &&
                Objects.equals(getFechaModi(), that.getFechaModi()) &&
                Objects.equals(getIdCiaUsuarioModi(), that.getIdCiaUsuarioModi()) &&
                Objects.equals(getFechaBaja(), that.getFechaBaja()) &&
                Objects.equals(getIdCiaUsuarioBaja(), that.getIdCiaUsuarioBaja());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdEstadoProyecto(), getNombre(), getFechaAlta(), getIdCiaUsuarioAlta(), getFechaModi(), getIdCiaUsuarioModi(), getFechaBaja(), getIdCiaUsuarioBaja());
    }

    @Override
    public String toString() {
        return "CtEstadosProyecto{" +
                "idEstadoProyecto=" + idEstadoProyecto +
                ", nombre='" + nombre + '\'' +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", fechaBaja=" + fechaBaja +
                ", idCiaUsuarioBaja=" + idCiaUsuarioBaja +
                '}';
    }
}
