package es.futurespace.intranet.entity.fichajes;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "EM_DATOS_SESION")
@Data
public class EmDatosSesion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idInicioSesion", nullable = false)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "idCiaEmpleado", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Column(name = "idCiaEmpleado", nullable = false)
    private Integer idCiaEmpleado;

    @Column(name = "ultimoInicioSesion", nullable = false)
    private Date ultimoInicioSesion;

    @Column(name = "anteriorInicioSesion", nullable = false)
    private Date anteriorInicioSesion;

    @Column(name = "fechaFinSesion")
    private Date fechaFinSesion; //TODO: No existe en bbdd

    @Column(name = "habilitada")
    private Integer habilitada;

    @Column(name = "iniciosSesionFallidos")
    private Integer iniciosSesionFallidos;

    @Column(name = "fechaDesbloqueo")
    private Date fechaDesbloqueo; //TODO: Not nullable en bbdd
}