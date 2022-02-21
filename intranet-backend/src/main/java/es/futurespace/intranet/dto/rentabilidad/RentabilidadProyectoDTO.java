package es.futurespace.intranet.dto.rentabilidad;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.Objects;

public class RentabilidadProyectoDTO {

    private Integer codigo;
    private String nombre;
    private String unidadEjecucion;
    private Date fechaInicio;
    private Date fechaFin;
    private Date fechaGarantia;
    private Integer codigoPadre;
    private String cliente;
    private Float valorOferta;
    private Float rentabilidadMinimaObjetivo;
    private Float rentabilidadInicial;
    private Float rentabilidadActualFinal;
    private String estado;

    /** Contructor por defecto **/
    public RentabilidadProyectoDTO() {
    }
    /** Coonstructor con parámetros**/
    public RentabilidadProyectoDTO(Integer codigo, String nombre, String unidadEjecucion, Date fechaInicio,
                                   Date fechaFin, Date fechaGarantia, Integer codigoPadre, String cliente, Float valorOferta,
                                   Float rentabilidadMinimaObjetivo, Float rentabilidadInicial,
                                   Float rentabilidadActualFinal, String estado) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.unidadEjecucion = unidadEjecucion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
        this.codigoPadre = codigoPadre;
        this.cliente = cliente;
        this.valorOferta = valorOferta;
        this.rentabilidadMinimaObjetivo = rentabilidadMinimaObjetivo;
        this.rentabilidadInicial = rentabilidadInicial;
        this.rentabilidadActualFinal = rentabilidadActualFinal;
        this.estado = estado;
    }
    /** Setters and Getters**/
    public Integer getCodigo() {
        return codigo;
    }

    public void setCodigo(Integer codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUnidadEjecucion() {
        return unidadEjecucion;
    }

    public void setUnidadEjecucion(String unidadEjecucion) {
        this.unidadEjecucion = unidadEjecucion;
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

    public Date getFechaGarantia() {
        return fechaGarantia;
    }

    public void setFechaGarantia(Date fechaGarantia) {
        this.fechaGarantia = fechaGarantia;
    }

    public Integer getCodigoPadre() {
        return codigoPadre;
    }

    public void setCodigoPadre(Integer codigoPadre) {
        this.codigoPadre = codigoPadre;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public Float getValorOferta() {
        return valorOferta;
    }

    public void setValorOferta(Float valorOferta) {
        this.valorOferta = valorOferta;
    }

    public Float getRentabilidadMinimaObjetivo() {
        return rentabilidadMinimaObjetivo;
    }

    public void setRentabilidadMinimaObjetivo(Float rentabilidadMinimaObjetivo) {
        this.rentabilidadMinimaObjetivo = rentabilidadMinimaObjetivo;
    }

    public Float getRentabilidadInicial() {
        return rentabilidadInicial;
    }

    public void setRentabilidadInicial(Float rentabilidadInicial) {
        this.rentabilidadInicial = rentabilidadInicial;
    }

    public Float getRentabilidadActualFinal() {
        return rentabilidadActualFinal;
    }

    public void setRentabilidadActualFinal(Float rentabilidadActualFinal) {
        this.rentabilidadActualFinal = rentabilidadActualFinal;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    /** Equeals and HashCode**/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RentabilidadProyectoDTO that = (RentabilidadProyectoDTO) o;
        return Objects.equals(codigo, that.codigo) && Objects.equals(nombre, that.nombre) && Objects.equals(unidadEjecucion, that.unidadEjecucion) && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin) && Objects.equals(fechaGarantia, that.fechaGarantia) && Objects.equals(codigoPadre, that.codigoPadre) && Objects.equals(cliente, that.cliente) && Objects.equals(valorOferta, that.valorOferta) && Objects.equals(rentabilidadMinimaObjetivo, that.rentabilidadMinimaObjetivo) && Objects.equals(rentabilidadInicial, that.rentabilidadInicial) && Objects.equals(rentabilidadActualFinal, that.rentabilidadActualFinal) && Objects.equals(estado, that.estado);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo, nombre, unidadEjecucion, fechaInicio, fechaFin, fechaGarantia, codigoPadre, cliente, valorOferta, rentabilidadMinimaObjetivo, rentabilidadInicial, rentabilidadActualFinal, estado);
    }

    /**toString **/
    @Override
    public String toString() {
        return "RentabilidadProyectoDTO{" +
                "codigo=" + codigo +
                ", nombre='" + nombre + '\'' +
                ", unidadEjecucion='" + unidadEjecucion + '\'' +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", fechaGarantia=" + fechaGarantia +
                ", codigoPadre=" + codigoPadre +
                ", cliente='" + cliente + '\'' +
                ", valorOferta=" + valorOferta +
                ", rentabilidadMinimaObjetivo=" + rentabilidadMinimaObjetivo +
                ", rentabilidadInicial=" + rentabilidadInicial +
                ", rentabilidadActualFinal=" + rentabilidadActualFinal +
                ", estado='" + estado + '\'' +
                '}';
    }
}
