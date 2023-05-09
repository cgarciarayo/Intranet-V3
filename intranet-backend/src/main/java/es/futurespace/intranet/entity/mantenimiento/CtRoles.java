package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

/**
 * An authority (a security role) used by Spring Security.
 */
@Entity
@Table(name = "CT_ROLES")
@Data
@NoArgsConstructor
public class CtRoles {

    @Id
    @Column(name = "idRol")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idRol;

    @Column(name = "nombre")
    private String nombre; //TODO: Not nullable en bbdd

    public CtRoles(String nombre) {
        this.nombre = nombre;
    }

    public CtRoles(Integer idRol, String nombre) {
        this.idRol = idRol;
        this.nombre = nombre;
    }
}
