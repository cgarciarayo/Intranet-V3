package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Entity
@Data
@Table(name = "PR_PEDIDOS")
public class PrPedidos {

    @Id
    @Column(name = "idPedido", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "uri", nullable = false)
    private String uri;

    @Column(name = "idProyecto", nullable = false)
    private Integer idProyecto;

    @Column(name = "fechaAlta", nullable = false, updatable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false, updatable = false)
    private Integer idCiaUsuarioAlta;

    @ManyToOne
    @JoinColumn(name="idCiaUsuarioAlta",
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleadoAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;

    @NotNull(message = "No puede faltar el proyecto de la petición.")
    @ManyToOne
    @JoinColumn(name = "idProyecto", referencedColumnName = "idProyecto", insertable = false, updatable = false)
    private PrProyectos proyecto;

    public PrPedidos(Integer id, String uri, Integer idProyecto, Date fechaAlta, Integer idCiaUsuarioAlta,
                     Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja, Integer idCiaUsuarioBaja, PrProyectos proyecto) {
        this.id = id;
        this.uri = uri;
        this.idProyecto = idProyecto;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaBaja = fechaBaja;
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
        this.proyecto = proyecto;
    }

    public PrPedidos() {
    }

    public PrPedidos(Integer idProyecto, String uri, Integer idCiaUsuarioAlta, Date fechaAlta) {
        this.idProyecto = idProyecto;
        this.uri = uri;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaAlta = fechaAlta;
    }

    public PrPedidos(Integer id, String uri, Integer idProyecto, Date fechaAlta, Integer idCiaUsuarioAlta, EmEmpleados empAlta) {
        this.id = id;
        this.uri = uri;
        this.idProyecto = idProyecto;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.empleadoAlta = new EmEmpleados(empAlta.getIdCiaEmpleado(), empAlta.getNombre(), empAlta.getPrimerApellido(), empAlta.getSegundoApellido(), empAlta.getEmail());
    }

}
