package es.futurespace.intranet.dto.proyectos;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
public class FichaProyectoDTO {

    private Integer idProyecto;

    private String nombre;

    private Date fechaInicio;

    private Date fechaFin;

    private Date fechaGarantia;

    private Date fechaArranqueProyecto;

    private String lugar;

    private String observaciones;

    private Integer idTipoProyecto;

    private Integer idProyectoPadre;

    private String nombreProyectoPadre;

    private Integer idCliente;

    private String nombreCliente;

    private Integer idUnidadEjecucion;

    private Integer idCiaRT;

    private Integer idCiaSegundoRT;

    private Integer idCiaRC;

    private Integer idEstadoProyecto;

    private Integer idTipoDesarrollo;

    private Integer idTipoGestorDocumental;

    private Integer idCompania;

    private String nombreCompania;

    public FichaProyectoDTO(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin,
                            Date fechaGarantia, String lugar, String observaciones, Integer idTipoProyecto, Integer idProyectoPadre,
                            String nombreProyectoPadre, Integer idCliente, String nombreCliente, Integer idUnidadEjecucion,
                            Integer idCiaRT, Integer idCiaSegundoRT, Integer idCiaRC, Integer idEstadoProyecto, Integer idTipoDesarrollo,
                            Integer idTipoGestorDocumental, Integer idCompania, String nombreCompania, Date fechaArranqueProyecto) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
        this.fechaArranqueProyecto = fechaArranqueProyecto;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.idTipoProyecto = idTipoProyecto;
        this.idProyectoPadre = idProyectoPadre;
        this.nombreProyectoPadre = nombreProyectoPadre;
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.idUnidadEjecucion = idUnidadEjecucion;
        this.idCiaRT = idCiaRT;
        this.idCiaSegundoRT = idCiaSegundoRT;
        this.idCiaRC = idCiaRC;
        this.idEstadoProyecto = idEstadoProyecto;
        this.idTipoDesarrollo = idTipoDesarrollo;
        this.idTipoGestorDocumental = idTipoGestorDocumental;
        this.idCompania = idCompania;
        this.nombreCompania = nombreCompania;
    }
}
