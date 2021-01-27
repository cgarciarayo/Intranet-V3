package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;


@Entity
@Table(name = "CT_UNIDADES_EJECUCION")
public class CtUnidadesEjecucion {

	@Id
	@Column(name="idUnidadEjecucion", length = 5, nullable = false)
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Integer idUnidadEjecucion;

	@Type(type = "string")
	@Column(name="nombre", length = 60, nullable = false)
	private String nombre;

	@Column(name = "idCiaDirector", length = 4, nullable = false)
	private Integer idCiaDirector;

	@Column(name = "idCiaPM")
	private Integer idCiaPM;

	@Column(name="fechaAlta")
	private Date fechaAlta;

	@Column(name="idCiaUsuarioAlta",length = 4, nullable = false)
	private Integer idCiaUsuarioAlta;

	@Column(name="fechaModi")
	private Date fechaModi;

	@Column(name="idCiaUsuarioModi", length = 4)
	private Integer idCiaUsuarioModi;

	@Column(name="fechaBaja")
	private Date fechaBaja;

	@Column(name="idCiaUsuarioBaja", length = 4)
	private Integer idCiaUsuarioBaja;

	@Transient
	private String nombreResponsable;


    public Integer getIdUnidadEjecucion() {
		return idUnidadEjecucion;
	}

	public void setIdUnidadEjecucion(Integer idUnidadEjecucion) {
		this.idUnidadEjecucion = idUnidadEjecucion;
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

	public String getNombreResponsable() {
		return nombreResponsable;
	}

	public void setNombreResponsable(String nombreResponsable) {
		this.nombreResponsable = nombreResponsable;
	}

	public Integer getIdCiaDirector() {
		return idCiaDirector;
	}

	public void setIdCiaDirector(Integer idCiaDirector) {
		this.idCiaDirector = idCiaDirector;
	}

	public Integer getIdCiaPM() {
		return idCiaPM;
	}

	public void setIdCiaPM(Integer idCiaPM) {
		this.idCiaPM = idCiaPM;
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
		if (o == null || getClass() != o.getClass()) return false;
		CtUnidadesEjecucion that = (CtUnidadesEjecucion) o;
		return Objects.equals(idUnidadEjecucion, that.idUnidadEjecucion) &&
				Objects.equals(nombre, that.nombre) &&
				Objects.equals(idCiaDirector, that.idCiaDirector) &&
				Objects.equals(idCiaPM, that.idCiaPM) &&
				Objects.equals(fechaAlta, that.fechaAlta) &&
				Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) &&
				Objects.equals(fechaModi, that.fechaModi) &&
				Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi) &&
				Objects.equals(fechaBaja, that.fechaBaja) &&
				Objects.equals(idCiaUsuarioBaja, that.idCiaUsuarioBaja) &&
				Objects.equals(nombreResponsable, that.nombreResponsable);
	}

	@Override
	public int hashCode() {
		return Objects.hash(idUnidadEjecucion, nombre, idCiaDirector, idCiaPM, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, fechaBaja, idCiaUsuarioBaja, nombreResponsable);
	}

	@Override
	public String toString() {
		return "CtUnidadesEjecucion [idUnidadEjecucion=" + idUnidadEjecucion + ", nombre=" + nombre + ", fechaAlta=" + fechaAlta + ", idCiaUsuarioAlta="
				+ idCiaUsuarioAlta + ", fechaModi=" + fechaModi + ", idCiaUsuarioModi=" + idCiaUsuarioModi + ", fechaBaja=" + fechaBaja
				+ ", idCiaUsuarioBaja=" + idCiaUsuarioBaja+ "]";
	}
}