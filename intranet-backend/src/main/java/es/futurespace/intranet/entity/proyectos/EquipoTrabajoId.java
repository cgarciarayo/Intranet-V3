package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;

import javax.persistence.Embeddable;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import java.io.Serializable;
import java.util.Objects;


@Data
@Embeddable
public class EquipoTrabajoId implements Serializable{
	
	private static final long serialVersionUID = 1L;

	@ManyToOne
	@JoinColumn(name="idCiaEmpleado",referencedColumnName = "idCiaEmpleado")
	private EmEmpleados empleado;
			
	@ManyToOne
	@JoinColumn(name="idProyecto", nullable = false)
	private PrProyectos proyecto;
	
	public EquipoTrabajoId(){}
	
	public EquipoTrabajoId(EmEmpleados empleado, PrProyectos proyecto){
		this.empleado = empleado;
		this.proyecto = proyecto;
	}	

}
