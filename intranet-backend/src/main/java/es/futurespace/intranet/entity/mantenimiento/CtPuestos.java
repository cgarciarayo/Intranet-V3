package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


@Entity
@Table(name = "CT_PUESTOS")
public class CtPuestos implements Serializable {

	@Id
    @Column(name = "idPuesto")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPuesto;

	@Type(type = "string")
    @Column(name = "nombre", length = 60, nullable = false)
    private String nombre;

	@Type(type = "string")
    @Column(name = "abreviatura", length = 4)
    private String abreviatura;
    
    @Column(name = "fechaAlta", nullable = false)
    //@Temporal(TemporalType.TIMESTAMP)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    //@Temporal(TemporalType.TIMESTAMP)
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    //@Temporal(TemporalType.TIMESTAMP)
    private Date fechaBaja;

	@Type(type = "big_decimal")
	@Column(name = "costeHora", precision = 12, scale = 3)
	private BigDecimal costeHora;

	@Column(name="idCiaUsuarioBaja")
	private Integer idCiaUsuarioBaja;

	public CtPuestos()
	{}

	public CtPuestos(Integer idPuesto, String nombre) {
		this.idPuesto = idPuesto;
		this.nombre = nombre;
	}

	public CtPuestos(String nombre, Date fechaAlta, Integer idCiaUsuarioAlta, Date fechaModi, Integer idCiaUsuarioModi,
					 Date fechaBaja, Integer idCiaUsuarioBaja) {
		this.nombre = nombre;
		this.fechaAlta = fechaAlta;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
		this.fechaModi = fechaModi;
		this.idCiaUsuarioModi = idCiaUsuarioModi;
		this.fechaBaja = fechaBaja;
		this.idCiaUsuarioBaja = idCiaUsuarioBaja;
	}

	public CtPuestos(String nombre, String abreviatura, Date fechaAlta, Integer idCiaUsuarioAlta, Date fechaModi,
					 Integer idCiaUsuarioModi, Date fechaBaja, Integer idCiaUsuarioBaja) {
		this.nombre = nombre;
		this.abreviatura = abreviatura;
		this.fechaAlta = fechaAlta;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
		this.fechaModi = fechaModi;
		this.idCiaUsuarioModi = idCiaUsuarioModi;
		this.fechaBaja = fechaBaja;
		this.idCiaUsuarioBaja = idCiaUsuarioBaja;
	}

	public CtPuestos(CtPuestos puestos) {
		this.idPuesto = puestos.idPuesto;
		this.nombre = puestos.nombre;
		this.fechaAlta = puestos.fechaAlta;
		this.idCiaUsuarioAlta = puestos.idCiaUsuarioAlta;
		this.fechaModi = puestos.fechaModi;
		this.idCiaUsuarioModi = puestos.idCiaUsuarioModi;
		this.fechaBaja = puestos.fechaBaja;
		this.idCiaUsuarioBaja = puestos.idCiaUsuarioBaja;
	}

	public CtPuestos(Integer idPuesto, String nombre, String abreviatura, Date fechaAlta, Integer idCiaUsuarioAlta,
					 Date fechaModi, Integer idCiaUsuarioModi, Date fechaBaja, Integer idCiaUsuarioBaja,
					 BigDecimal costeHora) {
		this.idPuesto = idPuesto;
		this.nombre = nombre;
		this.abreviatura = abreviatura;
		this.fechaAlta = fechaAlta;
		this.idCiaUsuarioAlta = idCiaUsuarioAlta;
		this.fechaModi = fechaModi;
		this.idCiaUsuarioModi = idCiaUsuarioModi;
		this.fechaBaja = fechaBaja;
		this.idCiaUsuarioBaja = idCiaUsuarioBaja;
		this.costeHora = costeHora;
	}

	public Integer getIdPuesto() {
		return idPuesto;
	}

	public void setIdPuesto(Integer idPuesto) {
		this.idPuesto = idPuesto;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public String getAbreviatura() {
		return abreviatura;
	}

	public void setAbreviatura(String abreviatura) {
		this.abreviatura = abreviatura;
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
		result = prime * result + ((abreviatura == null) ? 0 : abreviatura.hashCode());
		result = prime * result + ((nombre == null) ? 0 : nombre.hashCode());
		result = prime * result + ((fechaAlta == null) ? 0 : fechaAlta.hashCode());
		result = prime * result + ((fechaBaja == null) ? 0 : fechaBaja.hashCode());
		result = prime * result + ((fechaModi == null) ? 0 : fechaModi.hashCode());
		result = prime * result + ((idPuesto == null) ? 0 : idPuesto.hashCode());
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
		if (getClass() != obj.getClass())
			return false;
		CtPuestos other = (CtPuestos) obj;
		if (abreviatura == null) {
			if (other.abreviatura != null)
				return false;
		} else if (!abreviatura.equals(other.abreviatura))
			return false;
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
		if (idPuesto == null) {
			if (other.idPuesto != null)
				return false;
		} else if (!idPuesto.equals(other.idPuesto))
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

	public BigDecimal getCosteHora() {
		return costeHora;
	}

	public void setCosteHora(BigDecimal costeHora) {
		this.costeHora = costeHora;
	}


	@Override
	public String toString() {
		return "CtPuestos{" +
				"id=" + idPuesto +
				", nombre='" + nombre + '\'' +
				", abreviatura='" + abreviatura + '\'' +
				", fAlta=" + fechaAlta +
				", idCiaUsuarioAlta='" + idCiaUsuarioAlta + '\'' +
				", fModificacion=" + fechaModi +
				", idCiaUsuarioModi='" + idCiaUsuarioModi + '\'' +
				", fechaBaja=" + fechaBaja +
				", idCiaUsuarioBaja='" + idCiaUsuarioBaja + '\'' +
				", costeHora=" + costeHora +
				'}';
	}

}