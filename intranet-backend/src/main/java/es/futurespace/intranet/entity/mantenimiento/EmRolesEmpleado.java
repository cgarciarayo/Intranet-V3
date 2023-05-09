package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "EM_ROLES_EMPLEADO")
@Data
public class EmRolesEmpleado {

    @Id
    @Column(name = "idRolEmpleado")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idRolEmpleado;

    @Column(name = "idCiaEmpleado")
    private Integer idCiaEmpleado;

    @Column(name = "idRol")
    private Integer idRol; //TODO: Not nullable en bbdd

    @Column(name = "fechaAlta")
    private Date fechaAlta; //TODO: Not nullable en bbdd

    @Column(name = "idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta; //TODO: Not nullable en bbdd

    @ManyToOne
    @JoinColumn(name = "idRol", nullable = false,
            referencedColumnName = "idRol", insertable = false, updatable = false)
    private CtRoles ctRoles;
}
