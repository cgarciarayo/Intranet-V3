package es.futurespace.intranet.dto.ia;

import java.util.List;
import java.util.Objects;
import java.util.Set;

public class ProyectoPeriodoDTO {

    private Integer codigo;
    private String nombre;
    Set<PeriodoDTO> periodos;

    /**Contructor por defecto **/
    public ProyectoPeriodoDTO() {
    }
    /**Contructor con parámetros **/
    public ProyectoPeriodoDTO(Integer codigo, String nombre, Set<PeriodoDTO> periodos) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.periodos = periodos;
    }
    /**Getters and Setters **/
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

    public Set<PeriodoDTO> getPeriodos() {
        return periodos;
    }

    public void setPeriodos(Set<PeriodoDTO> periodos) {
        this.periodos = periodos;
    }
    /** Equals and HashCode**/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProyectoPeriodoDTO that = (ProyectoPeriodoDTO) o;
        return Objects.equals(codigo, that.codigo) && Objects.equals(nombre, that.nombre) && Objects.equals(periodos, that.periodos);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo, nombre, periodos);
    }
    /** toString **/
    @Override
    public String toString() {
        return "ProyectoPeriodoDTO{" +
                "codigo=" + codigo +
                ", nombre='" + nombre + '\'' +
                ", periodos=" + periodos +
                '}';
    }
}
