package es.futurespace.intranet.dto.rentabilidad;

import java.util.List;
import java.util.Objects;

public class DistribucionRentabilidadDTO {

    private Integer code;
    private String description;
    private String typeDescription;
    private List<MesEjecucionDTO> months;

    /**Constructor por defecto**/
    public DistribucionRentabilidadDTO() {
    }
    /**Constructor con parámetros**/
    public DistribucionRentabilidadDTO(Integer code, String description, String typeDescription, List<MesEjecucionDTO> months) {
        this.code = code;
        this.description = description;
        this.typeDescription = typeDescription;
        this.months = months;
    }
    /**Getters and Setters**/
    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTypeDescription() {
        return typeDescription;
    }

    public void setTypeDescription(String typeDescription) {
        this.typeDescription = typeDescription;
    }

    public List<MesEjecucionDTO> getMonths() {
        return months;
    }

    public void setMonths(List<MesEjecucionDTO> months) {
        this.months = months;
    }

    /**Equals  and HashCode**/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DistribucionRentabilidadDTO that = (DistribucionRentabilidadDTO) o;
        return Objects.equals(code, that.code) && Objects.equals(description, that.description) && Objects.equals(typeDescription, that.typeDescription) && Objects.equals(months, that.months);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, description, typeDescription, months);
    }

    /**toString**/
    @Override
    public String toString() {
        return "DistribucionRentabilidadDTO{" +
                "code=" + code +
                ", description='" + description + '\'' +
                ", typeDescription='" + typeDescription + '\'' +
                ", months=" + months +
                '}';
    }
}