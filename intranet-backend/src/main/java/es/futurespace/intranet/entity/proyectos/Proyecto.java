package es.futurespace.intranet.entity.proyectos;


import es.futurespace.intranet.entity.mantenimiento.*;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.Map;
import java.util.Objects;


//@Entity
//@Table(name = "PR_PROYECTOS")
public class Proyecto {

    @Id
    @Column(name = "ID_PROYECTO", nullable = false)
    @Type(type = "integer")
    @GeneratedValue(strategy=GenerationType.AUTO)
    private Integer id;

    @Column(name = "TX_NOMBRE", length = 125, nullable = false)
    @Type(type = "string")
    private String descripcion;

    @Column(name = "F_INICIO")
    private Date finicio;

    @Column(name = "F_FIN")
    private Date ffin;

    @Column(name = "F_GARANTIA")
    private Date fgarantia;

    @Column(name = "TX_LUGAR", length = 30)
    @Type(type = "string")
    private String lugar;


    @Column(name = "TX_OBSERVACIONES", length = 300)
    @Type(type = "string")
    private String observaciones;

    // Foreign Keys
    @ManyToOne
    @JoinColumn(name="ID_TIPOPRO")
    private CtTiposProyecto tipoproyecto;

    @ManyToOne
    @JoinColumn(name = "ID_SECCION", referencedColumnName = "idUnidadEjecucion")
    private CtUnidadesEjecucion unidadEjecucion;

    @ManyToOne
    @JoinColumn(name="ID_PROYECTO_PADRE")
    private Proyecto proyectopadre;

    @ManyToOne
    @JoinColumn(name="ID_CLIENTE", nullable = false)
    private CltClientes cliente;

    @ManyToOne
    @JoinColumn(name="ID_RESPONSABLE_PR", referencedColumnName = "idCiaEmpleado")
    private EmEmpleados empresponsable;

    @ManyToOne
    @JoinColumn(name="ID_RESPONSABLE_CM", referencedColumnName = "idCiaEmpleado")
    private EmEmpleados empcomercial;

    @ManyToOne
    @JoinColumn(name="idEstadosProyecto", referencedColumnName = "idEstadosProyecto", nullable = false)
    private CtEstadosProyecto estadopro;

    @ManyToOne
    @JoinColumn(name="ID_TIPODES")
    private CtTiposDesarrollo tipodesarrollo; //en el frontend es tipoDesarrollo

    @Column(name = "IMP_PVP", precision = 12, scale = 3)
    @Type(type = "big_decimal")
    private BigDecimal precio;

    @Column(name = "IMP_COSTEMED", precision = 12, scale = 3)
    @Type(type = "big_decimal")
    private BigDecimal costemedio;

    @Column(name = "IMP_MARGEN", precision = 12, scale = 3)
    @Type(type = "big_decimal")
    private BigDecimal margen;

    // Auditoria
    @Column(name = "F_ALTA")
    private java.util.Date falta;

    @Column(name = "idCiaUsuarioAlta",  nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "F_MODI")
    private java.util.Date fmodi;

    @Column(name = "idCiaUsuarioModi", length = 30)
    private Integer idCiaUsuarioModi;

    @Column(name = "F_BAJA")
    private Date fbaja;

    //ATRIBUTOS ESPECÍFICOS DE UNA OPORTUNIDAD

    @ManyToOne
    @JoinColumn(name="ID_PROB_VENTAS")
    private CtProbabilidadVentas probabilidadVentas;

    @ManyToOne
    @JoinColumn(name="ID_COMPROMISO")
    private CtCompromisos compromiso;

    @Column(name="TX_CLIENTE", length = 125)
    @Type(type = "string")
    private String textoCliente;

    @ManyToOne
    @JoinColumn(name="ID_TIPOCLI")
    private CtTipoCliente tipoCliente;

    @ManyToOne
    @JoinColumn(name="ID_SUBSECTOR")
    private CtSectores subsector;

    @Column(name="TX_PAIS", length = 125)
    @Type(type = "string")
    private String pais;

    @Column(name = "F_CIERRE")
    //@Temporal(TemporalType.DATE)
    private Date fcierre;

    @Column(name = "F_PEDIDO")
    //@Temporal(TemporalType.DATE)
    private Date fpedido;

    @Column(name="TX_INFLUENCIARFP", length = 2)
    @Type(type = "string")
    private String influenciaRFP;

    @ManyToOne
    @JoinColumn(name="idTipoGestorDocumental")
    private TiposGestorDocumental tipoGestorDocumental;

    /* atributo para mostrar los estados semanales de un proyecto*/
    @Transient
    transient private Map<String, String[][]> arrayImputacionesHora;


    /*
     * Metodos
     */

    public Proyecto(){
    }

    public Proyecto(Integer id, String descripcion, Date finicio, Date ffin, Date fgarantia, String lugar, String observaciones,
                    CtTiposProyecto tipoproyecto, CtUnidadesEjecucion unidadEjecucion, Proyecto proyectopadre, CltClientes cliente, EmEmpleados empresponsable,
                    EmEmpleados empcomercial, CtEstadosProyecto estadopro, CtTiposDesarrollo tipodesarrollo, BigDecimal precio,
                    BigDecimal costemedio, BigDecimal margen, Integer idCiaUsuarioAlta, Integer idCiaUsuarioModi, Date fbaja,
                    CtProbabilidadVentas probabilidadVentas, CtCompromisos compromiso, TiposGestorDocumental tipoGestorDocumental) {
        this.id = id;
        this.descripcion = descripcion;
        this.finicio = finicio;
        this.ffin = ffin;
        this.fgarantia = fgarantia;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.tipoproyecto = tipoproyecto;
        this.unidadEjecucion = unidadEjecucion;
        this.proyectopadre = proyectopadre;
        this.cliente = cliente;
        this.empresponsable = empresponsable;
        this.empcomercial = empcomercial;
        this.estadopro = estadopro;
        this.tipodesarrollo = tipodesarrollo;
        this.precio = precio;
        this.costemedio = costemedio;
        this.margen = margen;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fbaja = fbaja;
        this.probabilidadVentas = probabilidadVentas;
        this.compromiso = compromiso;
        this.tipoGestorDocumental = tipoGestorDocumental;
    }

    public Proyecto(Integer id, String descripcion, Date finicio, Date fprevfin, Date ffin, String lugar,
                    String observaciones, CtTiposProyecto tipoproyecto, CtUnidadesEjecucion unidadEjecucion, Proyecto proyectopadre,
                    EmEmpleados empresponsable, EmEmpleados empcomercial, CltClientes cliente,
                    CtEstadosProyecto estadoproyecto, CtTiposDesarrollo tipodesarrollo, Integer idCiaUsuarioAlta,
                    Integer idCiaUsuarioModi, Date fbaja, BigDecimal precio, BigDecimal costemedio, BigDecimal margen,
                    TiposGestorDocumental tipoGestorDocumental) {
        super();
        this.id = id;
        this.descripcion = descripcion;
        this.finicio = finicio;
        this.fgarantia = fprevfin;
        this.ffin = ffin;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.tipoproyecto = tipoproyecto;
        this.unidadEjecucion = unidadEjecucion;
        this.proyectopadre = proyectopadre;
        this.empresponsable = empresponsable;
        this.empcomercial = empcomercial;
        this.cliente = cliente;
        this.estadopro = estadoproyecto;
        this.tipodesarrollo = tipodesarrollo;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fbaja = fbaja;
        this.precio = precio;
        this.costemedio = costemedio;
        this.margen = margen;
        this.tipoGestorDocumental = tipoGestorDocumental;
    }

    public Proyecto(String descripcion, Date finicio, Date fprevfin, Date ffin, String lugar,
                    String observaciones, CtTiposProyecto tipoproyecto, CtUnidadesEjecucion unidadEjecucion, Proyecto proyectopadre,
                    EmEmpleados empresponsable, EmEmpleados empcomercial, CltClientes cliente,
                    CtEstadosProyecto estadoproyecto, CtTiposDesarrollo tipodesarrollo, Integer idCiaUsuarioAlta,
                    Integer idCiaUsuarioModi, Date fbaja, BigDecimal precio, BigDecimal costemedio, BigDecimal margen,
                    CtProbabilidadVentas probabilidadVentas, CtCompromisos compromiso, TiposGestorDocumental tipoGestorDocumental) {
        super();
        this.descripcion = descripcion;
        this.finicio = finicio;
        this.fgarantia = fprevfin;
        this.ffin = ffin;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.tipoproyecto = tipoproyecto;
        this.unidadEjecucion = unidadEjecucion;
        this.proyectopadre = proyectopadre;
        this.empresponsable = empresponsable;
        this.empcomercial = empcomercial;
        this.cliente = cliente;
        this.estadopro = estadoproyecto;
        this.tipodesarrollo = tipodesarrollo;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fbaja = fbaja;
        this.precio = precio;
        this.costemedio = costemedio;
        this.margen = margen;
        this.probabilidadVentas = probabilidadVentas;
        this.compromiso = compromiso;
        this.tipoGestorDocumental = tipoGestorDocumental;
    }

    public Proyecto(Integer id, String descripcion, Date finicio, Date ffin, Date fgarantia,
                    String lugar, String observaciones, CtTiposProyecto tipoproyecto, CtUnidadesEjecucion unidadEjecucion, Proyecto proyectopadre,
                    CltClientes cliente, EmEmpleados empresponsable, EmEmpleados empcomercial, CtEstadosProyecto estadopro,
                    CtTiposDesarrollo tipodesarrollo, BigDecimal precio, BigDecimal costemedio, BigDecimal margen,
                    Integer idCiaUsuarioAlta, Integer idCiaUsuarioModi, Date fbaja, CtProbabilidadVentas probabilidadVentas,
                    CtCompromisos compromiso, String textoCliente, CtTipoCliente tipoCliente, CtSectores subsector, String pais,
                    Date fcierre, Date fpedido, String influenciaRFP, TiposGestorDocumental tipoGestorDocumental) {
        this.id = id;
        this.descripcion = descripcion;
        this.finicio = finicio;
        this.ffin = ffin;
        this.fgarantia = fgarantia;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.tipoproyecto = tipoproyecto;
        this.unidadEjecucion = unidadEjecucion;
        this.proyectopadre = proyectopadre;
        this.cliente = cliente;
        this.empresponsable = empresponsable;
        this.empcomercial = empcomercial;
        this.estadopro = estadopro;
        this.tipodesarrollo = tipodesarrollo;
        this.precio = precio;
        this.costemedio = costemedio;
        this.margen = margen;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fbaja = fbaja;
        this.probabilidadVentas = probabilidadVentas;
        this.compromiso = compromiso;
        this.textoCliente = textoCliente;
        this.tipoCliente = tipoCliente;
        this.subsector = subsector;
        this.pais = pais;
        this.fcierre = fcierre;
        this.fpedido = fpedido;
        this.influenciaRFP = influenciaRFP;
        this.tipoGestorDocumental = tipoGestorDocumental;
    }

    public Proyecto(Proyecto proyecto) {
        this.id = proyecto.id;
        this.descripcion = proyecto.descripcion;
        this.finicio = proyecto.finicio;
        this.fgarantia = proyecto.fgarantia;
        this.ffin = proyecto.ffin;
        this.lugar = proyecto.lugar;
        this.observaciones = proyecto.observaciones;
        this.tipoproyecto = proyecto.tipoproyecto;
        this.unidadEjecucion = proyecto.unidadEjecucion;
        this.proyectopadre = proyecto.proyectopadre;
        this.empresponsable = proyecto.empresponsable;
        this.empcomercial = proyecto.empcomercial;
        this.cliente = proyecto.cliente;
        this.estadopro = proyecto.estadopro;
        this.tipodesarrollo = proyecto.tipodesarrollo;
        this.precio = proyecto.precio;
        this.costemedio = proyecto.costemedio;
        this.margen = proyecto.margen;
        this.idCiaUsuarioAlta = proyecto.idCiaUsuarioAlta;
        this.idCiaUsuarioModi = proyecto.idCiaUsuarioModi;
        this.fbaja = proyecto.fbaja;
        this.tipoGestorDocumental = proyecto.tipoGestorDocumental;
    }

    public CtTiposDesarrollo getTipodesarrollo() {
        return tipodesarrollo;
    }

    public void setTipodesarrollo(CtTiposDesarrollo tipodesarrollo) {
        this.tipodesarrollo = tipodesarrollo;
    }

    public CtProbabilidadVentas getProbabilidadVentas() {
        return probabilidadVentas;
    }

    public void setProbabilidadVentas(CtProbabilidadVentas probabilidadVentas) {
        this.probabilidadVentas = probabilidadVentas;
    }

    public CtCompromisos getCompromiso() {
        return compromiso;
    }

    public void setCompromiso(CtCompromisos compromiso) {
        this.compromiso = compromiso;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Date getFinicio() {
        return finicio;
    }

    public void setFinicio(Date finicio) {
        this.finicio = finicio;
    }

    public Date getFgarantia() {
        return fgarantia;
    }

    public void setFgarantia(Date fgarantia) {
        this.fgarantia = fgarantia;
    }

    public Date getFfin() {
        return ffin;
    }

    public void setFfin(Date ffin) {
        this.ffin = ffin;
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

    public CtTiposProyecto getTipoproyecto() {
        return tipoproyecto;
    }

    public CtUnidadesEjecucion getUnidadEjecucion() {
        return unidadEjecucion;
    }

    public Proyecto getProyectopadre() {
        return proyectopadre;
    }

    public void setTipoproyecto(CtTiposProyecto tipoproyecto) {
        this.tipoproyecto = tipoproyecto;
    }

    public void setProyectopadre(Proyecto proyectopadre) {
        this.proyectopadre = proyectopadre;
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

    public EmEmpleados getEmpresponsable() {
        return empresponsable;
    }

    public EmEmpleados getEmpcomercial() {
        return empcomercial;
    }

    public void setEmpresponsable(EmEmpleados empresponsable) {
        this.empresponsable = empresponsable;
    }

    public void setEmpcomercial(EmEmpleados empcomercial) {
        this.empcomercial = empcomercial;
    }


    public CtEstadosProyecto getEstadopro() {
        return estadopro;
    }

    public void setEstadopro(CtEstadosProyecto estadopro) {
        this.estadopro = estadopro;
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

    public BigDecimal getCostemedio() {
        return costemedio;
    }

    public void setCostemedio(BigDecimal costemedio) {
        this.costemedio = costemedio;
    }

    public BigDecimal getMargen() {
        return margen;
    }

    public void setMargen(BigDecimal margen) {
        this.margen = margen;
    }


    // Datos auditoria
    public java.util.Date  getFalta() {
        return falta;
    }

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public java.util.Date getFmodi() {
        return fmodi;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public Date getFbaja() {
        return fbaja;
    }

    public void setFbaja(Date fbaja) {
        this.fbaja = fbaja;
    }

    public String getTextoCliente() {
        return textoCliente;
    }

    public void setTextoCliente(String textoCliente) {
        this.textoCliente = textoCliente;
    }

    public CtTipoCliente getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(CtTipoCliente tipoCliente) {
        this.tipoCliente = tipoCliente;
    }

    public CtSectores getSubsector() {
        return subsector;
    }

    public void setSubsector(CtSectores subsector) {
        this.subsector = subsector;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public Date getFcierre() {
        return fcierre;
    }

    public void setFcierre(Date fcierre) {
        this.fcierre = fcierre;
    }

    public Date getFpedido() {
        return fpedido;
    }

    public void setFpedido(Date fpedido) {
        this.fpedido = fpedido;
    }

    public String getInfluenciaRFP() {
        return influenciaRFP;
    }

    public void setInfluenciaRFP(String influenciaRFP) {
        this.influenciaRFP = influenciaRFP;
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

    @PrePersist
    public void prePersist(){
        Date date = new Date(System.currentTimeMillis());
        this.falta = date;
    }

    @Override
    public String toString() {
        return "Proyecto{" +
                "id=" + id +
                ", descripcion='" + descripcion + '\'' +
                ", finicio=" + finicio +
                ", ffin=" + ffin +
                ", fgarantia=" + fgarantia +
                ", lugar='" + lugar + '\'' +
                ", observaciones='" + observaciones + '\'' +
                ", tipoproyecto=" + tipoproyecto +
                ", unidadEjecucion=" + unidadEjecucion +
                ", proyectopadre=" + proyectopadre +
                ", cliente=" + cliente +
                ", empresponsable=" + empresponsable +
                ", empcomercial=" + empcomercial +
                ", estadopro=" + estadopro +
                ", tipodesarrollo=" + tipodesarrollo +
                ", precio=" + precio +
                ", costemedio=" + costemedio +
                ", margen=" + margen +
                ", idCiaUsuarioAlta='" + idCiaUsuarioAlta + '\'' +
                ", usumodi='" + idCiaUsuarioModi + '\'' +
                ", fbaja=" + fbaja +
                ", probabilidadVentas=" + probabilidadVentas +
                ", compromiso=" + compromiso +
                ", tipoGestorDocumental=" + tipoGestorDocumental +
                '}';
    }

    @PreUpdate
    public void preUpdate(){
        Date date = new Date(System.currentTimeMillis());
        this.fmodi = date;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Proyecto)) return false;
        Proyecto proyecto = (Proyecto) o;
        return getIdCiaUsuarioAlta() == proyecto.getIdCiaUsuarioAlta() &&
                getIdCiaUsuarioModi() == proyecto.getIdCiaUsuarioModi() &&
                Objects.equals(getId(), proyecto.getId()) &&
                Objects.equals(getDescripcion(), proyecto.getDescripcion()) &&
                Objects.equals(getFinicio(), proyecto.getFinicio()) &&
                Objects.equals(getFfin(), proyecto.getFfin()) &&
                Objects.equals(getFgarantia(), proyecto.getFgarantia()) &&
                Objects.equals(getLugar(), proyecto.getLugar()) &&
                Objects.equals(getObservaciones(), proyecto.getObservaciones()) &&
                Objects.equals(getTipoproyecto(), proyecto.getTipoproyecto()) &&
                Objects.equals(getUnidadEjecucion(), proyecto.getUnidadEjecucion()) &&
                Objects.equals(getProyectopadre(), proyecto.getProyectopadre()) &&
                Objects.equals(getCliente(), proyecto.getCliente()) &&
                Objects.equals(getEmpresponsable(), proyecto.getEmpresponsable()) &&
                Objects.equals(getEmpcomercial(), proyecto.getEmpcomercial()) &&
                Objects.equals(getEstadopro(), proyecto.getEstadopro()) &&
                Objects.equals(getTipodesarrollo(), proyecto.getTipodesarrollo()) &&
                Objects.equals(getPrecio(), proyecto.getPrecio()) &&
                Objects.equals(getCostemedio(), proyecto.getCostemedio()) &&
                Objects.equals(getMargen(), proyecto.getMargen()) &&
                Objects.equals(getFalta(), proyecto.getFalta()) &&
                Objects.equals(getFmodi(), proyecto.getFmodi()) &&
                Objects.equals(getFbaja(), proyecto.getFbaja()) &&
                Objects.equals(getProbabilidadVentas(), proyecto.getProbabilidadVentas()) &&
                Objects.equals(getCompromiso(), proyecto.getCompromiso()) &&
                Objects.equals(getTextoCliente(), proyecto.getTextoCliente()) &&
                Objects.equals(getTipoCliente(), proyecto.getTipoCliente()) &&
                Objects.equals(getSubsector(), proyecto.getSubsector()) &&
                Objects.equals(getPais(), proyecto.getPais()) &&
                Objects.equals(getFcierre(), proyecto.getFcierre()) &&
                Objects.equals(getFpedido(), proyecto.getFpedido()) &&
                Objects.equals(getInfluenciaRFP(), proyecto.getInfluenciaRFP()) &&
                Objects.equals(getTipoGestorDocumental(), proyecto.getTipoGestorDocumental()) &&
                Objects.equals(getArrayImputacionesHora(), proyecto.getArrayImputacionesHora());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getDescripcion(), getFinicio(), getFfin(), getFgarantia(), getLugar(), getObservaciones(), getTipoproyecto(), getUnidadEjecucion(), getProyectopadre(), getCliente(), getEmpresponsable(), getEmpcomercial(), getEstadopro(), getTipodesarrollo(), getPrecio(), getCostemedio(), getMargen(), getFalta(), getIdCiaUsuarioAlta(), getFmodi(), getIdCiaUsuarioModi(), getFbaja(), getProbabilidadVentas(), getCompromiso(), getTextoCliente(), getTipoCliente(), getSubsector(), getPais(), getFcierre(), getFpedido(), getInfluenciaRFP(), getTipoGestorDocumental(), getArrayImputacionesHora());
    }
}
