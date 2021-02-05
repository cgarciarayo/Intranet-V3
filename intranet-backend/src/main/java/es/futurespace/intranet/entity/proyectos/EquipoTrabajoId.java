package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import javax.persistence.Embeddable;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import java.io.Serializable;
import java.util.Objects;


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

	public EmEmpleados getEmpleado(){
		return empleado;
	}
	
	public void setEmpleado(EmEmpleados empleado){
		this.empleado = empleado;
	}	

	public PrProyectos getProyecto(){
		return proyecto;
	}
	
	public void setProyecto(PrProyectos proyecto){
		this.proyecto = proyecto;
	}	
	
	public String toString(){
		
		return "EmpleadosProyecto{"+
				"id_empleado=" + empleado.getIdEmpleado()+
				", id_proyecto=" + proyecto.getIdProyecto() +
				"}";
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((empleado == null) ? 0 : empleado.hashCode());
		result = prime * result + ((proyecto == null) ? 0 : proyecto.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (!(obj instanceof EquipoTrabajoId)) return false;
		EquipoTrabajoId that = (EquipoTrabajoId) obj;
		return Objects.equals(getEmpleado(), that.getEmpleado()) &&
				Objects.equals(getProyecto(), that.getProyecto());
	}
}
