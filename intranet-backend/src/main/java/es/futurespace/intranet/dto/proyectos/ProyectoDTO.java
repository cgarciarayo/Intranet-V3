package es.futurespace.intranet.dto.proyectos;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;

public class ProyectoDTO {

    private static final Logger log = LogManager.getLogger(ProyectoDTO.class);

    private Integer idProyecto;

    private String nombre;

    private java.sql.Date fechaInicio;

    private java.sql.Date fechaFin;

    private java.sql.Date fechaGarantia;

    private String lugar;

    private String observaciones;

    private Integer idTipoProyecto;

    private Integer idUnidadEjecucion;

    private Integer idProyectoPadre;

    private Integer idCliente;

    private Integer idResponsablePR;

    private Integer idResponsableCM;

    private Integer idEstadoProyecto;

    private Integer idTipoDesarrollo;

    private Date fechaAlta;

    private Integer idCiaUsuarioAlta;

    private Date fechaModi;

    private Integer idCiaUsuarioModi;

    private Integer idSector;

    private String[][] arrayImputacionesHora;

    public ProyectoDTO() {
    }

    public ProyectoDTO(Integer idProyecto, String nombre, java.sql.Date fechaInicio, java.sql.Date fechaFin, java.sql.Date fechaGarantia,
                       String lugar, String observaciones, Integer idTipoProyecto, Integer idUnidadEjecucion, Integer idProyectoPadre,
                       Integer idCliente, Integer idResponsablePR, Integer idResponsableCM, Integer idEstadoProyecto, Integer idTipoDesarrollo,
                       Date fechaAlta, Integer idCiaUsuarioAlta, Date fechaModi, Integer idCiaUsuarioModi, Integer idSector,
                       String[][] arrayImputacionesHora) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.idTipoProyecto = idTipoProyecto;
        this.idUnidadEjecucion = idUnidadEjecucion;
        this.idProyectoPadre = idProyectoPadre;
        this.idCliente = idCliente;
        this.idResponsablePR = idResponsablePR;
        this.idResponsableCM = idResponsableCM;
        this.idEstadoProyecto = idEstadoProyecto;
        this.idTipoDesarrollo = idTipoDesarrollo;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.idSector = idSector;
        this.arrayImputacionesHora = arrayImputacionesHora;
    }

    public ProyectoDTO(PrProyectos proyecto) {
        this.idProyecto = proyecto.getIdProyecto();
        this.nombre = proyecto.getNombre();
        try {
            this.fechaInicio = proyecto.getFechaInicio();
        } catch (NullPointerException e) {
            this.fechaInicio = null;
        }
        try {
            this.fechaFin = proyecto.getFechaFin();
        } catch (NullPointerException e) {
            this.fechaFin = null;
        }
        try {
            this.fechaGarantia = proyecto.getFechaGarantia();
        } catch (NullPointerException e) {
            this.fechaGarantia = null;
        }
        this.lugar = proyecto.getLugar();
        this.observaciones = proyecto.getObservaciones();
        try {
           // this.idTipoProyecto = proyecto.getTipoproyecto().getIdTipoProyecto();
        } catch (NullPointerException e) {
            this.idTipoProyecto = null;
        }
        try {
            //this.idUnidadEjecucion = proyecto.getUnidadEjecucion().getIdUnidadEjecucion();
        } catch (NullPointerException e) {
            this.idUnidadEjecucion = null;
        }
        try {
            //this.idProyectoPadre = proyecto.getIdProyectoPadre().getIdProyecto();
        } catch (NullPointerException e) {
            log.error(e);
            this.idProyectoPadre = null;
        }
        try {
            this.idCliente = proyecto.getIdCliente();
        } catch (NullPointerException e) {
            this.idCliente = null;
        }
        try {
           // this.idResponsablePR = proyecto.getResponsablePR().getIdCiaEmpleado();
        } catch (NullPointerException e) {
            this.idResponsablePR = null;
        }
        try {
           // this.idResponsableCM = proyecto.getResponsableCM().getIdCiaEmpleado();
        } catch (NullPointerException e) {
            this.idResponsableCM = null;
        }
        try {
            this.idEstadoProyecto = proyecto.getIdEstadoproyecto();
        } catch (NullPointerException e) {
            this.idEstadoProyecto = null;
        }
        try {
            this.idTipoDesarrollo = proyecto.getIdTiposDesarrollo();
        } catch (NullPointerException e) {
            this.idTipoDesarrollo = null;
        }
        try {
            this.fechaAlta = proyecto.getFechaAlta();
        } catch (NullPointerException e) {
            this.fechaAlta = null;
        }
        this.idCiaUsuarioAlta = proyecto.getIdCiaUsuarioAlta();
        try {
            this.fechaModi = proyecto.getFechaModi();
        } catch (NullPointerException e) {
            this.fechaModi = null;
        }
        this.idCiaUsuarioModi = proyecto.getIdCiaUsuarioModi();
        try {
            //this.idSector = proyecto.getSector().getIdSector();
        } catch (NullPointerException e) {
            this.idSector = null;
        }
    }

    public static Logger getLog() { return log;}

    public Integer getIdProyecto() { return idProyecto; }

    public void setId(Integer idProyecto) { this.idProyecto = idProyecto; }

    public String getNombre() { return nombre;}

    public void setNombre(String nombre) { this.nombre = nombre; }

    public java.sql.Date getfechaInicio() { return fechaInicio; }

    public void setfechaInicio(java.sql.Date fechaInicio) { this.fechaInicio = fechaInicio; }

    public java.sql.Date getfechaFin() { return fechaFin; }

    public void setfechaFin(java.sql.Date fechaFin) { this.fechaFin = fechaFin;}

    public java.sql.Date getfechaGarantia() { return fechaGarantia; }

    public void setfechaGarantia(java.sql.Date fechaGarantia) { this.fechaGarantia = fechaGarantia; }

    public String getLugar() { return lugar; }

    public void setLugar(String lugar) { this.lugar = lugar; }

    public String getObservaciones() { return observaciones; }

    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public Integer getidTipoProyecto() { return idTipoProyecto; }

    public void setidTipoProyecto(Integer idTipoProyecto) { this.idTipoProyecto = idTipoProyecto; }

    public Integer getidUnidadEjecucion() { return idUnidadEjecucion;}

    public void setidUnidadEjecucion(Integer idUnidadEjecucion) { this.idUnidadEjecucion = idUnidadEjecucion; }

    public Integer getidProyectoPadre() { return idProyectoPadre; }

    public void setidProyectoPadre(Integer idProyectoPadre) { this.idProyectoPadre = idProyectoPadre; }

    public Integer getidCliente() { return idCliente; }

    public void setidCliente(Integer idCliente) { this.idCliente = idCliente; }

    public Integer getidResponsablePR() { return idResponsablePR; }

    public void setidResponsablePR(Integer idResponsablePR) { this.idResponsablePR = idResponsablePR; }

    public Integer getidResponsableCM() { return idResponsableCM; }

    public void setidResponsableCM(Integer idResponsableCM) { this.idResponsableCM = idResponsableCM; }

    public Integer getidEstadoProyecto() { return idEstadoProyecto; }

    public void setidEstadoProyecto(Integer idEstadoProyecto) { this.idEstadoProyecto = idEstadoProyecto; }

    public Integer getidTipoDesarrollo() { return idTipoDesarrollo; }

    public void setidTipoDesarrollo(Integer idTipoDesarrollo) { this.idTipoDesarrollo = idTipoDesarrollo; }

    public Date getfechaAlta() { return fechaAlta; }

    public void setfechaAlta(Date fechaAlta) { this.fechaAlta = fechaAlta; }

    public Integer getidCiaUsuarioAlta() { return idCiaUsuarioAlta; }

    public void setidCiaUsuarioAlta(Integer idCiaUsuarioAlta) { this.idCiaUsuarioAlta = idCiaUsuarioAlta; }

    public Date getfechaModi() { return fechaModi; }

    public void setfechaModi(Date fechaModi) { this.fechaModi = fechaModi; }

    public Integer getidCiaUsuarioModi() { return idCiaUsuarioModi; }

    public void setidCiaUsuarioModi(Integer idCiaUsuarioModi) { this.idCiaUsuarioModi = idCiaUsuarioModi; }

    public Integer getidSector() { return idSector; }

    public void setidSector(Integer idSector) { this.idSector = idSector; }

    public String[][] getArrayImputacionesHora() {
        return arrayImputacionesHora;
    }

    public void setArrayImputacionesHora(String[][] arrayImputacionesHora) {
        this.arrayImputacionesHora = arrayImputacionesHora;
    }

    @Override
    public String toString() {
        return "ProyectoDTO{" +
                "id=" + idProyecto +
                ", nombre='" + nombre + '\'' +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", fechaGarantia=" + fechaGarantia +
                ", lugar='" + lugar + '\'' +
                ", observaciones='" + observaciones + '\'' +
                ", idTipoProyecto=" + idTipoProyecto +
                ", idUnidadEjecucion=" + idUnidadEjecucion +
                ", idProyectoPadre=" + idProyectoPadre +
                ", idCliente=" + idCliente +
                ", idResponsablePR=" + idResponsablePR +
                ", idResponsableCM=" + idResponsableCM +
                ", idEstadoProyecto=" + idEstadoProyecto +
                ", idTipoDesarrollo=" + idTipoDesarrollo +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", idSector=" + idSector +
                ", arrayImputacionesHora=" + Arrays.toString(arrayImputacionesHora) +
                '}';
    }
}
