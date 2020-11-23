package es.futurespace.intranet.dto.mantenimiento;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;

import java.util.Date;

public class UnidadesEjecucionDTO {

  private Integer id;

  private String nombre;

  private Integer idCiaDirector;

  private Integer idCiaPM;

  public EmpleadoUnidadesEjecucionDTO empleadoPM;

  public EmpleadoUnidadesEjecucionDTO empleadoDirector;

  private Date fechaBaja;

    public UnidadesEjecucionDTO(CtUnidadesEjecucion unidadEjecucion) {
        this.id = unidadEjecucion.getId();
        this.nombre = unidadEjecucion.getNombre();
        this.idCiaPM = unidadEjecucion.getIdCiaPM();
        this.idCiaDirector = unidadEjecucion.getIdCiaDirector();
        this.empleadoPM = new EmpleadoUnidadesEjecucionDTO();
        this.empleadoDirector = new EmpleadoUnidadesEjecucionDTO();
        this.fechaBaja = unidadEjecucion.getFechaBaja();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getIdCiaDirector() {
        return idCiaDirector;
    }

    public void setIdCiaDirector(Integer idCiaDirector) {
        this.idCiaDirector = idCiaDirector;
    }

    public Integer getIdCiaPM() {
        return idCiaPM;
    }

    public void setIdCiaPM(Integer idCiaPM) {
        this.idCiaPM = idCiaPM;
    }

    public EmpleadoUnidadesEjecucionDTO getEmpleadoPM() {
        return empleadoPM;
    }

    public void setEmpleadoPM(EmpleadoUnidadesEjecucionDTO empleadoPM) {
        this.empleadoPM = empleadoPM;
    }

    public EmpleadoUnidadesEjecucionDTO getEmpleadoDirector() {
        return empleadoDirector;
    }

    public void setEmpleadoDirector(EmpleadoUnidadesEjecucionDTO empleadoDirector) {
        this.empleadoDirector = empleadoDirector;
    }

    public Date getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(Date fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    @Override
    public String toString() {
        return "UnidadesEjecucionDTO{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", idCiaDirector=" + idCiaDirector +
                ", idCiaPM=" + idCiaPM +
                ", empleadoPM=" + empleadoPM +
                ", empleadoDirector=" + empleadoDirector +
                ", fechaBaja=" + fechaBaja +
                '}';
    }
}
