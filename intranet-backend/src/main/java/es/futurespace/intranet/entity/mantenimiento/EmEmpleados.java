package es.futurespace.intranet.entity.mantenimiento;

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
public class EmEmpleados implements Serializable {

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

    @Column(name = "esManager")
    private boolean esManager;

    @Column(name = "fechaAlta", insertable = false)
    private java.util.Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi", insertable = false)
    private java.util.Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    private java.util.Date fechaBaja;

    @ManyToOne
    @JoinColumn(name = "idCiaManager",
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmManager manager;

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

    public EmEmpleados(String nombre, String primerApellido, String segundoApellido) {
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
    }

    public EmEmpleados(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String email) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
    }

    public EmEmpleados(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String email, Integer idPuesto, CtPuestos puesto) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
        this.idPuesto = idPuesto;
        this.puesto = puesto;
    }

    public EmEmpleados(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String email, CtOficinas oficina, CtPuestos puesto) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
        this.oficina = oficina;
        this.puesto = puesto;
    }

    public EmEmpleados(Integer idEmpleado, Integer idCiaEmpleado, Integer idCiaManager, String nombre, String primerApellido, String segundoApellido, String email) {
        this.idEmpleado = idEmpleado;
        this.idCiaEmpleado = idCiaEmpleado;
        this.idCiaManager = idCiaManager;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
    }

    public EmEmpleados(Integer idEmpleado, Integer idCiaEmpleado, Integer idCiaManager, String nombre, String primerApellido, String segundoApellido, String email,
                       Integer idPuesto, BigDecimal horasSemanales, java.util.Date fechaAltaCia, java.util.Date fechaBajaCia, Integer diasVacacionesPasado,
                       boolean vacacionesPasadoNoCaducan, Integer diasVacacionesPresente, Integer diasVacacionesFuturo, Integer idOficina, String tarjeta,
                       boolean accesoCPD, boolean accesoAlmacen, boolean excluidoNotificaciones) {
        this.idEmpleado = idEmpleado;
        this.idCiaEmpleado = idCiaEmpleado;
        this.idCiaManager = idCiaManager;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
        this.idPuesto = idPuesto;
        this.horasSemanales = horasSemanales;
        this.fechaAltaCia = fechaAltaCia != null ? new Date(fechaAltaCia.getTime()) : null;
        this.fechaBajaCia = fechaBajaCia != null ? new Date(fechaBajaCia.getTime()) : null;
        this.diasVacacionesPasado = diasVacacionesPasado;
        this.vacacionesPasadoNoCaducan = vacacionesPasadoNoCaducan;
        this.diasVacacionesPresente = diasVacacionesPresente;
        this.diasVacacionesFuturo = diasVacacionesFuturo;
        this.idOficina = idOficina;
        this.tarjeta = tarjeta;
        this.accesoCPD = accesoCPD;
        this.accesoAlmacen = accesoAlmacen;
        this.excluidoNotificaciones = excluidoNotificaciones;
        this.fechaAlta = fechaAlta != null ? new Date(fechaAlta.getTime()) : null;
        this.fechaBaja = fechaBaja != null ? new Date(fechaBaja.getTime()) : null;
    }
    public EmEmpleados(Integer idEmpleado, Integer idCiaEmpleado, Integer idCiaManager, String nombre, String primerApellido, String segundoApellido, String email,
                       Integer idPuesto, BigDecimal horasSemanales, java.util.Date fechaAltaCia, java.util.Date fechaBajaCia, Integer diasVacacionesPasado,
                       boolean vacacionesPasadoNoCaducan, Integer diasVacacionesPresente, Integer diasVacacionesFuturo, Integer idOficina, String tarjeta,
                       boolean accesoCPD, boolean accesoAlmacen, boolean excluidoNotificaciones, boolean esManager) {
        this.idEmpleado = idEmpleado;
        this.idCiaEmpleado = idCiaEmpleado;
        this.idCiaManager = idCiaManager;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
        this.idPuesto = idPuesto;
        this.horasSemanales = horasSemanales;
        this.fechaAltaCia = fechaAltaCia != null ? new Date(fechaAltaCia.getTime()) : null;
        this.fechaBajaCia = fechaBajaCia != null ? new Date(fechaBajaCia.getTime()) : null;
        this.diasVacacionesPasado = diasVacacionesPasado;
        this.vacacionesPasadoNoCaducan = vacacionesPasadoNoCaducan;
        this.diasVacacionesPresente = diasVacacionesPresente;
        this.diasVacacionesFuturo = diasVacacionesFuturo;
        this.idOficina = idOficina;
        this.tarjeta = tarjeta;
        this.accesoCPD = accesoCPD;
        this.accesoAlmacen = accesoAlmacen;
        this.excluidoNotificaciones = excluidoNotificaciones;
        this.esManager = esManager;
        this.fechaAlta = fechaAlta != null ? new Date(fechaAlta.getTime()) : null;
        this.fechaBaja = fechaBaja != null ? new Date(fechaBaja.getTime()) : null;
    }
}
