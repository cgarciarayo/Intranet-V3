package es.futurespace.intranet.dto;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.oficinas.CtOficinas;

import java.util.List;
import java.util.Objects;

public class EmpleadosLoginDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private String email;

    private List<CtRoles> roles;

    private CtOficinas oficina;

    private CtPuestos puesto;

    private Integer diasVacacionesPasado;

    private Integer diasVacacionesPresente;

    private Integer diasVacacionesTotal;

    private Integer diasSobreesfuerzo;

    private boolean vacacionesPasadoNoCaducan;

    public EmpleadosLoginDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String email, List<CtRoles> roles, CtOficinas oficina, CtPuestos puesto, Integer diasVacacionesPasado, Integer diasVacacionesPresente, Integer diasVacacionesTotal, Integer diasSobreesfuerzo, boolean vacacionesPasadoNoCaducan) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
        this.roles = roles;
        this.oficina = oficina;
        this.puesto = puesto;
        this.diasVacacionesPasado = diasVacacionesPasado;
        this.diasVacacionesPresente = diasVacacionesPresente;
        this.diasVacacionesTotal = diasVacacionesTotal;
        this.diasSobreesfuerzo = diasSobreesfuerzo;
        this.vacacionesPasadoNoCaducan = vacacionesPasadoNoCaducan;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<CtRoles> getRoles() { return roles; }

    public void setRoles(List<CtRoles> roles) { this.roles = roles; }

    public CtOficinas getOficina() { return oficina; }

    public void setOficina(CtOficinas oficina) { this.oficina = oficina; }

    public CtPuestos getPuesto() { return puesto; }

    public void setPuesto(CtPuestos puesto) { this.puesto = puesto; }

    public Integer getDiasVacacionesPasado() {
        return diasVacacionesPasado;
    }

    public void setDiasVacacionesPasado(Integer diasVacacionesPasado) {
        this.diasVacacionesPasado = diasVacacionesPasado;
    }

    public Integer getDiasVacacionesPresente() {
        return diasVacacionesPresente;
    }

    public void setDiasVacacionesPresente(Integer diasVacacionesPresente) {
        this.diasVacacionesPresente = diasVacacionesPresente;
    }

    public Integer getDiasVacacionesTotal() {
        return diasVacacionesTotal;
    }

    public void setDiasVacacionesTotal(Integer diasVacacionesTotal) {
        this.diasVacacionesTotal = diasVacacionesTotal;
    }

    public Integer getDiasSobreesfuerzo() {
        return diasSobreesfuerzo;
    }

    public void setDiasSobreesfuerzo(Integer diasSobreesfuerzo) {
        this.diasSobreesfuerzo = diasSobreesfuerzo;
    }

    public boolean getVacacionesPasadoNoCaducan() {
        return vacacionesPasadoNoCaducan;
    }

    public void setVacacionesPasadoNoCaducan(boolean vacacionesPasadoNoCaducan) {
        this.vacacionesPasadoNoCaducan = vacacionesPasadoNoCaducan;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmpleadosLoginDTO that = (EmpleadosLoginDTO) o;
        return Objects.equals(getIdCiaEmpleado(), that.getIdCiaEmpleado()) && Objects.equals(getNombre(), that.getNombre()) && Objects.equals(getPrimerApellido(), that.getPrimerApellido()) && Objects.equals(getSegundoApellido(), that.getSegundoApellido()) && Objects.equals(getEmail(), that.getEmail()) && Objects.equals(getRoles(), that.getRoles()) && Objects.equals(getOficina(), that.getOficina()) && Objects.equals(getPuesto(), that.getPuesto()) && Objects.equals(getDiasVacacionesPasado(), that.getDiasVacacionesPasado()) && Objects.equals(getDiasVacacionesPresente(), that.getDiasVacacionesPresente()) && Objects.equals(getDiasVacacionesTotal(), that.getDiasVacacionesTotal()) && Objects.equals(getDiasSobreesfuerzo(), that.getDiasSobreesfuerzo()) && Objects.equals(getVacacionesPasadoNoCaducan(), that.getVacacionesPasadoNoCaducan());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdCiaEmpleado(), getNombre(), getPrimerApellido(), getSegundoApellido(), getEmail(), getRoles(), getOficina(), getPuesto(), getDiasVacacionesPasado(), getDiasVacacionesPresente(), getDiasVacacionesTotal(), getDiasSobreesfuerzo(), getVacacionesPasadoNoCaducan());
    }

    @Override
    public String toString() {
        return "EmpleadosLoginDTO{" +
                "idCiaEmpleado=" + idCiaEmpleado +
                ", nombre='" + nombre + '\'' +
                ", primerApellido='" + primerApellido + '\'' +
                ", segundoApellido='" + segundoApellido + '\'' +
                ", email='" + email + '\'' +
                ", roles=" + roles +
                ", oficina=" + oficina +
                ", puesto=" + puesto +
                ", diasVacacionesPasado=" + diasVacacionesPasado +
                ", diasVacacionesPresente=" + diasVacacionesPresente +
                ", diasVacacionesTotal=" + diasVacacionesTotal +
                ", diasSobreesfuerzo=" + diasSobreesfuerzo +
                ", vacacionesPasadoNoCaducan=" + vacacionesPasadoNoCaducan +
                '}';
    }
}
