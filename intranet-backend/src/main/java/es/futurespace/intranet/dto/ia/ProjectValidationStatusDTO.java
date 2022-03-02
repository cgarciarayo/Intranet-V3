package es.futurespace.intranet.dto.ia;

import java.util.List;
import java.util.Objects;

public class ProjectValidationStatusDTO {

    private Integer codigo;
    private String nombre;
    private List<PeriodoDTO> periodos;

    /**contructor por defecto **/
    public ProjectValidationStatusDTO() {
    }
    /**contructor con parámetros **/
    public ProjectValidationStatusDTO(Integer codigo, String nombre, List<PeriodoDTO> periodos) {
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

    public List<PeriodoDTO> getPeriodos() {
        return periodos;
    }

    public void setPeriodos(List<PeriodoDTO> periodos) {
        this.periodos = periodos;
    }
    /** equals and HashCode**/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProjectValidationStatusDTO that = (ProjectValidationStatusDTO) o;
        return Objects.equals(codigo, that.codigo) && Objects.equals(nombre, that.nombre) && Objects.equals(periodos, that.periodos);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo, nombre, periodos);
    }
    /**toString **/
    @Override
    public String toString() {
        return "ProyectValidationStatusDTO{" +
                "codigo=" + codigo +
                ", nombre='" + nombre + '\'' +
                ", periodos=" + periodos +
                '}';
    }
}