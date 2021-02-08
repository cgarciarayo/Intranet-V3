package es.futurespace.intranet.entity.ia;


import es.futurespace.intranet.entity.proyectos.PrProyectos;

import javax.persistence.Embeddable;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.ManyToOne;
import java.io.Serializable;

@Embeddable
public class ProyectoImputadoPK implements Serializable {

    private static final long serialVersionUID = 1L;


   /* @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "ID_PROYECTO", nullable = false)

            })*/
   @ManyToOne
   @JoinColumn(name = "ID_PROYECTO", nullable = false, referencedColumnName = "idProyecto")
    private PrProyectos proyecto;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name="ID_EMPLEADO", insertable=false, updatable=false, referencedColumnName="ID_EMPLEADO"),
            @JoinColumn(name="F_INICIO", insertable=false, updatable=false, referencedColumnName="F_INICIO"),
            @JoinColumn(name="F_FIN", insertable=false, updatable=false, referencedColumnName="F_FIN")
            /*@JoinColumn(name = "ID_EMPLEADO", insertable = false, updatable = false),
            @JoinColumn(name = "F_FIN", insertable = false, updatable = false),
            @JoinColumn(name = "F_INICIO", insertable = false, updatable = false)*/
    })
    private PeriodoImputacion periodoImputacion;

    public ProyectoImputadoPK() {

    }

    public ProyectoImputadoPK(PrProyectos proyecto, PeriodoImputacion periodoImputacion) {
        this.proyecto = proyecto;
        this.periodoImputacion = periodoImputacion;
    }

    public PrProyectos getProyecto() {
        return proyecto;
    }

    public void setProyecto(PrProyectos proyecto) {
        this.proyecto = proyecto;
    }

    public PeriodoImputacion getPeriodoImputacion() {
        return periodoImputacion;
    }

    public void setPeriodoImputacion(PeriodoImputacion periodoImputacion) {
        this.periodoImputacion = periodoImputacion;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;

        result = prime * result + ((periodoImputacion == null) ? 0 : periodoImputacion.hashCode());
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
        ProyectoImputadoPK other = (ProyectoImputadoPK) obj;

        if (proyecto == null) {
            if (other.proyecto != null)
                return false;
        } else if (!proyecto.equals(other.proyecto))
            return false;
        if (periodoImputacion == null) {
            if (other.periodoImputacion != null)
                return false;
        } else if (!periodoImputacion.equals(other.periodoImputacion))
            return false;
        return true;
    }

    @Override
    public String toString() {
        return "ProyectoImputadoPK{" +
                "proyecto=" + proyecto +
                ", periodoImputacion=" + periodoImputacion +
                '}';
    }
}