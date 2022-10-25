package es.futurespace.intranet.dto.proyectos;

import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.proyectos.PrProyectos;

import java.sql.Date;
import java.util.Objects;

public class FichaProyectoDTO {

    private Integer idProyecto;
    private String nombre;
    private Date fechaInicio;
    private Date fechaFin;
    private Date fechaGarantia;
    private Date fechaKickOff;
    private String lugar;
    private String observaciones;
    private Integer idTipoProyecto;
    private Integer idProyectoPadre;
    private String nombreProyectoPadre;
    private Integer idCliente;
    private String nombreCliente;
    private Integer idUnidadEjecucion;
    private Integer idCiaRT;
    private Integer idCiaRC;
    private Integer idEstadoProyecto;
    private Integer idTipoDesarrollo;
    private Integer idTipoGestorDocumental;
    private Integer idCompania;
    private String nombreCompania;


    public FichaProyectoDTO() {
    }

    public FichaProyectoDTO(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin, Date fechaGarantia, String lugar, String observaciones, Integer idTipoProyecto, Integer idProyectoPadre, String nombreProyectoPadre, Integer idCliente, String nombreCliente, Integer idUnidadEjecucion, Integer idCiaRT, Integer idCiaRC, Integer idEstadoProyecto, Integer idTipoDesarrollo, Integer idTipoGestorDocumental) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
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
    }

    public FichaProyectoDTO(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin, Date fechaGarantia, String lugar, String observaciones, Integer idTipoProyecto, Integer idProyectoPadre, String nombreProyectoPadre, Integer idCliente, String nombreCliente, Integer idUnidadEjecucion, Integer idCiaRT, Integer idCiaRC, Integer idEstadoProyecto, Integer idTipoDesarrollo, Integer idTipoGestorDocumental, Integer idCompania, Date fechaKickOff) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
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
        this.fechaKickOff = fechaKickOff;
    }

    // TEST //
    public FichaProyectoDTO(PrProyectos pro){
        this.idProyecto = pro.getIdProyecto();
        this.nombre = pro.getNombre();
        this.fechaInicio = pro.getFechaInicio();
        this.fechaFin = pro.getFechaFin();
        this.fechaGarantia = pro.getFechaGarantia();
        this.lugar = pro.getLugar();
        this.observaciones = pro.getObservaciones();
        this.idTipoProyecto = pro.getIdTipoProyecto();
        this.idProyectoPadre = pro.getIdProyectoPadre();
        this.nombreProyectoPadre = pro.getProyectoPadre().getNombre();
        this.idCliente = pro.getIdCliente();
        this.nombreCliente = pro.getCliente().getNombre();
        this.idUnidadEjecucion = pro.getIdUnidadEjecucion();
        this.idCiaRT = pro.getIdCiaRT();
        this.idCiaRC = pro.getIdCiaRC();
        this.idEstadoProyecto = pro.getIdEstadoProyecto();
        this.idTipoDesarrollo = pro.getIdTipoDesarrollo();
        this.idTipoGestorDocumental = pro.getIdTipoGestorDocumental();
    }

    public FichaProyectoDTO(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin,
                            Date fechaGarantia, String lugar, String observaciones, Integer idTipoProyecto, Integer idProyectoPadre,
                            String nombreProyectoPadre, Integer idCliente, String nombreCliente, Integer idUnidadEjecucion,
                            Integer idCiaRT, Integer idCiaRC, Integer idEstadoProyecto, Integer idTipoDesarrollo,
                            Integer idTipoGestorDocumental, Integer idCompania, String nombreCompania, Date fechaKickOff) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
        this.fechaKickOff = fechaKickOff;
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
    }


//    public PrProyectos(Integer idProyecto, String nombre, java.util.Date fechaInicio, java.util.Date fechaFin, java.util.Date fechaGarantia, String lugar, String observaciones,
//                       Integer idTipoProyecto, Integer idProyectoPadre, Integer idCliente, Integer idUnidadEjecucion, Integer idCiaRT,
//                       Integer idCiaRC, Integer idEstadoProyecto, Integer idTipoDesarrollo, Integer idTipoGestorDocumental, ClClientes cliente, PrProyectos proPadre) {
//        this.idProyecto = idProyecto;
//        this.nombre = nombre;
//        this.fechaInicio = fechaInicio != null ? new Date(fechaInicio.getTime()) : null;
//        this.fechaFin = fechaFin != null ? new Date(fechaFin.getTime()) : null;
//        this.fechaGarantia = fechaGarantia != null ? new Date(fechaGarantia.getTime()) : null;
//        this.lugar = lugar != null ? lugar : null;
//        this.observaciones = observaciones != null ? observaciones : null;
//        this.idTipoProyecto = idTipoProyecto;
//        this.idProyectoPadre = idProyectoPadre != null ? idProyectoPadre : null;
//        this.idCliente = idCliente;
//        this.idUnidadEjecucion = idUnidadEjecucion != null ? idUnidadEjecucion : null;
//        this.idCiaRT = idCiaRT;
//        this.idCiaRC = idCiaRC;
//        this.idEstadoProyecto = idEstadoProyecto;
//        this.idTipoDesarrollo = idTipoDesarrollo;
//        this.idTipoGestorDocumental = idTipoGestorDocumental != null ? idTipoGestorDocumental : null;
//        this.cliente = new ClClientes(cliente.getIdCliente(), cliente.getNombre());
//        this.proyectoPadre = proPadre != null ? new PrProyectos(proPadre.getIdProyecto(), proPadre.nombre) : null;
//
//    }


    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public Date getFechaGarantia() {
        return fechaGarantia;
    }

    public void setFechaGarantia(Date fechaGarantia) {
        this.fechaGarantia = fechaGarantia;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Integer getIdTipoProyecto() {
        return idTipoProyecto;
    }

    public void setIdTipoProyecto(Integer idTipoProyecto) {
        this.idTipoProyecto = idTipoProyecto;
    }

    public Integer getIdProyectoPadre() {
        return idProyectoPadre;
    }

    public void setIdProyectoPadre(Integer idProyectoPadre) {
        this.idProyectoPadre = idProyectoPadre;
    }

    public String getNombreProyectoPadre() {
        return nombreProyectoPadre;
    }

    public void setNombreProyectoPadre(String nombreProyectoPadre) {
        this.nombreProyectoPadre = nombreProyectoPadre;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public Integer getIdUnidadEjecucion() {
        return idUnidadEjecucion;
    }

    public void setIdUnidadEjecucion(Integer idUnidadEjecucion) {
        this.idUnidadEjecucion = idUnidadEjecucion;
    }

    public Integer getIdCiaRT() {
        return idCiaRT;
    }

    public void setIdCiaRT(Integer idCiaRT) {
        this.idCiaRT = idCiaRT;
    }

    public Integer getIdCiaRC() {
        return idCiaRC;
    }

    public void setIdCiaRC(Integer idCiaRC) {
        this.idCiaRC = idCiaRC;
    }

    public Integer getIdEstadoProyecto() {
        return idEstadoProyecto;
    }

    public void setIdEstadoProyecto(Integer idEstadoProyecto) {
        this.idEstadoProyecto = idEstadoProyecto;
    }

    public Integer getIdTipoDesarrollo() {
        return idTipoDesarrollo;
    }

    public void setIdTipoDesarrollo(Integer idTipoDesarrollo) {
        this.idTipoDesarrollo = idTipoDesarrollo;
    }

    public Integer getIdTipoGestorDocumental() {
        return idTipoGestorDocumental;
    }



    public void setIdTipoGestorDocumental(Integer idTipoGestorDocumental) {
        this.idTipoGestorDocumental = idTipoGestorDocumental;
    }

    public Integer getIdCompania() {
        return idCompania;
    }

    public void setIdCompania(Integer idCompania) {
        this.idCompania = idCompania;
    }

    public String getNombreCompania() {
        return nombreCompania;
    }

    public void setNombreCompania(String nombreCompania) {
        this.nombreCompania = nombreCompania;
    }

    public Date getFechaKickOff() {
        return fechaKickOff;
    }

    public void setFechaKickOff(Date fechaKickOff) {
        this.fechaKickOff = fechaKickOff;
    }

    @Override
    public String toString() {
        return "FichaProyectoDTO{" +
                "idProyecto=" + idProyecto +
                ", nombre='" + nombre + '\'' +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", fechaGarantia=" + fechaGarantia +
                ", fechaKickOff=" + fechaKickOff +
                ", lugar='" + lugar + '\'' +
                ", observaciones='" + observaciones + '\'' +
                ", idTipoProyecto=" + idTipoProyecto +
                ", idProyectoPadre=" + idProyectoPadre +
                ", nombreProyectoPadre='" + nombreProyectoPadre + '\'' +
                ", idCliente=" + idCliente +
                ", nombreCliente='" + nombreCliente + '\'' +
                ", idUnidadEjecucion=" + idUnidadEjecucion +
                ", idCiaRT=" + idCiaRT +
                ", idCiaRC=" + idCiaRC +
                ", idEstadoProyecto=" + idEstadoProyecto +
                ", idTipoDesarrollo=" + idTipoDesarrollo +
                ", idTipoGestorDocumental=" + idTipoGestorDocumental +
                ", idCompania=" + idCompania +
                ", nombreCompania='" + nombreCompania + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FichaProyectoDTO that = (FichaProyectoDTO) o;
        return Objects.equals(idProyecto, that.idProyecto) && Objects.equals(nombre, that.nombre) && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin) && Objects.equals(fechaGarantia, that.fechaGarantia) && Objects.equals(fechaKickOff, that.fechaKickOff) && Objects.equals(lugar, that.lugar) && Objects.equals(observaciones, that.observaciones) && Objects.equals(idTipoProyecto, that.idTipoProyecto) && Objects.equals(idProyectoPadre, that.idProyectoPadre) && Objects.equals(nombreProyectoPadre, that.nombreProyectoPadre) && Objects.equals(idCliente, that.idCliente) && Objects.equals(nombreCliente, that.nombreCliente) && Objects.equals(idUnidadEjecucion, that.idUnidadEjecucion) && Objects.equals(idCiaRT, that.idCiaRT) && Objects.equals(idCiaRC, that.idCiaRC) && Objects.equals(idEstadoProyecto, that.idEstadoProyecto) && Objects.equals(idTipoDesarrollo, that.idTipoDesarrollo) && Objects.equals(idTipoGestorDocumental, that.idTipoGestorDocumental) && Objects.equals(idCompania, that.idCompania) && Objects.equals(nombreCompania, that.nombreCompania);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idProyecto, nombre, fechaInicio, fechaFin, fechaGarantia, fechaKickOff, lugar, observaciones, idTipoProyecto, idProyectoPadre, nombreProyectoPadre, idCliente, nombreCliente, idUnidadEjecucion, idCiaRT, idCiaRC, idEstadoProyecto, idTipoDesarrollo, idTipoGestorDocumental, idCompania, nombreCompania);
    }
}
