package es.futurespace.intranet.dto.rentabilidad;

import java.util.Map;
import java.util.Objects;

public class CostePuestosDTO {

    private Double horasPl;

    private Double horasDesigner;

    private Double horasDeveloper;

    private Double horasBecario;

    private Double horasAnalistaInteligencia;

    private Double horasAnalistaJuniorInteligencia;

    private Double horasAnalistaDatos;

    private Double horasAnalistaDatosJunior;

    public CostePuestosDTO(Double horasPl, Double horasDesigner, Double horasDeveloper, Double horasBecario, Double horasAnalistaInteligencia, Double horasAnalistaJuniorInteligencia, Double horasAnalistaDatos, Double horasAnalistaDatosJunior) {
        this.horasPl = horasPl;
        this.horasDesigner = horasDesigner;
        this.horasDeveloper = horasDeveloper;
        this.horasBecario = horasBecario;
        this.horasAnalistaInteligencia = horasAnalistaInteligencia;
        this.horasAnalistaJuniorInteligencia = horasAnalistaJuniorInteligencia;
        this.horasAnalistaDatos = horasAnalistaDatos;
        this.horasAnalistaDatosJunior = horasAnalistaDatosJunior;
    }

    public CostePuestosDTO() {

    }

    public Double getHorasPl() {
        return horasPl;
    }

    public void setHorasPl(Double horasPl) {
        this.horasPl = horasPl;
    }

    public Double getHorasDesigner() {
        return horasDesigner;
    }

    public void setHorasDesigner(Double horasDesigner) {
        this.horasDesigner = horasDesigner;
    }

    public Double getHorasDeveloper() {
        return horasDeveloper;
    }

    public void setHorasDeveloper(Double horasDeveloper) {
        this.horasDeveloper = horasDeveloper;
    }

    public Double getHorasBecario() {
        return horasBecario;
    }

    public void setHorasBecario(Double horasBecario) {
        this.horasBecario = horasBecario;
    }

    public Double getHorasAnalistaInteligencia() {
        return horasAnalistaInteligencia;
    }

    public void setHorasAnalistaInteligencia(Double horasAnalistaInteligencia) {
        this.horasAnalistaInteligencia = horasAnalistaInteligencia;
    }

    public Double getHorasAnalistaJuniorInteligencia() {
        return horasAnalistaJuniorInteligencia;
    }

    public void setHorasAnalistaJuniorInteligencia(Double horasAnalistaJuniorInteligencia) {
        this.horasAnalistaJuniorInteligencia = horasAnalistaJuniorInteligencia;
    }

    public Double getHorasAnalistaDatos() {
        return horasAnalistaDatos;
    }

    public void setHorasAnalistaDatos(Double horasAnalistaDatos) {
        this.horasAnalistaDatos = horasAnalistaDatos;
    }

    public Double getHorasAnalistaDatosJunior() {
        return horasAnalistaDatosJunior;
    }

    public void setHorasAnalistaDatosJunior(Double horasAnalistaDatosJunior) {
        this.horasAnalistaDatosJunior = horasAnalistaDatosJunior;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CostePuestosDTO that = (CostePuestosDTO) o;
        return Objects.equals(horasPl, that.horasPl) && Objects.equals(horasDesigner, that.horasDesigner) && Objects.equals(horasDeveloper, that.horasDeveloper) && Objects.equals(horasBecario, that.horasBecario) && Objects.equals(horasAnalistaInteligencia, that.horasAnalistaInteligencia) && Objects.equals(horasAnalistaJuniorInteligencia, that.horasAnalistaJuniorInteligencia) && Objects.equals(horasAnalistaDatos, that.horasAnalistaDatos) && Objects.equals(horasAnalistaDatosJunior, that.horasAnalistaDatosJunior);
    }

    @Override
    public int hashCode() {
        return Objects.hash(horasPl, horasDesigner, horasDeveloper, horasBecario, horasAnalistaInteligencia, horasAnalistaJuniorInteligencia, horasAnalistaDatos, horasAnalistaDatosJunior);
    }

    @Override
    public String toString() {
        return "CostePuestosDTO{" +
                "horasPl=" + horasPl +
                ", horasDesigner=" + horasDesigner +
                ", horasDeveloper=" + horasDeveloper +
                ", horasBecario=" + horasBecario +
                ", horasAnalistaInteligencia=" + horasAnalistaInteligencia +
                ", horasAnalistaJuniorInteligencia=" + horasAnalistaJuniorInteligencia +
                ", horasAnalistaDatos=" + horasAnalistaDatos +
                ", horasAnalistaDatosJunior=" + horasAnalistaDatosJunior +
                '}';
    }
}
