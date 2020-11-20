package es.futurespace.intranet.dto.mantenimiento;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EmpleadoUnidadesEjecucionDTO {

    private static final Logger log = LogManager.getLogger(EmpleadoUnidadesEjecucionDTO.class);

    private Integer id;

    private Integer idEmpleadoCia;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;


    public EmpleadoUnidadesEjecucionDTO(Object[] empleado) {
        this.id =(Integer)((Object[])empleado[0])[0];
        this.idEmpleadoCia = (Integer) ((Object[])empleado[0])[1];
        this.nombre = (String) ((Object[])empleado[0])[3];
        this.primerApellido = (String) ((Object[])empleado[0])[4];
        this.segundoApellido = (String) ((Object[])empleado[0])[5];
    }

    public EmpleadoUnidadesEjecucionDTO(){

    }

    public static Logger getLog() {
        return log;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdEmpleadoCia() {
        return idEmpleadoCia;
    }

    public void setIdEmpleadoCia(Integer idEmpleadoCia) {
        this.idEmpleadoCia = idEmpleadoCia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPrimerApellido() {
        return primerApellido;
    }

    public void setPrimerApellido(String primerApellido) {
        this.primerApellido = primerApellido;
    }

    public String getSegundoApellido() {
        return segundoApellido;
    }

    public void setSegundoApellido(String segundoApellido) {
        this.segundoApellido = segundoApellido;
    }


    @Override
    public String toString() {
        return "EmpleadoPmDTO{" +
                "id=" + id +
                ", idEmpleadoCia=" + idEmpleadoCia +
                ", nombre='" + nombre + '\'' +
                ", primerApellido='" + primerApellido + '\'' +
                ", segundoApellido='" + segundoApellido +
                '}';
    }
}