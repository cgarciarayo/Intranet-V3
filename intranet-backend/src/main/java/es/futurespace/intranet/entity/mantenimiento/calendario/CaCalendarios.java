package es.futurespace.intranet.entity.mantenimiento.calendario;


import javax.persistence.*;
import java.sql.Date;
import java.util.Objects;


@Entity
@Table(name="CA_CALENDARIOS")
public class CaCalendarios {

    @Id
    @Column(name = "idCalendario", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idCalendario;

    @Column(name = "fechaInicio", nullable = false)
    private java.sql.Date fechaInicio;

    @Column(name = "fechaFin", nullable = false)
    private java.sql.Date fechaFin;

    @Column(name = "idTipoJornada", nullable = false)
    private Integer idTipoJornada;

    @ManyToOne
    @JoinColumn(name= "idTipoJornada", referencedColumnName = "idTipoJornada", insertable = false, updatable = false)
    private CaTiposJornadas tipoJornada;

    @Column(name = "idTipoDia")
    private Integer idTipoDia;

    @ManyToOne
    @JoinColumn(name= "idTipoDia", referencedColumnName = "idTipoDia", insertable = false, updatable = false)
    private CtTiposDia tipoDia;

    @Column(name = "fechaAlta")
    private java.util.Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    private java.util.Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;

    public Integer getIdCalendario() {
        return idCalendario;
    }

    public void setIdCalendario(Integer idCalendario) {
        this.idCalendario = idCalendario;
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

    public Integer getIdTipoJornada() {
        return idTipoJornada;
    }

    public void setIdTipoJornada(Integer idTipoJornada) {
        this.idTipoJornada = idTipoJornada;
    }

    public CaTiposJornadas getTipoJornada() {
        return tipoJornada;
    }

    public void setTipoJornada(CaTiposJornadas tipoJornada) {
        this.tipoJornada = tipoJornada;
    }

    public Integer getIdTipoDia() {
        return idTipoDia;
    }

    public void setIdTipoDia(Integer idTipoDia) {
        this.idTipoDia = idTipoDia;
    }

    public CtTiposDia getTipoDia() {
        return tipoDia;
    }

    public void setTipoDia(CtTiposDia tipoDia) {
        this.tipoDia = tipoDia;
    }

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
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
        CaCalendarios that = (CaCalendarios) o;
        return idCalendario.equals(that.idCalendario) && fechaInicio.equals(that.fechaInicio) && fechaFin.equals(that.fechaFin) && idTipoJornada.equals(that.idTipoJornada) && tipoJornada.equals(that.tipoJornada) && Objects.equals(idTipoDia, that.idTipoDia) && Objects.equals(tipoDia, that.tipoDia) && Objects.equals(fechaAlta, that.fechaAlta) && idCiaUsuarioAlta.equals(that.idCiaUsuarioAlta) && Objects.equals(fechaModi, that.fechaModi) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi) && Objects.equals(fechaBaja, that.fechaBaja) && Objects.equals(idCiaUsuarioBaja, that.idCiaUsuarioBaja);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCalendario, fechaInicio, fechaFin, idTipoJornada, tipoJornada, idTipoDia, tipoDia, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, fechaBaja, idCiaUsuarioBaja);
    }

    @Override
    public String toString() {
        return "CaCalendarios{" +
                "idCalendario=" + idCalendario +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", tipoJornada=" + tipoJornada +
                ", tipoDia=" + tipoDia +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", fechaBaja=" + fechaBaja +
                ", idCiaUsuarioBaja=" + idCiaUsuarioBaja +
                '}';
    }
}
