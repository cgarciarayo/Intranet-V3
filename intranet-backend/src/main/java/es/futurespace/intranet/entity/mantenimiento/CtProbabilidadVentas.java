package es.futurespace.intranet.entity.mantenimiento;


import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name="CT_PROBABILIDAD_VENTAS")
public class CtProbabilidadVentas {
    @Id
    @Column(name="idProbabilidadVentas")
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer idProbabilidadVentas;

    @Column(name="probabilidad", nullable = false)
    private Integer probabilidad;

    @Column(name="fechaAlta")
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

    public CtProbabilidadVentas(){}

    public CtProbabilidadVentas(CtProbabilidadVentas ctTiposProyecto) {
        this.idProbabilidadVentas = ctTiposProyecto.idProbabilidadVentas;
        this.probabilidad = ctTiposProyecto.probabilidad;
        this.fechaAlta = ctTiposProyecto.fechaAlta;
        this.idCiaUsuarioAlta = ctTiposProyecto.idCiaUsuarioAlta;
        this.fechaModi = ctTiposProyecto.fechaModi;
        this.idCiaUsuarioModi = ctTiposProyecto.idCiaUsuarioModi;
        this.fechaBaja = ctTiposProyecto.fechaBaja;
        this.idCiaUsuarioBaja = ctTiposProyecto.idCiaUsuarioBaja;
    }

    public Integer getIdProbabilidadVentas() {
        return idProbabilidadVentas;
    }

    public void setidProbabilidadVentas(Integer idProbabilidadVentas) {
        this.idProbabilidadVentas = idProbabilidadVentas;
    }

    public Integer getProbabilidad() {
        return probabilidad;
    }

    public void setProbabilidad(Integer probabilidad) {
        this.probabilidad = probabilidad;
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
        if (o == null || getClass() != o.getClass()) return false;
        CtProbabilidadVentas that = (CtProbabilidadVentas) o;
        return Objects.equals(idProbabilidadVentas, that.idProbabilidadVentas) &&
                probabilidad.equals(that.probabilidad) &&
                Objects.equals(fechaAlta, that.fechaAlta) &&
                Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) &&
                Objects.equals(fechaModi, that.fechaModi) &&
                Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi) &&
                Objects.equals(fechaBaja, that.fechaBaja) &&
                Objects.equals(idCiaUsuarioBaja, that.idCiaUsuarioBaja);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idProbabilidadVentas, probabilidad, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, fechaBaja, idCiaUsuarioBaja);
    }

    @Override
    public String toString() {
        return "CtProbabilidadVentas{" +
                "idCiaUsuarioModi=" + idCiaUsuarioModi+
                ", probabilidad='" + probabilidad + '\'' +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta='" + idCiaUsuarioAlta + '\'' +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi='" + idCiaUsuarioModi + '\'' +
                ", fechaBaja='" + fechaBaja + '\'' +
                ", idCiaUsuarioBaja='" + idCiaUsuarioBaja + '\'' +
                '}';
    }
}
