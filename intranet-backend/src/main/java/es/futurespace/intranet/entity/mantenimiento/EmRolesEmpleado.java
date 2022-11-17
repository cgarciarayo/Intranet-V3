package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Data
@Table(name = "EM_ROLES_EMPLEADO")
public class EmRolesEmpleado {

    @Id
    @Column(name="idRolEmpleado")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idRolEmpleado;

    @Column(name="idCiaEmpleado")
    private Integer idCiaEmpleado;

    @Column(name="idRol")
    private Integer idRol;

    @Column(name="fechaAlta")
    private Date fechaAlta;

    @Column(name="idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta;

    @ManyToOne
    @JoinColumn(name= "idRol", nullable = false,
            referencedColumnName = "idRol", insertable = false, updatable = false)
    private CtRoles ctRoles;

}
