package es.futurespace.intranet.dto.proyectos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import es.futurespace.intranet.entity.mantenimiento.TiposGestorDocumental;
import es.futurespace.intranet.entity.proyectos.Ofertas;
import es.futurespace.intranet.entity.proyectos.Proyecto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PanelProyectoDTO {

    @JsonProperty("equipo")
    private Map<String, List<String>> equipo;

    @JsonProperty("equipoJson")
    private String equipoJson;


    @JsonProperty("ofertasABorrar")
    private List<Integer> ofertasABorrar;

    @JsonProperty("ofertasEditadas")
    private List<Ofertas> ofertasEditadas;

    @JsonProperty("ofertasNuevas")
    private List<Ofertas> ofertasNuevas;

    @JsonProperty("proyecto")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Proyecto proyecto;

    @JsonProperty("pedidosABorrar")
    private List<Long> pedidosAEliminar;

    @JsonProperty("masPresupuesto")
    private boolean masPresupuesto;

    /** Coste hora de los puestos. Necesario para calculos en Front de rentabilidad*/
    @JsonProperty("costeHora")
    private List<BigDecimal> costeHora;

    /**Lista ofertas del proyecto. Necesario para el front de ofertas*/
    @JsonProperty("numOfertas")
    private List<Ofertas> numOfertas;

    @JsonProperty("periodo")
    private List<Object []> getPeriodo;

    @JsonProperty("padre")
    private List<Object> padre;

    @JsonProperty("tiposGestorDocumental")
    private List<TiposGestorDocumental> tiposGestorDocumental;

    @JsonProperty("projectWithAnalysts")
    private boolean projectWithAnalysts;

    public PanelProyectoDTO(Map<String, List<String>> equipo, String equipoJson, List<Integer> ofertasABorrar, List<Ofertas> ofertasEditadas,
                            List<Ofertas> ofertasNuevas, Proyecto proyecto, List<Long> pedidosAEliminar, boolean masPresupuesto,
                            List<BigDecimal> costeHora, List<Ofertas> numOfertas, List<Object[]> getPeriodo, List<Object> padre,
                            List<TiposGestorDocumental> tiposGestorDocumental, boolean projectWithAnalysts) {
        this.equipo = equipo;
        this.equipoJson = equipoJson;
        this.ofertasABorrar = ofertasABorrar;
        this.ofertasEditadas = ofertasEditadas;
        this.ofertasNuevas = ofertasNuevas;
        this.proyecto = proyecto;
        this.pedidosAEliminar = pedidosAEliminar;
        this.masPresupuesto = masPresupuesto;
        this.costeHora = costeHora;
        this.numOfertas = numOfertas;
        this.getPeriodo = getPeriodo;
        this.padre = padre;
        this.tiposGestorDocumental = tiposGestorDocumental;
        this.projectWithAnalysts = projectWithAnalysts;
    }

    public PanelProyectoDTO(){
    }

    public List<Object[]> getGetPeriodo() {
        return getPeriodo;
    }

    public void setGetPeriodo(List<Object[]> getPeriodo) {
        this.getPeriodo = getPeriodo;
    }

    public String getEquipoJson() {
        return equipoJson;
    }

    public void setEquipoJson(String equipoJson) {
        this.equipoJson = equipoJson;
    }

    public Map<String, List<String>> getEquipo() {
        return equipo;
    }

    public void setEquipo(Map<String, List<String>> equipo) {
        this.equipo = equipo;
    }

    public List<Integer> getOfertasABorrar() {
        return ofertasABorrar;
    }

    public void setOfertasABorrar(List<Integer> ofertasABorrar) {
        this.ofertasABorrar = ofertasABorrar;
    }

    public List<Ofertas> getOfertasEditadas() {
        return ofertasEditadas;
    }

    public void setOfertasEditadas(List<Ofertas> ofertasEditadas) {
        this.ofertasEditadas = ofertasEditadas;
    }

    public List<Ofertas> getOfertasNuevas() {
        return ofertasNuevas;
    }

    public void setOfertasNuevas(List<Ofertas> ofertasNuevas) {
        this.ofertasNuevas = ofertasNuevas;
    }

    public Proyecto getProyecto() {
        return proyecto;
    }

    public void setProyecto(Proyecto proyecto) {
        this.proyecto = proyecto;
    }

    public List<Long> getPedidosAEliminar() {
        return pedidosAEliminar;
    }

    public void setPedidosAEliminar(List<Long> pedidosABorrar) {
        this.pedidosAEliminar = pedidosABorrar;
    }

    public boolean isMasPresupuesto() {
        return masPresupuesto;
    }

    public void setMasPresupuesto(boolean masPresupuesto) {
        this.masPresupuesto = masPresupuesto;
    }

    public List<BigDecimal> getCosteHora() {
        return costeHora;
    }

    public void setCosteHora(List<BigDecimal> costeHora) {
        this.costeHora = costeHora;
    }

    public List<Ofertas> getNumOfertas() {
        return numOfertas;
    }

    public void setNumOfertas(List<Ofertas> numOfertas) {
        this.numOfertas = numOfertas;
    }

    public List<Object> getPadre() {
        return padre;
    }

    public void setPadre(List<Object> padre) {
        this.padre = padre;
    }

    public List<TiposGestorDocumental> getTiposGestorDocumental() {
        return tiposGestorDocumental;
    }

    public void setTiposGestorDocumental(List<TiposGestorDocumental> tiposGestorDocumental) {
        this.tiposGestorDocumental = tiposGestorDocumental;
    }

    public boolean isProjectWithAnalysts() {
        return projectWithAnalysts;
    }

    public void setProjectWithAnalysts(boolean projectWithAnalysts) {
        this.projectWithAnalysts = projectWithAnalysts;
    }

    @Override
    public String toString() {
        return "PanelProyectoDTO{" +
          "equipo=" + equipo +
          ", equipoJson='" + equipoJson + '\'' +
          ", ofertasABorrar=" + ofertasABorrar +
          ", ofertasEditadas=" + ofertasEditadas +
          ", ofertasNuevas=" + ofertasNuevas +
          ", proyecto=" + proyecto +
          ", pedidosAEliminar=" + pedidosAEliminar +
          ", masPresupuesto=" + masPresupuesto +
          ", costeHora=" + costeHora +
          ", numOfertas=" + numOfertas +
          ", getPeriodo=" + getPeriodo +
          ", padre=" + padre +
          ", tiposGestorDocumental=" + tiposGestorDocumental +
          ", projectWithAnalysts=" + projectWithAnalysts +
          '}';
    }
}
