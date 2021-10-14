package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;


@Entity
@Table(name = "PR_VALIDADORES")
public class PrValidadores implements Serializable {

	@Id
	@Column(name = "idValidador", nullable = false)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer idValidador;

	@Column(name= "idCiaEmpleado")
	private Integer idCiaEmpleado;

	@ManyToOne
	@JoinColumn(name = "idCiaEmpleado",
			referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
	private EmEmpleados empleado;

	@Column(name= "idProyecto")
	private Integer idProyecto;

	@ManyToOne
	@JoinColumn(name = "idProyecto",
			referencedColumnName = "idProyecto", insertable = false, updatable = false)
	private PrProyectos proyecto;

	@Column (name="fechaInicio")
	private java.sql.Date fechaInicio;

	@Column (name="fechaFin")
	private java.sql.Date fechaFin;

	@Column(name="fechaAlta", nullable = false)
	private java.util.Date fechaAlta;

	@Column(name = "idCiaUsuarioAlta",nullable = false)
	private Integer idCiaUsuarioAlta;

	@Column(name="fechaModi")
	private java.util.Date fechaModi;

	@Column(name="idCiaUsuarioModi")
	private Integer idCiaUsuarioModi;

	public Integer getIdValidador() {
		return idValidador;
	}

	public void setIdValidador(Integer idValidador) {
		this.idValidador = idValidador;
	}

	public Integer getIdCiaEmpleado() {
		return idCiaEmpleado;
	}

	public void setIdCiaEmpleado(Integer idCiaEmpleado) {
		this.idCiaEmpleado = idCiaEmpleado;
	}

	public EmEmpleados getEmpleado() {
		return empleado;
	}

	public void setEmpleado(EmEmpleados empleado) {
		this.empleado = empleado;
	}

	public Integer getIdProyecto() {
		return idProyecto;
	}

	public void setIdProyecto(Integer idProyecto) {
		this.idProyecto = idProyecto;
	}

	public PrProyectos getProyecto() {
		return proyecto;
	}

	public void setProyecto(PrProyectos proyecto) {
		this.proyecto = proyecto;
	}

	public java.sql.Date getFechaInicio() {
		return fechaInicio;
	}

	public void setFechaInicio(java.sql.Date fechaInicio) {
		this.fechaInicio = fechaInicio;
	}

	public java.sql.Date getFechaFin() {
		return fechaFin;
	}

	public void setFechaFin(java.sql.Date fechaFin) {
		this.fechaFin = fechaFin;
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

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		PrValidadores that = (PrValidadores) o;
		return Objects.equals(idValidador, that.idValidador) && Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(empleado, that.empleado) && Objects.equals(idProyecto, that.idProyecto) && Objects.equals(proyecto, that.proyecto) && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin) && Objects.equals(fechaAlta, that.fechaAlta) && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) && Objects.equals(fechaModi, that.fechaModi) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi);
	}

	@Override
	public int hashCode() {
		return Objects.hash(idValidador, idCiaEmpleado, empleado, idProyecto, proyecto, fechaInicio, fechaFin, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi);
	}

	@Override
	public String toString() {
		return "Validadores{" +
				"idProyecto=" + idProyecto +
				", idCiaEmpleado=" + idCiaEmpleado +
				", fechaInicio=" + fechaInicio +
				", fechaFin=" + fechaFin +
				", fechaAlta=" + fechaAlta +
				", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
				", fechaModi=" + fechaModi +
				", idCiaUsuarioModi=" + idCiaUsuarioModi +
				'}';
	}
}
