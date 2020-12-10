package es.futurespace.intranet.entity.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.Empleado;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name="EM_PETICIONES_VACACIONES")
public class EmPeticionesVacaciones {

    @Id
    @Column(name = "idPeticionesVacaciones", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idPeticionesVacaciones;

    @ManyToOne
    @JoinColumn(name = "idCiaEmpleado")
    @Type(type = "integer")
    private Empleado empleado;

    @ManyToOne
    @JoinColumn(name = "idEstadoVacaciones")
    @Type(type = "integer")
    private EmEstadosVacaciones estadoVacaciones;

    @Column(name = "fechaInicio")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaInicio;

    @Column(name = "fechaFin")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaFin;

    @Column(name = "fechaAlta")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaAlta;

    @Type(type = "integer")
    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaModi;

    @Type(type = "integer")
    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Type(type = "string")
    @Column(name = "descripcion", length = 300)
    private String descripcion;

    @Type(type = "string")
    @Column(name = "proyectosAsignados", length = 300)
    private String proyectosAsignados;

    /**
     * Constructor por defecto
     */
    public EmPeticionesVacaciones(){}

    /**
     * Constructor creado
     *
     * @param idPeticionesVacaciones el id de las peticiones realizadas para las vacaciones
     * @param empleado idCia del empleado al que se le solicitan las peticiones
     * @param estadoVacaciones id del estado en el que se encuentran las vacaciones
     * @param fechaInicio fecha de inicio de las vacaciones
     * @param fechaFin fecha de fin de las vacaciones
     * @param fechaAlta fecha en el que se registra la solicitud de las vacaciones
     * @param idCiaUsuarioAlta idCia del usuario que solicita las vacaciones
     * @param fechaModi fecha de modificación del registro de solicitud
     * @param idCiaUsuarioModi idCia del usuario que modifica la petición
     * @param descripcion descripción de la solicitud
     * @param proyectosAsignados lista de proyectos que tiene asignados el empleado
     */
    public EmPeticionesVacaciones(Integer idPeticionesVacaciones, Empleado empleado, EmEstadosVacaciones estadoVacaciones,
                                  Date fechaInicio, Date fechaFin, Date fechaAlta, Integer idCiaUsuarioAlta,
                                  Date fechaModi, Integer idCiaUsuarioModi, String descripcion, String proyectosAsignados) {

        this.idPeticionesVacaciones = idPeticionesVacaciones;
        this.empleado = empleado;
        this.estadoVacaciones = estadoVacaciones;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.descripcion = descripcion;
        this.proyectosAsignados = proyectosAsignados;
    }

    /**
     * Constructor creado
     *
     * @param peticionesVacaciones objeto de tipo EmPeticionesVacaciones
     */
    public EmPeticionesVacaciones(EmPeticionesVacaciones peticionesVacaciones) {
        this.idPeticionesVacaciones = peticionesVacaciones.idPeticionesVacaciones;
        this.empleado = peticionesVacaciones.empleado;
        this.estadoVacaciones = peticionesVacaciones.estadoVacaciones;
        this.fechaInicio = peticionesVacaciones.fechaInicio;
        this.fechaFin = peticionesVacaciones.fechaFin;
        this.fechaAlta = peticionesVacaciones.fechaAlta;
        this.idCiaUsuarioAlta = peticionesVacaciones.idCiaUsuarioAlta;
        this.fechaModi = peticionesVacaciones.fechaModi;
        this.idCiaUsuarioModi = peticionesVacaciones.idCiaUsuarioModi;
        this.descripcion = peticionesVacaciones.descripcion;
        this.proyectosAsignados = peticionesVacaciones.proyectosAsignados;
    }

    /**
     * Devuelve el id de las peticiones realizadas para las vacaciones
     * @return idPeticionesVacaciones el id de las peticiones realizadas para las vacaciones
     */
    public Integer getIdPeticionesVacaciones() {
        return idPeticionesVacaciones;
    }

    /**
     * Setea el id de las peticiones realizadas para las vacaciones
     * @param idPeticionesVacaciones el id de las peticiones realizadas para las vacaciones
     */
    public void setIdPeticionesVacaciones(Integer idPeticionesVacaciones) {
        this.idPeticionesVacaciones = idPeticionesVacaciones;
    }

    /**
     * Devuelve el empleado al que se le solicitan las peticiones
     * @return Empleado el empleado al que se le solicitan las peticiones
     */
    public Empleado getEmpleado() {
        return empleado;
    }

    /**
     * Setea el empleado al que se le solicitan las peticiones
     * @param Empleado  del empleado al que se le solicitan las peticiones
     */
    public void setEmpleado(Empleado Empleado) {
        this.empleado = Empleado;
    }

    /**
     * Devuelve el estado en el que se encuentran las vacaciones
     * @return estadoVacaciones id del estado en el que se encuentran las vacaciones
     */
    public EmEstadosVacaciones getEstadoVacaciones() {
        return estadoVacaciones;
    }

    /**
     * Setea el id del estado en el que se encuentran las vacaciones
     * @param estadoVacaciones id del estado en el que se encuentran las vacaciones
     */
    public void setEstadoVacaciones(EmEstadosVacaciones estadoVacaciones) {
        this.estadoVacaciones = estadoVacaciones;
    }

    /**
     * Devuelve la fecha de inicio de las vacaciones
     * @return fechaInicio la fecha de inicio de las vacaciones
     */
    public Date getFechaInicio() {
        return fechaInicio;
    }

    /**
     * Setea la fecha de inicio de las vacaciones
     * @param fechaInicio la fecha de inicio de las vacaciones
     */
    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    /**
     * Devuelve la fecha de fin de las vacaciones
     * @return fechaFin la fecha de fin de las vacaciones
     */
    public Date getFechaFin() {
        return fechaFin;
    }

    /**
     * Setea la fecha de fin de las vacaciones
     * @param fechaFin la fecha de fin de las vacaciones
     */
    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    /**
     * Devuelve la fecha de alta de las vacaciones
     * @return fechaAlta la fecha de alta de las vacaciones
     */
    public Date getFechaAlta() {
        return fechaAlta;
    }

    /**
     * Setea la fecha de alta de las vacaciones
     * @param fechaAlta la fecha de alta de las vacaciones
     */
    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    /**
     * Devuelve el idCia del usuario que solicita las vacaciones
     * @return idCiaUsuarioAlta el idCia del usuario que solicita las vacaciones
     */
    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    /**
     * Setea el idCia del usuario que solicita las vacaciones
     * @param idCiaUsuarioAlta el idCia del usuario que solicita las vacaciones
     */
    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    /**
     * Devuelve la fecha de modificación del registro de solicitud
     * @return fechaModi la fecha de modificación del registro de solicitud
     */
    public Date getFechaModi() {
        return fechaModi;
    }

    /**
     * Setea la fecha de modificación del registro de solicitud
     * @param fechaModi la fecha de modificación del registro de solicitud
     */
    public void setFechaModi(Date fechaModi) {
        this.fechaModi = fechaModi;
    }

    /**
     * Devuelve el idCia del usuario que modifica la petición
     * @return idCiaUsuarioModi el idCia del usuario que modifica la petición
     */
    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    /**
     * Setea el idCia del usuario que modifica la petición
     * @param idCiaUsuarioModi el idCia del usuario que modifica la petición
     */
    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    /**
     * Devuelve la descripción de la solicitud
     * @return descripción la descripción de la solicitud
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Setea la descripción de la solicitud
     * @param descripcion descripción de la solicitud
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Devuelve la lista de proyectos que tiene asignados el empleado
     * @return proyectosAsignados la lista de proyectos que tiene asignados el empleado
     */
    public String getProyectosAsignados() {
        return proyectosAsignados;
    }

    /**
     * Setea la lista de proyectos que tiene asignados el empleado
     * @param proyectosAsignados la lista de proyectos que tiene asignados el empleado
     */
    public void setProyectosAsignados(String proyectosAsignados) {
        this.proyectosAsignados = proyectosAsignados;
    }

    /**
     * Metodo equals de la entidad
     * @param o objeto pasado por parametro para comparar
     * @return false/true el resultado de comparar
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmPeticionesVacaciones that = (EmPeticionesVacaciones) o;
        return Objects.equals(idPeticionesVacaciones, that.idPeticionesVacaciones) && Objects.equals(empleado, that.empleado) && Objects.equals(estadoVacaciones, that.estadoVacaciones) && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin) && Objects.equals(fechaAlta, that.fechaAlta) && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) && Objects.equals(fechaModi, that.fechaModi) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi) && Objects.equals(descripcion, that.descripcion) && Objects.equals(proyectosAsignados, that.proyectosAsignados);
    }

    /**
     * Metodo HashCode de la entidad
     * @return result
     */
    @Override
    public int hashCode() {
        return Objects.hash(idPeticionesVacaciones, empleado, estadoVacaciones, fechaInicio, fechaFin, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, descripcion, proyectosAsignados);
    }

    /**
     * Metodo toString para devolver el contenido del objeto
     * @return EmPeticionesVacaciones el objeto EmPeticionesVacaciones
     */
    @Override
    public String toString() {
        return "EmPeticionesVacaciones{" +
                "idPeticionesVacaciones=" + idPeticionesVacaciones +
                ", idCiaEmpleado=" + empleado +
                ", idEstadoVacaciones=" + estadoVacaciones +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", descripcion='" + descripcion + '\'' +
                ", proyectosAsignados='" + proyectosAsignados + '\'' +
                '}';
    }
}
