package es.futurespace.intranet.entity.proyectos;


import es.futurespace.intranet.entity.mantenimiento.*;
import org.hibernate.annotations.Type;

import javax.persistence.*;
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
    @GeneratedValue(strategy=GenerationType.AUTO)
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

    // Foreign Keys
    @ManyToOne
    @JoinColumn(name="idTipoProyecto",referencedColumnName = "idTipoProyecto")
    private CtTiposProyecto tipoproyecto;

    @ManyToOne
    @JoinColumn(name = "idUnidadEjecucion", referencedColumnName = "idUnidadEjecucion")
    private CtUnidadesEjecucion unidadEjecucion;

    @ManyToOne
    @JoinColumn(name="idProyectoPadre", referencedColumnName = "idProyecto")
    private PrProyectos idProyectoPadre;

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

    public PrProyectos(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin, Date fechaGarantia, String lugar, String observaciones,
                    CtTiposProyecto tipoproyecto, CtUnidadesEjecucion unidadEjecucion, PrProyectos idProyectoPadre, CltClientes cliente, EmEmpleados responsablePR,
                    EmEmpleados responsableCM, CtEstadosProyecto estadoproyecto, CtTiposDesarrollo tipodesarrollo, BigDecimal precio,Integer idCiaUsuarioAlta, Integer idCiaUsuarioModi, Date fbaja,
                    CtProbabilidadVentas probabilidadVentas,TiposGestorDocumental tipoGestorDocumental) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia= fechaGarantia;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.tipoproyecto = tipoproyecto;
        this.unidadEjecucion = unidadEjecucion;
        this.idProyectoPadre = idProyectoPadre;
        this.cliente = cliente;
        this.responsablePR = responsablePR;
        this.responsableCM = responsableCM;
        this.estadoproyecto = estadoproyecto;
        this.tipodesarrollo = tipodesarrollo;
        this.precio = precio;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.tipoGestorDocumental = tipoGestorDocumental;
    }

    public PrProyectos(Integer idProyecto, String nombre, Date fechaInicio, Date fechaGarantia, Date fechaFin, String lugar,
                    String observaciones, CtTiposProyecto tipoproyecto, CtUnidadesEjecucion unidadEjecucion, PrProyectos idProyectoPadre,
                    EmEmpleados responsablePR, EmEmpleados responsableCM, CltClientes cliente,
                    CtEstadosProyecto estadoproyecto, CtTiposDesarrollo tipodesarrollo, Integer idCiaUsuarioAlta,
                    Integer idCiaUsuarioModi, BigDecimal precio, TiposGestorDocumental tipoGestorDocumental) {
        super();
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaGarantia = fechaGarantia;
        this.fechaFin = fechaFin;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.tipoproyecto = tipoproyecto;
        this.unidadEjecucion = unidadEjecucion;
        this.idProyectoPadre = idProyectoPadre;
        this.responsablePR = responsablePR;
        this.responsableCM = responsableCM;
        this.cliente = cliente;
        this.estadoproyecto = estadoproyecto;
        this.tipodesarrollo = tipodesarrollo;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.precio = precio;
        this.tipoGestorDocumental = tipoGestorDocumental;
    }

    public PrProyectos(String nombre, Date fechaInicio, Date fechaGarantia, Date fechaFin, String lugar,
                    String observaciones, CtTiposProyecto tipoproyecto, CtUnidadesEjecucion unidadEjecucion, PrProyectos idProyectoPadre,
                    EmEmpleados responsablePR, EmEmpleados responsableCM, CltClientes cliente,
                    CtEstadosProyecto estadoproyecto, CtTiposDesarrollo tipodesarrollo, Integer idCiaUsuarioAlta,
                    Integer idCiaUsuarioModi, BigDecimal precio, CtProbabilidadVentas probabilidadVentas, TiposGestorDocumental tipoGestorDocumental) {
        super();
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaGarantia = fechaGarantia;
        this.fechaFin = fechaFin;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.tipoproyecto = tipoproyecto;
        this.unidadEjecucion = unidadEjecucion;
        this.idProyectoPadre = idProyectoPadre;
        this.responsablePR = responsablePR;
        this.responsableCM = responsableCM;
        this.cliente = cliente;
        this.estadoproyecto = estadoproyecto;
        this.tipodesarrollo = tipodesarrollo;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.precio = precio;
        this.tipoGestorDocumental = tipoGestorDocumental;
    }

    public PrProyectos(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin, Date fechaGarantia,
                    String lugar, String observaciones, CtTiposProyecto tipoproyecto, CtUnidadesEjecucion unidadEjecucion, PrProyectos idProyectoPadre,
                    CltClientes cliente, EmEmpleados responsablePR, EmEmpleados responsableCM, CtEstadosProyecto estadoproyecto,
                    CtTiposDesarrollo tipodesarrollo, BigDecimal precio, Integer idCiaUsuarioAlta, Integer idCiaUsuarioModi,CtProbabilidadVentas probabilidadVentas,
                    CtSectores sector,TiposGestorDocumental tipoGestorDocumental) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.tipoproyecto = tipoproyecto;
        this.unidadEjecucion = unidadEjecucion;
        this.idProyectoPadre = idProyectoPadre;
        this.cliente = cliente;
        this.responsablePR = responsablePR;
        this.responsableCM = responsableCM;
        this.estadoproyecto = estadoproyecto;
        this.tipodesarrollo = tipodesarrollo;
        this.precio = precio;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.sector = sector;
        this.tipoGestorDocumental = tipoGestorDocumental;
    }

    public PrProyectos(PrProyectos proyecto) {
        this.idProyecto = proyecto.idProyecto;
        this.nombre = proyecto.nombre;
        this.fechaInicio = proyecto.fechaInicio;
        this.fechaGarantia = proyecto.fechaGarantia;
        this.fechaFin = proyecto.fechaFin;
        this.lugar = proyecto.lugar;
        this.observaciones = proyecto.observaciones;
        this.tipoproyecto = proyecto.tipoproyecto;
        this.unidadEjecucion = proyecto.unidadEjecucion;
        this.idProyectoPadre = proyecto.idProyectoPadre;
        this.responsablePR = proyecto.responsablePR;
        this.responsableCM = proyecto.responsableCM;
        this.cliente = proyecto.cliente;
        this.estadoproyecto = proyecto.estadoproyecto;
        this.tipodesarrollo = proyecto.tipodesarrollo;
        this.precio = proyecto.precio;
        this.idCiaUsuarioAlta = proyecto.idCiaUsuarioAlta;
        this.idCiaUsuarioModi = proyecto.idCiaUsuarioModi;
        this.tipoGestorDocumental = proyecto.tipoGestorDocumental;
    }

    public CtTiposDesarrollo getTipodesarrollo() {
        return tipodesarrollo;
    }

    public void setTipodesarrollo(CtTiposDesarrollo tipodesarrollo) {
        this.tipodesarrollo = tipodesarrollo;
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

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public CtTiposProyecto getTipoproyecto() {
        return tipoproyecto;
    }

    public CtUnidadesEjecucion getUnidadEjecucion() {
        return unidadEjecucion;
    }

    public PrProyectos getIdProyectoPadre() {
        return idProyectoPadre;
    }

    public void setTipoproyecto(CtTiposProyecto tipoproyecto) {
        this.tipoproyecto = tipoproyecto;
    }

    public void setProyectopadre(PrProyectos idProyectoPadre) {
        this.idProyectoPadre = idProyectoPadre;
    }

    public void setUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion) {
        this.unidadEjecucion = unidadEjecucion;
    }

    public CltClientes getCliente() {
        return cliente;
    }

    public void setCliente(CltClientes cliente) {
        this.cliente = cliente;
    }

    public EmEmpleados getResponsablePR() {
        return responsablePR;
    }

    public EmEmpleados getResponsableCM() {
        return responsableCM;
    }

    public void setResponsablePR(EmEmpleados responsablePR) {
        this.responsablePR = responsablePR;
    }

    public void setResponsableCM(EmEmpleados responsableCM) { this.responsableCM = responsableCM; }

    public CtEstadosProyecto getEstadoproyecto() {
        return estadoproyecto;
    }

    public void setEstadoproyecto(CtEstadosProyecto estadoproyecto) {
        this.estadoproyecto = estadoproyecto;
    }

    public CtTiposDesarrollo getTipoDesarrollo() {
        return tipodesarrollo;
    }

    public void setTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) {
        this.tipodesarrollo = tipoDesarrollo;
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

    public CtSectores getSector() {
        return sector;
    }

    public void setSector(CtSectores sector) {
        this.sector = sector;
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
