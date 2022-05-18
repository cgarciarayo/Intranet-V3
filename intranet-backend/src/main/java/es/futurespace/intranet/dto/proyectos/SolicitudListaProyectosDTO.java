package es.futurespace.intranet.dto.proyectos;


import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Objects;

public class SolicitudListaProyectosDTO {
    private Pageable pageable;
    private List<Integer> unidadesEjecucion;
    private boolean activos;
    private String searchByCode;
    private String searchByName;
    private String filterStartDateDesde;
    private String filterStartDateHasta;
    private String filterEndDateDesde;
    private String filterEndDateHasta;
    private String filterWarrantyDateDesde;
    private String filterWarrantyDateHasta;
    private List<Integer> estados;
    private List<Integer> clientesSelectedIds;
    private List<Integer> rtsSelectedIds;
    private List<Integer> rcsSelectedIds;
    private List<Integer> proyectosPadreSelectedIds;
    private boolean filterEquipoTrabajo;
    private boolean filterOferta;
    private boolean filterPedido;

    public Pageable getPageable() {
        return pageable;
    }

    public void setPageable(Pageable pageable) {
        this.pageable = pageable;
    }

    public List<Integer> getUnidadesEjecucion() {
        return unidadesEjecucion;
    }

    public void setUnidadesEjecucion(List<Integer> unidadesEjecucion) {
        this.unidadesEjecucion = unidadesEjecucion;
    }

    public boolean isActivos() {
        return activos;
    }

    public void setActivos(boolean activos) {
        this.activos = activos;
    }

    public String getSearchByCode() {
        return searchByCode;
    }

    public void setSearchByCode(String searchByCode) {
        this.searchByCode = searchByCode;
    }

    public String getSearchByName() {
        return searchByName;
    }

    public void setSearchByName(String searchByName) {
        this.searchByName = searchByName;
    }

    public String getFilterStartDateDesde() {
        return filterStartDateDesde;
    }

    public void setFilterStartDateDesde(String filterStartDateDesde) {
        this.filterStartDateDesde = filterStartDateDesde;
    }

    public String getFilterStartDateHasta() {
        return filterStartDateHasta;
    }

    public void setFilterStartDateHasta(String filterStartDateHasta) {
        this.filterStartDateHasta = filterStartDateHasta;
    }

    public String getFilterEndDateDesde() {
        return filterEndDateDesde;
    }

    public void setFilterEndDateDesde(String filterEndDateDesde) {
        this.filterEndDateDesde = filterEndDateDesde;
    }

    public String getFilterEndDateHasta() {
        return filterEndDateHasta;
    }

    public void setFilterEndDateHasta(String filterEndDateHasta) {
        this.filterEndDateHasta = filterEndDateHasta;
    }

    public String getFilterWarrantyDateDesde() {
        return filterWarrantyDateDesde;
    }

    public void setFilterWarrantyDateDesde(String filterWarrantyDateDesde) {
        this.filterWarrantyDateDesde = filterWarrantyDateDesde;
    }

    public String getFilterWarrantyDateHasta() {
        return filterWarrantyDateHasta;
    }

    public void setFilterWarrantyDateHasta(String filterWarrantyDateHasta) {
        this.filterWarrantyDateHasta = filterWarrantyDateHasta;
    }

    public List<Integer> getEstados() {
        return estados;
    }

    public void setEstados(List<Integer> estados) {
        this.estados = estados;
    }

    public List<Integer> getClientesSelectedIds() {
        return clientesSelectedIds;
    }

    public void setClientesSelectedIds(List<Integer> clientesSelectedIds) {
        this.clientesSelectedIds = clientesSelectedIds;
    }

    public List<Integer> getRtsSelectedIds() {
        return rtsSelectedIds;
    }

    public void setRtsSelectedIds(List<Integer> rtsSelectedIds) {
        this.rtsSelectedIds = rtsSelectedIds;
    }

    public List<Integer> getRcsSelectedIds() {
        return rcsSelectedIds;
    }

    public void setRcsSelectedIds(List<Integer> rcsSelectedIds) {
        this.rcsSelectedIds = rcsSelectedIds;
    }

    public List<Integer> getProyectosPadreSelectedIds() {
        return proyectosPadreSelectedIds;
    }

    public void setProyectosPadreSelectedIds(List<Integer> proyectosPadreSelectedIds) {
        this.proyectosPadreSelectedIds = proyectosPadreSelectedIds;
    }

    public boolean isFilterEquipoTrabajo() {
        return filterEquipoTrabajo;
    }

    public void setFilterEquipoTrabajo(boolean filterEquipoTrabajo) {
        this.filterEquipoTrabajo = filterEquipoTrabajo;
    }

    public boolean isFilterOferta() {
        return filterOferta;
    }

    public void setFilterOferta(boolean filterOferta) {
        this.filterOferta = filterOferta;
    }

    public boolean isFilterPedido() {
        return filterPedido;
    }

    public void setFilterPedido(boolean filterPedido) {
        this.filterPedido = filterPedido;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SolicitudListaProyectosDTO that = (SolicitudListaProyectosDTO) o;
        return isActivos() == that.isActivos() && isFilterEquipoTrabajo() == that.isFilterEquipoTrabajo() && isFilterOferta() == that.isFilterOferta() && isFilterPedido() == that.isFilterPedido() && Objects.equals(getPageable(), that.getPageable()) && Objects.equals(getUnidadesEjecucion(), that.getUnidadesEjecucion()) && Objects.equals(getSearchByCode(), that.getSearchByCode()) && Objects.equals(getSearchByName(), that.getSearchByName()) && Objects.equals(getFilterStartDateDesde(), that.getFilterStartDateDesde()) && Objects.equals(getFilterStartDateHasta(), that.getFilterStartDateHasta()) && Objects.equals(getFilterEndDateDesde(), that.getFilterEndDateDesde()) && Objects.equals(getFilterEndDateHasta(), that.getFilterEndDateHasta()) && Objects.equals(getFilterWarrantyDateDesde(), that.getFilterWarrantyDateDesde()) && Objects.equals(getFilterWarrantyDateHasta(), that.getFilterWarrantyDateHasta()) && Objects.equals(getEstados(), that.getEstados()) && Objects.equals(getClientesSelectedIds(), that.getClientesSelectedIds()) && Objects.equals(getRtsSelectedIds(), that.getRtsSelectedIds()) && Objects.equals(getRcsSelectedIds(), that.getRcsSelectedIds()) && Objects.equals(getProyectosPadreSelectedIds(), that.getProyectosPadreSelectedIds());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getPageable(), getUnidadesEjecucion(), isActivos(), getSearchByCode(), getSearchByName(), getFilterStartDateDesde(), getFilterStartDateHasta(), getFilterEndDateDesde(), getFilterEndDateHasta(), getFilterWarrantyDateDesde(), getFilterWarrantyDateHasta(), getEstados(), getClientesSelectedIds(), getRtsSelectedIds(), getRcsSelectedIds(), getProyectosPadreSelectedIds(), isFilterEquipoTrabajo(), isFilterOferta(), isFilterPedido());
    }

    @Override
    public String toString() {
        return "SolicitudListaProyectosDTO{" +
                "pageable=" + pageable +
                ", unidadesEjecucion=" + unidadesEjecucion +
                ", activos=" + activos +
                ", searchByCode='" + searchByCode + '\'' +
                ", searchByName='" + searchByName + '\'' +
                ", filterStartDateDesde='" + filterStartDateDesde + '\'' +
                ", filterStartDateHasta='" + filterStartDateHasta + '\'' +
                ", filterEndDateDesde='" + filterEndDateDesde + '\'' +
                ", filterEndDateHasta='" + filterEndDateHasta + '\'' +
                ", filterWarrantyDateDesde='" + filterWarrantyDateDesde + '\'' +
                ", filterWarrantyDateHasta='" + filterWarrantyDateHasta + '\'' +
                ", estados=" + estados +
                ", clientesSelectedIds=" + clientesSelectedIds +
                ", rtsSelectedIds=" + rtsSelectedIds +
                ", rcsSelectedIds=" + rcsSelectedIds +
                ", proyectosPadreSelectedIds=" + proyectosPadreSelectedIds +
                ", filterEquipoTrabajo=" + filterEquipoTrabajo +
                ", filterOferta=" + filterOferta +
                ", filterPedido=" + filterPedido +
                '}';
    }
}
