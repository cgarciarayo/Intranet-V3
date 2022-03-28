package es.futurespace.intranet.dto.ia;

import java.sql.Date;
import java.util.Objects;

public class ImputacionesEmpleadoDTO {

    private Integer codigo;
    private String nombre;
    private String unidad;
    private String actividad;
    private Date fecha;
    private Float horasImputadas;
    private String estado;

    /**contructor por defecto**/
    public ImputacionesEmpleadoDTO() {
    }
    /**constructor con parámetros**/
    public ImputacionesEmpleadoDTO(Integer codigo, String nombre, String unidad, String actividad, Date fecha, Float horasImputadas, String estado) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.unidad = unidad;
        this.actividad = actividad;
        this.fecha = fecha;
        this.horasImputadas = horasImputadas;
        this.estado = estado;
    }
    /**Getters y Setters**/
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

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        this.unidad = unidad;
    }

    public String getActividad() {
        return actividad;
    }

    public void setActividad(String actividad) {
        this.actividad = actividad;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public Float getHorasImputadas() {
        return horasImputadas;
    }

    public void setHorasImputadas(Float horasImputadas) {
        this.horasImputadas = horasImputadas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
    /**Equals and HashCode**/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ImputacionesEmpleadoDTO that = (ImputacionesEmpleadoDTO) o;
        return Objects.equals(codigo, that.codigo) && Objects.equals(nombre, that.nombre) && Objects.equals(unidad, that.unidad) && Objects.equals(actividad, that.actividad) && Objects.equals(fecha, that.fecha) && Objects.equals(horasImputadas, that.horasImputadas) && Objects.equals(estado, that.estado);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo, nombre, unidad, actividad, fecha, horasImputadas, estado);
    }
    /**toString**/
    @Override
    public String toString() {
        return "ImputacionesEmpleadoDTO{" +
                "codigo=" + codigo +
                ", nombre='" + nombre + '\'' +
                ", unidad='" + unidad + '\'' +
                ", actividad='" + actividad + '\'' +
                ", fecha=" + fecha +
                ", horasImputadas=" + horasImputadas +
                ", estado='" + estado + '\'' +
                '}';
    }
}
