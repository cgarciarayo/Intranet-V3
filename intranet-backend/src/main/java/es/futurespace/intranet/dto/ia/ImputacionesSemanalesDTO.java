package es.futurespace.intranet.dto.ia;

import java.math.BigDecimal;
import java.util.UUID;

public class ImputacionesSemanalesDTO {

    private UUID uuid;

    private Integer idSemana;

    private Integer idMes;

    private Integer idCiaEmpleado;

    private String unidadEjecucion;

    private String idProyectoPadre;

    private Integer idProyecto;

    private String proyecto;

    private String cliente;

    private String actividad;

    private String estado;

    private BigDecimal horasTotalSemana;

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public Integer getIdSemana() {
        return idSemana;
    }

    public void setIdSemana(Integer idSemana) {
        this.idSemana = idSemana;
    }

    public Integer getIdMes() {
        return idMes;
    }

    public void setIdMes(Integer idMes) {
        this.idMes = idMes;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public String getUnidadEjecucion() {
        return unidadEjecucion;
    }

    public void setUnidadEjecucion(String unidadEjecucion) {
        this.unidadEjecucion = unidadEjecucion;
    }

    public String getIdProyectoPadre() {
        return idProyectoPadre;
    }

    public void setIdProyectoPadre(String idProyectoPadre) {
        this.idProyectoPadre = idProyectoPadre;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public String getProyecto() {
        return proyecto;
    }

    public void setProyecto(String proyecto) {
        this.proyecto = proyecto;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public String getActividad() {
        return actividad;
    }

    public void setActividad(String actividad) {
        this.actividad = actividad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public BigDecimal getHorasTotalSemana() {
        return horasTotalSemana;
    }

    public void setHorasTotalSemana(BigDecimal horasTotalSemana) {
        this.horasTotalSemana = horasTotalSemana;
    }

    @Override
    public String toString() {
        return "ImputacionesSemanalesDTO{" +
                "uuid=" + uuid +
                ", idSemana=" + idSemana +
                ", idMes=" + idMes +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", unidadEjecucion='" + unidadEjecucion + '\'' +
                ", idProyectoPadre='" + idProyectoPadre + '\'' +
                ", idProyecto=" + idProyecto +
                ", proyecto='" + proyecto + '\'' +
                ", cliente='" + cliente + '\'' +
                ", actividad='" + actividad + '\'' +
                ", estado='" + estado + '\'' +
                ", horasTotalSemana=" + horasTotalSemana +
                '}';
    }
}
