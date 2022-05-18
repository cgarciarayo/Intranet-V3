package es.futurespace.intranet.dto.ia;

import java.sql.Date;
import java.util.Objects;

public class PeriodoDTO {

    private String periodo;
    private String estado;

    /**contructor por defecto **/
    public PeriodoDTO() {

    }
    /**contructor con parámetros **/
    public PeriodoDTO(String periodo, String estado) {
        this.periodo = periodo;
        this.estado = estado;
    }
    /** getters y setters **/
    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
    /** equals and hashCode **/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PeriodoDTO that = (PeriodoDTO) o;
        return Objects.equals(periodo, that.periodo) && Objects.equals(estado, that.estado);
    }

    @Override
    public int hashCode() {
        return Objects.hash(periodo, estado);
    }
    /** toString**/
    @Override
    public String toString() {
        return "PeriodoDTO{" +
                "periodo='" + periodo + '\'' +
                ", estado='" + estado + '\'' +
                '}';
    }
}