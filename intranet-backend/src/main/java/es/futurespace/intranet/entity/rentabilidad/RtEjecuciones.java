package es.futurespace.intranet.entity.rentabilidad;


import javax.persistence.*;
import java.util.Date;
import java.util.Objects;


@Entity
@Table(name="RT_EJECUCIONES")

public class RtEjecuciones {

    @Id
    @Column(name = "idEjecucion")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEjecucion;

    @Column(name = "idProyecto")
    private Integer idProyecto;

    @Column(name = "idTipoCalculoRentabilidad")
    private Integer idTipoCalculoRentabilidad;

    @Column(name = "mes")
    private java.sql.Date mes;

    @Column(name = "valor", scale = 9,precision = 2)
    private Float valor;

    @Column(name = "fechaAlta")
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;


    public RtEjecuciones() {
    }

    public Integer getIdEjecucion() {
        return idEjecucion;
    }

    public void setIdEjecucion(Integer idEjecucion) {
        this.idEjecucion = idEjecucion;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public Integer getIdTipoCalculoRentabilidad() {
        return idTipoCalculoRentabilidad;
    }

    public void setIdTipoCalculoRentabilidad(Integer idTipoCalculoRentabilidad) {
        this.idTipoCalculoRentabilidad = idTipoCalculoRentabilidad;
    }

    public java.sql.Date getMes() {
        return mes;
    }

    public void setMes(java.sql.Date mes) {
        this.mes = mes;
    }

    public Float getValor() {
        return valor;
    }

    public void setValor(Float valor) {
        this.valor = valor;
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
        RtEjecuciones that = (RtEjecuciones) o;
        return Objects.equals(getIdEjecucion(), that.getIdEjecucion()) && Objects.equals(getIdProyecto(), that.getIdProyecto()) && Objects.equals(getIdTipoCalculoRentabilidad(), that.getIdTipoCalculoRentabilidad()) && Objects.equals(getMes(), that.getMes()) && Objects.equals(getValor(), that.getValor()) && Objects.equals(getFechaAlta(), that.getFechaAlta()) && Objects.equals(getIdCiaUsuarioAlta(), that.getIdCiaUsuarioAlta()) && Objects.equals(getFechaModi(), that.getFechaModi()) && Objects.equals(getIdCiaUsuarioModi(), that.getIdCiaUsuarioModi());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdEjecucion(), getIdProyecto(), getIdTipoCalculoRentabilidad(), getMes(), getValor(), getFechaAlta(), getIdCiaUsuarioAlta(), getFechaModi(), getIdCiaUsuarioModi());
    }

    @Override
    public String toString() {
        return "RtEjecuciones{" +
                "idEjecucion=" + idEjecucion +
                ", idProyecto=" + idProyecto +
                ", idTipoCalculoRentabilidad=" + idTipoCalculoRentabilidad +
                ", mes=" + mes +
                ", valor=" + valor +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                '}';
    }
}