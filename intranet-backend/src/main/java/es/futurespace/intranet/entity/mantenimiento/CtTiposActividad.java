package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;

/**
 * Entidad de la tabla CT_TIPOS_ACTIVIDAD con sus columnas correspondientes (idTipoActividad, nombre,fechAlta,
 * idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, fechaBaja, idCiaUsuarioBaja)
 */
@Entity
@Table(name = "CT_TIPOS_ACTIVIDAD")
public class CtTiposActividad {
	
	@Id
    @Column(name = "idTipoActividad", nullable = false)
	@GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idTipoActividad;

	@Type(type = "string")
	@Column(name = "nombre", length = 100, nullable = false)
	private String nombre;
	
	@Column(name = "fechaAlta", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date fechaAlta;

	@Column(name = "idCiaUsuarioAlta", nullable = false)
	private Integer idCiaUsuarioAlta;
	
	@Column(name = "fechaModi")
	@Temporal(TemporalType.TIMESTAMP)
	private Date fechaModi;

	@Column(name = "idCiaUsuarioModi")
	private Integer idCiaUsuarioModi;
	
	@Column(name = "fechaBaja")
	@Temporal(TemporalType.TIMESTAMP)
	private Date fechaBaja;

	@Column(name="idCiaUsuarioBaja")
	private Integer idCiaUsuarioBaja;

	/**
	 * Constructor por defecto
	 */
	public CtTiposActividad(){}

	/**
	 * Constructor creado
	 *
	 * @param ctTiposActividad el objeto tipoActividad
	 */
	public CtTiposActividad(CtTiposActividad ctTiposActividad) {
		this.idTipoActividad = ctTiposActividad.idTipoActividad;
		this.nombre = ctTiposActividad.nombre;
		this.fechaAlta = ctTiposActividad.fechaAlta;
		this.idCiaUsuarioAlta = ctTiposActividad.idCiaUsuarioAlta;
		this.fechaModi = ctTiposActividad.fechaModi;
		this.idCiaUsuarioModi = ctTiposActividad.idCiaUsuarioModi;
		this.fechaBaja = ctTiposActividad.fechaBaja;
		this.idCiaUsuarioBaja = ctTiposActividad.idCiaUsuarioBaja;
	}

	/**
	 * Devuelve el idTipoActividad
	 * @return  idTipoActividad el id del TipoActividad
	 */
	public Integer getIdTipoActividad() {
		return idTipoActividad;
	}

	/**
	 * Setea el idTipoActividad
	 * @param idTipoActividad el id del TipoActividad
	 */
	public void setIdTipoActividad(Integer idTipoActividad) {
		this.idTipoActividad = idTipoActividad;
	}

	/**
	 * Devuelve el nombre
	 * @return nombre el nombre del TipoActividad
	 */
	public String getNombre() {
		return nombre;
	}

	/**
	 * Setea el nombre del TipoActividad
	 * @param nombre el nombre del TipoActividad
	 */
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	/**
	 * Devuelve la fechaAlta
	 * @return fechaAlta la fecha de alta del TipoActividad
	 */
	public Date getFechaAlta() {
		return fechaAlta;
	}

	/**
	 * Setea la fechaAlta
	 * @param fechaAlta la fecha de alta del tipoActividad
	 */
	public void setFechaAlta(Date fechaAlta) {
		this.fechaAlta = fechaAlta;
	}

	/**
	 * Devuelve un idCia del usuario de alta
	 * @return idCiaUsuarioAlta el idCia del usuario de alta
	 */
	public Integer getIdCiaUsuarioAlta() {
		return idCiaUsuarioAlta;
	}

	/**
	 * Setea el idCia del usuario de alta
	 * @param idCiaUsuarioAltad el idCia del usuario de alta
	 */
	public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAltad) {
		this.idCiaUsuarioAlta = idCiaUsuarioAltad;
	}

	/**
	 * Devuelve la fecha de modificacion del TipoActividad
	 * @return fechaModi la fecha de modificacion del TipoActividad
	 */
	public Date getFechaModi() {
		return fechaModi;
	}

	/**
	 * Setea la fecha de modificacion del TipoActividad
	 * @param fechaModi la fecha de modificacion del TipoActividad
	 */
	public void setFechaModi(Date fechaModi) {
		this.fechaModi = fechaModi;
	}

	/**
	 * Devuelve el idCia del usuario de modificacion
	 * @return idCiaUsuarioModi el idCia del usuario de modificacion
	 */
	public Integer getIdCiaUsuarioModi() {
		return idCiaUsuarioModi;
	}

	/**
	 * Setea el idCia del usuario de modificacion
	 * @param idCiaUsuarioModi el idCia del usuario de modificacion
	 */
	public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
		this.idCiaUsuarioModi = idCiaUsuarioModi;
	}

	/**
	 * Devuelve la fecha de baja del tipoActividad
	 * @return fechaBaja la fecha de baja del tipoActividad
	 */
	public Date getFechaBaja() {
		return fechaBaja;
	}

	/**
	 * Setea la fecha de baja del tipoActividad
	 * @param fechaBaja la fecha de baja del tipoActividad
	 */
	public void setFechaBaja(Date fechaBaja) {
		this.fechaBaja = fechaBaja;
	}

	/**
	 * Devuelve el idCia del usuario de baja
	 * @return idCiaUsuarioBaja el idCia del usuario de baja
	 */
	public Integer getIdCiaUsuarioBaja() {
		return idCiaUsuarioBaja;
	}

	/**
	 * Setea el el idCia del usuario de baja
	 * @param idCiaUsuarioBaja el idCia del usuario de baja
	 */
	public void setIdCiaUsuarioBaja(Integer idCiaUsuarioBaja) {
		this.idCiaUsuarioBaja = idCiaUsuarioBaja;
	}

	/**
	 * Registra la fecha de alta como la hora actual
	 */
	@PrePersist
    public void prePersist() {
        this.fechaAlta = new Date(System.currentTimeMillis());
    }

	/**
	 * Registra la fecha de modificacion como la hora actual
	 */
	@PreUpdate
    public void preUpdate() {
        this.fechaModi = new Date(System.currentTimeMillis());
    }

	/**
	 * Metodo HashCode de la entidad
	 * @return result
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((nombre == null) ? 0 : nombre.hashCode());
		result = prime * result + ((fechaAlta == null) ? 0 : fechaAlta.hashCode());
		result = prime * result + ((fechaBaja == null) ? 0 : fechaBaja.hashCode());
		result = prime * result + ((fechaModi == null) ? 0 : fechaModi.hashCode());
		result = prime * result + ((idTipoActividad == null) ? 0 : idTipoActividad.hashCode());
		result = prime * result + ((idCiaUsuarioAlta == null) ? 0 : idCiaUsuarioAlta.hashCode());
		result = prime * result + ((idCiaUsuarioModi == null) ? 0 : idCiaUsuarioModi.hashCode());
		return result;
	}

	/**
	 * Metodo equals de la entidad
	 * @param obj objeto pasado por parametro para comparar
	 * @return false/true el resultado de comparar
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		CtTiposActividad other = (CtTiposActividad) obj;
		if (nombre == null) {
			if (other.nombre != null)
				return false;
		} else if (!nombre.equals(other.nombre))
			return false;
		if (fechaAlta == null) {
			if (other.fechaAlta != null)
				return false;
		} else if (!fechaAlta.equals(other.fechaAlta))
			return false;
		if (fechaBaja == null) {
			if (other.fechaBaja != null)
				return false;
		} else if (!fechaBaja.equals(other.fechaBaja))
			return false;
		if (fechaModi == null) {
			if (other.fechaModi != null)
				return false;
		} else if (!fechaModi.equals(other.fechaModi))
			return false;
		if (idTipoActividad == null) {
			if (other.idTipoActividad != null)
				return false;
		} else if (!idTipoActividad.equals(other.idTipoActividad))
			return false;
		if (idCiaUsuarioAlta == null) {
			if (other.idCiaUsuarioAlta != null)
				return false;
		} else if (!idCiaUsuarioAlta.equals(other.idCiaUsuarioAlta))
			return false;
		if (idCiaUsuarioModi == null) {
			return other.idCiaUsuarioModi == null;
		} else return idCiaUsuarioModi.equals(other.idCiaUsuarioModi);
	}

	/**
	 * Metodo toString para devolver el contenido del objeto
	 * @return CtTiposActividad el objeto tipoActividad
	 */
	@Override
	public String toString() {
		return "CtTiposActividad{" +
				"idTipoActividad=" + idTipoActividad +
				", nombre='" + nombre + '\'' +
				", fechaAlta=" + fechaAlta +
				", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
				", fechaModi=" + fechaModi +
				", idCiaUsuarioModi=" + idCiaUsuarioModi +
				", fechaBaja=" + fechaBaja +
				", idCiaUsuarioBaja=" + idCiaUsuarioBaja +
				'}';
	}
}
