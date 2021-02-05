package es.futurespace.intranet.entity.rentabilidad;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;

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
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @OneToOne
    @JoinColumn(name = "idProyecto", nullable = false,
            referencedColumnName = "ID_PROYECTO",insertable = false, updatable = false)
    private PrProyectos proyecto;

    @ManyToOne
    @JoinColumn(name= "idCiaUsuarioAlta", nullable = false,
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleadoAlt;

    @ManyToOne
    @JoinColumn(name= "idCiaUsuarioModi", nullable = false,
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleadoMod;

    public RtEstadosRentabilidad(){}

    public RtEstadosRentabilidad(Integer idProyecto, BigDecimal valorOferta, BigDecimal rentabilidadMinimaObjetivo,
                                 BigDecimal rentabilidadInicial, BigDecimal rentabilidadActualFinal,
                                 Integer idCiaUsuarioAlta, Integer idCiaUsuarioModi) {
        this.idProyecto = idProyecto;
        this.valorOferta = valorOferta;
        this.rentabilidadMinimaObjetivo = rentabilidadMinimaObjetivo;
        this.rentabilidadInicial = rentabilidadInicial;
        this.rentabilidadActualFinal = rentabilidadActualFinal;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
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
        if (o == null || getClass() != o.getClass()) return false;
        RtEstadosRentabilidad that = (RtEstadosRentabilidad) o;
        return Objects.equals(idProyecto, that.idProyecto) &&
                Objects.equals(valorOferta, that.valorOferta) &&
                Objects.equals(rentabilidadMinimaObjetivo, that.rentabilidadMinimaObjetivo) &&
                Objects.equals(rentabilidadInicial, that.rentabilidadInicial) &&
                Objects.equals(rentabilidadActualFinal, that.rentabilidadActualFinal) &&
                Objects.equals(fechaAlta, that.fechaAlta) &&
                Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) &&
                Objects.equals(fechaModi, that.fechaModi) &&
                Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi) &&
                Objects.equals(proyecto, that.proyecto) &&
                Objects.equals(empleadoAlt, that.empleadoAlt) &&
                Objects.equals(empleadoMod, that.empleadoMod);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idProyecto, valorOferta, rentabilidadMinimaObjetivo, rentabilidadInicial, rentabilidadActualFinal, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, proyecto, empleadoAlt, empleadoMod);
    }

    @Override
    public String toString() {
        return "RtEstadosRentabilidad{" +
                "idProyecto=" + idProyecto +
                ", valorOferta=" + valorOferta +
                ", rentabilidadMinimaObjetivo=" + rentabilidadMinimaObjetivo +
                ", rentabilidadInicial=" + rentabilidadInicial +
                ", rentabilidadActualFinal=" + rentabilidadActualFinal +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", proyecto=" + proyecto +
                ", empleadoAlt=" + empleadoAlt +
                ", empleadoMod=" + empleadoMod +
                '}';
    }
}
