package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name="CT_TIPOS_DESARROLLO")
public class CtTiposDesarrollo {

    @Id
    @Column(name="idTipoDesarrollo")
    @Type(type = "integer")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idTipoDesarrollo;

    @Column(name="nombre", length = 50, nullable = false)
    @Type(type = "string")
    private String nombre;

    @Column(name="fechaAlta", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaAlta = new Date(System.currentTimeMillis());

    @Column(name="idCiaUsuarioAlta", length = 4, nullable = false)
    @Type(type = "integer")
    private Integer idCiaUsuarioAlta;

    @Column(name="fechaModi")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaModi;

    @Column(name="idCiaUsuarioModi", length = 4)
    @Type(type = "integer")
    private Integer idCiaUsuarioModi;

    @Column(name="fechaBaja")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaBaja;

    @Column(name="idCiaUsuarioBaja", length = 4)
    @Type(type = "integer")
    private Integer idCiaUsuarioBaja;

    public CtTiposDesarrollo(){}

    public CtTiposDesarrollo(Integer idTipoDesarrollo, String nombre,
                             Date fechaAlta, Integer idCiaUsuarioAlta,
                             Date fechaModi, Integer idCiaUsuarioModi,
                             Date fechaBaja, Integer idCiaUsuarioBaja) {
        this.idTipoDesarrollo = idTipoDesarrollo;
        this.nombre = nombre;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaBaja = fechaBaja;
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }

    public Integer getIdTipoDesarrollo() {
        return idTipoDesarrollo;
    }

    public void setIdTipoDesarrollo(Integer idTipoDesarrollo) {
        this.idTipoDesarrollo = idTipoDesarrollo;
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
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CtTiposDesarrollo)) return false;
        CtTiposDesarrollo that = (CtTiposDesarrollo) o;
        return getIdTipoDesarrollo().equals(that.getIdTipoDesarrollo()) &&
                Objects.equals(getNombre(), that.getNombre()) &&
                Objects.equals(getFechaAlta(), that.getFechaAlta()) &&
                Objects.equals(getIdCiaUsuarioAlta(), that.getIdCiaUsuarioAlta()) &&
                Objects.equals(getFechaModi(), that.getFechaModi()) &&
                Objects.equals(getIdCiaUsuarioModi(), that.getIdCiaUsuarioModi()) &&
                Objects.equals(getFechaBaja(), that.getFechaBaja());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdTipoDesarrollo(),
                getFechaAlta(), getIdCiaUsuarioAlta(),
                getFechaModi(), getIdCiaUsuarioModi(),
                getFechaBaja(), getIdCiaUsuarioBaja());
    }

    @Override
    public String toString() {
        return "CtTiposDesarrollo{" +
                "idTipoDesarrollo=" + idTipoDesarrollo + ", " +
                "nombre=" + nombre + ", " +
                "fechaAlta=" + fechaAlta + ", " +
                "idCiaUsuarioAlta=" + idCiaUsuarioAlta + ", " +
                "fechaModi=" + fechaModi + ", " +
                "idCiaUsuarioModi=" + idCiaUsuarioModi + ", " +
                "fechaBaja=" + fechaBaja + ", " +
                "idCiaUsuarioBaja=" + idCiaUsuarioBaja + ", " +
                "}";
    }

}

