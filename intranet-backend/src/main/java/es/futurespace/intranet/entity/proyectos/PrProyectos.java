package es.futurespace.intranet.entity.proyectos;


import es.futurespace.intranet.entity.mantenimiento.*;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.sql.Date;
import java.util.Objects;


@Entity
@Table(name = "PR_PROYECTOS")
public class PrProyectos {

    @Id
    @Column(name = "idProyecto", nullable = false)
    @Type(type = "integer")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idProyecto;

    @Column(name = "nombre", length = 125, nullable = false)
    @Type(type = "string")
    private String nombre;

    @Column(name = "fechaInicio")
    private Date fechaInicio;

    @Column(name = "fechaFin")
    private Date fechaFin;

    @Column(name = "fechaGarantia")
    private Date fechaGarantia;

    @Column(name = "lugar", length = 30)
    @Type(type = "string")
    private String lugar;

    @Column(name = "observaciones", length = 300)
    @Type(type = "string")
    private String observaciones;

    @Column(name="idTipoProyecto", length = 4,insertable = false,updatable = false)
    @Type(type="integer")
    private Integer idTipoProyecto;

    @Column(name= "idProyectoPadre", length=11,insertable = false,updatable = false)
    @Type(type="integer")
    private Integer idProyectoPadre;

    @Column(name="idCliente", length = 4, insertable = false,updatable = false)
    @Type(type = "integer")
    private Integer idCliente;

    @Column(name="idUnidadEjecucion", length = 4, insertable = false,updatable = false)
    @Type(type = "integer")
    private Integer idUnidadEjecucion;

    @Column(name="idResponsablePR", length = 4,insertable = false,updatable = false)
    @Type(type = "integer")
    private Integer idResponsablePR;

    @Column(name="idResponsableCM", length = 4,insertable = false,updatable = false)
    @Type(type = "integer")
    private Integer idResponsableCM;

    @Column(name="idEstadosProyecto", length = 4,insertable = false,updatable = false)
    @Type(type = "integer")
    private Integer idEstadoProyecto;

    @Column(name="idTipoDesarrollo", length = 4,insertable = false,updatable = false)
    @Type(type = "integer")
    private Integer idTipoDesarrollo;


    @Column(name="idSector", length = 4,insertable = false,updatable = false)
    @Type(type = "integer")
    private Integer idSector;

    @Column(name="idTipoGestorDocumental", length = 4,insertable = false,updatable = false)
    @Type(type = "integer")
    private Integer idTipoGestorDocumental;

    // Foreign Keys
    @ManyToOne
    @JoinColumn(name="idTipoProyecto",referencedColumnName = "idTipoProyecto")
    private CtTiposProyecto tipoproyecto;

    @ManyToOne
    @JoinColumn(name = "idUnidadEjecucion", referencedColumnName = "idUnidadEjecucion")
    private CtUnidadesEjecucion unidadEjecucion;

    @ManyToOne
    @JoinColumn(name="idProyectoPadre", referencedColumnName = "idProyecto")
    private PrProyectos proyectoPadre;

    @ManyToOne
    @JoinColumn(name="idCliente", nullable = false, referencedColumnName = "idCliente")
    private CltClientes cliente;

    @ManyToOne
    @JoinColumn(name="idResponsablePR", referencedColumnName = "idCiaEmpleado")
    private EmEmpleados responsablePR;

    @ManyToOne
    @JoinColumn(name="idResponsableCM", referencedColumnName = "idCiaEmpleado")
    private EmEmpleados responsableCM;

    @ManyToOne
    @JoinColumn(name="idEstadosProyecto", referencedColumnName = "idEstadosProyecto", nullable = false)
    private CtEstadosProyecto estadoproyecto;

    @ManyToOne
    @JoinColumn(name="idTipoDesarrollo",referencedColumnName = "idTipoDesarrollo")
    private CtTiposDesarrollo tipodesarrollo; //en el frontend es tipoDesarrollo



    // Auditoria
    @Column(name = "fechaAlta")
    private java.util.Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta",  nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 30)
    private Integer idCiaUsuarioModi;


    //ATRIBUTOS ESPECÍFICOS DE UNA OPORTUNIDAD

    @ManyToOne
    @JoinColumn(name="idSector",referencedColumnName = "idSector")
    private CtSectores sector;

    @ManyToOne
    @JoinColumn(name="idTipoGestorDocumental", referencedColumnName = "idTipoGestorDocumental")
    private TiposGestorDocumental tipoGestorDocumental;



    /*
     * Metodos
     */

    public PrProyectos(){
    }

    public PrProyectos(Integer idProyecto, String nombre, Integer idProyectoPadre, CtUnidadesEjecucion unidadEjecucion,
                       CltClientes cliente) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.idProyectoPadre = idProyectoPadre;
        this.unidadEjecucion = unidadEjecucion;
        this.cliente = cliente;
    }

    public static PrProyectos getProjectLimited(PrProyectos proyecto) {
        Integer idProyectoAux = proyecto.getIdProyecto();
        String nombreAux = proyecto.getNombre();
        Integer idProyectoPadreAux = proyecto.getIdProyectoPadre();
        CtUnidadesEjecucion unidadEjecucionAux = proyecto.unidadEjecucion;
        CltClientes clienteAux = proyecto.cliente;
        return new PrProyectos(idProyectoAux, nombreAux, idProyectoPadreAux, unidadEjecucionAux,clienteAux);
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setId(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Date getFechaInicio() { return fechaInicio; }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaGarantia() {
        return fechaGarantia;
    }

    public void setFechaGarantia(Date fechaGarantia) {
        this.fechaGarantia = fechaGarantia;
    }

    public Date getFechaFin() { return fechaFin; }

    public void setFechaFin(Date fechaFin) { this.fechaFin = fechaFin; }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public String getObservaciones() { return observaciones; }

    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public Integer getIdTipoproyecto() { return idTipoProyecto; }

    public void setIdTipoProyecto(Integer tipoProyecto){this.idTipoProyecto=tipoProyecto;}

    public Integer getIdUnidadEjecucion() {
        return idUnidadEjecucion;
    }

    public void setIdUnidadEjecucion(Integer idUnidadEjecucion) {
        this.idUnidadEjecucion = idUnidadEjecucion;
    }

    public Integer getIdProyectoPadre() { return idProyectoPadre; }

    public void setTipoproyecto(Integer idTipoProyecto) { this.idTipoProyecto = idTipoProyecto; }

    public void setProyectopadre(Integer idProyectoPadre) { this.idProyectoPadre = idProyectoPadre; }

    public void setUnidadEjecucion(Integer unidadEjecucion) {
        this.idUnidadEjecucion = unidadEjecucion;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public Integer getIdResponsablePR() { return idResponsablePR; }

    public void setIdResponsablePR(Integer responsablePR){this.idResponsablePR=responsablePR;}

    public Integer getIdResponsableCM() { return idResponsableCM; }

    public void setIdResponsableCM(Integer responsableCM){this.idResponsableCM=responsableCM;}

    public void setResponsablePR(Integer responsablePR) {
        this.idResponsablePR = responsablePR;
    }

    public void setResponsableCM(Integer responsableCM) { this.idResponsableCM = responsableCM; }

    public Integer getIdEstadoproyecto() {
        return idEstadoProyecto;
    }

    public void setIdEstadoproyecto(Integer estadoproyecto) {
        this.idEstadoProyecto = estadoproyecto;
    }

    public Integer getIdTiposDesarrollo() { return idTipoDesarrollo; }

    public void setIdTipoDesarrollo(Integer tipoDesarrollo) { this.idTipoDesarrollo = tipoDesarrollo; }

    public Integer getIdSector() {
        return idSector;
    }

    public void setIdSector(Integer idSector) { this.idSector = idSector; }

    // Datos auditoria
    public java.util.Date  getFechaAlta() {
        return fechaAlta;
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

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }


    //FK
    public CtTiposProyecto getTipoProyecto(){return this.tipoproyecto;}

    public void setTipoproyecto(CtTiposProyecto tipoProyecto){this.tipoproyecto=tipoProyecto;}

    public CtUnidadesEjecucion getUnidadEjecucion() { return unidadEjecucion; }

    public void setUnidadesEjecucion(CtUnidadesEjecucion unidadEjecucion){this.unidadEjecucion=unidadEjecucion;}

    public PrProyectos getProyectoPadre(){return this.proyectoPadre;}

    public void setIdProyectoPadre(PrProyectos proyectoPadre){this.proyectoPadre=proyectoPadre;}

    public CltClientes getCliente() { return cliente; }

    public void setCliente(CltClientes cliente){this.cliente=cliente;}

    public EmEmpleados getResponsablePR(){return this.responsablePR;}

    public void setResponsablePR(EmEmpleados responsablePR){this.responsablePR=responsablePR;}

    public EmEmpleados getResponsableCM(){return this.responsableCM;}

    public void setResponsableCM(EmEmpleados responsableCM){this.responsableCM=responsableCM;}

    public CtEstadosProyecto getEstadoProyecto(){return this.estadoproyecto;}

    public void setEstadoProyecto(CtEstadosProyecto estadoproyecto){this.estadoproyecto=estadoproyecto;}

    public CtTiposDesarrollo getTiposDesarrollo(){return this.tipodesarrollo;}

    public void setTiposDesarrollo(CtTiposDesarrollo tipoDesarrollo){this.tipodesarrollo=tipoDesarrollo;}

    public Integer getIdTipoGestorDocumental() { return idTipoGestorDocumental; }

    public void setIdTipoGestorDocumental(Integer idTipoGestorDocumental) { this.idTipoGestorDocumental = idTipoGestorDocumental;}

    public CtSectores getSector(){return this.sector;}

    public void setSector(CtSectores sector){this.sector=sector;}

    public TiposGestorDocumental getTipoGestorDocumental(){return this.tipoGestorDocumental;}

    public void setTipoGestorDocumental(TiposGestorDocumental tipoGestorDocumental){this.tipoGestorDocumental=tipoGestorDocumental;}



    @Override
    public String toString() {
        return "Proyecto{" +
                "idProyecto=" + idProyecto +
                ", nombre='" + nombre + '\'' +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", fechaGarantía=" + fechaGarantia +
                ", lugar='" + lugar + '\'' +
                ", observaciones='" + observaciones + '\'' +
                ", tipoproyecto=" + tipoproyecto +
                ", unidadEjecucion=" + unidadEjecucion +
                ", proyectopadre=" + idProyectoPadre +
                ", cliente=" + cliente +
                ", empresponsable=" + responsablePR +
                ", empcomercial=" + responsableCM +
                ", estadopro=" + estadoproyecto +
                ", tipodesarrollo=" + tipodesarrollo +
                ", idCiaUsuarioAlta='" + idCiaUsuarioAlta + '\'' +
                ", usumodi='" + idCiaUsuarioModi + '\'' +
                ", tipoGestorDocumental=" + tipoGestorDocumental +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PrProyectos)) return false;
        PrProyectos proyecto = (PrProyectos) o;
        return getIdCiaUsuarioAlta() == proyecto.getIdCiaUsuarioAlta() &&
                getIdCiaUsuarioModi() == proyecto.getIdCiaUsuarioModi() &&
                Objects.equals(getIdProyecto(), proyecto.getIdProyecto()) &&
                Objects.equals(getNombre(), proyecto.getNombre()) &&
                Objects.equals(getFechaInicio(), proyecto.getFechaInicio()) &&
                Objects.equals(getFechaFin(), proyecto.getFechaFin()) &&
                Objects.equals(getFechaGarantia(), proyecto.getFechaGarantia()) &&
                Objects.equals(getLugar(), proyecto.getLugar()) &&
                Objects.equals(getObservaciones(), proyecto.getObservaciones()) &&
                Objects.equals(getIdTipoproyecto(), proyecto.getIdTipoproyecto()) &&
                Objects.equals(getUnidadEjecucion(), proyecto.getUnidadEjecucion()) &&
                Objects.equals(getIdProyectoPadre(), proyecto.getIdProyectoPadre()) &&
                Objects.equals(getCliente(), proyecto.getCliente()) &&
                Objects.equals(getResponsablePR(), proyecto.getResponsablePR()) &&
                Objects.equals(getResponsableCM(), proyecto.getResponsableCM()) &&
                Objects.equals(getIdEstadoproyecto(), proyecto.getIdEstadoproyecto()) &&
                Objects.equals(getIdTiposDesarrollo(), proyecto.getIdTiposDesarrollo()) &&
                Objects.equals(getFechaAlta(), proyecto.getFechaAlta()) &&
                Objects.equals(getFechaModi(), proyecto.getFechaModi()) &&
                Objects.equals(getIdSector(), proyecto.getIdSector()) &&
                Objects.equals(getTipoGestorDocumental(), proyecto.getTipoGestorDocumental());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdProyecto(), getNombre(), getFechaInicio(), getFechaFin(), getFechaGarantia(),
                getLugar(), getObservaciones(), getIdTipoproyecto(), getIdUnidadEjecucion(), getIdProyectoPadre(), getIdCliente(),
                getIdResponsablePR(), getIdResponsableCM(), getIdEstadoproyecto(), getIdTiposDesarrollo(), getFechaAlta(),
                getIdCiaUsuarioAlta(), getFechaModi(), getIdCiaUsuarioModi(),getIdSector(),getTipoGestorDocumental());
    }
}
