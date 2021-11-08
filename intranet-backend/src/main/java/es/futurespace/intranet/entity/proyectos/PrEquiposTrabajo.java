package es.futurespace.intranet.entity.proyectos;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.sql.Date;
import java.util.Objects;


import javax.validation.constraints.NotNull;
import java.io.Serializable;



@Entity
@Table(name = "PR_EQUIPOS_TRABAJO")
public class PrEquiposTrabajo implements Serializable{

    private static final long serialVersionUID = 1L;

    @Id
    @Type(type = "integer")
    @Column(name = "idEquipoTrabajo", length = 11, nullable = false)
    @GeneratedValue(strategy=GenerationType.AUTO)
    private Integer idEquipoTrabajo;

    @Column(name="idCiaEmpleado")
    private Integer idCiaEmpleado;

    @ManyToOne
    @JoinColumn(name="idCiaEmpleado",referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Column(name="idProyecto")
    private Integer idProyecto;

    @ManyToOne
    @JoinColumn(name="idProyecto", nullable = false, referencedColumnName = "idProyecto", insertable = false, updatable = false)
    private PrProyectos proyecto;

    @Column (name="fechaInicio")
    private Date fechaInicio;


    @Column (name="fechaFin")
    private Date fechaFin;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaAlta", nullable = false)
    private java.util.Date fechaAlta;

    @NotNull
    @Type(type="integer")
    @Column(name="idCiaUsuarioAlta", length = 4, nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaModi")
    private java.util.Date fechaModi;

    @Type(type="integer")
    @Column(name="idCiaUsuarioModi", length = 4)
    private Integer idCiaUsuarioModi;

    @Type(type="integer")
    @Column(name="dedicacion", length = 3)
    private Integer dedicacion;



    public PrEquiposTrabajo(){}

    public PrEquiposTrabajo(Integer idEquipoTrabajo, EmEmpleados empleado, java.util.Date fechaInicio, java.util.Date fechaFin, Integer dedicacion){

        this.idEquipoTrabajo=idEquipoTrabajo;
        this.empleado = new EmEmpleados(empleado.getIdCiaEmpleado(), empleado.getNombre(), empleado.getPrimerApellido(), empleado.getSegundoApellido(), empleado.getEmail());
        this.fechaInicio=new Date(fechaInicio.getTime());
        this.fechaFin=new Date(fechaFin.getTime());
        this.dedicacion=dedicacion;
    }
    public PrEquiposTrabajo (PrEquiposTrabajo cmproyectosEmpleados){
        this.idEquipoTrabajo = cmproyectosEmpleados.idEquipoTrabajo;
        this.empleado = cmproyectosEmpleados.empleado;
        this.proyecto = cmproyectosEmpleados.proyecto;
        this.fechaInicio = cmproyectosEmpleados.fechaInicio;
        this.fechaFin = cmproyectosEmpleados.fechaFin;
        this.dedicacion=cmproyectosEmpleados.dedicacion;
        this.idCiaUsuarioAlta = cmproyectosEmpleados.idCiaUsuarioAlta;
        this.idCiaUsuarioModi = cmproyectosEmpleados.idCiaUsuarioModi;
        this.fechaAlta = cmproyectosEmpleados.fechaAlta;
        this.fechaModi = cmproyectosEmpleados.fechaModi;
    }

    public Integer getIdEquipoTrabajo(){return idEquipoTrabajo;}

    public void setIdProyectoEmpleado(Integer idProyectoEmpleado){ this.idEquipoTrabajo=idProyectoEmpleado;}

    public EmEmpleados getEmpleado(){ return empleado; }

    public void setEmpleado(EmEmpleados empleado){ this.empleado = empleado; }

    public PrProyectos getProyecto(){ return proyecto; }

    public void setProyecto(PrProyectos proyecto){ this.proyecto = proyecto; }

    public Date getFechaInicio(){return fechaInicio;}

    public void setFechaInicio(Date fechaInicio){this.fechaInicio=fechaInicio;}

    public Date getFechaFin(){return fechaFin;}

    public void setFechaFin(Date fechaFin){this.fechaFin=fechaFin;}

    public java.util.Date getFechaAlta(){return fechaAlta;}

    public void setFechaAlta(java.util.Date fechaAlta){this.fechaAlta=fechaAlta;}

    public Integer getIdCiaUsuarioAlta(){return idCiaUsuarioAlta;}

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta){this.idCiaUsuarioAlta=idCiaUsuarioAlta;}

    public java.util.Date getFechaModi(){return fechaModi;}

    public void setFechaModi(java.util.Date fechaModi){this.fechaModi=fechaModi;}

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi){this.idCiaUsuarioModi=idCiaUsuarioModi;}

    public Integer getIdCiaUsuarioModi(){return idCiaUsuarioModi;}

    public Integer getDedicacion(){return dedicacion;}

    public void setDedicacion(Integer dedicacion){this.dedicacion=dedicacion;}

    public String toString(){

        return "EmpleadosProyecto{"+
                "idPoryecto empleado="+ idEquipoTrabajo+
                "id_empleado=" + empleado.getIdEmpleado()+
                ", id_proyecto=" + proyecto.getIdProyecto() +
                ",fecha inicio=" + fechaInicio+
                ",fecha fin=" + fechaFin +
                ",idCiausuarioAlta=" +idCiaUsuarioAlta+
                ",fecha alta=" +fechaAlta+
                ",idCiaUsuarioModi=" +idCiaUsuarioModi+
                ",fechaModi=" + fechaModi+
                ",porcentaje=" +dedicacion+
                "}";
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdEquipoTrabajo(), getEmpleado(), getProyecto(), getFechaInicio(), getFechaFin(),
                getIdCiaUsuarioAlta(), getIdCiaUsuarioModi(), getFechaAlta(), getFechaModi(),getDedicacion());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {return true;}
        if (!(obj instanceof PrEquiposTrabajo)) return false;
        PrEquiposTrabajo that = (PrEquiposTrabajo) obj;
        return getIdEquipoTrabajo().equals(that.getIdEquipoTrabajo()) &&
                getEmpleado().equals(that.getEmpleado()) &&
                getProyecto().equals(that.getProyecto()) &&
                getFechaInicio().equals(that.getFechaInicio()) &&
                getFechaFin().equals(that.getFechaFin()) &&
                getFechaAlta().equals(that.getFechaAlta()) &&
                getIdCiaUsuarioAlta().equals(that.getIdCiaUsuarioAlta()) &&
                getFechaModi().equals(that.getFechaModi()) &&
                getIdCiaUsuarioModi().equals(that.getIdCiaUsuarioModi()) &&
                getDedicacion().equals(that.getDedicacion());
    }
}
