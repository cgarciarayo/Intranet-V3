package es.futurespace.intranet.dto.proyectos;

import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.sql.Date;

@Data
@Log4j2
@NoArgsConstructor
public class FichaProyectoDTO {


    @NotNull
    private Integer idProyecto;

    @NotNull
    @NotBlank(message = LogConstants.LOG_NOMBRE_NOVACIO)
    @Size(max = 125,message = LogConstants.LOG_VALID_NOMBRE)
    private String nombre;

    private Date fechaInicio;

    private Date fechaFin;

    private Date fechaGarantia;

    private Date fechaArranqueProyecto;

    //Campo para dar de baja.
    private Date fechaBaja;

    @NotNull
    @NotBlank(message = LogConstants.LOG_PLACE_NULL)
    private String lugar;

    @Size(max=300,message = LogConstants.LOG_VALID_OBSERVACIONES)
    private String observaciones;
    @NotNull(message = LogConstants.LOG_VALID_IDPROJECT)
    private Integer idTipoProyecto;

    private Integer idProyectoPadre;

    private String nombreProyectoPadre;

    @NotNull(message = LogConstants.LOG_IDCLIENTE_NULL)
    private Integer idCliente;

    private String nombreCliente;
    @NotNull(message = LogConstants.LOG_VALID_EJECUTION)
    private Integer idUnidadEjecucion;

    private Integer idLineaNegocio;

    @NotNull
    private Integer idCiaRT;

    @NotNull
    private Integer idCiaSegundoRT;

    private Integer idCiaRC;

    @NotNull(message=LogConstants.LOG_STATEPROYECTO_NULL)
    private Integer idEstadoProyecto;
    @NotNull(message = LogConstants.LOG_IDDEVELOP)
    private Integer idTipoDesarrollo;

    @NotNull(message = LogConstants.LOG_VALID_DOCUMENTATION)
    private Integer idTipoGestorDocumental;

    private Integer idCompania;

    private String nombreCompania;

    public FichaProyectoDTO(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin,
                            Date fechaGarantia, Date fechaBaja, String lugar, String observaciones, Integer idTipoProyecto, Integer idProyectoPadre,
                            String nombreProyectoPadre, Integer idCliente, String nombreCliente, Integer idUnidadEjecucion,
                            Integer idCiaRT, Integer idCiaRC, Integer idEstadoProyecto, Integer idTipoDesarrollo,
                            Integer idTipoGestorDocumental, Integer idCompania, String nombreCompania, Date fechaArranqueProyecto,
                            Integer idLineaNegocio) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
        this.fechaArranqueProyecto = fechaArranqueProyecto;
        this.fechaBaja = fechaBaja;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.idTipoProyecto = idTipoProyecto;
        this.idProyectoPadre = idProyectoPadre;
        this.nombreProyectoPadre = nombreProyectoPadre;
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.idUnidadEjecucion = idUnidadEjecucion;
        this.idCiaRT = idCiaRT;
        this.idCiaRC = idCiaRC;
        this.idEstadoProyecto = idEstadoProyecto;
        this.idTipoDesarrollo = idTipoDesarrollo;
        this.idTipoGestorDocumental = idTipoGestorDocumental;
        this.idCompania = idCompania;
        this.nombreCompania = nombreCompania;
        this.idLineaNegocio = idLineaNegocio;
    }
}
