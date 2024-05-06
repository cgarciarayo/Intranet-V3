package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;

import jakarta.persistence.*;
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

    @Column(name = "idRol",nullable = false)
    private Integer idRol;

    @Column(name = "fechaAlta",nullable = false,insertable = false,updatable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta",nullable = false)
    private Integer idCiaUsuarioAlta;

    @ManyToOne
    @JoinColumn(name = "idRol", nullable = false,
            referencedColumnName = "idRol", insertable = false, updatable = false)
    private CtRoles ctRoles;
}
