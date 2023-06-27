package es.futurespace.intranet.dto.proyectos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.*;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Data
public class PanelProyectoDTO {

    @JsonProperty("equipo")
    private List<PrEquiposTrabajo> equipo;

    @JsonProperty("equipoJson")
    private String equipoJson;

    @JsonProperty("ofertasABorrar")
    private List<Integer> ofertasABorrar;

    @JsonProperty("prOfertasEditadas")
    private List<PrOfertas> ofertasEditadas;

    @JsonProperty("prOfertasNuevas")
    private List<PrOfertas> ofertasNuevas;

    @JsonProperty("proyecto")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private PrProyectos proyecto;

    @JsonProperty("validadores")
    private List<EmEmpleados> validadores;

    /**
     * Lista pedidos del proyecto
     */
    @JsonProperty("pedidos")
    private List<PrPedidos> pedidos;

    @JsonProperty("pedidosABorrar")
    private List<Integer> pedidosAEliminar;

    @JsonProperty("pedidosEditados")
    private List<PedidoPanelProyectoDTO> pedidosEditados;

    @JsonProperty("pedidosNuevos")
    private List<PedidoPanelProyectoDTO> pedidosNuevos;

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

    /**
     * Coste hora de los puestos. Necesario para calculos en Front de rentabilidad
     */
    @JsonProperty("costeHora")
    private List<BigDecimal> costeHora;

    /**
     * Lista ofertas del proyecto. Necesario para el front de ofertas
     */
    @JsonProperty("numOfertas")
    private List<PrOfertas> numOfertas;

    @JsonProperty("periodo")
    private List<Object[]> getPeriodo;

    @JsonProperty("padre")
    private List<Object> padre;

    @JsonProperty("tiposGestorDocumental")
    private List<CtTiposGestorDocumental> tiposGestorDocumental;

    @JsonProperty("projectWithAnalysts")
    private boolean projectWithAnalysts;
}
