package es.futurespace.intranet.dto.proyectos;
import es.futurespace.intranet.entity.proyectos.Proyecto;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.util.Arrays;

public class ProyectoDTO {

    private static final Logger log = LogManager.getLogger(ProyectoDTO.class);

    private Integer id;

    private String descripcion;

    private Long finicio;

    private Long ffin;

    private Long fgarantia;

    private String lugar;

    private String observaciones;

    private Integer tipoproyecto;

    private Integer unidadEjecucion;

    private Integer proyectopadre;

    private Long cliente;

    private Integer empresponsable;

    private Integer empcomercial;

    private Integer estadopro;

    private Integer tipodesarrollo;

    private BigDecimal precio;

    private BigDecimal costemedio;

    private BigDecimal margen;

    private Long falta;

    private Integer usualta;

    private Long fmodi;

    private Integer usumodi;

    private Long fbaja;

    private Integer probabilidadVentas;

    private Integer compromiso;

    private String textoCliente;

    private Integer tipoCliente;

    private Integer subsector;

    private String pais;

    private Long fcierre;

    private Long fpedido;

    private String influenciaRFP;

    private String[][] arrayImputacionesHora;

    public ProyectoDTO() {
    }

    public ProyectoDTO(Integer id, String descripcion, Long finicio, Long ffin, Long fgarantia, String lugar, String observaciones, Integer tipoproyecto, Integer unidadEjecucion, Integer proyectopadre,
                       Long cliente, Integer empresponsable, Integer empcomercial, Integer estadopro, Integer tipodesarrollo, BigDecimal precio, BigDecimal costemedio, BigDecimal margen, Long falta,
                       Integer usualta, Long fmodi, Integer usumodi, Long fbaja, Integer probabilidadVentas, Integer compromiso, String textoCliente, Integer tipoCliente, Integer subsector,
                       String pais, Long fcierre, Long fpedido, String influenciaRFP, String[][] arrayImputacionesHora) {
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
        this.falta = falta;
        this.usualta = usualta;
        this.fmodi = fmodi;
        this.usumodi = usumodi;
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
        this.arrayImputacionesHora = arrayImputacionesHora;
    }

    public ProyectoDTO(Proyecto proyecto) {
        this.id = proyecto.getId();
        this.descripcion = proyecto.getDescripcion();
        try {
            this.finicio = proyecto.getFinicio().getTime();
        } catch (NullPointerException e) {
            this.finicio = null;
        }
        try {
            this.ffin = proyecto.getFfin().getTime();
        } catch (NullPointerException e) {
            this.ffin = null;
        }
        try {
            this.fgarantia = proyecto.getFgarantia().getTime();
        } catch (NullPointerException e) {
            this.fgarantia = null;
        }
        this.lugar = proyecto.getLugar();
        this.observaciones = proyecto.getObservaciones();
        try {
            this.tipoproyecto = proyecto.getTipoproyecto().getIdTipoProyecto();
        } catch (NullPointerException e) {
            this.tipoproyecto = null;
        }
        try {
            this.unidadEjecucion = proyecto.getUnidadEjecucion().getIdUnidadEjecucion();
        } catch (NullPointerException e) {
            this.unidadEjecucion = null;
        }
        try {
            this.proyectopadre = proyecto.getProyectopadre().getId();
        } catch (NullPointerException e) {
            log.error(e);
            this.proyectopadre = null;
        }
        try {
            this.cliente = Long.valueOf(proyecto.getCliente().getIdCliente());
        } catch (NullPointerException e) {
            this.cliente = null;
        }
        try {
            this.empresponsable = proyecto.getEmpresponsable().getIdEmpleado();
        } catch (NullPointerException e) {
            this.empresponsable = null;
        }
        try {
            this.empcomercial = proyecto.getEmpcomercial().getIdEmpleado();
        } catch (NullPointerException e) {
            this.empcomercial = null;
        }
        try {
            this.estadopro = proyecto.getEstadopro().getIdEstadosProyecto();
        } catch (NullPointerException e) {
            this.estadopro = null;
        }
        try {
            this.tipodesarrollo = proyecto.getTipodesarrollo().getIdTipoDesarrollo();
        } catch (NullPointerException e) {
            this.tipodesarrollo = null;
        }
        this.precio = proyecto.getPrecio();
        this.costemedio = proyecto.getCostemedio();
        this.margen = proyecto.getMargen();
        try {
            this.falta = proyecto.getFalta().getTime();
        } catch (NullPointerException e) {
            this.falta = null;
        }
        this.usualta = proyecto.getIdCiaUsuarioAlta();
        try {
            this.fmodi = proyecto.getFmodi().getTime();
        } catch (NullPointerException e) {
            this.fmodi = null;
        }
        this.usumodi = proyecto.getIdCiaUsuarioModi();
        try {
            this.fbaja = proyecto.getFbaja().getTime();
        } catch (NullPointerException e) {
            this.fbaja = null;
        }
        try {
            this.probabilidadVentas = proyecto.getProbabilidadVentas().getIdProbabilidadVentas();
        } catch (NullPointerException e) {
            this.probabilidadVentas = null;
        }
        try {
            this.compromiso = proyecto.getCompromiso().getIdCompromiso();
        } catch (NullPointerException e) {
            this.compromiso = null;
        }
        this.textoCliente = proyecto.getTextoCliente();
        try {
            this.tipoCliente = proyecto.getTipoCliente().getIdTipoCli();
        } catch (NullPointerException e) {
            this.tipoCliente = null;
        }
        try {
            this.subsector = proyecto.getSubsector().getIdSector();
        } catch (NullPointerException e) {
            this.subsector = null;
        }
        this.pais = proyecto.getPais();
        try {
            this.fcierre = proyecto.getFcierre().getTime();
        } catch (NullPointerException e) {
            this.fcierre = null;
        }
        try {
            this.fpedido = proyecto.getFpedido().getTime();
        } catch (NullPointerException e) {
            this.fpedido = null;
        }
        this.influenciaRFP = proyecto.getInfluenciaRFP();
    }


    public static Logger getLog() {
        return log;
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

    public Long getFinicio() {
        return finicio;
    }

    public void setFinicio(Long finicio) {
        this.finicio = finicio;
    }

    public Long getFfin() {
        return ffin;
    }

    public void setFfin(Long ffin) {
        this.ffin = ffin;
    }

    public Long getFgarantia() {
        return fgarantia;
    }

    public void setFgarantia(Long fgarantia) {
        this.fgarantia = fgarantia;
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

    public Integer getTipoproyecto() {
        return tipoproyecto;
    }

    public void setTipoproyecto(Integer tipoproyecto) {
        this.tipoproyecto = tipoproyecto;
    }

    public Integer getUnidadEjecucion() {
        return unidadEjecucion;
    }

    public void setUnidadEjecucion(Integer unidadEjecucion) {
        this.unidadEjecucion = unidadEjecucion;
    }

    public Integer getProyectopadre() {
        return proyectopadre;
    }

    public void setProyectopadre(Integer proyectopadre) {
        this.proyectopadre = proyectopadre;
    }

    public Long getCliente() {
        return cliente;
    }

    public void setCliente(Long cliente) {
        this.cliente = cliente;
    }

    public Integer getEmpresponsable() {
        return empresponsable;
    }

    public void setEmpresponsable(Integer empresponsable) {
        this.empresponsable = empresponsable;
    }

    public Integer getEmpcomercial() {
        return empcomercial;
    }

    public void setEmpcomercial(Integer empcomercial) {
        this.empcomercial = empcomercial;
    }

    public Integer getEstadopro() {
        return estadopro;
    }

    public void setEstadopro(Integer estadopro) {
        this.estadopro = estadopro;
    }

    public Integer getTipodesarrollo() {
        return tipodesarrollo;
    }

    public void setTipodesarrollo(Integer tipodesarrollo) {
        this.tipodesarrollo = tipodesarrollo;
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

    public Long getFalta() {
        return falta;
    }

    public void setFalta(Long falta) {
        this.falta = falta;
    }

    public Integer getUsualta() {
        return usualta;
    }

    public void setUsualta(Integer usualta) {
        this.usualta = usualta;
    }

    public Long getFmodi() {
        return fmodi;
    }

    public void setFmodi(Long fmodi) {
        this.fmodi = fmodi;
    }

    public Integer getUsumodi() {
        return usumodi;
    }

    public void setUsumodi(Integer usumodi) {
        this.usumodi = usumodi;
    }

    public Long getFbaja() {
        return fbaja;
    }

    public void setFbaja(Long fbaja) {
        this.fbaja = fbaja;
    }

    public Integer getProbabilidadVentas() {
        return probabilidadVentas;
    }

    public void setProbabilidadVentas(Integer probabilidadVentas) {
        this.probabilidadVentas = probabilidadVentas;
    }

    public Integer getCompromiso() {
        return compromiso;
    }

    public void setCompromiso(Integer compromiso) {
        this.compromiso = compromiso;
    }

    public String getTextoCliente() {
        return textoCliente;
    }

    public void setTextoCliente(String textoCliente) {
        this.textoCliente = textoCliente;
    }

    public Integer getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(Integer tipoCliente) {
        this.tipoCliente = tipoCliente;
    }

    public Integer getSubsector() {
        return subsector;
    }

    public void setSubsector(Integer subsector) {
        this.subsector = subsector;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public Long getFcierre() {
        return fcierre;
    }

    public void setFcierre(Long fcierre) {
        this.fcierre = fcierre;
    }

    public Long getFpedido() {
        return fpedido;
    }

    public void setFpedido(Long fpedido) {
        this.fpedido = fpedido;
    }

    public String getInfluenciaRFP() {
        return influenciaRFP;
    }

    public void setInfluenciaRFP(String influenciaRFP) {
        this.influenciaRFP = influenciaRFP;
    }

    public String[][] getArrayImputacionesHora() {
        return arrayImputacionesHora;
    }

    public void setArrayImputacionesHora(String[][] arrayImputacionesHora) {
        this.arrayImputacionesHora = arrayImputacionesHora;
    }

    @Override
    public String toString() {
        return "ProyectoDTO{" +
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
                ", falta=" + falta +
                ", usualta=" + usualta +
                ", fmodi=" + fmodi +
                ", usumodi=" + usumodi +
                ", fbaja=" + fbaja +
                ", probabilidadVentas=" + probabilidadVentas +
                ", compromiso=" + compromiso +
                ", textoCliente='" + textoCliente + '\'' +
                ", tipoCliente=" + tipoCliente +
                ", subsector=" + subsector +
                ", pais='" + pais + '\'' +
                ", fcierre=" + fcierre +
                ", fpedido=" + fpedido +
                ", influenciaRFP='" + influenciaRFP + '\'' +
                ", arrayImputacionesHora=" + Arrays.toString(arrayImputacionesHora) +
                '}';
    }
}
