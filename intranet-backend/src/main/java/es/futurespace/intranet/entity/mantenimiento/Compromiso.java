package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.sql.Date;

@Entity
@Table(name="PR_COMPROMISO")
public class Compromiso {

	@Id
	@Type(type = "long")
	@Column(name="ID_COMPROMISO", nullable = false)
	@GeneratedValue(strategy=GenerationType.AUTO)
	private Long id;

	@Type(type = "string")
	@Column(name="TX_DESCRIPCION", length = 18, nullable = false)
	private String descripcion;

	@Column(name="F_ALTA", nullable = false)
	//@Temporal(TemporalType.TIMESTAMP)
	private Date fechaAlta;

	@Type(type = "string")
	@Column(name="TX_USUALTA", nullable = false, length = 30)
	private String usuAlta;

	@Column(name="F_MODI")
	//@Temporal(TemporalType.TIMESTAMP)
	private Date fechaModi;

	@Type(type = "string")
	@Column(name="TX_USUMODI")
	private String usuModi;

	@Column(name="F_BAJA")
	//@Temporal(TemporalType.TIMESTAMP)
	private Date fechaBaja;

	public Compromiso(long id, String descripcion, Date fechaAlta, String usuAlta, Date fechaModi, String usuModi, Date fechaBaja){
		this.id = id;
		this.descripcion = descripcion;
		this.fechaAlta = fechaAlta;
		this.usuAlta = usuAlta;
		this.fechaModi = fechaModi;
		this.usuModi = usuModi;
		this.fechaBaja = fechaBaja;
	}

	public Compromiso(String descripcion, Date fechaAlta, String usuAlta, Date fechaModi, String usuModi, Date fechaBaja){
		this.descripcion = descripcion;
		this.fechaAlta = fechaAlta;
		this.usuAlta = usuAlta;
		this.fechaModi = fechaModi;
		this.usuModi = usuModi;
		this.fechaBaja = fechaBaja;
	}

	public Compromiso(String descripcion, Date fechaAlta, String usuAlta) {
		this.descripcion = descripcion;
		this.fechaAlta = fechaAlta;
		this.usuAlta = usuAlta;
	}

	public Compromiso(Compromiso compromiso){
		this.id = compromiso.id;
		this.descripcion = compromiso.descripcion;
		this.fechaAlta = compromiso.fechaAlta;
		this.usuAlta = compromiso.usuAlta;
		this.fechaModi = compromiso.fechaModi;
		this.usuModi = compromiso.usuModi;
		this.fechaBaja = compromiso.fechaBaja;
	}

	public Compromiso(){
		//Constructor vacio
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Date getFechaAlta() {
		return fechaAlta;
	}

	public void setFechaAlta(Date fechaAlta) {
		this.fechaAlta = fechaAlta;
	}

	public String getUsuAlta() {
		return usuAlta;
	}

	public void setUsuAlta(String usuAlta) {
		this.usuAlta = usuAlta;
	}

	public Date getFechaModi() {
		return fechaModi;
	}

	public void setFechaModi(Date fechaModi) {
		this.fechaModi = fechaModi;
	}

	public String getUsuModi() {
		return usuModi;
	}

	public void setUsuModi(String usuModi) {
		this.usuModi = usuModi;
	}

	public Date getFechaBaja() {
		return fechaBaja;
	}

	public void setFechaBaja(Date fechaBaja) {
		this.fechaBaja = fechaBaja;
	}
	
	@PrePersist
	public void prePersist(){
		Date d = new Date(System.currentTimeMillis());
		this.fechaAlta = d;
		//User user = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin()).get();
		//this.usuAlta = user.getLogin();
		//this.usuAlta = "root";
}

	@PreUpdate
	public void preUpdate(){
		Date d = new Date(System.currentTimeMillis());
		this.fechaModi = d;
		//this.usuModi = "root";
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((descripcion == null) ? 0 : descripcion.hashCode());
		result = prime * result + ((fechaAlta == null) ? 0 : fechaAlta.hashCode());
		result = prime * result + ((fechaBaja == null) ? 0 : fechaBaja.hashCode());
		result = prime * result + ((fechaModi == null) ? 0 : fechaModi.hashCode());
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((usuAlta == null) ? 0 : usuAlta.hashCode());
		result = prime * result + ((usuModi == null) ? 0 : usuModi.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if ((getClass() != obj.getClass())|| (obj == null))
			return false;
		Compromiso other = (Compromiso) obj;
		if (descripcion == null) {
			if (other.descripcion != null)
				return false;
		} else if (!descripcion.equals(other.descripcion))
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
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (usuAlta == null) {
			if (other.usuAlta != null)
				return false;
		} else if (!usuAlta.equals(other.usuAlta))
			return false;
		if (usuModi == null) {
			if (other.usuModi != null)
				return false;
		} else if (!usuModi.equals(other.usuModi))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "Compromiso [id=" + id + ", descripcion=" + descripcion + ", fechaAlta=" + fechaAlta + ", usuAlta="
				+ usuAlta + ", fechaModi=" + fechaModi + ", usuModi=" + usuModi + ", fechaBaja=" + fechaBaja + "]";
	}
}