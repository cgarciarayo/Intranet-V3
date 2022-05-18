package es.futurespace.intranet.dto.rentabilidad;

import java.util.Objects;

public class CalidadDTO {

    private Integer codigo;
    private String nombre;
    private String fechaInicio;
    private String fechaFin;
    private String fechaGarantia;
    private String estado;
    private Boolean oferta;
    private Boolean pedido;

    /**Constructor por defecto**/
    public CalidadDTO() {
    }
    /**Contructor ocn parámetros**/
    public CalidadDTO(Integer codigo, String nombre, String fechaInicio, String fechaFin, String fechaGarantia, String estado, Boolean oferta, Boolean pedido) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
        this.estado = estado;
        this.oferta = oferta;
        this.pedido = pedido;
    }
    /**Getters and Setters**/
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

    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(String fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getFechaGarantia() {
        return fechaGarantia;
    }

    public void setFechaGarantia(String fechaGarantia) {
        this.fechaGarantia = fechaGarantia;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Boolean getOferta() {
        return oferta;
    }

    public void setOferta(Boolean oferta) {
        this.oferta = oferta;
    }

    public Boolean getPedido() {
        return pedido;
    }

    public void setPedido(Boolean pedido) {
        this.pedido = pedido;
    }
    /**Equals and HashCode**/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CalidadDTO that = (CalidadDTO) o;
        return Objects.equals(codigo, that.codigo) && Objects.equals(nombre, that.nombre) && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin) && Objects.equals(fechaGarantia, that.fechaGarantia) && Objects.equals(estado, that.estado) && Objects.equals(oferta, that.oferta) && Objects.equals(pedido, that.pedido);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo, nombre, fechaInicio, fechaFin, fechaGarantia, estado, oferta, pedido);
    }

    /**toString**/
    @Override
    public String toString() {
        return "CalidadDTO{" +
                "codigo=" + codigo +
                ", nombre='" + nombre + '\'' +
                ", fechaInicio='" + fechaInicio + '\'' +
                ", fechaFin='" + fechaFin + '\'' +
                ", fechaGarantia='" + fechaGarantia + '\'' +
                ", estado='" + estado + '\'' +
                ", oferta=" + oferta +
                ", pedido=" + pedido +
                '}';
    }
}
