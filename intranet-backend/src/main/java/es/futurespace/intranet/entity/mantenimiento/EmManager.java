package es.futurespace.intranet.entity.mantenimiento;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.entity.oficinas.CtOficinas;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "EM_EMPLEADOS")
@Data
@NoArgsConstructor
public class EmManager implements Serializable {
    @Id
    @Column(name = "idEmpleado", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEmpleado;

    @Column(name = "idCiaEmpleado", nullable = false)
    private Integer idCiaEmpleado;

    @Column(name = "idCiaManager")
    private Integer idCiaManager;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "primerApellido", nullable = false)
    private String primerApellido;

    @Column(name = "segundoApellido")
    private String segundoApellido;

    @Column(name = "email")
    private String email;

    @Column(name = "idUnidadEjecucion", nullable = false)
    private Integer idUnidadEjecucion;

    @Column(name = "idPuesto")
    private Integer idPuesto;

    @Column(name = "horasSemanales")
    private BigDecimal horasSemanales;

    @Column(name = "fechaAltaCia")
    private Date fechaAltaCia;

    @Column(name = "fechaBajaCia")
    private Date fechaBajaCia;

    @Column(name = "diasVacacionesPasado")
    private Integer diasVacacionesPasado;

    @Column(name = "vacacionesPasadoNoCaducan")
    private boolean vacacionesPasadoNoCaducan;

    @Column(name = "diasVacacionesPresente")
    private Integer diasVacacionesPresente;

    @Column(name = "diasVacacionesFuturo")
    private Integer diasVacacionesFuturo;

    @Column(name = "diasSobreesfuerzo")
    private Integer diasSobreesfuerzo;

    @Column(name = "diasVacacionesTotales")
    private Integer diasVacacionesTotal;

    @Column(name = "cuentaBancaria")
    private String cuentaBancaria;

    @Column(name = "idOficina")
    private Integer idOficina;

    @Column(name = "tarjeta")
    private String tarjeta;

    @Column(name = "accesoCPD", nullable = false)
    private boolean accesoCPD;

    @Column(name = "accesoAlmacen", nullable = false)
    private boolean accesoAlmacen;

    @Column(name = "excluidoNotificaciones")
    private boolean excluidoNotificaciones;

    @Column(name = "fechaAlta", insertable = false)
    private java.util.Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi", insertable = false)
    private java.util.Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @ManyToOne
    @JoinColumn(name = "idOficina", nullable = false,
            referencedColumnName = "idOficina", insertable = false, updatable = false)
    private CtOficinas oficina;

    @ManyToOne
    @JoinColumn(name = "idPuesto", nullable = false,
            referencedColumnName = "idPuesto", insertable = false, updatable = false)
    private CtPuestos puesto;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "EM_ROLES_EMPLEADO",
            joinColumns = {@JoinColumn(name = "idCiaEmpleado", referencedColumnName = "idCiaEmpleado")},
            inverseJoinColumns = {@JoinColumn(name = "idRol", referencedColumnName = "idRol")})
    private List<CtRoles> roles = new ArrayList<>();

    /**
     * Método para convertir un EmManager en un EmEmpleado
     * @return un objeto EmEmpleados
     */
    public EmEmpleados toEmEmpleado(){
        ObjectMapper mapper = new ObjectMapper();
        return mapper.convertValue(this,EmEmpleados.class);
    }
}
