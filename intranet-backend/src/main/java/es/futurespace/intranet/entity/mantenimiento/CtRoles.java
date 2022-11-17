package es.futurespace.intranet.entity.mantenimiento;


import lombok.Data;

import javax.persistence.*;
import java.util.Objects;

/**
 * An authority (a security role) used by Spring Security.
 */
@Entity
@Data
@Table(name = "CT_ROLES")
public class CtRoles {

    @Id
    @Column(name="idRol")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idRol;


    @Column(name="nombre")
    private String nombre;

    public CtRoles() {

    }

    public CtRoles(String nombre) {
    	this.nombre = nombre;
	}

    public CtRoles(Integer idRol, String nombre) {
        this.idRol = idRol;
        this.nombre = nombre;
    }

}
