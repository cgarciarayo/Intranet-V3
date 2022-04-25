package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;

@Entity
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

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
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

    public EmEmpleados getEmpleadoAlta() {
        return empleadoAlta;
    }

    public void setEmpleadoAlta(EmEmpleados empleadoAlta) {
        this.empleadoAlta = empleadoAlta;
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

    public Integer getIdCiaUsuarioBaja() {
        return idCiaUsuarioBaja;
    }

    public void setIdCiaUsuarioBaja(Integer idCiaUsuarioBaja) {
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }

    public PrProyectos getProyecto() {
        return proyecto;
    }

    public void setProyecto(PrProyectos proyecto) {
        this.proyecto = proyecto;
    }
}
