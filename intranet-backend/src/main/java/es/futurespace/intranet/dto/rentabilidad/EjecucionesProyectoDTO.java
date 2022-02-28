package es.futurespace.intranet.dto.rentabilidad;

import java.sql.Date;
import java.util.Map;
import java.util.Objects;

public class EjecucionesProyectoDTO {

    private Integer idProyecto;

    private Map<String,Float> gradoAvance;

    private Map<String,Float> horasOtros;

    private Map<String,Float> horasPl;

    private Map<String,Float> horasDesigner;

    private Map<String,Float> horasDeveloper;

    private Map<String,Float> otrosCostes;

    private Map<String,Float> horasBecario;

    private Map<String,Float> horasAnalistaInteligencia;

    private Map<String,Float> horasAnalistaJuniorInteligencia;

    private Map<String,Float> horasAnalistaDatos;

    private Map<String,Float> horasAnalistaDatosJunior;

    public EjecucionesProyectoDTO() {
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public Map<String,Float> getGradoAvance() {
        return gradoAvance;
    }

    public void setGradoAvance(Map<String,Float> gradoAvance) {
        this.gradoAvance = gradoAvance;
    }

    public Map<String,Float> getHorasOtros() {
        return horasOtros;
    }

    public void setHorasOtros(Map<String,Float> horasOtros) {
        this.horasOtros = horasOtros;
    }

    public Map<String,Float> getHorasPl() {
        return horasPl;
    }

    public void setHorasPl(Map<String,Float> horasPl) {
        this.horasPl = horasPl;
    }

    public Map<String,Float> getHorasDesigner() {
        return horasDesigner;
    }

    public void setHorasDesigner(Map<String,Float> horasDesigner) {
        this.horasDesigner = horasDesigner;
    }

    public Map<String,Float> getHorasDeveloper() {
        return horasDeveloper;
    }

    public void setHorasDeveloper(Map<String,Float> horasDeveloper) {
        this.horasDeveloper = horasDeveloper;
    }

    public Map<String,Float> getOtrosCostes() {
        return otrosCostes;
    }

    public void setOtrosCostes(Map<String,Float> otrosCostes) {
        this.otrosCostes = otrosCostes;
    }

    public Map<String,Float> getHorasBecario() {
        return horasBecario;
    }

    public void setHorasBecario(Map<String,Float> horasBecario) {
        this.horasBecario = horasBecario;
    }

    public Map<String,Float> getHorasAnalistaInteligencia() {
        return horasAnalistaInteligencia;
    }

    public void setHorasAnalistaInteligencia(Map<String,Float> horasAnalistaInteligencia) {
        this.horasAnalistaInteligencia = horasAnalistaInteligencia;
    }

    public Map<String,Float> getHorasAnalistaJuniorInteligencia() {
        return horasAnalistaJuniorInteligencia;
    }

    public void setHorasAnalistaJuniorInteligencia(Map<String,Float> horasAnalistaJuniorInteligencia) {
        this.horasAnalistaJuniorInteligencia = horasAnalistaJuniorInteligencia;
    }

    public Map<String,Float> getHorasAnalistaDatos() {
        return horasAnalistaDatos;
    }

    public void setHorasAnalistaDatos(Map<String,Float> horasAnalistaDatos) {
        this.horasAnalistaDatos = horasAnalistaDatos;
    }

    public Map<String,Float> getHorasAnalistaDatosJunior() {
        return horasAnalistaDatosJunior;
    }

    public void setHorasAnalistaDatosJunior(Map<String,Float> horasAnalistaDatosJunior) {
        this.horasAnalistaDatosJunior = horasAnalistaDatosJunior;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EjecucionesProyectoDTO that = (EjecucionesProyectoDTO) o;
        return Objects.equals(getIdProyecto(), that.getIdProyecto()) && Objects.equals(getGradoAvance(), that.getGradoAvance()) && Objects.equals(getHorasOtros(), that.getHorasOtros()) && Objects.equals(getHorasPl(), that.getHorasPl()) && Objects.equals(getHorasDesigner(), that.getHorasDesigner()) && Objects.equals(getHorasDeveloper(), that.getHorasDeveloper()) && Objects.equals(getOtrosCostes(), that.getOtrosCostes()) && Objects.equals(getHorasBecario(), that.getHorasBecario()) && Objects.equals(getHorasAnalistaInteligencia(), that.getHorasAnalistaInteligencia()) && Objects.equals(getHorasAnalistaJuniorInteligencia(), that.getHorasAnalistaJuniorInteligencia()) && Objects.equals(getHorasAnalistaDatos(), that.getHorasAnalistaDatos()) && Objects.equals(getHorasAnalistaDatosJunior(), that.getHorasAnalistaDatosJunior());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdProyecto(), getGradoAvance(), getHorasOtros(), getHorasPl(), getHorasDesigner(), getHorasDeveloper(), getOtrosCostes(), getHorasBecario(), getHorasAnalistaInteligencia(), getHorasAnalistaJuniorInteligencia(), getHorasAnalistaDatos(), getHorasAnalistaDatosJunior());
    }

    @Override
    public String toString() {
        return "EjecucionesProyectoDTO{" +
                "idProyecto=" + idProyecto +
                ", gradoAvance=" + gradoAvance +
                ", horasOtros=" + horasOtros +
                ", horasPl=" + horasPl +
                ", horasDesigner=" + horasDesigner +
                ", horasDeveloper=" + horasDeveloper +
                ", otrosCostes=" + otrosCostes +
                ", horasBecario=" + horasBecario +
                ", horasAnalistaInteligencia=" + horasAnalistaInteligencia +
                ", horasAnalistaJuniorInteligencia=" + horasAnalistaJuniorInteligencia +
                ", horasAnalistaDatos=" + horasAnalistaDatos +
                ", horasAnalistaDatosJunior=" + horasAnalistaDatosJunior +
                '}';
    }
}
