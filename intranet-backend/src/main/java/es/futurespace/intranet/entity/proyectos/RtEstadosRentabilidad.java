package es.futurespace.intranet.entity.proyectos;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "RT_ESTADOS_RENTABILIDAD")
public class RtEstadosRentabilidad {

    @Id
    @Column(name = "idProyecto")
    private Integer idProyecto;

    @Column(name = "valorOferta")
    private BigDecimal valorOferta;

    @Column(name = "rentMinObjetivo",scale = 5,precision = 2)
    private BigDecimal rentabilidadMinimaObjetivo;

    @Column(name= "rentInicial",scale = 5,precision = 2)
    private BigDecimal rentabilidadInicial;

    @Column(name = "rentActualFinal",scale = 5,precision = 2)
    private BigDecimal rentabilidadActualFinal;

    @Column(name = "fechaAlta")
    private Date fAlta;

    @Column(name = "idUsuarioAlta")
    private Integer usualta;

    @Column(name = "fechaModi")
    private Date fmodi;

    @Column(name = "idUsuarioModi")
    private Integer usumodi;

    @OneToOne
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

    public RtEstadosRentabilidad(){}

    public RtEstadosRentabilidad(Integer idProyecto,BigDecimal valorOferta,BigDecimal rentabilidadMinimaObjetivo,
                                 BigDecimal rentabilidadInicial,BigDecimal rentabilidadActualFinal,
                                 Integer usualta,Integer usumodi){

        this.idProyecto = idProyecto;
        this.valorOferta = valorOferta;
        this.rentabilidadMinimaObjetivo = rentabilidadMinimaObjetivo;
        this.rentabilidadInicial = rentabilidadInicial;
        this.rentabilidadActualFinal = rentabilidadActualFinal;
        this.usualta = usualta;
        this.usumodi = usumodi;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public BigDecimal getValorOferta() {
        return valorOferta;
    }

    public void setValorOferta(BigDecimal valorOferta) {
        this.valorOferta = valorOferta;
    }

    public BigDecimal getRentabilidadMinimaObjetivo() {
        return rentabilidadMinimaObjetivo;
    }

    public void setRentabilidadMinimaObjetivo(BigDecimal rentabilidadMinimaObjetivo) {
        this.rentabilidadMinimaObjetivo = rentabilidadMinimaObjetivo;
    }

    public BigDecimal getRentabilidadInicial() {
        return rentabilidadInicial;
    }

    public void setRentabilidadInicial(BigDecimal rentabilidadInicial) {
        this.rentabilidadInicial = rentabilidadInicial;
    }

    public BigDecimal getRentabilidadActualFinal() {
        return rentabilidadActualFinal;
    }

    public void setRentabilidadActualFinal(BigDecimal rentabilidadActualFinal) {
        this.rentabilidadActualFinal = rentabilidadActualFinal;
    }

    public Date getfAlta() {
        return fAlta;
    }

    public Integer getUsualta() {
        return usualta;
    }

    public void setUsualta(Integer usualta) {
        this.usualta = usualta;
    }

    public Date getFmodi() {
        return fmodi;
    }

    public Integer getUsumodi() {
        return usumodi;
    }

    public void setUsumodi(Integer usumodi) {
        this.usumodi = usumodi;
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
        if (!(o instanceof RtEstadosRentabilidad)) return false;
        RtEstadosRentabilidad that = (RtEstadosRentabilidad) o;
        return Objects.equals(getIdProyecto(), that.getIdProyecto()) &&
                Objects.equals(getValorOferta(), that.getValorOferta()) &&
                Objects.equals(getRentabilidadMinimaObjetivo(), that.getRentabilidadMinimaObjetivo()) &&
                Objects.equals(getRentabilidadInicial(), that.getRentabilidadInicial()) &&
                Objects.equals(getRentabilidadActualFinal(), that.getRentabilidadActualFinal()) &&
                Objects.equals(getfAlta(), that.getfAlta()) &&
                Objects.equals(getUsualta(), that.getUsualta()) &&
                Objects.equals(getFmodi(), that.getFmodi()) &&
                Objects.equals(getUsumodi(), that.getUsumodi()) &&
                Objects.equals(getProyecto(), that.getProyecto()) &&
                Objects.equals(getEmpleadoAlt(), that.getEmpleadoAlt()) &&
                Objects.equals(getEmpleadoMod(), that.getEmpleadoMod());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdProyecto(), getValorOferta(), getRentabilidadMinimaObjetivo(), getRentabilidadInicial(), getRentabilidadActualFinal(), getfAlta(), getUsualta(), getFmodi(), getUsumodi(), getProyecto(), getEmpleadoAlt(), getEmpleadoMod());
    }

    @Override
    public String toString() {
        return "RtEstadosRentabilidad{" +
                "idProyecto=" + idProyecto +
                ", valorOferta=" + valorOferta +
                ", rentabilidadMinimaObjetivo=" + rentabilidadMinimaObjetivo +
                ", rentabilidadInicial=" + rentabilidadInicial +
                ", rentabilidadActualFinal=" + rentabilidadActualFinal +
                ", fAlta=" + fAlta +
                ", usualta=" + usualta +
                ", fmodi=" + fmodi +
                ", usumodi=" + usumodi +
                ", proyecto=" + proyecto +
                ", empleadoAlt=" + empleadoAlt +
                ", empleadoMod=" + empleadoMod +
                '}';
    }
}
