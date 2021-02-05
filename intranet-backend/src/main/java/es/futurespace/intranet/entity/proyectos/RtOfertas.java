package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;


@Entity
@Table(name="RT_OFERTAS")

public class RtOfertas {

    @EmbeddedId
    private RtOfertasPk rtOfertasPk;

    @Column(name = "valor",scale = 9, precision = 2)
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
    private PrProyectos proyecto;

    @ManyToOne
    @JoinColumn(name= "idUsuarioAlta", nullable = false,
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleadoAlt;

    @ManyToOne
    @JoinColumn(name= "idUsuarioModi", nullable = false,
            referencedColumnName = "IdCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleadoMod;

    public RtOfertas(){}

    public RtOfertas(RtOfertasPk rtOfertasPk, BigDecimal valor,
                     Integer idUsualta, Integer idUsumodi){

        this.rtOfertasPk= rtOfertasPk;
        this.valor = valor;
        this.idUsualta = idUsualta;
        this.idUsumodi = idUsumodi;
    }

    public RtOfertasPk getRtOfertasPk() {
        return rtOfertasPk;
    }

    public void setRtOfertasPk(RtOfertasPk rtOfertasPk) {
        this.rtOfertasPk = rtOfertasPk;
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

    public PrProyectos getProyecto() {
        return proyecto;
    }

    public void setProyecto(PrProyectos proyecto) {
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
        if (!(o instanceof RtOfertas)) return false;
        RtOfertas rtOfertas = (RtOfertas) o;
        return getIdUsualta() == rtOfertas.getIdUsualta() &&
                getIdUsumodi() == rtOfertas.getIdUsumodi() &&
                Objects.equals(getRtOfertasPk(), rtOfertas.getRtOfertasPk()) &&
                Objects.equals(getValor(), rtOfertas.getValor()) &&
                Objects.equals(getfAlta(), rtOfertas.getfAlta()) &&
                Objects.equals(getfModi(), rtOfertas.getfModi()) &&
                Objects.equals(getProyecto(), rtOfertas.getProyecto()) &&
                Objects.equals(getEmpleadoAlt(), rtOfertas.getEmpleadoAlt()) &&
                Objects.equals(getEmpleadoMod(), rtOfertas.getEmpleadoMod());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getRtOfertasPk(), getValor(), getfAlta(), getIdUsualta(),
                getfModi(), getIdUsumodi(), getProyecto(), getEmpleadoAlt(), getEmpleadoMod());
    }

    @Override
    public String toString() {
        return "RtOfertas{" +
                "rtOfertasPk=" + rtOfertasPk +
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
