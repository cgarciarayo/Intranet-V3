package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Entity
@Table(name = "PR_PEDIDOS")
@Data
@NoArgsConstructor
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
    @JoinColumn(name = "idCiaUsuarioAlta",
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

    public PrPedidos(Integer id, String uri, Integer idProyecto, Date fechaAlta, Integer idCiaUsuarioAlta, EmEmpleados empAlta) {
        this.id = id;
        this.uri = uri;
        this.idProyecto = idProyecto;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.empleadoAlta = new EmEmpleados(empAlta.getIdCiaEmpleado(), empAlta.getNombre(), empAlta.getPrimerApellido(), empAlta.getSegundoApellido(), empAlta.getEmail());
    }
    public PrPedidos(Integer id, String uri, Integer idProyecto, Date fechaAlta, Integer idCiaUsuarioAlta, EmEmpleados empAlta, Date fechaBaja) {
        this.id = id;
        this.uri = uri;
        this.idProyecto = idProyecto;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.empleadoAlta = new EmEmpleados(empAlta.getIdCiaEmpleado(), empAlta.getNombre(), empAlta.getPrimerApellido(), empAlta.getSegundoApellido(), empAlta.getEmail());
        this.fechaBaja = fechaBaja;
    }
}
