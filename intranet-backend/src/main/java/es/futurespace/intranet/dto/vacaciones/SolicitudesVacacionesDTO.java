package es.futurespace.intranet.dto.vacaciones;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@JsonTypeInfo( use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = CtEstadosVacaciones.class, name = "estadoVacaciones"),
        @JsonSubTypes.Type(value = EmpleadosDTO.class, name = "empleado"),
})
public class SolicitudesVacacionesDTO {

    private Integer idSolicitudVacaciones;

    private Integer idEstadoVacaciones;

    private CtEstadosVacaciones estadoVacaciones;

    private Integer idCiaEmpleado;

    private EmpleadosDTO empleado;
    private List<String> rtsPorValidar;

    private String descripcion;

    private Integer diasPasadoConsumidos;

    private Integer diasPresenteConsumidos;

    private Integer diasSobreEsfuerzoConsumidos;

    private java.util.Date fechaAlta;

    public SolicitudesVacacionesDTO() {
    }

    public SolicitudesVacacionesDTO(Integer idSolicitudVacaciones, Integer idEstadoVacaciones, CtEstadosVacaciones estadoVacaciones, Integer idCiaEmpleado, EmpleadosDTO empleado, String descripcion, Integer diasPasadoConsumidos, Integer diasPresenteConsumidos, Integer diasSobreEsfuerzoConsumidos, Date fechaAlta) {
        this.idSolicitudVacaciones = idSolicitudVacaciones;
        this.idEstadoVacaciones = idEstadoVacaciones;
        this.estadoVacaciones = estadoVacaciones;
        this.idCiaEmpleado = idCiaEmpleado;
        this.empleado = empleado;
        this.descripcion = descripcion;
        this.diasPasadoConsumidos = diasPasadoConsumidos;
        this.diasPresenteConsumidos = diasPresenteConsumidos;
        this.diasSobreEsfuerzoConsumidos = diasSobreEsfuerzoConsumidos;
        this.fechaAlta = fechaAlta;
    }

    public SolicitudesVacacionesDTO(Integer idSolicitudVacaciones, Integer idEstadoVacaciones, CtEstadosVacaciones estadoVacaciones, Integer idCiaEmpleado, EmpleadosDTO empleado, List<String> rtsPorValidar, String descripcion, Integer diasPasadoConsumidos, Integer diasPresenteConsumidos, Integer diasSobreEsfuerzoConsumidos, Date fechaAlta) {
        this.idSolicitudVacaciones = idSolicitudVacaciones;
        this.idEstadoVacaciones = idEstadoVacaciones;
        this.estadoVacaciones = estadoVacaciones;
        this.idCiaEmpleado = idCiaEmpleado;
        this.empleado = empleado;
        this.rtsPorValidar = rtsPorValidar;
        this.descripcion = descripcion;
        this.diasPasadoConsumidos = diasPasadoConsumidos;
        this.diasPresenteConsumidos = diasPresenteConsumidos;
        this.diasSobreEsfuerzoConsumidos = diasSobreEsfuerzoConsumidos;
        this.fechaAlta = fechaAlta;
    }

    public Integer getIdSolicitudVacaciones() {
        return idSolicitudVacaciones;
    }

    public void setIdSolicitudVacaciones(Integer idSolicitudVacaciones) {
        this.idSolicitudVacaciones = idSolicitudVacaciones;
    }

    public Integer getIdEstadoVacaciones() {
        return idEstadoVacaciones;
    }

    public void setIdEstadoVacaciones(Integer idEstadoVacaciones) {
        this.idEstadoVacaciones = idEstadoVacaciones;
    }

    public CtEstadosVacaciones getEstadoVacaciones() {
        return estadoVacaciones;
    }

    public void setEstadoVacaciones(CtEstadosVacaciones estadoVacaciones) {
        this.estadoVacaciones = estadoVacaciones;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public EmpleadosDTO getEmpleado() {
        return empleado;
    }

    public void setEmpleado(EmpleadosDTO empleado) {
        this.empleado = empleado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getDiasPasadoConsumidos() {
        return diasPasadoConsumidos;
    }

    public void setDiasPasadoConsumidos(Integer diasPasadoConsumidos) {
        this.diasPasadoConsumidos = diasPasadoConsumidos;
    }

    public Integer getDiasPresenteConsumidos() {
        return diasPresenteConsumidos;
    }

    public void setDiasPresenteConsumidos(Integer diasPresenteConsumidos) {
        this.diasPresenteConsumidos = diasPresenteConsumidos;
    }

    public Integer getDiasSobreEsfuerzoConsumidos() {
        return diasSobreEsfuerzoConsumidos;
    }

    public void setDiasSobreEsfuerzoConsumidos(Integer diasSobreEsfuerzoConsumidos) {
        this.diasSobreEsfuerzoConsumidos = diasSobreEsfuerzoConsumidos;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public List<String> getRtsPorValidar() {
        return rtsPorValidar;
    }

    public void setRtsPorValidar(List<String> rtsPorValidar) {
        this.rtsPorValidar = rtsPorValidar;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SolicitudesVacacionesDTO that = (SolicitudesVacacionesDTO) o;
        return Objects.equals(idSolicitudVacaciones, that.idSolicitudVacaciones) && Objects.equals(idEstadoVacaciones, that.idEstadoVacaciones) && Objects.equals(estadoVacaciones, that.estadoVacaciones) && Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(empleado, that.empleado) && Objects.equals(rtsPorValidar, that.rtsPorValidar) && Objects.equals(descripcion, that.descripcion) && Objects.equals(diasPasadoConsumidos, that.diasPasadoConsumidos) && Objects.equals(diasPresenteConsumidos, that.diasPresenteConsumidos) && Objects.equals(diasSobreEsfuerzoConsumidos, that.diasSobreEsfuerzoConsumidos) && Objects.equals(fechaAlta, that.fechaAlta);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSolicitudVacaciones, idEstadoVacaciones, estadoVacaciones, idCiaEmpleado, empleado, rtsPorValidar, descripcion, diasPasadoConsumidos, diasPresenteConsumidos, diasSobreEsfuerzoConsumidos, fechaAlta);
    }

    @Override
    public String toString() {
        return "SolicitudesVacacionesDTO{" +
                "idSolicitudVacaciones=" + idSolicitudVacaciones +
                ", idEstadoVacaciones=" + idEstadoVacaciones +
                ", estadoVacaciones=" + estadoVacaciones +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", empleado=" + empleado +
                ", rtsPorValidar=" + rtsPorValidar +
                ", descripcion='" + descripcion + '\'' +
                ", diasPasadoConsumidos=" + diasPasadoConsumidos +
                ", diasPresenteConsumidos=" + diasPresenteConsumidos +
                ", diasSobreEsfuerzoConsumidos=" + diasSobreEsfuerzoConsumidos +
                ", fechaAlta=" + fechaAlta +
                '}';
    }
}