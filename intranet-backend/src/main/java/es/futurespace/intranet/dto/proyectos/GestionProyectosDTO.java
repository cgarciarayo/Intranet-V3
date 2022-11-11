package es.futurespace.intranet.dto.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;

import java.util.Objects;

/**
 * Esta clase es un DTO para el panel de Gestion de Proyectos > Proyectos (lista de proyectos)
 */
public class GestionProyectosDTO {

    private PrProyectos proyecto;

    boolean tieneEquipoTrabajo;

    boolean tieneOferta;

    boolean tienePedido;

    String urlUltimaOferta;

    String uriUltimoPedido;

    public GestionProyectosDTO() {
    }

    public GestionProyectosDTO(PrProyectos proyecto, boolean equipoTrabajo, boolean tieneOferta, boolean tienePedido, String urlUltimaOferta, String uriUltimoPedido) {
        this.proyecto = proyecto;
        this.tieneEquipoTrabajo = equipoTrabajo;
        this.tieneOferta = tieneOferta;
        this.tienePedido = tienePedido;
        this.urlUltimaOferta = urlUltimaOferta;
        this.uriUltimoPedido = uriUltimoPedido;
    }

    public PrProyectos getProyecto() {
        return proyecto;
    }

    public void setProyecto(PrProyectos proyecto) {
        this.proyecto = proyecto;
    }

    public boolean isTieneEquipoTrabajo() {
        return tieneEquipoTrabajo;
    }

    public void setTieneEquipoTrabajo(boolean tieneEquipoTrabajo) {
        this.tieneEquipoTrabajo = tieneEquipoTrabajo;
    }

    public boolean isTieneOferta() {
        return tieneOferta;
    }

    public void setTieneOferta(boolean tieneOferta) {
        this.tieneOferta = tieneOferta;
    }

    public boolean isTienePedido() {
        return tienePedido;
    }

    public void setTienePedido(boolean tienePedido) {
        this.tienePedido = tienePedido;
    }

    public String getUrlUltimaOferta() {
        return urlUltimaOferta;
    }

    public String getUriUltimoPedido() {
        return uriUltimoPedido;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GestionProyectosDTO)) return false;
        GestionProyectosDTO that = (GestionProyectosDTO) o;
        return isTieneEquipoTrabajo() == that.isTieneEquipoTrabajo() &&
                isTieneOferta() == that.isTieneOferta() &&
                isTienePedido() == that.isTienePedido() &&
                getProyecto().equals(that.getProyecto()) &&
                getUrlUltimaOferta().equals(that.getUrlUltimaOferta()) &&
                getUriUltimoPedido().equals(that.getUriUltimoPedido());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getProyecto(), isTieneEquipoTrabajo(), isTieneOferta(), isTienePedido(), getUrlUltimaOferta(), getUriUltimoPedido());
    }

    @Override
    public String toString() {
        return "GestionProyectosDTO{" +
                "proyecto=" + proyecto +
                ", equipoTrabajo=" + tieneEquipoTrabajo +
                ", tieneOferta=" + tieneOferta +
                ", tienePedido=" + tienePedido +
                ", urlUltimaOferta=" + urlUltimaOferta +
                ", uriUltimoPedido=" + uriUltimoPedido +
                '}';
    }
}
