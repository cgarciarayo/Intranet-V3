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
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((probabilidad == null) ? 0 : probabilidad.hashCode());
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
        if (!(o instanceof CtProbabilidadVentas)) return false;
        CtProbabilidadVentas that = (CtProbabilidadVentas) o;
        return getIdProbabilidadVentas().equals(that.getIdProbabilidadVentas()) &&
                Objects.equals(getProbabilidad(), that.getProbabilidad()) &&
                Objects.equals(getFechaAlta(), that.getFechaAlta()) &&
                Objects.equals(getIdCiaUsuarioAlta(), that.getIdCiaUsuarioAlta()) &&
                Objects.equals(getFechaModi(), that.getFechaModi()) &&
                Objects.equals(getIdCiaUsuarioModi(), that.getIdCiaUsuarioModi()) &&
                Objects.equals(getFechaBaja(), that.getFechaBaja());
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
