package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name="CT_COMPROMISOS")
public class CtCompromisos {

	@Id
	@Column(name="idCompromiso", nullable = false)
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Integer idCompromiso;

	@Type(type = "string")
	@Column(name="nombre", length = 30, nullable = false)
	private String nombre;

	@Column(name="fechaAlta", nullable = false)
	private Date fechaAlta;

	@Column(name="idCiaUsuarioAlta", nullable = false)
	private Integer idCiaUsuarioAlta;

	@Column(name="fechaModi")
	private Date fechaModi;

	@Column(name="idCiaUsuarioModi")
	private Integer idCiaUsuarioModi;

	@Column(name="fechaBaja")
	private Date fechaBaja;

    @Column(name="idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;

	public Integer getIdCompromiso() {
		return idCompromiso;
	}

	public void setIdCompromiso(Integer idCompromiso) {
		this.idCompromiso = idCompromiso;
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

	public Integer getIdCiaUsuarioAlta() {
		return idCiaUsuarioAlta;
	}

	public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
	}

	public Date getFechaModi() {
		return fechaModi;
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
		if (o == null || getClass() != o.getClass()) return false;
		CtCompromisos that = (CtCompromisos) o;
		return Objects.equals(idCompromiso, that.idCompromiso) &&
				Objects.equals(nombre, that.nombre) &&
				Objects.equals(fechaAlta, that.fechaAlta) &&
				Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) &&
				Objects.equals(fechaModi, that.fechaModi) &&
				Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi) &&
				Objects.equals(fechaBaja, that.fechaBaja) &&
				Objects.equals(idCiaUsuarioBaja, that.idCiaUsuarioBaja);
	}

	@Override
	public int hashCode() {
		return Objects.hash(idCompromiso, nombre, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, fechaBaja, idCiaUsuarioBaja);
	}

	@Override
	public String toString() {
		return "CtCompromisos{" +
				"idCompromiso=" + idCompromiso +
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