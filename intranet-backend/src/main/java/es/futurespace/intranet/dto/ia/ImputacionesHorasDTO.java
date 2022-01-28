package es.futurespace.intranet.dto.ia;

import java.util.List;
import java.util.Objects;

public class ImputacionesHorasDTO {

    private Integer codigoPro;

    private Integer idImputacion;

    private String nombrePro;

    private String nombreUnidad;

    private String actividadNombre;

    List<FechasIAsDTO> fechas;

    private Float total;

    /** contructor por defecto **/
    public ImputacionesHorasDTO(){

    }
    /** contructor con parámetros **/
    public ImputacionesHorasDTO(Integer codigoPro, String nombrePro, String nombreUnidad, String actividadNombre, List<FechasIAsDTO> fechas, Float total) {
        this.codigoPro = codigoPro;
        this.nombrePro = nombrePro;
        this.nombreUnidad = nombreUnidad;
        this.actividadNombre = actividadNombre;
        this.fechas = fechas;
        this.total = total;
    }
    /** Getters and Setters**/
    public Integer getIdImputacion() {
        return idImputacion;
    }

    public void setIdImputacion(Integer idImputacion) {
        this.idImputacion = idImputacion;
    }


    public Integer getCodigoPro() {
        return codigoPro;
    }

    public void setCodigoPro(Integer codigoPro) {
        this.codigoPro = codigoPro;
    }

    public String getNombrePro() {
        return nombrePro;
    }

    public void setNombrePro(String nombrePro) {
        this.nombrePro = nombrePro;
    }

    public String getNombreUnidad() {
        return nombreUnidad;
    }

    public void setNombreUnidad(String nombreUnidad) {
        this.nombreUnidad = nombreUnidad;
    }

    public String getActividadNombre() {
        return actividadNombre;
    }

    public void setActividadNombre(String actividadNombre) {
        this.actividadNombre = actividadNombre;
    }

    public List<FechasIAsDTO> getFechas() {
        return fechas;
    }

    public void setFechas(List<FechasIAsDTO> fechas) {
        this.fechas = fechas;
    }

    public void addFecha(FechasIAsDTO fecha){
        this.fechas.add(fecha);
    }

    public void removeFecha(FechasIAsDTO fecha){
        this.fechas.remove(fecha);
    }

    public Float getTotal() {
        return total;
    }

    public void setTotal(Float total) {
        this.total = total;
    }
    /** equals and HashCode **/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ImputacionesHorasDTO that = (ImputacionesHorasDTO) o;
        return Objects.equals(codigoPro, that.codigoPro) && Objects.equals(nombrePro, that.nombrePro) && Objects.equals(nombreUnidad, that.nombreUnidad) && Objects.equals(actividadNombre, that.actividadNombre) && Objects.equals(fechas, that.fechas) && Objects.equals(total, that.total);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigoPro, nombrePro, nombreUnidad, actividadNombre, fechas, total);
    }
    /** toString**/
    @Override
    public String toString() {
        return "ImputacionesHorasDTO{" +
                "codigoPro='" + codigoPro + '\'' +
                ", nombrePro='" + nombrePro + '\'' +
                ", nombreUnidad='" + nombreUnidad + '\'' +
                ", actividadNombre='" + actividadNombre + '\'' +
                ", fechas=" + fechas +
                ", total=" + total +
                '}';
    }
}
