package es.futurespace.intranet.entity.mantenimiento;


import javax.persistence.*;


import org.hibernate.annotations.Type;

import java.util.Date;

@Entity
@Table(name="CT_TIPOS_CLIENTE")
public class CtTipoCliente {
	@Id
    @Column(name="idTiposCli", nullable = false)
	@GeneratedValue(strategy=GenerationType.AUTO)
	@Type(type="integer")
    private Integer idTiposCliente;

	@Column(name="nombre", nullable = false)
	@Type(type="string")
	private String nombre;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaAlta", nullable = false)
    private Date fechaAlta;
	
	@Column(name="idCiaUsuarioAlta", nullable = false)
	private Integer idCiaUsuarioAlta;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaModificacion")
    private Date fechaModificacion;
	
	@Column(name="idCiausuarioModificacion")
	private Integer idCiaUsuarioModificacion;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaBaja")
    private Date fechaBaja;

	@Column(name="idCiaUsuarioBaja")
	private Integer idCiaUsuarioBaja;

	public CtTipoCliente (){ }

	/**
	 * Contructor de la clase TipoCliente que incluye el Id de tipo cliente
	 * @param idTiposCliente idetnificador que se autogenera en la BDD por cada nuevo tipo de cliente
	 * @param nombre nombre del tipo de cliente
	 * @param fechaAlta fecha en la que se crea un nuevo tipo de cliente
	 * @param idCiaUsuarioAlta idCia del usuario que genera el tipo de cliente
	 * @param fechaModificacion fecha de modificación del tippo cliente que inicialmente será null.
	 * @param idCiaUsuarioModificacion usuario que modficia el tipo cliente
	 * @param fechaBaja fecha de baja que inicialmente será null y solo varía en caso de dar de baja el tipo cliente
	 * @param idCiaUsuarioBaja usuario que da de baja el tipo cliente
	 */
	public CtTipoCliente(Integer idTiposCliente, String nombre, Date fechaAlta, Integer idCiaUsuarioAlta, Date fechaModificacion,
			Integer idCiaUsuarioModificacion, Date fechaBaja, Integer idCiaUsuarioBaja) {
		super();
		this.idTiposCliente = idTiposCliente;
		this.nombre = nombre;
		this.fechaAlta = fechaAlta;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
		this.fechaModificacion = fechaModificacion;
		this.idCiaUsuarioModificacion = idCiaUsuarioModificacion;
		this.fechaBaja = fechaBaja;
		this.idCiaUsuarioBaja=idCiaUsuarioBaja;
	}

	/**
	 * Constructor de tipo cliente
	 * @param nombre nombre del tipo cliente
	 * @param fechaAlta fecha en la que se crea un nuevo tipo de cliente
	 * @param idCiaUsuarioAlta idCia del usuario que genera el tipo de cliente
	 * @param fechaModificacion fecha de modificación del tippo cliente que inicialmente será null.
	 * @param idCiaUsuarioModificacion usuario que modficia el tipo cliente
	 * @param fechaBaja fecha de baja que inicialmente será null y solo varía en caso de dar de baja el tipo cliente
	 * @param idCiaUsuarioBaja usuario que da de baja el tipo cliente
	 */
	public CtTipoCliente(String nombre, Date fechaAlta, Integer idCiaUsuarioAlta, Date fechaModificacion,
					   Integer idCiaUsuarioModificacion, Date fechaBaja, Integer idCiaUsuarioBaja) {
		super();
		this.nombre = nombre;
		this.fechaAlta = fechaAlta;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
		this.fechaModificacion = fechaModificacion;
		this.idCiaUsuarioModificacion = idCiaUsuarioModificacion;
		this.fechaBaja = fechaBaja;
		this.idCiaUsuarioBaja=idCiaUsuarioBaja;
	}

	/**
	 * Clase que devuelve el identificador de tipo cliente
	 * @return Integer con el identificador de tipo cliente
	 */

	public Integer getIdTiposCliente() {
		return idTiposCliente;
	}

	/**
	 * Modifica el identificador de tipo cliente
	 * @param idTiposCliente Integer con el nuevo identificador que se quiere modificar
	 */
	public void setIdTiposCliente(Integer idTiposCliente) {
		this.idTiposCliente = idTiposCliente;
	}

	/**
	 * Clase que devuevle el nombre de tipo cliente
	 * @return String con el nombre del tipo cliente
	 */

	public String getNombre() {
		return nombre;
	}

	/**
	 * modifica el nombre del tipo cliente
	 * @param nombre String con el nuevo nombre que queremos para el tipo cliente
	 */

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	/**
	 * Devuelve la fecha de alta del tipo cliente
	 * @return devuelve la fecha de alta de tipo cliente que se genera al dar de alta un tipo cliente en la base de datos
	 */

	public Date getFechaAltaAlta() {
		return fechaAlta;
	}

	/**
	 * Modificar la fecha de alta
	 * @param fechaAlta Date con la nueva fecha de alta que queremos generar
	 */

	public void setFechaAlta(Date fechaAlta) {
		this.fechaAlta = fechaAlta;
	}

	/**
	 * Devuelve el usuario de alta del tipo cleinte
	 * @return Integer con el dientificador de usuario que da de alta un tipo cliente
	 */

	public Integer getIdCiaUsuarioAlta() {
		return idCiaUsuarioAlta;
	}

	/**
	 * Modifica el usuario que da de alta un tipo cliente
	 * @param idCiaUsuarioAlta Integer con el idCia del usuario que queremos modificar
	 */

	public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
	}

	/**
	 * Devuelve la fecha de moficiación del tipo usuario
	 * @return Date con la fecha de modificación de un tipo cliente que se genera en la BDD
	 */

	public Date getFechaModificacion() {
		return fechaModificacion;
	}

	/**
	 * Modifica la fecha de modificación de un tipo cliente
	 * @param fechaModificacion Date con la nueva fecha de modificación
	 */
	public void setFechaModificacion(Date fechaModificacion) {
		this.fechaModificacion = fechaModificacion;
	}

	/**
	 * Devuelve el usuario que ha realizado al modificación de un tipo cliente
	 * @return Integer con el identificador del usuario que ha modificado un tipo cliente
	 */
	public Integer getIdCiaUsuarioModificacion() {
		return idCiaUsuarioModificacion;
	}

	/**
	 * Modifica el usuario que ha modificado un tipo cliente
	 * @param idCiaUsuarioModificacion Integer con el nuevo usuario que ha modificado un tipo cliente
	 */
	public void setIdCiaUsuarioModificacion(Integer idCiaUsuarioModificacion) {
		this.idCiaUsuarioModificacion = idCiaUsuarioModificacion;
	}

	/**
	 * Devuelve la fecha de baja de un tipo cliente
	 * @return Date generado en el back con la fecha de baja de un tipo cliente
	 */

	public Date getFechaBaja() {
		return fechaBaja;
	}

	/**
	 * Modifica la fehca de baja de un tipo cliente
	 * @param fechaBaja Date con la nueva fecha de baja de un tipo cliente
	 */

	public void setFechaBaja(Date fechaBaja) {
		this.fechaBaja = fechaBaja;
	}

	/**
	 * Devuelve el usuario que da de baja un tipo cliente
	 * @return integer con el identificador dle ususario que da de baja un tipo cliente.
	 */

	public Integer getIdCiaUsuarioBaja() {
		return idCiaUsuarioBaja;
	}

	/**
	 * Modifica el usuario que da de baja un tipo cliente
	 * @param idCiaUsuarioBaja Integer con el usuario que da de baja un tipo cliente
	 */

	public void setIdCiaUsuarioBaja(Integer idCiaUsuarioBaja) {
		this.idCiaUsuarioBaja = idCiaUsuarioBaja;
	}
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((nombre == null) ? 0 : nombre.hashCode());
		result = prime * result + ((fechaBaja == null) ? 0 : fechaBaja.hashCode());
		result = prime * result + ((fechaAlta == null) ? 0 : fechaAlta.hashCode());
		result = prime * result + ((fechaModificacion == null) ? 0 : fechaModificacion.hashCode());
		result = prime * result + ((idTiposCliente == null) ? 0 : idTiposCliente.hashCode());
		result = prime * result + ((idCiaUsuarioAlta== null) ? 0 : idCiaUsuarioAlta.hashCode());
		result = prime * result + ((idCiaUsuarioModificacion == null) ? 0 : idCiaUsuarioModificacion.hashCode());
		result = prime * result + ((idCiaUsuarioBaja == null) ? 0 : idCiaUsuarioBaja.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		CtTipoCliente other = (CtTipoCliente) obj;
		if (nombre == null) {
			if (other.nombre != null)
				return false;
		} else if (!nombre.equals(other.nombre))
			return false;
		if (fechaBaja == null) {
			if (other.fechaBaja != null)
				return false;
		} else if (!fechaBaja.equals(other.fechaBaja))
			return false;
		if (fechaAlta == null) {
			if (other.fechaAlta != null)
				return false;
		} else if (!fechaAlta.equals(other.fechaAlta))
			return false;
		if (fechaModificacion == null) {
			if (other.fechaModificacion != null)
				return false;
		} else if (!fechaModificacion.equals(other.fechaModificacion))
			return false;
		if (idTiposCliente == null) {
			if (other.idTiposCliente != null)
				return false;
		} else if (!idTiposCliente.equals(other.idTiposCliente))
			return false;
		if (idCiaUsuarioAlta == null) {
			if (other.idCiaUsuarioAlta != null)
				return false;
		} else if (!idCiaUsuarioAlta.equals(other.idCiaUsuarioAlta))
			return false;
		if (idCiaUsuarioModificacion == null) {
			if (other.idCiaUsuarioModificacion != null)
				return false;
		} else if (!idCiaUsuarioModificacion.equals(other.idCiaUsuarioModificacion))
			return false;
		if(idCiaUsuarioBaja==null){
			if(other.idCiaUsuarioBaja !=null )
				return false;
		}else if(!idCiaUsuarioBaja.equals(other.idCiaUsuarioBaja))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "TipoCliente [id=" + idTiposCliente + ", nombre=" + nombre +  ", fechaAlta=" + fechaAlta +
				", idCiaUsuarioAlta=" + idCiaUsuarioAlta + ", fechaModificacion=" + fechaModificacion +
				", idCiaUsuarioModificacion=" + idCiaUsuarioModificacion + ", fechaBaja=" + fechaBaja +
				",idCiaUsuarioBaja=" + idCiaUsuarioBaja+"]";
	}
}
