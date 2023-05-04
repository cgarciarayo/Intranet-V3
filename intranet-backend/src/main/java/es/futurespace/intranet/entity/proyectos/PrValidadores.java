package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "PR_VALIDADORES")
@Data
public class PrValidadores implements Serializable {

    @Id
    @Column(name = "idValidador", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idValidador;

    @Column(name = "idCiaEmpleado")
    private Integer idCiaEmpleado;

    @ManyToOne
    @JoinColumn(name = "idCiaEmpleado",
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Column(name = "idProyecto")
    private Integer idProyecto;

    @ManyToOne
    @JoinColumn(name = "idProyecto",
            referencedColumnName = "idProyecto", insertable = false, updatable = false)
    private PrProyectos proyecto;

    @Column(name = "fechaInicio")
    private java.sql.Date fechaInicio; //TODO: JAVA SQL DATE!

    @Column(name = "fechaFin")
    private java.sql.Date fechaFin;

    @Column(name = "fechaAlta")
    private java.util.Date fechaAlta; //TODO: Not nullable en bbdd

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;
}
