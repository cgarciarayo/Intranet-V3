package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "PR_OFERTAS")
@Data
public class PrOfertas {

    @Id
    @Column(name = "idOferta", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idOferta;

    @Column(name = "idResponsableComercial")
    private Integer idResponsableComercial;

    @ManyToOne
    @JoinColumn(name = "idResponsableComercial",
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleadoResponsableComercial;

    @Column(name = "idProyecto")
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

    @Column(name = "idEstadoOferta", nullable = false)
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

    public PrOfertas() {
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
     * @param idProyecto             Proyecto
     * @param idEstadoOferta         EstadosOferta
     * @param idResponsableComercial EmEmpleados
     * @param numeroOferta           Integer
     * @param numeroRevision         Integer
     * @param numeroVersion          Integer
     * @param idCiaUsuarioAlta       String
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
}