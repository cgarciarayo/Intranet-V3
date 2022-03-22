package es.futurespace.intranet.dto.rentabilidad;

import java.util.Objects;

public class EstadoRentabilidadDTO {

    private Integer idProyecto;
    private Double valorOferta;
    private Double rentabilidadInicial;
    private Double rentabilidadMinimaObjetivo;

    public EstadoRentabilidadDTO() {
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public Double getValorOferta() {
        return valorOferta;
    }

    public void setValorOferta(Double valorOferta) {
        this.valorOferta = valorOferta;
    }

    public Double getRentabilidadInicial() {
        return rentabilidadInicial;
    }

    public void setRentabilidadInicial(Double rentabilidadInicial) {
        this.rentabilidadInicial = rentabilidadInicial;
    }

    public Double getRentabilidadMinimaObjetivo() {
        return rentabilidadMinimaObjetivo;
    }

    public void setRentabilidadMinimaObjetivo(Double rentabilidadMinimaObjetivo) {
        this.rentabilidadMinimaObjetivo = rentabilidadMinimaObjetivo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EstadoRentabilidadDTO that = (EstadoRentabilidadDTO) o;
        return Objects.equals(getIdProyecto(), that.getIdProyecto()) && Objects.equals(getValorOferta(), that.getValorOferta()) && Objects.equals(getRentabilidadInicial(), that.getRentabilidadInicial()) && Objects.equals(getRentabilidadMinimaObjetivo(), that.getRentabilidadMinimaObjetivo());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdProyecto(), getValorOferta(), getRentabilidadInicial(), getRentabilidadMinimaObjetivo());
    }

    @Override
    public String toString() {
        return "EstadoRentabilidadDTO{" +
                "idProyecto=" + idProyecto +
                ", valorOferta=" + valorOferta +
                ", rentabilidadInicial=" + rentabilidadInicial +
                ", rentabilidadMinimaObjetivo=" + rentabilidadMinimaObjetivo +
                '}';
    }
}
