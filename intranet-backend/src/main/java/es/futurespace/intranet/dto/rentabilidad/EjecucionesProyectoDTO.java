package es.futurespace.intranet.dto.rentabilidad;

import java.util.Map;
import java.util.Objects;

public class EjecucionesProyectoDTO {

    private Integer idProyecto;

    private Map<String,Boolean> esEditableColumna;

    private Map<String,Boolean> esEditableGradoAvance;

    private Map<String, Double> gradoAvance;

    private Map<String, Double> horasOtros;

    private Map<String, Double> horasPl;

    private Map<String, Double> horasDesigner;

    private Map<String, Double> horasDeveloper;

    private Map<String, Double> otrosCostes;

    private Map<String, Double> horasBecario;

    private Map<String, Double> horasAnalistaInteligencia;

    private Map<String, Double> horasAnalistaJuniorInteligencia;

    private Map<String, Double> horasAnalistaDatos;

    private Map<String, Double> horasAnalistaDatosJunior;

    private Map<String, Double> costeTotal;

    public EjecucionesProyectoDTO() {
        //Constructor vacio
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public Map<String, Boolean> getEsEditableColumna() {
        return esEditableColumna;
    }

    public void setEsEditableColumna(Map<String, Boolean> esEditableColumna) {
        this.esEditableColumna = esEditableColumna;
    }

    public Map<String, Boolean> getEsEditableGradoAvance() {
        return esEditableGradoAvance;
    }

    public void setEsEditableGradoAvance(Map<String, Boolean> esEditableGradoAvance) {
        this.esEditableGradoAvance = esEditableGradoAvance;
    }

    public Map<String, Double> getGradoAvance() {
        return gradoAvance;
    }

    public void setGradoAvance(Map<String, Double> gradoAvance) {
        this.gradoAvance = gradoAvance;
    }

    public Map<String, Double> getHorasOtros() {
        return horasOtros;
    }

    public void setHorasOtros(Map<String, Double> horasOtros) {
        this.horasOtros = horasOtros;
    }

    public Map<String, Double> getHorasPl() {
        return horasPl;
    }

    public void setHorasPl(Map<String, Double> horasPl) {
        this.horasPl = horasPl;
    }

    public Map<String, Double> getHorasDesigner() {
        return horasDesigner;
    }

    public void setHorasDesigner(Map<String, Double> horasDesigner) {
        this.horasDesigner = horasDesigner;
    }

    public Map<String, Double> getHorasDeveloper() {
        return horasDeveloper;
    }

    public void setHorasDeveloper(Map<String, Double> horasDeveloper) {
        this.horasDeveloper = horasDeveloper;
    }

    public Map<String, Double> getOtrosCostes() {
        return otrosCostes;
    }

    public void setOtrosCostes(Map<String, Double> otrosCostes) {
        this.otrosCostes = otrosCostes;
    }

    public Map<String, Double> getHorasBecario() {
        return horasBecario;
    }

    public void setHorasBecario(Map<String, Double> horasBecario) {
        this.horasBecario = horasBecario;
    }

    public Map<String, Double> getHorasAnalistaInteligencia() {
        return horasAnalistaInteligencia;
    }

    public void setHorasAnalistaInteligencia(Map<String, Double> horasAnalistaInteligencia) {
        this.horasAnalistaInteligencia = horasAnalistaInteligencia;
    }

    public Map<String, Double> getHorasAnalistaJuniorInteligencia() {
        return horasAnalistaJuniorInteligencia;
    }

    public void setHorasAnalistaJuniorInteligencia(Map<String, Double> horasAnalistaJuniorInteligencia) {
        this.horasAnalistaJuniorInteligencia = horasAnalistaJuniorInteligencia;
    }

    public Map<String, Double> getHorasAnalistaDatos() {
        return horasAnalistaDatos;
    }

    public void setHorasAnalistaDatos(Map<String, Double> horasAnalistaDatos) {
        this.horasAnalistaDatos = horasAnalistaDatos;
    }

    public Map<String, Double> getHorasAnalistaDatosJunior() {
        return horasAnalistaDatosJunior;
    }

    public void setHorasAnalistaDatosJunior(Map<String, Double> horasAnalistaDatosJunior) {
        this.horasAnalistaDatosJunior = horasAnalistaDatosJunior;
    }

    public Map<String, Double> getCosteTotal() {
        return costeTotal;
    }

    public void setCosteTotal(Map<String, Double> costeTotal) {
        this.costeTotal = costeTotal;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EjecucionesProyectoDTO that = (EjecucionesProyectoDTO) o;
        return Objects.equals(getIdProyecto(), that.getIdProyecto()) && Objects.equals(getEsEditableColumna(), that.getEsEditableColumna()) && Objects.equals(getEsEditableGradoAvance(), that.getEsEditableGradoAvance()) && Objects.equals(getGradoAvance(), that.getGradoAvance()) && Objects.equals(getHorasOtros(), that.getHorasOtros()) && Objects.equals(getHorasPl(), that.getHorasPl()) && Objects.equals(getHorasDesigner(), that.getHorasDesigner()) && Objects.equals(getHorasDeveloper(), that.getHorasDeveloper()) && Objects.equals(getOtrosCostes(), that.getOtrosCostes()) && Objects.equals(getHorasBecario(), that.getHorasBecario()) && Objects.equals(getHorasAnalistaInteligencia(), that.getHorasAnalistaInteligencia()) && Objects.equals(getHorasAnalistaJuniorInteligencia(), that.getHorasAnalistaJuniorInteligencia()) && Objects.equals(getHorasAnalistaDatos(), that.getHorasAnalistaDatos()) && Objects.equals(getHorasAnalistaDatosJunior(), that.getHorasAnalistaDatosJunior()) && Objects.equals(getCosteTotal(), that.getCosteTotal());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdProyecto(), getEsEditableColumna(), getEsEditableGradoAvance(), getGradoAvance(), getHorasOtros(), getHorasPl(), getHorasDesigner(), getHorasDeveloper(), getOtrosCostes(), getHorasBecario(), getHorasAnalistaInteligencia(), getHorasAnalistaJuniorInteligencia(), getHorasAnalistaDatos(), getHorasAnalistaDatosJunior(), getCosteTotal());
    }

    @Override
    public String toString() {
        return "EjecucionesProyectoDTO{" +
                "idProyecto=" + idProyecto +
                ", esEditableColumna=" + esEditableColumna +
                ", esEditableGradoAvance=" + esEditableGradoAvance +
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
                ", costeTotal=" + costeTotal +
                '}';
    }
}
