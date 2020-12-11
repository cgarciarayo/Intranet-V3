package es.futurespace.intranet.entity.proyectos;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;


@Entity
@Table(name = "PR_VALIDADORES")
public class Validadores {
	
	@EmbeddedId
	private EmpleadosProyectoId epid;
	
		 
	@Column(name = "F_ALTA", nullable = false)
	private Date falta;
	
	@Column(name = "idCiaUsuarioAlta",nullable = false)
	@Type(type = "integer")
	private Integer idCiaUsuarioAlta;

	public Validadores(){
	}

	public Validadores(EmpleadosProyectoId epid, Date falta, Integer idCiaUsuarioAlta) {
		this.epid = epid;
		this.falta = falta;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
	}


	public EmpleadosProyectoId getEpid() {
		return epid;
	}

	public void setEpid(EmpleadosProyectoId epid) {
		this.epid = epid;
	}
	
	public Date getFalta() {
		return falta;
	}

	public void setFalta(Date falta) {
		this.falta = falta;
	}

	public Integer getIdCiaUsuarioAlta() {
		return idCiaUsuarioAlta;
	}

	public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
	}


	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof Validadores)) return false;
		Validadores that = (Validadores) o;
		return Objects.equals(getEpid(), that.getEpid()) &&
				Objects.equals(getFalta(), that.getFalta()) &&
				Objects.equals(getIdCiaUsuarioAlta(), that.getIdCiaUsuarioAlta());
	}

	@Override
	public int hashCode() {
		return Objects.hash(getEpid(), getFalta(), getIdCiaUsuarioAlta());
	}

	@Override
	public String toString() {
		return "Validadores{" +
				"epid=" + epid +
				", falta=" + falta +
				", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
				'}';
	}
}
