package es.futurespace.intranet.entity.proyectos;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.sql.Date;
import java.util.Objects;


@Data
@Entity
@Table(name = "PR_EQUIPOS_TRABAJO")
public class PrEquiposTrabajo implements Serializable{

    private static final long serialVersionUID = 1L;

    @Id
    @Type(type = "integer")
    @Column(name = "idEquipoTrabajo", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idEquipoTrabajo;

    @Column(name="idCiaEmpleado")
    private Integer idCiaEmpleado;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name="idCiaEmpleado",referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Column(name="idProyecto")
    private Integer idProyecto;

    @ManyToOne
    @JoinColumn(name="idProyecto", nullable = false, referencedColumnName = "idProyecto", insertable = false, updatable = false)
    private PrProyectos proyecto;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaAlta", nullable = false)
    private java.util.Date fechaAlta;

    @NotNull
    @Column(name="idCiaUsuarioAlta", length = 4, nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaModi")
    private java.util.Date fechaModi;

    @Column(name="idCiaUsuarioModi", length = 4)
    private Integer idCiaUsuarioModi;

    @Column(name="dedicacion", length = 3)
    private Integer dedicacion;

    @Column(name="fechaInicio")
    private Date fechaInicio;

    @Column(name="fechaFin")
    private Date fechaFin;

    public PrEquiposTrabajo() { }

    public PrEquiposTrabajo(Integer idEquipoTrabajo, EmEmpleados empleado, Integer dedicacion){
        this.idEquipoTrabajo=idEquipoTrabajo;
        this.empleado = new EmEmpleados(empleado.getIdCiaEmpleado(), empleado.getNombre(), empleado.getPrimerApellido(), empleado.getSegundoApellido(), empleado.getEmail());
        this.dedicacion=dedicacion;
    }

    public PrEquiposTrabajo (PrEquiposTrabajo cmproyectosEmpleados){
        this.idEquipoTrabajo = cmproyectosEmpleados.idEquipoTrabajo;
        this.empleado = cmproyectosEmpleados.empleado;
        this.proyecto = cmproyectosEmpleados.proyecto;
        this.dedicacion=cmproyectosEmpleados.dedicacion;
        this.idCiaUsuarioAlta = cmproyectosEmpleados.idCiaUsuarioAlta;
        this.idCiaUsuarioModi = cmproyectosEmpleados.idCiaUsuarioModi;
        this.fechaAlta = cmproyectosEmpleados.fechaAlta;
        this.fechaModi = cmproyectosEmpleados.fechaModi;
    }
}
