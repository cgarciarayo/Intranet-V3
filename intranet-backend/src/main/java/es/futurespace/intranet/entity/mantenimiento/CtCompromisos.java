package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name="CT_COMPROMISOS")
public class CtCompromisos {

	@Id
	@Column(name="idCompromiso", nullable = false)
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Integer idCompromiso;

	@Type(type = "string")
	@Column(name="nombre", length = 100, nullable = false)
	private String nombre;

	@Column(name="fechaAlta", nullable = false)
	//@Temporal(TemporalType.TIMESTAMP)
	private Date fechaAlta;

	@Column(name="idCiaUsuarioAlta", nullable = false)
	private Integer idCiaUsuarioAlta;

	@Column(name="fechaModi")
	//@Temporal(TemporalType.TIMESTAMP)
	private Date fechaModi;

	@Column(name="idCiaUsuarioModi")
	private Integer idCiaUsuarioModi;

	@Column(name="fechaBaja")
	//@Temporal(TemporalType.TIMESTAMP)
	private Date fechaBaja;

    @Column(name="idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;

	public CtCompromisos(int idCompromiso, String nombre, Date fechaAlta, Integer idCiaUsuarioAlta, Date fechaModi,
                         Integer idCiaUsuarioModi, Date fechaBaja, Integer idCiaUsuarioBaja){
		this.idCompromiso = idCompromiso;
		this.nombre = nombre;
		this.fechaAlta = fechaAlta;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
		this.fechaModi = fechaModi;
		this.idCiaUsuarioModi = idCiaUsuarioModi;
		this.fechaBaja = fechaBaja;
		this.idCiaUsuarioBaja = idCiaUsuarioBaja;
	}

	public CtCompromisos(String nombre, Date fechaAlta, Integer idCiaUsuarioAlta, Date fechaModi,
                         Integer idCiaUsuarioModi, Date fechaBaja, Integer idCiaUsuarioBaja){
		this.nombre = nombre;
		this.fechaAlta = fechaAlta;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
		this.fechaModi = fechaModi;
		this.idCiaUsuarioModi = idCiaUsuarioModi;
		this.fechaBaja = fechaBaja;
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
	}

	public CtCompromisos(String nombre, Date fechaAlta, Integer idCiaUsuarioAlta) {
		this.nombre = nombre;
		this.fechaAlta = fechaAlta;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
	}

	public CtCompromisos(CtCompromisos compromiso){
		this.idCompromiso = compromiso.idCompromiso;
		this.nombre = compromiso.nombre;
		this.fechaAlta = compromiso.fechaAlta;
		this.idCiaUsuarioAlta = compromiso.idCiaUsuarioAlta;
		this.fechaModi = compromiso.fechaModi;
		this.idCiaUsuarioModi = compromiso.idCiaUsuarioModi;
		this.fechaBaja = compromiso.fechaBaja;
        this.idCiaUsuarioBaja = compromiso.idCiaUsuarioBaja;
	}

	public CtCompromisos(){
		//Constructor vacio
	}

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



	@PrePersist
	public void prePersist(){
		this.fechaAlta = new Date(System.currentTimeMillis());
	}

	@PreUpdate
	public void preUpdate(){
		this.fechaModi = new Date(System.currentTimeMillis());
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((nombre == null) ? 0 : nombre.hashCode());
		result = prime * result + ((fechaAlta == null) ? 0 : fechaAlta.hashCode());
		result = prime * result + ((fechaBaja == null) ? 0 : fechaBaja.hashCode());
		result = prime * result + ((fechaModi == null) ? 0 : fechaModi.hashCode());
		result = prime * result + ((idCompromiso == null) ? 0 : idCompromiso.hashCode());
		result = prime * result + ((idCiaUsuarioAlta == null) ? 0 : idCiaUsuarioAlta.hashCode());
		result = prime * result + ((idCiaUsuarioModi == null) ? 0 : idCiaUsuarioModi.hashCode());
        result = prime * result + ((idCiaUsuarioBaja == null) ? 0 : idCiaUsuarioBaja.hashCode());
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
		CtCompromisos other = (CtCompromisos) obj;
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
		if (idCompromiso == null) {
			if (other.idCompromiso != null)
				return false;
		} else if (!idCompromiso.equals(other.idCompromiso))
			return false;
		if (idCiaUsuarioAlta == null) {
			if (other.idCiaUsuarioAlta != null)
				return false;
		} else if (!idCiaUsuarioAlta.equals(other.idCiaUsuarioAlta))
			return false;
		if (idCiaUsuarioModi == null) {
			if (other.idCiaUsuarioModi != null)
				return false;
		} else if (!idCiaUsuarioModi.equals(other.idCiaUsuarioModi))
			return false;
        if (idCiaUsuarioBaja == null) {
            if (other.idCiaUsuarioBaja != null)
                return false;
        } else if (!idCiaUsuarioBaja.equals(other.idCiaUsuarioBaja))
            return false;
		return true;
	}

	@Override
	public String toString() {
		return "CtCompromisos [idCompromiso=" + idCompromiso + ", nombre=" + nombre + ", fechaAlta=" + fechaAlta
                + ", idCiaUsuarioAlta=" + idCiaUsuarioAlta + ", fechaModi=" + fechaModi
                + ", idCiaUsuarioModi=" + idCiaUsuarioModi + ", fechaBaja=" + fechaBaja
                + ", idCiaUsuarioBaja=" + idCiaUsuarioBaja + "]";
	}
}