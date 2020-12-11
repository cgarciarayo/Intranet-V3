package es.futurespace.intranet.entity.ia;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


@Entity
@Table(name = "EM_IMPUTACIONES_HORAS")
public class ImputacionHoras implements Comparable<ImputacionHoras>, Serializable{

	@EmbeddedId
	public ImputacionHorasPK imputacionHorasPK;


	@Type(type = "big_decimal")
	@Column(name = "N_HORAS", nullable = false, precision = 5, scale = 2)
	private BigDecimal numeroHoras;

	// Auditing
	//@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "F_ALTA", nullable = false)
	private Date fechaAlta;

	@Type(type = "string")
	@Column(name = "TX_USUALTA", length = 30, nullable = false)
	private String usuarioAlta;

	//@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "F_MODI")
	private Date fechaModificacion;

	@Type(type = "string")
	@Column(name = "TX_USUMODI", length = 30)
	private String usuarioModificacion;

	public ImputacionHoras() { }

	public ImputacionHorasPK getImputacionHorasPK() {
		return imputacionHorasPK;
	}

	public void setImputacionHorasPK(ImputacionHorasPK imputacionHorasPK) {
		this.imputacionHorasPK = imputacionHorasPK;
	}

	public BigDecimal getNumeroHoras() {
		return numeroHoras;
	}

	public void setNumeroHoras(BigDecimal numeroHoras) {
		this.numeroHoras = numeroHoras;
	}

	public Date getFechaAlta() {
		return fechaAlta;
	}

	public String getUsuarioAlta() {
		return usuarioAlta;
	}

	public void setUsuarioAlta(String usuarioAlta) {
		this.usuarioAlta = usuarioAlta;
	}

	public Date getFechaModificacion() {
		return fechaModificacion;
	}

	public String getUsuarioModificacion() {
		return usuarioModificacion;
	}

	public void setUsuarioModificacion(String usuarioModificacion) {
		this.usuarioModificacion = usuarioModificacion;
	}

	public boolean tieneCeroHoras() {
		return numeroHoras.compareTo(BigDecimal.ZERO) == 0;
	}


	public boolean tieneHorasValidas (){
		//Devuelve 0 si el nÃºmero de horas es igual a 8, 1 si es mayor a 8
		int val1 = numeroHoras.compareTo(new BigDecimal("8"));
		//Devuelve 0 si el nÃºmero de horas es igual a 0, -1 si es mayor a 0
		int val2 = numeroHoras.compareTo(new BigDecimal("0"));
		if ( val1 == 1 || val2== -1){
			return false;
		}
		else
			return true;
	}

	@PrePersist
	public void prePersist() {
		long millis=System.currentTimeMillis();
		this.fechaAlta = new Date(millis);
	}

	@PreUpdate
	public void preUpdate() {
		long millis=System.currentTimeMillis();
		this.fechaModificacion = new Date(millis);
	}

	@Override
	public String toString() {
		return "ImputacionHoras [imputacionHorasPK=" + imputacionHorasPK + ", numeroHoras=" + numeroHoras + ", fechaAlta="
				+ fechaAlta + ", usuarioAlta=" + usuarioAlta + ", fechaModificacion=" + fechaModificacion
				+ ", usuarioModificacion=" + usuarioModificacion + "]";
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((imputacionHorasPK == null) ? 0 : imputacionHorasPK.hashCode());
		result = prime * result + ((fechaAlta == null) ? 0 : fechaAlta.hashCode());
		result = prime * result + ((fechaModificacion == null) ? 0 : fechaModificacion.hashCode());
		result = prime * result + ((numeroHoras == null) ? 0 : numeroHoras.hashCode());
		result = prime * result + ((usuarioAlta == null) ? 0 : usuarioAlta.hashCode());
		result = prime * result + ((usuarioModificacion == null) ? 0 : usuarioModificacion.hashCode());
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
		ImputacionHoras other = (ImputacionHoras) obj;
		if (imputacionHorasPK == null) {
			if (other.imputacionHorasPK != null)
				return false;
		} else if (!imputacionHorasPK.equals(other.imputacionHorasPK))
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

		if (numeroHoras == null) {
			if (other.numeroHoras != null)
				return false;
		} else if (!numeroHoras.equals(other.numeroHoras))
			return false;


		if (usuarioAlta == null) {
			if (other.usuarioAlta != null)
				return false;
		} else if (!usuarioAlta.equals(other.usuarioAlta))
			return false;
		if (usuarioModificacion == null) {
			if (other.usuarioModificacion != null)
				return false;
		} else if (!usuarioModificacion.equals(other.usuarioModificacion))
			return false;
		return true;
	}

	@Override
	public int compareTo(ImputacionHoras al) {
   /* if (this.imputacionHorasPK.getPryValidado().getProyecto().getId().compareTo(al.getImputacionHorasPK().getPryValidado().getProyecto().getId()) < 0) {
		return -1;
	}
	if (this.imputacionHorasPK.getPryValidado().getProyecto().getId().compareTo(al.getImputacionHorasPK().getPryValidado().getProyecto().getId()) > 0) {
		return 1;
	}*/
		return 0;
	}
}

