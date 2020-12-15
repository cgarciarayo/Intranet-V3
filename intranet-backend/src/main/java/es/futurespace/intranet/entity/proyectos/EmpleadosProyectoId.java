package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.hibernate.annotations.Type;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotNull;
import java.io.Serializable;


@Embeddable
public class EmpleadosProyectoId implements Serializable{
	
	private static final long serialVersionUID = 1L;

	@ManyToOne
	@JoinColumn(name="ID_EMPLEADO",referencedColumnName = "idCiaEmpleado")
	private EmEmpleados empleado;
			
	@ManyToOne
	@JoinColumn(name="ID_PROYECTO", nullable = false)
	private Proyecto proyecto;
	
	public EmpleadosProyectoId(){}
	
	public EmpleadosProyectoId(EmEmpleados empleado, Proyecto proyecto){
		this.empleado = empleado;
		this.proyecto = proyecto;
	}	

	public EmEmpleados getEmpleado(){
		return empleado;
	}
	
	public void setEmpleado(EmEmpleados empleado){
		this.empleado = empleado;
	}	

	public Proyecto getProyecto(){
		return proyecto;
	}
	
	public void setProyecto(Proyecto proyecto){
		this.proyecto = proyecto;
	}	
	
	public String toString(){
		
		return "EmpleadosProyecto{"+
				"id_empleado=" + empleado.getIdEmpleado()+
				", id_proyecto=" + proyecto.getId() +			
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
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		EmpleadosProyectoId other = (EmpleadosProyectoId) obj;
		if (empleado == null) {
			if (other.empleado != null)
				return false;
		} else if (!empleado.equals(other.empleado))
			return false;
		if (proyecto == null) {
			if (other.proyecto != null)
				return false;
		} else if (!proyecto.equals(other.proyecto))
			return false;
		return true;
	}
}
