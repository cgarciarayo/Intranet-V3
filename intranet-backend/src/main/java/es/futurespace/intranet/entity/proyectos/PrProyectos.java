package es.futurespace.intranet.entity.proyectos;


import es.futurespace.intranet.entity.mantenimiento.*;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import javax.persistence.criteria.CriteriaBuilder;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.Map;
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


    @Column(name = "IMP_PVP", precision = 12, scale = 3)
    @Type(type = "big_decimal")
    private BigDecimal precio;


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
    @JoinColumn(name="idSector")
    private CtSectores sector;

    @ManyToOne
    @JoinColumn(name="idTipoGestorDocumental")
    private TiposGestorDocumental tipoGestorDocumental;

    /* atributo para mostrar los estados semanales de un proyecto*/
    @Transient
    transient private Map<String, String[][]> arrayImputacionesHora;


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

    public Integer getTipodesarrollo() {
        return idTipoDesarrollo;
    }

    public void setTipodesarrollo(Integer tipodesarrollo) {
        this.idTipoDesarrollo = tipodesarrollo;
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

    public Integer getTipoproyecto() { return idTipoProyecto; }

    public Integer getIdUnidadEjecucion() {
        return idUnidadEjecucion;
    }

    public void setIdUnidadEjecucion(Integer idUnidadEjecucion) {
        this.idUnidadEjecucion = idUnidadEjecucion;
    }

    public CtUnidadesEjecucion getUnidadEjecucion() {
        return unidadEjecucion;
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

    public CltClientes getCliente() {
        return cliente;
    }

    public Integer getResponsablePR() {
        return idResponsablePR;
    }

    public Integer getResponsableCM() { return idResponsableCM; }

    public void setResponsablePR(Integer responsablePR) {
        this.idResponsablePR = responsablePR;
    }

    public void setResponsableCM(Integer responsableCM) { this.idResponsableCM = responsableCM; }

    public Integer getEstadoproyecto() {
        return idEstadoProyecto;
    }

    public void setEstadoproyecto(Integer estadoproyecto) {
        this.idEstadoProyecto = estadoproyecto;
    }

    public Integer getTipoDesarrollo() {
        return idTipoDesarrollo;
    }

    public void setTipoDesarrollo(Integer tipoDesarrollo) {
        this.idTipoDesarrollo = tipoDesarrollo;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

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

    public Integer getSector() {
        return idSector;
    }

    public void setSector(Integer idSector) {
        this.idSector = idSector;
    }

    /**/
    public Map<String, String[][]> getArrayImputacionesHora() {
        return arrayImputacionesHora;
    }

    public void setArrayImputacionesHora(Map<String, String[][]> arrayImputacionesHora) {
        this.arrayImputacionesHora = arrayImputacionesHora;
    }

    public void addIH(String descripcionActividad, int fila, int col, String numHoras){
        this.arrayImputacionesHora.get(descripcionActividad)[fila][col] = numHoras;
    }

    public TiposGestorDocumental getTipoGestorDocumental() {
        return tipoGestorDocumental;
    }

    public void setTipoGestorDocumental(TiposGestorDocumental tipoGestorDocumental) {
        this.tipoGestorDocumental = tipoGestorDocumental;
    }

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
                ", precio=" + precio +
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
                Objects.equals(getTipoproyecto(), proyecto.getTipoproyecto()) &&
                Objects.equals(getUnidadEjecucion(), proyecto.getUnidadEjecucion()) &&
                Objects.equals(getIdProyectoPadre(), proyecto.getIdProyectoPadre()) &&
                Objects.equals(getCliente(), proyecto.getCliente()) &&
                Objects.equals(getResponsablePR(), proyecto.getResponsablePR()) &&
                Objects.equals(getResponsableCM(), proyecto.getResponsableCM()) &&
                Objects.equals(getEstadoproyecto(), proyecto.getEstadoproyecto()) &&
                Objects.equals(getTipodesarrollo(), proyecto.getTipodesarrollo()) &&
                Objects.equals(getPrecio(), proyecto.getPrecio()) &&
                Objects.equals(getFechaAlta(), proyecto.getFechaAlta()) &&
                Objects.equals(getFechaModi(), proyecto.getFechaModi()) &&
                Objects.equals(getSector(), proyecto.getSector()) &&
                Objects.equals(getTipoGestorDocumental(), proyecto.getTipoGestorDocumental()) &&
                Objects.equals(getArrayImputacionesHora(), proyecto.getArrayImputacionesHora());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdProyecto(), getNombre(), getFechaInicio(), getFechaFin(), getFechaGarantia(),
                getLugar(), getObservaciones(), getTipoproyecto(), getUnidadEjecucion(), getIdProyectoPadre(), getCliente(),
                getResponsablePR(), getResponsableCM(), getEstadoproyecto(), getTipodesarrollo(), getPrecio(), getFechaAlta(),
                getIdCiaUsuarioAlta(), getFechaModi(), getIdCiaUsuarioModi(),getSector(),getTipoGestorDocumental(),
                getArrayImputacionesHora());
    }
}
