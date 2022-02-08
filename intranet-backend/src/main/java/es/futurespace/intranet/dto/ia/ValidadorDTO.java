package es.futurespace.intranet.dto.ia;

import java.util.List;
import java.util.Objects;

public class ValidadorDTO {

    private Integer codEmp;
    private String nombre;
    private List<PeriodoDTO> periodo;

    /** contructor por defecto **/
    public ValidadorDTO() {
    }

    /** contructor con parámetros **/
    public ValidadorDTO(Integer codEmp, String nombre, List<PeriodoDTO> periodo) {
        this.codEmp = codEmp;
        this.nombre = nombre;
        this.periodo = periodo;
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
    /** cequals and hascode **/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValidadorDTO that = (ValidadorDTO) o;
        return Objects.equals(codEmp, that.codEmp) && Objects.equals(nombre, that.nombre) && Objects.equals(periodo, that.periodo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codEmp, nombre, periodo);
    }
    /** toString **/
    @Override
    public String toString() {
        return "ValidadorDTO{" +
                "codEmp=" + codEmp +
                ", nombre='" + nombre + '\'' +
                ", periodo=" + periodo +
                '}';
    }
}