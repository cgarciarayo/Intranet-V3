package es.futurespace.intranet.entity.mantenimiento;

import java.util.Date;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.Type;

@Entity
@Table(name="CT_TIPOS_PROYECTO")
public class CtTiposProyecto {

    @Id
    @Column(name="idTipoProyecto")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idTipoProyecto;

    @Column(name="nombre", nullable = false, length = 50)
    @Type(type = "string")
    private String nombre;

    @Column(name="fechaAlta", nullable = false, columnDefinition = "timestamp default current_timestamp()")
    //@Temporal(TemporalType.TIMESTAMP)
    private Date fechaAlta;

    @Column(name="idCiaUsuarioAlta", nullable = false)

    private Integer idCiaUsuarioAlta;

    @Column(name="fechaModi")
    //@Temporal(TemporalType.TIMESTAMP)
    private Date fechaModi;

    @Column(name="idCiaUsuarioModi")
    //@Type(type = "string")
    private Integer idCiaUsuarioModi;

    @Column(name="fechaBaja")
    //@Temporal(TemporalType.TIMESTAMP)
    private Date fechaBaja;

    @Column(name="idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;

    public CtTiposProyecto(){
    }


    public CtTiposProyecto(String nombre, Date fechaAlta, Integer idCiaUsuarioAlta, Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja, Integer idCiaUsuarioBaja) {
        this.nombre = nombre;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaBaja = fechaBaja;
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }

    public CtTiposProyecto(CtTiposProyecto ctTiposProyecto) {
        this.idTipoProyecto = ctTiposProyecto.idTipoProyecto;
        this.nombre = ctTiposProyecto.nombre;
        this.fechaAlta = ctTiposProyecto.fechaAlta;
        this.idCiaUsuarioAlta = ctTiposProyecto.idCiaUsuarioAlta;
        this.fechaModi = ctTiposProyecto.fechaModi;
        this.idCiaUsuarioModi = ctTiposProyecto.idCiaUsuarioModi;
        this.fechaBaja = ctTiposProyecto.fechaBaja;
        this.idCiaUsuarioBaja = ctTiposProyecto.idCiaUsuarioBaja;
    }

    public Integer getIdTipoProyecto() {
        return idTipoProyecto;
    }

    public void setIdTipoProyecto(Integer idTipoProyecto) {
        this.idTipoProyecto = idTipoProyecto;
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

    public Date getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(Date fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public Integer getIdCiaUsuarioBaja() {
        return idCiaUsuarioBaja;
    }

    public void setIdCiaUsuarioBaja(Integer idCiaUsuarioBaja) {
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }


    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((nombre == null) ? 0 : nombre.hashCode());
        result = prime * result + ((fechaAlta == null) ? 0 : fechaAlta.hashCode());
        result = prime * result + ((fechaBaja == null) ? 0 : fechaBaja.hashCode());
        result = prime * result + ((fechaModi == null) ? 0 : fechaModi.hashCode());
        result = prime * result + ((idCiaUsuarioModi== null) ? 0 : idCiaUsuarioModi.hashCode());
        result = prime * result + ((idCiaUsuarioAlta == null) ? 0 : idCiaUsuarioAlta.hashCode());
        result = prime * result + ((idCiaUsuarioBaja == null) ? 0 : idCiaUsuarioBaja.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CtTiposProyecto)) return false;
        CtTiposProyecto that = (CtTiposProyecto) o;
        return getIdTipoProyecto().equals(that.getIdTipoProyecto()) &&
                Objects.equals(getNombre(), that.getNombre()) &&
                Objects.equals(getFechaAlta(), that.getFechaAlta()) &&
                Objects.equals(getIdCiaUsuarioAlta(), that.getIdCiaUsuarioAlta()) &&
                Objects.equals(getFechaModi(), that.getFechaModi()) &&
                Objects.equals(getIdCiaUsuarioModi(), that.getIdCiaUsuarioModi()) &&
                Objects.equals(getFechaBaja(), that.getFechaBaja());
    }

    @Override
    public String toString() {
        return "CtTiposProyecto{" +
                "idCiaUsuarioModi=" + idCiaUsuarioModi+
                ", nombre='" + nombre + '\'' +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta='" + idCiaUsuarioAlta + '\'' +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi='" + idCiaUsuarioModi + '\'' +
                ", fechaBaja='" + fechaBaja + '\'' +
                ", idCiaUsuarioBaja='" + idCiaUsuarioBaja + '\'' +
                '}';
    }
}
