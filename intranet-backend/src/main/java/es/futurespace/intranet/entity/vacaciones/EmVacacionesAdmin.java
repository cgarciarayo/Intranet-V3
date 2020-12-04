package es.futurespace.intranet.entity.vacaciones;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "EM_VACACIONES_ADMIN")
public class EmVacacionesAdmin {

    @Id
    @Column(name = "idVacacionesAdmin", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idVacacionesAdmin;

    @Type(type = "string")
    @Column(name = "descripción", length = 300)
    private String descripcion;

    @Column(name = "numVacaciones")
    private Integer numVacaciones;

    @Column(name = "fechaCaducidad")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCaducidad;

    @Type(type = "string")
    @Column(name = "cargadas", length = 2)
    private String cargadas;

    /**
     * Constructor por defecto
     */
    public EmVacacionesAdmin(){}

    /**
     * Constructor creado
     *
     * @param idVacacionesAdmin el id de EM_Vacaciones_Admin
     */
    public EmVacacionesAdmin(Integer idVacacionesAdmin) {
        this.idVacacionesAdmin = idVacacionesAdmin;
    }

    /**
     * Constructor creado
     *
     * @param idVacacionesAdmin el id de EM_Vacaciones_Admin
     * @param descripcion la descripción de EM_Vacaciones_Admin
     * @param numVacaciones el numero de vacaciones de EM_Vacaciones_Admin
     * @param fechaCaducidad la fecha de caducidad de EM_Vacaciones_Admin
     */
    public EmVacacionesAdmin(Integer idVacacionesAdmin, String descripcion, Integer numVacaciones, Date fechaCaducidad) {
        this.idVacacionesAdmin = idVacacionesAdmin;
        this.descripcion = descripcion;
        this.numVacaciones = numVacaciones;
        this.fechaCaducidad = fechaCaducidad;
    }

    /**
     * Constructor creado
     *
     * @param emVacacionesAdmin objeto EmVacacionesAdmin con las variables de la clase
     */
    public EmVacacionesAdmin(EmVacacionesAdmin emVacacionesAdmin){
        this.idVacacionesAdmin = emVacacionesAdmin.idVacacionesAdmin;
        this.descripcion = emVacacionesAdmin.descripcion;
        this.numVacaciones = emVacacionesAdmin.numVacaciones;
        this.fechaCaducidad = emVacacionesAdmin.fechaCaducidad;
        this.cargadas = emVacacionesAdmin.cargadas;
    }

    /**
     * Devuelve idVacacionesAdmin
     * @return idVacacionesAdmin el id de EmVacacionesAdmin
     */
    public Integer getIdVacacionesAdmin() {
        return idVacacionesAdmin;
    }

    /**
     * Setea el idVacacionesAdmin
     * @param idVacacionesAdmin el id de EmVacacionesAdmin
     */
    public void setIdVacacionesAdmin(Integer idVacacionesAdmin) {
        this.idVacacionesAdmin = idVacacionesAdmin;
    }

    /**
     * Devuelve la descripcion
     * @return descripcion la descripcion de EmVacacionesAdmin
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Setea la descripcion
     * @param descripcion descripcion de EmVacacionesAdmin
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Devuelve el numVacaciones
     * @return numVacaciones el numero de vacaciones de EmVacacionesAdmin
     */
    public Integer getNumVacaciones() {
        return numVacaciones;
    }

    /**
     * Setea el numVacaciones
     * @param numVacaciones el numero de vacaciones de EmVacacionesAdmin
     */
    public void setNumVacaciones(Integer numVacaciones) {
        this.numVacaciones = numVacaciones;
    }

    /**
     * Devuelve la fechaCaducidad
     * @return fechaCaducidad la fecha de caducidad de EmVacacionesAdmin
     */
    public Date getFechaCaducidad() {
        return fechaCaducidad;
    }

    /**
     * Setea la fechaCaducidad
     * @param fechaCaducidad la fecha de caducidad de EmVacacionesAdmin
     */
    public void setFechaCaducidad(Date fechaCaducidad) {
        this.fechaCaducidad = fechaCaducidad;
    }

    /**
     * Devuelve si están cargadas o no las vacaciones anuales
     * @return cargadas booleano de si estan cargadas o no las vacaciones
     */
    public String getCargadas() {
        return cargadas;
    }

    /**
     * Setea si están cargadas o no las vacaciones anuales
     * @param cargadas booleano de si estan cargadas o no las vacaciones
     */
    public void setCargadas(String cargadas) {
        this.cargadas = cargadas;
    }

    /**
     * Metodo HashCode de la entidad
     * @return result
     */
    @Override
    public int hashCode() {
        return Objects.hash(idVacacionesAdmin, descripcion, numVacaciones, fechaCaducidad, cargadas);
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
        EmVacacionesAdmin that = (EmVacacionesAdmin) o;
        return Objects.equals(idVacacionesAdmin, that.idVacacionesAdmin) && Objects.equals(descripcion, that.descripcion)
                && Objects.equals(numVacaciones, that.numVacaciones) && Objects.equals(fechaCaducidad, that.fechaCaducidad)
                && Objects.equals(cargadas, that.cargadas);
    }

    /**
     * Metodo toString para devolver el contenido del objeto
     * @return EmVacacionesAdmin el objeto EmVacacionesAdmin
     */
    @Override
    public String toString() {
        return "EmVacacionesAdmin{" +
                "idVacacionesAdmin=" + idVacacionesAdmin +
                ", descripcion='" + descripcion + '\'' +
                ", numVacaciones=" + numVacaciones +
                ", fechaCaducidad=" + fechaCaducidad +
                ", cargadas='" + cargadas + '\'' +
                '}';
    }
}
