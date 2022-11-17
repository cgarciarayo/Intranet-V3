package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Data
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

}
