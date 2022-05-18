package es.futurespace.intranet.dto.rentabilidad;

import java.util.Objects;

public class EstadoRentabilidadDTO {

    private Integer idProyecto;
    private Double valorOferta;
    private Double rentabilidadInicial;
    private Double rentabilidadMinimaObjetivo;
    private Double rentabilidadActualFinal;

    public EstadoRentabilidadDTO(Integer idProyecto, Double valorOferta, Double rentabilidadInicial, Double rentabilidadMinimaObjetivo, Double rentabilidadActualFinal) {
        this.idProyecto = idProyecto;
        this.valorOferta = valorOferta;
        this.rentabilidadInicial = rentabilidadInicial;
        this.rentabilidadMinimaObjetivo = rentabilidadMinimaObjetivo;
        this.rentabilidadActualFinal = rentabilidadActualFinal;
    }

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

    public Double getRentabilidadActualFinal() {
        return rentabilidadActualFinal;
    }

    public void setRentabilidadActualFinal(Double rentabilidadActualFinal) {
        this.rentabilidadActualFinal = rentabilidadActualFinal;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EstadoRentabilidadDTO that = (EstadoRentabilidadDTO) o;
        return Objects.equals(idProyecto, that.idProyecto) && Objects.equals(valorOferta, that.valorOferta) && Objects.equals(rentabilidadInicial, that.rentabilidadInicial) && Objects.equals(rentabilidadMinimaObjetivo, that.rentabilidadMinimaObjetivo) && Objects.equals(rentabilidadActualFinal, that.rentabilidadActualFinal);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idProyecto, valorOferta, rentabilidadInicial, rentabilidadMinimaObjetivo, rentabilidadActualFinal);
    }

    @Override
    public String toString() {
        return "EstadoRentabilidadDTO{" +
                "idProyecto=" + idProyecto +
                ", valorOferta=" + valorOferta +
                ", rentabilidadInicial=" + rentabilidadInicial +
                ", rentabilidadMinimaObjetivo=" + rentabilidadMinimaObjetivo +
                ", rentabilidadActualFinal=" + rentabilidadActualFinal +
                '}';
    }


}
