package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.Objects;

@Entity
@Table(name = "PR_OFERTAS")
public class Ofertas {

    @Id
    @Column(name = "idOferta", length = 7, nullable = false)
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer idOferta;

    @ManyToOne
    @JoinColumn(name="idResponsableComercial", referencedColumnName = "ID_EMPLEADO_CIA")
    private Empleado idResponsableComercial;

    @ManyToOne
    @JoinColumn(name = "idProyecto", nullable = false)
    private Proyecto idProyecto;

    @Type(type = "int")
    @Column(name = "nOferta", length = 5, nullable = false)
    private Integer nOferta;

    @Type(type = "int")
    @Column(name = "nVersion", length = 2, nullable = false)
    private Integer nVersion;

    @Type(type = "int")
    @Column(name = "nRevision", length = 2, nullable = false)
    private Integer nRevision;

    @Type(type = "string")
    @Column(name = "url", length = 500)
    private String url;

    @ManyToOne
    @JoinColumn(name = "idEstadoOferta", nullable = false)
    private CtEstadosOferta idEstadoOferta;

    @Type(type = "big_decimal")
    @Column(name = "importe", precision = 12, scale = 3)
    private BigDecimal importe;

    @Column(name = "fechaAlta", nullable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    //@Temporal(TemporalType.TIMESTAMP)
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    private Date fechaBaja;

    public Ofertas(Integer idOferta, Empleado idResponsableComercial, Proyecto idProyecto, Integer nOferta, Integer nVersion, Integer nRevision, String url, CtEstadosOferta idEstadoOferta,
                   BigDecimal importe, Date fechaAlta, Integer idCiaUsuarioAlta, Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja) {
        this.idOferta = idOferta;
        this.idResponsableComercial = idResponsableComercial;
        this.idProyecto = idProyecto;
        this.nOferta = nOferta;
        this.nVersion = nVersion;
        this.nRevision = nRevision;
        this.url = url;
        this.idEstadoOferta = idEstadoOferta;
        this.importe = importe;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaBaja = fechaBaja;
    }

    public Ofertas(Empleado idResponsableComercial, Proyecto idProyecto, Integer nOferta, Integer nVersion, Integer nRevision, String url, CtEstadosOferta idEstadoOferta,
                   BigDecimal importe, Date fechaAlta, Integer idCiaUsuarioAlta, Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja) {
        this.idResponsableComercial = idResponsableComercial;
        this.idProyecto = idProyecto;
        this.nOferta = nOferta;
        this.nVersion = nVersion;
        this.nRevision = nRevision;
        this.url = url;
        this.idEstadoOferta = idEstadoOferta;
        this.importe = importe;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaBaja = fechaBaja;
    }

    /**
     * Constructor mínimo. La oferta con la información que no puede ser null en la BD
     *
     * @param idProyecto       Proyecto
     * @param idEstadoOferta       EstadosOferta
     * @param idResponsableComercial      Empleado
     * @param nOferta   Integer
     * @param nRevision Integer
     * @param nVersion  Integer
     * @param idCiaUsuarioAlta     String
     */
    public Ofertas(Proyecto idProyecto, Empleado idResponsableComercial, CtEstadosOferta idEstadoOferta, Integer nOferta, Integer nVersion, Integer nRevision,
                   Integer idCiaUsuarioAlta) {
        this.idResponsableComercial = idResponsableComercial;
        this.idProyecto = idProyecto;
        this.nOferta = nOferta;
        this.nVersion = nVersion;
        this.nRevision = nRevision;
        this.idEstadoOferta = idEstadoOferta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    /**
     * Constructor mínimo para la migración
     *
     * @param minimo Ofertas Objeto oferta con la información que no puede ser null en la BD
     * @param url    String
     */
    public Ofertas(Ofertas minimo, String url) {
        this.idProyecto = minimo.idProyecto;
        this.idResponsableComercial = minimo.idResponsableComercial;
        this.nOferta = minimo.nOferta;
        this.nVersion = minimo.nVersion;
        this.nRevision = minimo.nRevision;
        this.idEstadoOferta = minimo.idEstadoOferta;
        this.fechaAlta = minimo.fechaAlta;
        this.idCiaUsuarioAlta = minimo.idCiaUsuarioAlta;
        this.url = url;

    }

    public Ofertas(Ofertas ofertas) {
        this.idOferta = ofertas.idOferta;
        this.idResponsableComercial = ofertas.idResponsableComercial;
        this.idProyecto = ofertas.idProyecto;
        this.nOferta = ofertas.nOferta;
        this.nVersion = ofertas.nVersion;
        this.nRevision = ofertas.nRevision;
        this.url = ofertas.url;
        this.idEstadoOferta = ofertas.idEstadoOferta;
        this.importe = ofertas.importe;
        this.fechaAlta = ofertas.fechaAlta;
        this.idCiaUsuarioAlta = ofertas.idCiaUsuarioAlta;
        this.fechaModi = ofertas.fechaModi;
        this.idCiaUsuarioModi = ofertas.idCiaUsuarioModi;
        this.fechaBaja = ofertas.fechaBaja;
    }

    public Ofertas() {
    }

    public Integer getIdOferta() {
        return idOferta;
    }

    public void setIdOferta(Integer idOferta) {
        this.idOferta = idOferta;
    }

    public Empleado getIdResponsableComercial() {
        return idResponsableComercial;
    }

    public void setIdResponsableComercial(Empleado idResponsableComercial) {
        this.idResponsableComercial = idResponsableComercial;
    }

    public Proyecto getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Proyecto idProyecto) {
        this.idProyecto = idProyecto;
    }

    public Integer getNOferta() {
        return nOferta;
    }

    public void setNOferta(Integer nOferta) {
        this.nOferta = nOferta;
    }

    public Integer getNVersion() {
        return nVersion;
    }

    public void setNVersion(Integer nVersion) {
        this.nVersion = nVersion;
    }

    public Integer getNRevision() {
        return nRevision;
    }

    public void setNRevision(Integer nRevision) {
        this.nRevision = nRevision;
    }

    public String getURL() {
        return url;
    }

    public void setURL(String url) {
        this.url = url;
    }

    public CtEstadosOferta getIdEstadoOferta() {
        return idEstadoOferta;
    }

    public void setIdEstadoOferta(CtEstadosOferta idEstadoOferta) {
        this.idEstadoOferta = idEstadoOferta;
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

    @PrePersist
    public void prePersist() {
        Date d = new Date(System.currentTimeMillis());
        this.fechaAlta = d;
    }

    @PreUpdate
    public void preUpdate() {
        Date d = new Date(System.currentTimeMillis());
        this.fechaModi = d;
    }

    /**
     * Compara si dos ofertas son iguales, atendiendo a las ofertas que se crean a partir de un nombre de fichero.
     * Se comparan idPro, Versión y Revisión
     */
    public boolean sonEquivalentes(Ofertas other) {
        if (this == other)
            return true;
        if (other == null)
            return false;

        /*if (idPro == null) {
            if (other.idPro != null)
                return false;
        } else if (!idPro.equals(other.idPro))
            return false;*/

        if (nRevision == null) {
            if (other.nRevision != null)
                return false;
        } else if (!nRevision.equals(other.nRevision))
            return false;

        if (nVersion == null) {
            if (other.nVersion != null)
                return false;
        } else if (!nVersion.equals(other.nVersion))
            return false;

        return true;
    }

    @Override
    public String toString() {
        return "Ofertas [id=" + idOferta + ", idResp=" + idResponsableComercial + ", idPro=" + idProyecto + ", numOferta=" + nOferta
                + ", numVersion=" + nVersion + ", numRevision=" + nRevision + ", url=" + url + ", idEst=" + idEstadoOferta
                + ", importe=" + importe + ", fechaAlta=" + fechaAlta + ", idCiaUsuarioAlta=" + idCiaUsuarioAlta + ", fechaModi="
                + fechaModi + ", usuModi=" + idCiaUsuarioModi + ", fechaBaja=" + fechaBaja + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ofertas)) return false;
        Ofertas ofertas = (Ofertas) o;
        return getIdCiaUsuarioAlta() == ofertas.getIdCiaUsuarioAlta() &&
                getIdCiaUsuarioModi() == ofertas.getIdCiaUsuarioModi() &&
                Objects.equals(getIdOferta(), ofertas.getIdOferta()) &&
                Objects.equals(getIdResponsableComercial(), ofertas.getIdResponsableComercial()) &&
                Objects.equals(getIdProyecto(), ofertas.getIdProyecto()) &&
                Objects.equals(getNOferta(), ofertas.getNOferta()) &&
                Objects.equals(getNVersion(), ofertas.getNVersion()) &&
                Objects.equals(getNRevision(), ofertas.getNRevision()) &&
                Objects.equals(url, ofertas.url) &&
                Objects.equals(getIdEstadoOferta(), ofertas.getIdEstadoOferta()) &&
                Objects.equals(getImporte(), ofertas.getImporte()) &&
                Objects.equals(getFechaAlta(), ofertas.getFechaAlta()) &&
                Objects.equals(getFechaModi(), ofertas.getFechaModi()) &&
                Objects.equals(getFechaBaja(), ofertas.getFechaBaja());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdOferta(), getIdResponsableComercial(), getIdProyecto(), getNOferta(), getNVersion(), getNRevision(), url, getIdEstadoOferta(), getImporte(), getFechaAlta(), getIdCiaUsuarioAlta(), getFechaModi(), getIdCiaUsuarioModi(), getFechaBaja());
    }
}