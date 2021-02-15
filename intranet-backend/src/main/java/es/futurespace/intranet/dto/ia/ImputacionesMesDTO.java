package es.futurespace.intranet.dto.ia;

import java.util.List;

public class ImputacionesMesDTO {

    private Integer idMes;

    private String nombre;

    private Integer idCiaEmpleado;

    private List<ImputacionesSemanalesDTO> imputacionesMes;

    public Integer getIdMes() {
        return idMes;
    }

    public void setIdMes(Integer idMes) {
        this.idMes = idMes;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public List<ImputacionesSemanalesDTO> getImputacionesMes() {
        return imputacionesMes;
    }

    public void setImputacionesMes(List<ImputacionesSemanalesDTO> imputacionesMes) {
        this.imputacionesMes = imputacionesMes;
    }

    @Override
    public String toString() {
        return "ImputacionesMesDTO{" +
                "idMes=" + idMes +
                ", nombre='" + nombre + '\'' +
                ", idCiaEmpleado='" + idCiaEmpleado + '\'' +
                ", imputacioneMes=" + imputacionesMes +
                '}';
    }
}
