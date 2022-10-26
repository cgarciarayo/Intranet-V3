package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "PR_OFERTAS")
public class PrOfertas {

    @Id
    @Column(name = "idOferta", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idOferta;

    @Column(name = "idResponsableComercial")
    private Integer idResponsableComercial;
    
    @ManyToOne
    @JoinColumn(name="idResponsableComercial",
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleadoResponsableComercial;

    @Column(name= "idProyecto")
    private Integer idProyecto;

    @ManyToOne
    @JoinColumn(name = "idProyecto",
            referencedColumnName = "idProyecto", insertable = false, updatable = false)
    private PrProyectos proyecto;

    @Column(name = "numeroOferta", nullable = false)
    private Integer numeroOferta;

    @Column(name = "numeroVersion", nullable = false)
    private Integer numeroVersion;

    @Column(name = "numeroRevision", nullable = false)
    private Integer numeroRevision;

    @Column(name = "url", length = 500)
    private String url;

    @Column(name= "idEstadoOferta", nullable = false)
    private Integer idEstadoOferta;

    @ManyToOne
    @JoinColumn(name = "idEstadoOferta",
            referencedColumnName = "idEstadoOferta", insertable = false, updatable = false)
    private CtEstadosOferta estadoOferta;

    @Type(type = "big_decimal")
    @Column(name = "importe", precision = 12, scale = 3)
    private BigDecimal importe;

    @Column(name = "fechaAlta", nullable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    private Date fechaBaja;

    @Column(name = "autor")
    private String autor;

    public PrOfertas(Integer idOferta, Integer idResponsableComercial, Integer idProyecto, Integer numeroOferta, Integer numeroVersion, Integer numeroRevision, String url, Integer idEstadoOferta,
                     BigDecimal importe, Date fechaAlta, Integer idCiaUsuarioAlta, Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja) {
        this.idOferta = idOferta;
        this.idResponsableComercial = idResponsableComercial;
        this.idProyecto = idProyecto;
        this.numeroOferta = numeroOferta;
        this.numeroVersion = numeroVersion;
        this.numeroRevision = numeroRevision;
        this.url = url;
        this.idEstadoOferta = idEstadoOferta;
        this.importe = importe;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaBaja = fechaBaja;
    }

    public PrOfertas(Integer idResponsableComercial, Integer idProyecto, Integer numeroOferta, Integer numeroVersion, Integer numeroRevision, String url, Integer idEstadoOferta,
                     BigDecimal importe, Date fechaAlta, Integer idCiaUsuarioAlta, Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja) {
        this.idResponsableComercial = idResponsableComercial;
        this.idProyecto = idProyecto;
        this.numeroOferta = numeroOferta;
        this.numeroVersion = numeroVersion;
        this.numeroRevision = numeroRevision;
        this.url = url;
        this.idEstadoOferta = idEstadoOferta;
        this.importe = importe;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaBaja = fechaBaja;
    }

    public PrOfertas(Integer idOferta, Integer idResponsableComercial, EmEmpleados rc, Integer numeroOferta, Integer numeroVersion, Integer numeroRevision, String url, Integer idEstadoOferta, CtEstadosOferta estadoOferta, BigDecimal importe, String autor) {
        this.idOferta = idOferta;
        this.idResponsableComercial = idResponsableComercial;
        this.empleadoResponsableComercial = new EmEmpleados(rc.getIdCiaEmpleado(), rc.getNombre(), rc.getPrimerApellido(), rc.getSegundoApellido(), rc.getEmail());
        this.numeroOferta = numeroOferta;
        this.numeroVersion = numeroVersion;
        this.numeroRevision = numeroRevision;
        this.url = url;
        this.idEstadoOferta = idEstadoOferta;
        this.estadoOferta = estadoOferta;
        this.importe = importe;
        this.autor = autor;
    }

    /**
     * Constructor mínimo. La oferta con la información que no puede ser null en la BD
     *
     * @param idProyecto       Proyecto
     * @param idEstadoOferta       EstadosOferta
     * @param idResponsableComercial      EmEmpleados
     * @param numeroOferta   Integer
     * @param numeroRevision Integer
     * @param numeroVersion  Integer
     * @param idCiaUsuarioAlta     String
     */
    public PrOfertas(Integer idProyecto, Integer idResponsableComercial, Integer idEstadoOferta, Integer numeroOferta, Integer numeroVersion, Integer numeroRevision,
                     String url, String autor, Integer idCiaUsuarioAlta, Date fechaAlta) {
        this.idResponsableComercial = idResponsableComercial;
        this.idProyecto = idProyecto;
        this.numeroOferta = numeroOferta;
        this.numeroVersion = numeroVersion;
        this.numeroRevision = numeroRevision;
        this.url = url;
        this.autor = autor;
        this.idEstadoOferta = idEstadoOferta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaAlta = fechaAlta;
    }

    public PrOfertas(Integer idOferta, Integer idResponsableComercial, Integer idProyecto, Integer numeroOferta, Integer numeroVersion, Integer numeroRevision, String url, Integer idEstadoOferta, Date fechaAlta, Integer idCiaUsuarioAlta, String autor) {
        this.idOferta = idOferta;
        this.idResponsableComercial = idResponsableComercial;
        this.idProyecto = idProyecto;
        this.numeroOferta = numeroOferta;
        this.numeroVersion = numeroVersion;
        this.numeroRevision = numeroRevision;
        this.url = url;
        this.idEstadoOferta = idEstadoOferta;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.autor = autor;
    }

    /**
     * Constructor mínimo para la migración
     *
     * @param minimo PrOfertas Objeto oferta con la información que no puede ser null en la BD
     * @param url    String
     */
    public PrOfertas(PrOfertas minimo, String url) {
        this.idProyecto = minimo.idProyecto;
        this.idResponsableComercial = minimo.idResponsableComercial;
        this.numeroOferta = minimo.numeroOferta;
        this.numeroVersion = minimo.numeroVersion;
        this.numeroRevision = minimo.numeroRevision;
        this.idEstadoOferta = minimo.idEstadoOferta;
        this.fechaAlta = minimo.fechaAlta;
        this.idCiaUsuarioAlta = minimo.idCiaUsuarioAlta;
        this.url = url;

    }

    public PrOfertas(PrOfertas prOfertas) {
        this.idOferta = prOfertas.idOferta;
        this.idResponsableComercial = prOfertas.idResponsableComercial;
        this.idProyecto = prOfertas.idProyecto;
        this.numeroOferta = prOfertas.numeroOferta;
        this.numeroVersion = prOfertas.numeroVersion;
        this.numeroRevision = prOfertas.numeroRevision;
        this.url = prOfertas.url;
        this.idEstadoOferta = prOfertas.idEstadoOferta;
        this.importe = prOfertas.importe;
        this.fechaAlta = prOfertas.fechaAlta;
        this.idCiaUsuarioAlta = prOfertas.idCiaUsuarioAlta;
        this.fechaModi = prOfertas.fechaModi;
        this.idCiaUsuarioModi = prOfertas.idCiaUsuarioModi;
        this.fechaBaja = prOfertas.fechaBaja;
    }

    public PrOfertas() {
    }

    public Integer getIdOferta() {
        return idOferta;
    }

    public void setIdOferta(Integer idOferta) {
        this.idOferta = idOferta;
    }

    public Integer getIdResponsableComercial() {
        return idResponsableComercial;
    }

    public void setIdResponsableComercial(Integer idResponsableComercial) {
        this.idResponsableComercial = idResponsableComercial;
    }

    public EmEmpleados getEmpleadoResponsableComercial() {
        return empleadoResponsableComercial;
    }

    public void setEmpleadoResponsableComercial(EmEmpleados empleadoResponsableComercial) {
        this.empleadoResponsableComercial = empleadoResponsableComercial;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public PrProyectos getProyecto() {
        return proyecto;
    }

    public void setProyecto(PrProyectos proyecto) {
        this.proyecto = proyecto;
    }

    public Integer getNumeroOferta() {
        return numeroOferta;
    }

    public void setNumeroOferta(Integer numeroOferta) {
        this.numeroOferta = numeroOferta;
    }

    public Integer getNumeroVersion() {
        return numeroVersion;
    }

    public void setNumeroVersion(Integer numeroVersion) {
        this.numeroVersion = numeroVersion;
    }

    public Integer getNumeroRevision() {
        return numeroRevision;
    }

    public void setNumeroRevision(Integer numeroRevision) {
        this.numeroRevision = numeroRevision;
    }

    public String getURL() {
        return url;
    }

    public void setURL(String url) {
        this.url = url;
    }

    public Integer getIdEstadoOferta() {
        return idEstadoOferta;
    }

    public void setIdEstadoOferta(Integer idEstadoOferta) {
        this.idEstadoOferta = idEstadoOferta;
    }

    public CtEstadosOferta getEstadoOferta() {
        return estadoOferta;
    }

    public void setEstadoOferta(CtEstadosOferta estadoOferta) {
        this.estadoOferta = estadoOferta;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public void setImporte(BigDecimal importe) {
        this.importe = importe;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public Date getFechaModi() {
        return fechaModi;
    }

    public void setFechaModi(Date fechaModi) {
        this.fechaModi = fechaModi;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public Date getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(Date fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    /**
     * Compara si dos ofertas son iguales, atendiendo a las ofertas que se crean a partir de un nombre de fichero.
     * Se comparan idPro, Versión y Revisión
     */
    public boolean sonEquivalentes(PrOfertas other) {
        if (this == other)
            return true;
        if (other == null)
            return false;
        if (numeroRevision == null) {
            if (other.numeroRevision != null)
                return false;
        } else if (!numeroRevision.equals(other.numeroRevision))
            return false;

        if (numeroVersion == null) {
            if (other.numeroVersion != null)
                return false;
        } else if (!numeroVersion.equals(other.numeroVersion))
            return false;

        return true;
    }

    @Override
    public String toString() {
        return "PrOfertas{" +
                "idOferta=" + idOferta +
                ", idResponsableComercial=" + idResponsableComercial +
                ", empleadoResponsableComercial=" + empleadoResponsableComercial +
                ", idProyecto=" + idProyecto +
                ", proyecto=" + proyecto +
                ", numeroOferta=" + numeroOferta +
                ", numeroVersion=" + numeroVersion +
                ", numeroRevision=" + numeroRevision +
                ", url='" + url + '\'' +
                ", idEstadoOferta=" + idEstadoOferta +
                ", estadoOferta=" + estadoOferta +
                ", importe=" + importe +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", fechaBaja=" + fechaBaja +
                ", autor='" + autor + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PrOfertas prOfertas = (PrOfertas) o;
        return Objects.equals(idOferta, prOfertas.idOferta) && Objects.equals(idResponsableComercial, prOfertas.idResponsableComercial) && Objects.equals(empleadoResponsableComercial, prOfertas.empleadoResponsableComercial) && Objects.equals(idProyecto, prOfertas.idProyecto) && Objects.equals(proyecto, prOfertas.proyecto) && Objects.equals(numeroOferta, prOfertas.numeroOferta) && Objects.equals(numeroVersion, prOfertas.numeroVersion) && Objects.equals(numeroRevision, prOfertas.numeroRevision) && Objects.equals(url, prOfertas.url) && Objects.equals(idEstadoOferta, prOfertas.idEstadoOferta) && Objects.equals(estadoOferta, prOfertas.estadoOferta) && Objects.equals(importe, prOfertas.importe) && Objects.equals(fechaAlta, prOfertas.fechaAlta) && Objects.equals(idCiaUsuarioAlta, prOfertas.idCiaUsuarioAlta) && Objects.equals(fechaModi, prOfertas.fechaModi) && Objects.equals(idCiaUsuarioModi, prOfertas.idCiaUsuarioModi) && Objects.equals(fechaBaja, prOfertas.fechaBaja) && Objects.equals(autor, prOfertas.autor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idOferta, idResponsableComercial, empleadoResponsableComercial, idProyecto, proyecto, numeroOferta, numeroVersion, numeroRevision, url, idEstadoOferta, estadoOferta, importe, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, fechaBaja, autor);
    }
}