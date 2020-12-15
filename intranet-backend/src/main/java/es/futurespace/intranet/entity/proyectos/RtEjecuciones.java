package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;


@Entity
@Table(name="RT_EJECUCIONES")

public class RtEjecuciones {

    @EmbeddedId
    private RtEjecucionesPk rtEjecucionesPk;

    @Column(name = "valor", scale = 9,precision = 2)
    private BigDecimal valor;

    @Column(name = "fechaAlta")
    private Date fAlta;

    @Column(name = "idUsuarioAlta")
    private Integer idUsualta;

    @Column(name = "fechaModi")
    private Date fModi;

    @Column(name = "idUsuarioModi")
    private Integer idUsumodi;


    @ManyToOne
    @JoinColumn(name = "idProyecto", nullable = false,
            referencedColumnName = "ID_PROYECTO",insertable = false, updatable = false)
    private Proyecto proyecto;

    @ManyToOne
    @JoinColumn(name= "idUsuarioAlta", nullable = false,
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleadoAlt;

    @ManyToOne
    @JoinColumn(name= "idUsuarioModi", nullable = false,
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleadoMod;


    public RtEjecuciones(){}


    public RtEjecuciones(RtEjecucionesPk rtEjecucionesPk, BigDecimal valor,
                         Integer idUsualta, Integer idUsumodi){

        this.rtEjecucionesPk= rtEjecucionesPk;
        this.valor = valor;
        this.idUsualta = idUsualta;
        this.idUsumodi = idUsumodi;
    }

    public RtEjecucionesPk getRtEjecucionesPk() {
        return rtEjecucionesPk;
    }

    public void setRtEjecucionesPk(RtEjecucionesPk rtEjecucionesPk) {
        this.rtEjecucionesPk = rtEjecucionesPk;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public Date getfAlta() {
        return fAlta;
    }

    public Integer getIdUsualta() {
        return idUsualta;
    }

    public void setIdUsualta(Integer idUsualta) {
        this.idUsualta = idUsualta;
    }

    public Date getfModi() {
        return fModi;
    }

    public Integer getIdUsumodi() {
        return idUsumodi;
    }

    public void setIdUsumodi(Integer idUsumodi) {
        this.idUsumodi = idUsumodi;
    }

    public Proyecto getProyecto() {
        return proyecto;
    }

    public void setProyecto(Proyecto proyecto) {
        this.proyecto = proyecto;
    }

    public EmEmpleados getEmpleadoAlt() {
        return empleadoAlt;
    }

    public void setEmpleadoAlt(EmEmpleados empleadoAlt) {
        this.empleadoAlt = empleadoAlt;
    }

    public EmEmpleados getEmpleadoMod() {
        return empleadoMod;
    }

    public void setEmpleadoMod(EmEmpleados empleadoMod) {
        this.empleadoMod = empleadoMod;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RtEjecuciones)) return false;
        RtEjecuciones that = (RtEjecuciones) o;
        return Objects.equals(getRtEjecucionesPk(), that.getRtEjecucionesPk()) &&
                Objects.equals(getValor(), that.getValor()) &&
                Objects.equals(getfAlta(), that.getfAlta()) &&
                Objects.equals(getIdUsualta(), that.getIdUsualta()) &&
                Objects.equals(getfModi(), that.getfModi()) &&
                Objects.equals(getIdUsumodi(), that.getIdUsumodi()) &&
                Objects.equals(getProyecto(), that.getProyecto()) &&
                Objects.equals(getEmpleadoAlt(), that.getEmpleadoAlt()) &&
                Objects.equals(getEmpleadoMod(), that.getEmpleadoMod());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getRtEjecucionesPk(), getValor(), getfAlta(), getIdUsualta(),
                getfModi(), getIdUsumodi(), getProyecto(), getEmpleadoAlt(), getEmpleadoMod());
    }

    @Override
    public String toString() {
        return "RtEjecuciones{" +
                "rtEjecucionesPk=" + rtEjecucionesPk +
                ", valor=" + valor +
                ", fAlta=" + fAlta +
                ", idUsualta=" + idUsualta +
                ", fModi=" + fModi +
                ", idUsumodi=" + idUsumodi +
                ", proyecto=" + proyecto +
                ", empleadoAlt=" + empleadoAlt +
                ", empleadoMod=" + empleadoMod +
                '}';
    }
}