package es.futurespace.intranet.dto;

public class SelectorUnidadEjecucionDTO {

    private Integer idUnidadEjecucion;

    private String nombre;

    public SelectorUnidadEjecucionDTO(Integer idUnidadEjecucion, String nombre) {
        this.idUnidadEjecucion = idUnidadEjecucion;
        this.nombre = nombre;
    }

    public Integer getIdUnidadEjecucion() {
        return idUnidadEjecucion;
    }

    public void setIdUnidadEjecucion(Integer idUnidadEjecucion) {
        this.idUnidadEjecucion = idUnidadEjecucion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return "SelectorUnidadEjecucionDTO{" +
                "idUnidadEjecucion=" + idUnidadEjecucion +
                ", nombre='" + nombre + '\'' +
                '}';
    }
}
