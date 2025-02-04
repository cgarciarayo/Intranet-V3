package es.futurespace.intranet.dto.vacaciones;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = CtEstadosVacaciones.class, name = "estadoVacaciones"),
        @JsonSubTypes.Type(value = EmpleadosDTO.class, name = "empleado"),
})
@Data
@NoArgsConstructor
public class SolicitudesVacacionesDTO {

    @NotNull(message = LogConstants.LOG_ID_NOT_NULL)
    private Integer idSolicitudVacaciones;
    @NotNull(message = LogConstants.LOG_ID_NOT_NULL)
    private Integer idEstadoVacaciones;

    private CtEstadosVacaciones estadoVacaciones;
    @NotNull(message = LogConstants.LOG_VALIDATEIDCIAEMPLEADO)
    private Integer idCiaEmpleado;

    private EmpleadosDTO empleado;
    private List<String> rtsPorValidar;
    private String rtRechazar;
    @NotBlank
    @NotNull
    private String descripcion;

    private Integer diasPasadoConsumidos;

    private Integer diasPresenteConsumidos;

    private Integer diasSobreEsfuerzoConsumidos;

    private Integer diasFuturoConsumidos;

    private Date fechaAlta;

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
    public SolicitudesVacacionesDTO(Integer idSolicitudVacaciones, Integer idEstadoVacaciones, CtEstadosVacaciones estadoVacaciones, Integer idCiaEmpleado, EmpleadosDTO empleado, List<String> rtsPorValidar,String rtRechazar, String descripcion, Integer diasPasadoConsumidos, Integer diasPresenteConsumidos, Integer diasSobreEsfuerzoConsumidos, Date fechaAlta) {
        this.idSolicitudVacaciones = idSolicitudVacaciones;
        this.idEstadoVacaciones = idEstadoVacaciones;
        this.estadoVacaciones = estadoVacaciones;
        this.idCiaEmpleado = idCiaEmpleado;
        this.empleado = empleado;
        this.rtsPorValidar = rtsPorValidar;
        this.rtRechazar=rtRechazar;
        this.descripcion = descripcion;
        this.diasPasadoConsumidos = diasPasadoConsumidos;
        this.diasPresenteConsumidos = diasPresenteConsumidos;
        this.diasSobreEsfuerzoConsumidos = diasSobreEsfuerzoConsumidos;
        this.fechaAlta = fechaAlta;
    }

}