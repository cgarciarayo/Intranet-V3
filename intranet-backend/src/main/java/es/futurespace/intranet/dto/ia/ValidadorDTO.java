package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.entity.mantenimiento.CtRoles;

import java.util.List;
import java.util.Objects;

public class ValidadorDTO {

    private Integer codEmp;
    private String nombre;
    private List<PeriodoDTO> periodo;
    private List<CtRoles> rol;

    /** contructor por defecto **/
    public ValidadorDTO() {
    }

    /** contructor con parámetros **/
    public ValidadorDTO(Integer codEmp, String nombre, List<PeriodoDTO> periodo, List<CtRoles> rol) {
        this.codEmp = codEmp;
        this.nombre = nombre;
        this.periodo = periodo;
        this.rol = rol;
    }
    /** getters and setters **/
    public Integer getCodEmp() {
        return codEmp;
    }

    public void setCodEmp(Integer codEmp) {
        this.codEmp = codEmp;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<PeriodoDTO> getPeriodo() {
        return periodo;
    }

    public void setPeriodo(List<PeriodoDTO> periodo) {
        this.periodo = periodo;
    }

    public List<CtRoles> getRol() {
        return rol;
    }

    public void setRol(List<CtRoles> rol) {
        this.rol = rol;
    }

    /** equals and hascode **/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValidadorDTO that = (ValidadorDTO) o;
        return Objects.equals(codEmp, that.codEmp) && Objects.equals(nombre, that.nombre) && Objects.equals(periodo, that.periodo) && Objects.equals(rol, that.rol);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codEmp, nombre, periodo, rol);
    }

    /** toString **/
    @Override
    public String toString() {
        return "ValidadorDTO{" +
                "codEmp=" + codEmp +
                ", nombre='" + nombre + '\'' +
                ", periodo=" + periodo +
                ", rol=" + rol +
                '}';
    }
}