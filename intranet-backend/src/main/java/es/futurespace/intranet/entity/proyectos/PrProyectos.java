package es.futurespace.intranet.entity.proyectos;


import es.futurespace.intranet.entity.mantenimiento.*;

import javax.persistence.*;
import java.sql.Date;
import java.util.Objects;


@Entity
@Table(name = "PR_PROYECTOS")
public class PrProyectos {

    @Id
    @Column(name = "idProyecto", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idProyecto;

    @Column(name = "nombre", length = 125, nullable = false)
    private String nombre;

    @Column(name = "fechaInicio")
    private Date fechaInicio;

    @Column(name = "fechaFin")
    private Date fechaFin;

    @Column(name = "fechaGarantia")
    private Date fechaGarantia;

    @Column(name = "lugar", length = 30)
    private String lugar;

    @Column(name = "observaciones", length = 300)
    private String observaciones;

    @Column(name="idTipoProyecto")
    private Integer idTipoProyecto;

    @ManyToOne
    @JoinColumn(name="idTipoProyecto",
            referencedColumnName = "idTipoProyecto",insertable = false,updatable = false)
    private CtTiposProyecto tipoProyecto;

    @Column(name= "idProyectoPadre")
    private Integer idProyectoPadre;

    @ManyToOne
    @JoinColumn(name="idProyectoPadre",
            referencedColumnName = "idProyecto",insertable = false,updatable = false)
    private PrProyectos proyectoPadre;

    @Column(name="idCliente")
    private Integer idCliente;

    @ManyToOne
    @JoinColumn(name="idCliente",
            referencedColumnName = "idCliente",insertable = false,updatable = false)
    private ClClientes cliente;

    @Column(name="idCompania")
    private Integer idCompania;

    @ManyToOne
    @JoinColumn(name="idCompania",
            referencedColumnName = "idCompania",insertable = false,updatable = false)
    private CoCompania compania;

    @Column(name="idUnidadEjecucion")
    private Integer idUnidadEjecucion;

    @ManyToOne
    @JoinColumn(name = "idUnidadEjecucion",
            referencedColumnName = "idUnidadEjecucion",insertable = false,updatable = false)
    private CtUnidadesEjecucion unidadEjecucion;

    @Column(name="idCiaRT")
    private Integer idCiaRT;

    @ManyToOne
    @JoinColumn(name="idCiaRT",
            referencedColumnName = "idCiaEmpleado",insertable = false,updatable = false)
    private EmEmpleados responsableTecnico;

    @Column(name="idCiaRC")
    private Integer idCiaRC;

    @ManyToOne
    @JoinColumn(name="idCiaRC",
            referencedColumnName = "idCiaEmpleado",insertable = false,updatable = false)
    private EmEmpleados responsableComercial;

    @Column(name="idEstadoProyecto")
    private Integer idEstadoProyecto;

    @ManyToOne
    @JoinColumn(name="idEstadoProyecto",
            referencedColumnName = "idEstadoProyecto",insertable = false,updatable = false)
    private CtEstadosProyecto estadoProyecto;

    @Column(name="idTipoDesarrollo")
    private Integer idTipoDesarrollo;

    @ManyToOne
    @JoinColumn(name="idTipoDesarrollo",
            referencedColumnName = "idTipoDesarrollo",insertable = false,updatable = false)
    private CtTiposDesarrollo tipoDesarrollo;

    @Column(name="idTipoGestorDocumental")
    private Integer idTipoGestorDocumental;

    @ManyToOne
    @JoinColumn(name="idTipoGestorDocumental",
            referencedColumnName = "idTipoGestorDocumental",insertable = false,updatable = false)
    private CtTiposGestorDocumental tipoGestorDocumental;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaAlta")
    private java.util.Date fechaAlta  = new java.util.Date(System.currentTimeMillis());

    @Column(name = "idCiaUsuarioAlta",  nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 30)
    private Integer idCiaUsuarioModi;

    public PrProyectos(){
    }

    public PrProyectos(Integer idProyecto, String nombre) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
    }

    public PrProyectos(Integer idProyecto, String nombre, Integer idCiaRT) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.idCiaRT = idCiaRT;
    }

    public PrProyectos(Integer idProyecto, String nombre, java.util.Date fechaInicio, java.util.Date fechaFin, String estado) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = new Date(fechaInicio.getTime());
        if (fechaFin != null) {
            this.fechaFin = new Date(fechaFin.getTime());
        }
        else {
            this.fechaFin = null;
        }
        this.estadoProyecto = new CtEstadosProyecto();
        this.estadoProyecto.setNombre(estado);
    }

    public PrProyectos(Integer idProyecto, String nombre, Integer idProyectoPadre, CtUnidadesEjecucion unidadEjecucion,
                       ClClientes cliente) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.idProyectoPadre = idProyectoPadre;
        this.unidadEjecucion = unidadEjecucion;
        this.cliente = cliente;
    }

    public PrProyectos(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin, Date fechaGarantia, String lugar, String observaciones, Integer idTipoProyecto, Integer idProyectoPadre, Integer idCliente, Integer idUnidadEjecucion, Integer idCiaRT, Integer idCiaRC, Integer idEstadoProyecto, Integer idTipoDesarrollo, Integer idTipoGestorDocumental) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.idTipoProyecto = idTipoProyecto;
        this.idProyectoPadre = idProyectoPadre;
        this.idCliente = idCliente;
        this.idUnidadEjecucion = idUnidadEjecucion;
        this.idCiaRT = idCiaRT;
        this.idCiaRC = idCiaRC;
        this.idEstadoProyecto = idEstadoProyecto;
        this.idTipoDesarrollo = idTipoDesarrollo;
        this.idTipoGestorDocumental = idTipoGestorDocumental;
    }

    public PrProyectos(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin, Date fechaGarantia, String lugar, String observaciones, Integer idTipoProyecto, CtTiposProyecto tipoProyecto, Integer idProyectoPadre, PrProyectos proyectoPadre, Integer idCliente, ClClientes cliente, Integer idCompania, Integer idUnidadEjecucion, CtUnidadesEjecucion unidadEjecucion, Integer idCiaRT, EmEmpleados responsableTecnico, Integer idCiaRC, EmEmpleados responsableComercial, Integer idEstadoProyecto, CtEstadosProyecto estadoProyecto, Integer idTipoDesarrollo, CtTiposDesarrollo tipoDesarrollo, Integer idTipoGestorDocumental, CtTiposGestorDocumental tipoGestorDocumental, java.util.Date fechaAlta, Integer idCiaUsuarioAlta, java.util.Date fechaModi, Integer idCiaUsuarioModi) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.idTipoProyecto = idTipoProyecto;
        this.tipoProyecto = tipoProyecto;
        this.idProyectoPadre = idProyectoPadre;
        this.proyectoPadre = proyectoPadre;
        this.idCliente = idCliente;
        this.cliente = cliente;
        this.idCompania = idCompania;
        this.idUnidadEjecucion = idUnidadEjecucion;
        this.unidadEjecucion = unidadEjecucion;
        this.idCiaRT = idCiaRT;
        this.responsableTecnico = responsableTecnico;
        this.idCiaRC = idCiaRC;
        this.responsableComercial = responsableComercial;
        this.idEstadoProyecto = idEstadoProyecto;
        this.estadoProyecto = estadoProyecto;
        this.idTipoDesarrollo = idTipoDesarrollo;
        this.tipoDesarrollo = tipoDesarrollo;
        this.idTipoGestorDocumental = idTipoGestorDocumental;
        this.tipoGestorDocumental = tipoGestorDocumental;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public PrProyectos(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin, Date fechaGarantia, String lugar, String observaciones, Integer idTipoProyecto, CtTiposProyecto tipoProyecto, Integer idProyectoPadre, PrProyectos proyectoPadre, Integer idCliente, ClClientes cliente, Integer idCompania, CoCompania compania, Integer idUnidadEjecucion, CtUnidadesEjecucion unidadEjecucion, Integer idCiaRT, EmEmpleados responsableTecnico, Integer idCiaRC, EmEmpleados responsableComercial, Integer idEstadoProyecto, CtEstadosProyecto estadoProyecto, Integer idTipoDesarrollo, CtTiposDesarrollo tipoDesarrollo, Integer idTipoGestorDocumental, CtTiposGestorDocumental tipoGestorDocumental, java.util.Date fechaAlta, Integer idCiaUsuarioAlta, java.util.Date fechaModi, Integer idCiaUsuarioModi) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.idTipoProyecto = idTipoProyecto;
        this.tipoProyecto = tipoProyecto;
        this.idProyectoPadre = idProyectoPadre;
        this.proyectoPadre = proyectoPadre;
        this.idCliente = idCliente;
        this.cliente = cliente;
        this.idCompania = idCompania;
        this.compania = compania;
        this.idUnidadEjecucion = idUnidadEjecucion;
        this.unidadEjecucion = unidadEjecucion;
        this.idCiaRT = idCiaRT;
        this.responsableTecnico = responsableTecnico;
        this.idCiaRC = idCiaRC;
        this.responsableComercial = responsableComercial;
        this.idEstadoProyecto = idEstadoProyecto;
        this.estadoProyecto = estadoProyecto;
        this.idTipoDesarrollo = idTipoDesarrollo;
        this.tipoDesarrollo = tipoDesarrollo;
        this.idTipoGestorDocumental = idTipoGestorDocumental;
        this.tipoGestorDocumental = tipoGestorDocumental;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public PrProyectos(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin, Date fechaGarantia, String lugar, String observaciones, Integer idTipoProyecto, Integer idProyectoPadre, Integer idCliente, Integer idUnidadEjecucion, Integer idCiaRT, Integer idCiaRC, Integer idEstadoProyecto, Integer idTipoDesarrollo, Integer idTipoGestorDocumental, Integer idCompania) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.idTipoProyecto = idTipoProyecto;
        this.idProyectoPadre = idProyectoPadre;
        this.idCliente = idCliente;
        this.idCompania = idCompania;
        this.idUnidadEjecucion = idUnidadEjecucion;
        this.idCiaRT = idCiaRT;
        this.idCiaRC = idCiaRC;
        this.idEstadoProyecto = idEstadoProyecto;
        this.idTipoDesarrollo = idTipoDesarrollo;
        this.idTipoGestorDocumental = idTipoGestorDocumental;
    }

    public static PrProyectos getProjectLimited(PrProyectos proyecto) {
        Integer idProyectoAux = proyecto.getIdProyecto();
        String nombreAux = proyecto.getNombre();
        Integer idProyectoPadreAux = proyecto.getIdProyectoPadre();
        CtUnidadesEjecucion unidadEjecucionAux = proyecto.unidadEjecucion;
        ClClientes clienteAux = proyecto.cliente;
        return new PrProyectos(idProyectoAux, nombreAux, idProyectoPadreAux, unidadEjecucionAux,clienteAux);
    }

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

    public CtTiposProyecto getTipoProyecto() {
        return tipoProyecto;
    }

    public void setTipoProyecto(CtTiposProyecto tipoProyecto) {
        this.tipoProyecto = tipoProyecto;
    }

    public Integer getIdProyectoPadre() {
        return idProyectoPadre;
    }

    public void setIdProyectoPadre(Integer idProyectoPadre) {
        this.idProyectoPadre = idProyectoPadre;
    }

    @Deprecated
    public PrProyectos getProyectoPadre() {
        return proyectoPadre;
    }

    @Deprecated
    public void setProyectoPadre(PrProyectos proyectoPadre) {
        this.proyectoPadre = proyectoPadre;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public ClClientes getCliente() {
        return cliente;
    }

    public void setCliente(ClClientes cliente) {
        this.cliente = cliente;
    }

    public Integer getIdUnidadEjecucion() {
        return idUnidadEjecucion;
    }

    public void setIdUnidadEjecucion(Integer idUnidadEjecucion) {
        this.idUnidadEjecucion = idUnidadEjecucion;
    }

    public CtUnidadesEjecucion getUnidadEjecucion() {
        return unidadEjecucion;
    }

    public void setUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion) {
        this.unidadEjecucion = unidadEjecucion;
    }

    public Integer getIdCiaRT() {
        return idCiaRT;
    }

    public void setIdCiaRT(Integer idCiaRT) {
        this.idCiaRT = idCiaRT;
    }

    public EmEmpleados getResponsableTecnico() {
        return responsableTecnico;
    }

    public void setResponsableTecnico(EmEmpleados responsableTecnico) {
        this.responsableTecnico = responsableTecnico;
    }

    public Integer getIdCiaRC() {
        return idCiaRC;
    }

    public void setIdCiaRC(Integer idCiaRC) {
        this.idCiaRC = idCiaRC;
    }

    public EmEmpleados getResponsableComercial() {
        return responsableComercial;
    }

    public void setResponsableComercial(EmEmpleados responsableComercial) {
        this.responsableComercial = responsableComercial;
    }

    public Integer getIdEstadoProyecto() {
        return idEstadoProyecto;
    }

    public void setIdEstadoProyecto(Integer idEstadoProyecto) {
        this.idEstadoProyecto = idEstadoProyecto;
    }

    public CtEstadosProyecto getEstadoProyecto() {
        return estadoProyecto;
    }

    public void setEstadoProyecto(CtEstadosProyecto estadoProyecto) {
        this.estadoProyecto = estadoProyecto;
    }

    public Integer getIdTipoDesarrollo() {
        return idTipoDesarrollo;
    }

    public void setIdTipoDesarrollo(Integer idTipoDesarrollo) {
        this.idTipoDesarrollo = idTipoDesarrollo;
    }

    public CtTiposDesarrollo getTipoDesarrollo() {
        return tipoDesarrollo;
    }

    public void setTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) {
        this.tipoDesarrollo = tipoDesarrollo;
    }

    public Integer getIdTipoGestorDocumental() {
        return idTipoGestorDocumental;
    }

    public void setIdTipoGestorDocumental(Integer idTipoGestorDocumental) {
        this.idTipoGestorDocumental = idTipoGestorDocumental;
    }

    public CtTiposGestorDocumental getTipoGestorDocumental() {
        return tipoGestorDocumental;
    }

    public void setTipoGestorDocumental(CtTiposGestorDocumental tipoGestorDocumental) {
        this.tipoGestorDocumental = tipoGestorDocumental;
    }

    public java.util.Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(java.util.Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public java.util.Date getFechaModi() {
        return fechaModi;
    }

    public void setFechaModi(java.util.Date fechaModi) {
        this.fechaModi = fechaModi;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public Integer getIdCompania() {
        return idCompania;
    }

    public void setIdCompania(Integer idCompania) {
        this.idCompania = idCompania;
    }

    public CoCompania getCompania() {
        return compania;
    }

    public void setCompania(CoCompania compania) {
        this.compania = compania;
    }

    @Override
    public String toString() {
        return "PrProyectos{" +
                "idProyecto=" + idProyecto +
                ", nombre='" + nombre + '\'' +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", fechaGarantia=" + fechaGarantia +
                ", lugar='" + lugar + '\'' +
                ", observaciones='" + observaciones + '\'' +
                ", idTipoProyecto=" + idTipoProyecto +
                ", tipoProyecto=" + tipoProyecto +
                ", idProyectoPadre=" + idProyectoPadre +
                ", proyectoPadre=" + proyectoPadre +
                ", idCliente=" + idCliente +
                ", cliente=" + cliente +
                ", idCompania=" + idCompania +
                ", compania=" + compania +
                ", idUnidadEjecucion=" + idUnidadEjecucion +
                ", unidadEjecucion=" + unidadEjecucion +
                ", idCiaRT=" + idCiaRT +
                ", responsableTecnico=" + responsableTecnico +
                ", idCiaRC=" + idCiaRC +
                ", responsableComercial=" + responsableComercial +
                ", idEstadoProyecto=" + idEstadoProyecto +
                ", estadoProyecto=" + estadoProyecto +
                ", idTipoDesarrollo=" + idTipoDesarrollo +
                ", tipoDesarrollo=" + tipoDesarrollo +
                ", idTipoGestorDocumental=" + idTipoGestorDocumental +
                ", tipoGestorDocumental=" + tipoGestorDocumental +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PrProyectos that = (PrProyectos) o;
        return Objects.equals(idProyecto, that.idProyecto) && Objects.equals(nombre, that.nombre)
                && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin)
                && Objects.equals(fechaGarantia, that.fechaGarantia) && Objects.equals(lugar, that.lugar)
                && Objects.equals(observaciones, that.observaciones) && Objects.equals(idTipoProyecto, that.idTipoProyecto)
                && Objects.equals(tipoProyecto, that.tipoProyecto) && Objects.equals(idProyectoPadre, that.idProyectoPadre)
                && Objects.equals(proyectoPadre, that.proyectoPadre) && Objects.equals(idCliente, that.idCliente)
                && Objects.equals(cliente, that.cliente) && Objects.equals(idUnidadEjecucion, that.idUnidadEjecucion)
                && Objects.equals(unidadEjecucion, that.unidadEjecucion) && Objects.equals(idCiaRT, that.idCiaRT)
                && Objects.equals(responsableTecnico, that.responsableTecnico) && Objects.equals(idCiaRC, that.idCiaRC)
                && Objects.equals(responsableComercial, that.responsableComercial) && Objects.equals(idEstadoProyecto, that.idEstadoProyecto)
                && Objects.equals(estadoProyecto, that.estadoProyecto) && Objects.equals(idTipoDesarrollo, that.idTipoDesarrollo)
                && Objects.equals(tipoDesarrollo, that.tipoDesarrollo) && Objects.equals(idTipoGestorDocumental, that.idTipoGestorDocumental)
                && Objects.equals(tipoGestorDocumental, that.tipoGestorDocumental) && Objects.equals(fechaAlta, that.fechaAlta)
                && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) && Objects.equals(fechaModi, that.fechaModi)
                && Objects.equals(compania, that.compania) && Objects.equals(idCompania, that.idCompania)
                && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idProyecto, nombre, fechaInicio, fechaFin, fechaGarantia, lugar, observaciones,
                idTipoProyecto, tipoProyecto, idProyectoPadre, proyectoPadre, idCliente, cliente, idUnidadEjecucion,
                unidadEjecucion, idCiaRT, responsableTecnico, idCiaRC, responsableComercial, idEstadoProyecto,
                estadoProyecto, idTipoDesarrollo, tipoDesarrollo, idTipoGestorDocumental, tipoGestorDocumental,
                fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, compania, idCompania);
    }
}
