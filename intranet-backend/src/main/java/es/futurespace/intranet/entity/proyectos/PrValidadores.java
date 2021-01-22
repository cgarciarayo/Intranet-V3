package es.futurespace.intranet.entity.proyectos;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;


@Entity
@Table(name = "PR_VALIDADORES")
public class PrValidadores {
	
	@EmbeddedId
	private EquipoTrabajoId equipoTrabajoId;

	@Column (name="fechaInicio")
	private java.sql.Date fechaInicio;


	@Column (name="fechaFin")
	private java.sql.Date fechaFin;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaAlta", nullable = false)
	private java.util.Date fechaAlta;

	
	@Column(name = "idCiaUsuarioAlta",nullable = false)
	@Type(type = "integer")
	private Integer idCiaUsuarioAlta;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="fechaModi")
	private java.util.Date fechaModi;

	@Type(type="integer")
	@Column(name="idCiaUsuarioModi", length = 4)
	private Integer idCiaUsuarioModi;

	public PrValidadores(){
	}

	public PrValidadores(EquipoTrabajoId equipoTrabajoId, java.sql.Date fechaInicio, java.sql.Date fechaFin,
						 Date fechaAlta, Integer idCiaUsuarioAlta, Date fechaModi,Integer idCiaUsuarioModi) {
		this.equipoTrabajoId = equipoTrabajoId;
		this.fechaInicio=fechaInicio;
		this.fechaFin=fechaFin;
		this.fechaAlta=fechaAlta;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
		this.fechaModi=fechaModi;
		this.idCiaUsuarioModi=idCiaUsuarioModi;
	}


	public EquipoTrabajoId getEpid() {
		return equipoTrabajoId;
	}

	public void setEpid(EquipoTrabajoId epid) {
		this.equipoTrabajoId = epid;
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

	public java.sql.Date getFechaInicio(){return fechaInicio;}

	public void setFechaInicio(java.sql.Date fechaInicio){this.fechaInicio=fechaInicio;}

	public java.sql.Date getFechaFin(){return fechaFin;}

	public void setFechaFin(java.sql.Date fechaFin){this.fechaFin=fechaFin;}

	public Date getFechaModi(){return fechaModi;}

	public void setFechaModi(Date fechaModi){this.fechaModi=fechaModi;}

	public Integer getIdCiaUsuarioModi(){return idCiaUsuarioModi;}

	public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi){this.idCiaUsuarioModi=idCiaUsuarioModi;}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof PrValidadores)) return false;
		PrValidadores that = (PrValidadores) o;
		return Objects.equals(getEpid(), that.getEpid()) &&
				Objects.equals(getFechaAlta(), that.getFechaAlta()) &&
				Objects.equals(getFechaFin(),that.getFechaFin()) &&
				Objects.equals(getFechaInicio(),that.getFechaInicio()) &&
				Objects.equals(getFechaModi(),that.getFechaModi()) &&
				Objects.equals(getIdCiaUsuarioModi(),that.getIdCiaUsuarioModi()) &&
				Objects.equals(getIdCiaUsuarioAlta(), that.getIdCiaUsuarioAlta());
	}

	@Override
	public int hashCode() {
		return Objects.hash(getEpid(), getFechaAlta(), getIdCiaUsuarioAlta(),
				getFechaFin(),getFechaInicio(),getFechaModi(),getIdCiaUsuarioModi());
	}

	@Override
	public String toString() {
		return "Validadores{" +
				"equipoTabajoId=" + equipoTrabajoId +
				", fechaInicio=" + fechaInicio +
				",fechaFin=" + fechaFin +
				", fechaAlta=" + fechaAlta +
				", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
				", fechaModi=" + fechaModi +
				",idCiaUsuarioModi=" + idCiaUsuarioModi +
				'}';
	}
}
