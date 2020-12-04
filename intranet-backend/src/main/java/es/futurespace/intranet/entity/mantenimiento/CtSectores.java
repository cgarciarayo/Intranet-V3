package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "CT_SECTORES")
public class CtSectores {

	@Id
	@Type(type = "integer")
	@Column(name = "idSector", nullable = false)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer idSector;
	
	@Type(type = "string")
	@Column(name = "nombre", length = 50)
	private String nombre;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaAlta")
	private Date fechaAlta;

	@Column(name = "idCiaUsuarioAlta", nullable = false)
	private Integer idCiaUsuarioAlta;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaModi")
	private Date fechaModi;

	@Column(name = "idCiaUsuarioModi")
	private Integer idCiaUsuarioModi;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaBaja")
	private Date fechaBaja;

	@Column(name = "idCiaUsuarioBaja")
	private Integer idCiaUsuarioBaja;
	
	public CtSectores() { }
	
	public CtSectores(Integer idSector, String nombre, Date fechaAlta, Integer idCiaUsuarioAlta,
                      Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja, Integer idCiaUsuarioBaja) {
		super();
		this.idSector = idSector;
		this.nombre = nombre;
		this.fechaAlta = fechaAlta;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
		this.fechaModi = fechaModi;
		this.idCiaUsuarioModi = idCiaUsuarioModi;
		this.fechaBaja = fechaBaja;
		this.idCiaUsuarioBaja = idCiaUsuarioBaja;
	}

	public CtSectores(String nombre, Date fechaAlta, Integer idCiaUsuarioAlta,
                      Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja, Integer idCiaUsuarioBaja) {
		super();
		this.nombre = nombre;
		this.fechaAlta = fechaAlta;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
		this.fechaModi = fechaModi;
		this.idCiaUsuarioModi = idCiaUsuarioModi;
		this.fechaBaja = fechaBaja;
		this.idCiaUsuarioBaja = idCiaUsuarioBaja;
	}
	
	public CtSectores(CtSectores ctSectores) {
		this.idSector = ctSectores.idSector;
		this.nombre = ctSectores.nombre;
		this.fechaAlta = ctSectores.fechaAlta;
		this.idCiaUsuarioAlta = ctSectores.idCiaUsuarioAlta;
		this.fechaModi = ctSectores.fechaModi;
		this.idCiaUsuarioModi = ctSectores.idCiaUsuarioModi;
		this.fechaBaja = ctSectores.fechaBaja;
		this.idCiaUsuarioBaja = ctSectores.idCiaUsuarioBaja;
	}

	public Integer getIdSector() {
		return idSector;
	}
	public void setIdSector(Integer idSector) {
		this.idSector = idSector;
	}

	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public Date getFechaAlta() {
		return fechaAlta;
	}
	public void setFechaAlta(Date fechaAlta) {
		this.fechaAlta = fechaAlta;
	}

	public Integer getIdCiaUsuarioAlta() {
		return idCiaUsuarioAlta;
	}
	public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
	}

	public Date getFechaModi() {
		return fechaModi;
	}
	public void setFechaModi(Date fechaModi) {
		this.fechaModi = fechaModi;
	}

	public Integer getIdCiaUsuarioModi() {
		return idCiaUsuarioModi;
	}
	public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
		this.idCiaUsuarioModi = idCiaUsuarioModi;
	}

	public Date getFechaBaja() {
		return fechaBaja;
	}
	public void setFechaBaja(Date fechaBaja) {
		this.fechaBaja = fechaBaja;
	}

	public Integer getIdCiaUsuarioBaja() {
		return idCiaUsuarioBaja;
	}
	public void setIdCiaUsuarioBaja(Integer idCiaUsuarioBaja) {
		this.idCiaUsuarioBaja = idCiaUsuarioBaja;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof CtSectores)) return false;
		CtSectores that = (CtSectores) o;
		return getIdSector().equals(that.getIdSector()) &&
				getNombre().equals(that.getNombre()) &&
				Objects.equals(getFechaAlta(), that.getFechaAlta()) &&
				getIdCiaUsuarioAlta().equals(that.getIdCiaUsuarioAlta()) &&
				Objects.equals(getFechaModi(), that.getFechaModi()) &&
				Objects.equals(getIdCiaUsuarioModi(), that.getIdCiaUsuarioModi()) &&
				Objects.equals(getFechaBaja(), that.getFechaBaja()) &&
				Objects.equals(getIdCiaUsuarioBaja(), that.getIdCiaUsuarioBaja());
	}

	@Override
	public int hashCode() {
		return Objects.hash(getIdSector(), getNombre(), getFechaAlta(), getIdCiaUsuarioAlta(), getFechaModi(), getIdCiaUsuarioModi(), getFechaBaja(), getIdCiaUsuarioBaja());
	}

	@Override
	public String toString() {
		return "CtSectores{" +
				"idSector=" + idSector +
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
