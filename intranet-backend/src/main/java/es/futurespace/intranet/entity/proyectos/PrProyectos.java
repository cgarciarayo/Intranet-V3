package es.futurespace.intranet.entity.proyectos;


import es.futurespace.intranet.entity.mantenimiento.*;
import lombok.Data;

import javax.persistence.*;
import java.sql.Date;
import java.util.Objects;


@Entity
@Data
@Table(name = "PR_PROYECTOS")
public class PrProyectos {

    @Id
    @Column(name = "idProyecto", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idProyecto;

    @Column(name = "nombre", length = 125, nullable = false)
    private String nombre;

    @Column(name = "fechaInicio")
    private Date fechaInicio;

    @Column(name = "fechaFin")
    private Date fechaFin;

    @Column(name = "fechaGarantia")
    private Date fechaGarantia;

    @Column(name = "fechaKickOff")
    private Date fechaKickOff;

    @Column(name = "lugar", length = 30)
    private String lugar;

    @Column(name = "observaciones", length = 300)
    private String observaciones;

    @Column(name="idTipoProyecto")
    private Integer idTipoProyecto;

    @ManyToOne
    @JoinColumn(name="idTipoProyecto",
            referencedColumnName = "idTipoProyecto",insertable = false,updatable = false)
    private CtTiposProyecto tipoProyecto;

    @Column(name= "idProyectoPadre")
    private Integer idProyectoPadre;

    @ManyToOne
    @JoinColumn(name="idProyectoPadre",
            referencedColumnName = "idProyecto",insertable = false,updatable = false)
    private PrProyectos proyectoPadre;

    @Column(name="idCliente")
    private Integer idCliente;

    @ManyToOne
    @JoinColumn(name="idCliente",
            referencedColumnName = "idCliente",insertable = false,updatable = false)
    private ClClientes cliente;

    @Column(name="idCompania")
    private Integer idCompania;

    @ManyToOne
    @JoinColumn(name="idCompania",
            referencedColumnName = "idCompania",insertable = false,updatable = false)
    private CoCompania compania;

    @Column(name="idUnidadEjecucion")
    private Integer idUnidadEjecucion;

    @ManyToOne
    @JoinColumn(name = "idUnidadEjecucion",
            referencedColumnName = "idUnidadEjecucion",insertable = false,updatable = false)
    private CtUnidadesEjecucion unidadEjecucion;

    @Column(name="idCiaRT")
    private Integer idCiaRT;

    @ManyToOne
    @JoinColumn(name="idCiaRT",
            referencedColumnName = "idCiaEmpleado",insertable = false,updatable = false)
    private EmEmpleados responsableTecnico;

    @Column(name="idCiaRC")
    private Integer idCiaRC;

    @ManyToOne
    @JoinColumn(name="idCiaRC",
            referencedColumnName = "idCiaEmpleado",insertable = false,updatable = false)
    private EmEmpleados responsableComercial;

    @Column(name="idEstadoProyecto")
    private Integer idEstadoProyecto;

    @ManyToOne
    @JoinColumn(name="idEstadoProyecto",
            referencedColumnName = "idEstadoProyecto",insertable = false,updatable = false)
    private CtEstadosProyecto estadoProyecto;

    @Column(name="idTipoDesarrollo")
    private Integer idTipoDesarrollo;

    @ManyToOne
    @JoinColumn(name="idTipoDesarrollo",
            referencedColumnName = "idTipoDesarrollo",insertable = false,updatable = false)
    private CtTiposDesarrollo tipoDesarrollo;

    @Column(name="idTipoGestorDocumental")
    private Integer idTipoGestorDocumental;

    @ManyToOne
    @JoinColumn(name="idTipoGestorDocumental",
            referencedColumnName = "idTipoGestorDocumental",insertable = false,updatable = false)
    private CtTiposGestorDocumental tipoGestorDocumental;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaAlta")
    private java.util.Date fechaAlta  = new java.util.Date(System.currentTimeMillis());

    @Column(name = "idCiaUsuarioAlta",  nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 30)
    private Integer idCiaUsuarioModi;

    public PrProyectos(){
    }

    public PrProyectos(Integer idProyecto, String nombre) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
    }

    public PrProyectos(Integer idProyecto, String nombre, Integer idCiaRT) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.idCiaRT = idCiaRT;
    }

    public PrProyectos(Integer idProyecto, String nombre, java.util.Date fechaInicio, java.util.Date fechaFin, String estado) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = new Date(fechaInicio.getTime());
        if (fechaFin != null) {
            this.fechaFin = new Date(fechaFin.getTime());
        }
        else {
            this.fechaFin = null;
        }
        this.estadoProyecto = new CtEstadosProyecto();
        this.estadoProyecto.setNombre(estado);
    }

    public PrProyectos(Integer idProyecto, String nombre, Integer idProyectoPadre, CtUnidadesEjecucion unidadEjecucion,
                       ClClientes cliente) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.idProyectoPadre = idProyectoPadre;
        this.unidadEjecucion = unidadEjecucion;
        this.cliente = cliente;
    }

    public PrProyectos(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin, Date fechaGarantia, String lugar, String observaciones, Integer idTipoProyecto, Integer idProyectoPadre, Integer idCliente, Integer idUnidadEjecucion, Integer idCiaRT, Integer idCiaRC, Integer idEstadoProyecto, Integer idTipoDesarrollo, Integer idTipoGestorDocumental) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.idTipoProyecto = idTipoProyecto;
        this.idProyectoPadre = idProyectoPadre;
        this.idCliente = idCliente;
        this.idUnidadEjecucion = idUnidadEjecucion;
        this.idCiaRT = idCiaRT;
        this.idCiaRC = idCiaRC;
        this.idEstadoProyecto = idEstadoProyecto;
        this.idTipoDesarrollo = idTipoDesarrollo;
        this.idTipoGestorDocumental = idTipoGestorDocumental;
    }

    public PrProyectos(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin, Date fechaGarantia, Date fechaKickOff, String lugar, String observaciones, Integer idTipoProyecto, CtTiposProyecto tipoProyecto, Integer idProyectoPadre, PrProyectos proyectoPadre, Integer idCliente, ClClientes cliente, Integer idCompania, CoCompania compania, Integer idUnidadEjecucion, CtUnidadesEjecucion unidadEjecucion, Integer idCiaRT, EmEmpleados responsableTecnico, Integer idCiaRC, EmEmpleados responsableComercial, Integer idEstadoProyecto, CtEstadosProyecto estadoProyecto, Integer idTipoDesarrollo, CtTiposDesarrollo tipoDesarrollo, Integer idTipoGestorDocumental, CtTiposGestorDocumental tipoGestorDocumental, java.util.Date fechaAlta, Integer idCiaUsuarioAlta, java.util.Date fechaModi, Integer idCiaUsuarioModi) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
        this.fechaKickOff = fechaKickOff;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.idTipoProyecto = idTipoProyecto;
        this.tipoProyecto = tipoProyecto;
        this.idProyectoPadre = idProyectoPadre;
        this.proyectoPadre = proyectoPadre;
        this.idCliente = idCliente;
        this.cliente = cliente;
        this.idCompania = idCompania;
        this.compania = compania;
        this.idUnidadEjecucion = idUnidadEjecucion;
        this.unidadEjecucion = unidadEjecucion;
        this.idCiaRT = idCiaRT;
        this.responsableTecnico = responsableTecnico;
        this.idCiaRC = idCiaRC;
        this.responsableComercial = responsableComercial;
        this.idEstadoProyecto = idEstadoProyecto;
        this.estadoProyecto = estadoProyecto;
        this.idTipoDesarrollo = idTipoDesarrollo;
        this.tipoDesarrollo = tipoDesarrollo;
        this.idTipoGestorDocumental = idTipoGestorDocumental;
        this.tipoGestorDocumental = tipoGestorDocumental;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public PrProyectos(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin, Date fechaGarantia, String lugar, String observaciones, Integer idTipoProyecto, Integer idProyectoPadre, Integer idCliente, Integer idUnidadEjecucion, Integer idCiaRT, Integer idCiaRC, Integer idEstadoProyecto, Integer idTipoDesarrollo, Integer idTipoGestorDocumental, Integer idCompania, Date fechaKickOff) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGarantia = fechaGarantia;
        this.fechaKickOff = fechaKickOff;
        this.lugar = lugar;
        this.observaciones = observaciones;
        this.idTipoProyecto = idTipoProyecto;
        this.idProyectoPadre = idProyectoPadre;
        this.idCliente = idCliente;
        this.idCompania = idCompania;
        this.idUnidadEjecucion = idUnidadEjecucion;
        this.idCiaRT = idCiaRT;
        this.idCiaRC = idCiaRC;
        this.idEstadoProyecto = idEstadoProyecto;
        this.idTipoDesarrollo = idTipoDesarrollo;
        this.idTipoGestorDocumental = idTipoGestorDocumental;
    }

    public static PrProyectos getProjectLimited(PrProyectos proyecto) {
        Integer idProyectoAux = proyecto.getIdProyecto();
        String nombreAux = proyecto.getNombre();
        Integer idProyectoPadreAux = proyecto.getIdProyectoPadre();
        CtUnidadesEjecucion unidadEjecucionAux = proyecto.unidadEjecucion;
        ClClientes clienteAux = proyecto.cliente;
        return new PrProyectos(idProyectoAux, nombreAux, idProyectoPadreAux, unidadEjecucionAux,clienteAux);
    }
}
