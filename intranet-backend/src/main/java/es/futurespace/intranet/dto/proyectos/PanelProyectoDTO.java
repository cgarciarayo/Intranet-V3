package es.futurespace.intranet.dto.proyectos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.*;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PanelProyectoDTO {

    @JsonProperty("equipo")
    private List<PrEquiposTrabajo> equipo;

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
    private PrProyectos proyecto;

    @JsonProperty("validadores")
    private List<PrValidadores> validadores;

    @JsonProperty("validadoresAEliminar")
    private List<PrValidadores> validadoresAEliminar;

    /**Lista pedidos del proyecto*/
    @JsonProperty("pedidos")
    private List<PrPedido> pedidos;

    @JsonProperty("pedidosABorrar")
    private List<Integer> pedidosAEliminar;

    @JsonProperty("pedidosEditados")
    private List<PedidoDTO> pedidosEditados;

    @JsonProperty("pedidosNuevos")
    private List<PedidoDTO> pedidosNuevos;

    @JsonProperty("estadosRentabilidad")
    private RtEstadosRentabilidad estadosRentabilidad;

    @JsonProperty("ofertas")
    private List<RtEjecuciones> ofertas;

    @JsonProperty("ejecuciones")
    private List<RtEjecuciones> ejecuciones;

    @JsonProperty("masPresupuesto")
    private boolean masPresupuesto;

    @JsonProperty("ejecucionesEliminar")
    private List<RtEjecuciones> ejecucionesEliminar;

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

    public PanelProyectoDTO(List<PrEquiposTrabajo> equipo, String equipoJson, List<Integer> ofertasABorrar, List<Ofertas> ofertasEditadas,
                            List<Ofertas> ofertasNuevas, PrProyectos proyecto, List<PrValidadores> validadores, List<PrValidadores> validadoresAEliminar, List<PrPedido> pedidos,
                            List<Integer> pedidosAEliminar, List<PedidoDTO> pedidosEditados, List<PedidoDTO> pedidosNuevos, RtEstadosRentabilidad estadosRentabilidad, List<RtEjecuciones> ofertas,
                            List<RtEjecuciones> ejecuciones, boolean masPresupuesto, List<RtEjecuciones> ejecucionesEliminar, List<BigDecimal> costeHora, List<Ofertas> numOfertas,
                            List<Object []> getPeriodo, List<Object> padre, List<TiposGestorDocumental> tiposGestorDocumental, boolean projectWithAnalysts) {
        this.equipo = equipo;
        this.equipoJson = equipoJson;
        this.ofertasABorrar = ofertasABorrar;
        this.ofertasEditadas = ofertasEditadas;
        this.ofertasNuevas = ofertasNuevas;
        this.proyecto = proyecto;
        this.validadores = validadores;
        this.validadoresAEliminar = validadoresAEliminar;
        this.pedidos = pedidos;
        this.pedidosAEliminar = pedidosAEliminar;
        this.pedidosEditados = pedidosEditados;
        this.pedidosNuevos = pedidosNuevos;
        this.estadosRentabilidad = estadosRentabilidad;
        this.ofertas = ofertas;
        this.ejecuciones = ejecuciones;
        this.masPresupuesto = masPresupuesto;
        this.ejecucionesEliminar = ejecucionesEliminar;
        this.costeHora = costeHora;
        this.numOfertas=numOfertas;
        this.getPeriodo=getPeriodo;
        this.padre=padre;
        this.tiposGestorDocumental=tiposGestorDocumental;
        this.projectWithAnalysts=projectWithAnalysts;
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

    public List<PrEquiposTrabajo> getEquipo() { return equipo; }

    public void setEquipo(List<PrEquiposTrabajo> equipo) { this.equipo = equipo; }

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

    public PrProyectos getProyecto() {
        return proyecto;
    }

    public void setProyecto(PrProyectos proyecto) {
        this.proyecto = proyecto;
    }

    public List<PrValidadores> getValidadores() {
        return validadores;
    }

    public void setValidadores(List<PrValidadores> validadores) {
        this.validadores = validadores;
    }

    public List<PrValidadores> getValidadoresAEliminar() {
        return validadoresAEliminar;
    }

    public void setValidadoresAEliminar(List<PrValidadores> validadoresAEliminar) {
        this.validadoresAEliminar = validadoresAEliminar;
    }

    public List<PrPedido> getPedidos() { return pedidos; }

    public void setPedidos(List<PrPedido> pedidos) { this.pedidos = pedidos; }

    public List<Integer> getPedidosAEliminar() {
        return pedidosAEliminar;
    }

    public void setPedidosAEliminar(List<Integer> pedidosABorrar) {
        this.pedidosAEliminar = pedidosABorrar;
    }

    public List<PedidoDTO> getPedidosEditados() {
        return pedidosEditados;
    }

    public void setPedidosEditados(List<PedidoDTO> pedidosEditados) {
        this.pedidosEditados = pedidosEditados;
    }

    public List<PedidoDTO> getPedidosNuevos() {
        return pedidosNuevos;
    }

    public void setPedidosNuevos(List<PedidoDTO> pedidosNuevos) {
        this.pedidosNuevos = pedidosNuevos;
    }

    public RtEstadosRentabilidad getEstadosRentabilidad() {
        return estadosRentabilidad;
    }

    public void setEstadosRentabilidad(RtEstadosRentabilidad estadosRentabilidad) {
        this.estadosRentabilidad = estadosRentabilidad;
    }

    public List<RtEjecuciones> getOfertas() {
        return ofertas;
    }

    public void setOfertas(List<RtEjecuciones> ofertas) {
        this.ofertas = ofertas;
    }

    public List<RtEjecuciones> getEjecuciones() {
        return ejecuciones;
    }

    public void setEjecuciones(List<RtEjecuciones> ejecuciones) {
        this.ejecuciones = ejecuciones;
    }

    public boolean isMasPresupuesto() {
        return masPresupuesto;
    }

    public void setMasPresupuesto(boolean masPresupuesto) {
        this.masPresupuesto = masPresupuesto;
    }

    public List<RtEjecuciones> getEjecucionesEliminar() {
        return ejecucionesEliminar;
    }

    public void setEjecucionesEliminar(List<RtEjecuciones> ejecucionesEliminar) {
        this.ejecucionesEliminar = ejecucionesEliminar;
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

    public String toString() {
        return "PanelProyectoDTO{" +
                "equipo=" + equipo +
                ", ofertasABorrar=" + ofertasABorrar +
                ", ofertasEditadas=" + ofertasEditadas +
                ", ofertasNuevas=" + ofertasNuevas +
                ", proyecto=" + proyecto +
                ", validadores=" + validadores +
                ", validadoresAEliminar=" + validadoresAEliminar +
                ", pedidos=" + pedidos +
                ", pedidosAEliminar=" + pedidosAEliminar +
                ", pedidosEditados=" + pedidosEditados +
                ", pedidosNuevos=" + pedidosNuevos +
                ", estadosRentabilidad=" + estadosRentabilidad +
                ", ofertas=" + ofertas +
                ", ejecuciones=" + ejecuciones +
                ", masPresupuesto=" + masPresupuesto +
                ", ejecucionesEliminar=" + ejecucionesEliminar +
                '}';
    }
}
