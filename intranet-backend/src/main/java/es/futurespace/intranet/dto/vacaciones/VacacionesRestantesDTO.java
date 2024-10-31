package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

public class VacacionesRestantesDTO {

    private Integer idCiaEmpleado;

    private String nombreEmpleado;

    private String nombreManager;

    private Integer diasVacacionesPasado;

    private Integer diasVacacionesPresente;

    private Integer diasVacacionesFuturo;

    public VacacionesRestantesDTO(Integer idCiaEmpleado, String nombreEmpleado, String nombreManager, Integer diasVacacionesPasado, Integer diasVacacionesPresente, Integer diasVacacionesFuturo) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombreEmpleado = nombreEmpleado;
        this.nombreManager = nombreManager;
        this.diasVacacionesPasado = diasVacacionesPasado;
        this.diasVacacionesPresente = diasVacacionesPresente;
        this.diasVacacionesFuturo = diasVacacionesFuturo;
    }

    public Integer getIdCiaEmpleado(){
        return idCiaEmpleado;
    }

    public String getNombreEmpleado() {
        return nombreEmpleado;
    }

    public String getNombreManager() {
        return nombreManager;
    }

    public Integer getDiasVacacionesPasado() {
        return diasVacacionesPasado;
    }

    public Integer getDiasVacacionesPresente() {
        return diasVacacionesPresente;
    }

    public Integer getDiasVacacionesFuturo() {
        return diasVacacionesFuturo;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public void setNombreEmpleado(String nombreEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
    }

    public void setNombreManager(String nombreManager) {
        this.nombreManager = nombreManager;
    }

    public void setDiasVacacionesPasado(Integer diasVacacionesPasado) {
        this.diasVacacionesPasado = diasVacacionesPasado;
    }

    public void setDiasVacacionesPresente(Integer diasVacacionesPresente) {
        this.diasVacacionesPresente = diasVacacionesPresente;
    }

    public void setDiasVacacionesFuturo(Integer diasVacacionesFuturo) {
        this.diasVacacionesFuturo = diasVacacionesFuturo;
    }
}
