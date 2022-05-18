package es.futurespace.intranet.dto.rentabilidad;

import java.util.List;
import java.util.Objects;

public class DistribucionRentabilidadDTO {

    private Integer code;
    private String name;
    private String unitExecution;
    private String developmentType;
    private String client;
    private String fechaInicio;
    private String fechaFin;
    private String fechaGarantia;
    private List<MesEjecucionDTO> months;

    /**Constructor por defecto**/
    public DistribucionRentabilidadDTO() {
    }
    /**Constructor con parámetros**/
    public DistribucionRentabilidadDTO(Integer code, String name, String unitExecution, String developmentType, String client,
                                       String fechaInicio, String fechaFin, String fechaGarantia, List<MesEjecucionDTO> months) {
        this.code = code;
        this.name = name;
        this.unitExecution = unitExecution;
        this.developmentType = developmentType;
        this.client = client;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
        this.months = months;
    }

    /**Getters and Setters**/
    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(String fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getFechaGarantia() {
        return fechaGarantia;
    }

    public void setFechaGarantia(String fechaGarantia) {
        this.fechaGarantia = fechaGarantia;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnitExecution() {
        return unitExecution;
    }

    public void setUnitExecution(String unitExecution) {
        this.unitExecution = unitExecution;
    }

    public String getDevelopmentType() {
        return developmentType;
    }

    public void setDevelopmentType(String developmentType) {
        this.developmentType = developmentType;
    }

    public String getClient() {
        return client;
    }

    public void setClient(String client) {
        this.client = client;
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
        return Objects.equals(code, that.code) && Objects.equals(name, that.name) && Objects.equals(unitExecution, that.unitExecution) && Objects.equals(developmentType, that.developmentType) && Objects.equals(client, that.client) && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin) && Objects.equals(fechaGarantia, that.fechaGarantia) && Objects.equals(months, that.months);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, name, unitExecution, developmentType, client, fechaInicio, fechaFin, fechaGarantia, months);
    }

    /**toString**/
    @Override
    public String toString() {
        return "DistribucionRentabilidadDTO{" +
                "code=" + code +
                ", name='" + name + '\'' +
                ", unitExecution='" + unitExecution + '\'' +
                ", developmentType='" + developmentType + '\'' +
                ", client='" + client + '\'' +
                ", fechaInicio='" + fechaInicio + '\'' +
                ", fechaFin='" + fechaFin + '\'' +
                ", fechaGarantia='" + fechaGarantia + '\'' +
                ", months=" + months +
                '}';
    }
}