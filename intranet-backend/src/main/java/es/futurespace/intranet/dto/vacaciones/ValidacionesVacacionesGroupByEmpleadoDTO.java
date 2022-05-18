package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.dto.EmpleadosDTO;

import java.util.List;
import java.util.Objects;

public class ValidacionesVacacionesGroupByEmpleadoDTO {

    private EmpleadosDTO empleado;
    private List<ValidacionesVacacionesDTO> validacionesVacacionesDTOList;

    public EmpleadosDTO getEmpleado() {
        return empleado;
    }

    public void setEmpleado(EmpleadosDTO empleado) {
        this.empleado = empleado;
    }

    public List<ValidacionesVacacionesDTO> getValidacionesVacacionesDTOList() {
        return validacionesVacacionesDTOList;
    }

    public void setValidacionesVacacionesDTOList(List<ValidacionesVacacionesDTO> validacionesVacacionesDTOList) {
        this.validacionesVacacionesDTOList = validacionesVacacionesDTOList;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValidacionesVacacionesGroupByEmpleadoDTO that = (ValidacionesVacacionesGroupByEmpleadoDTO) o;
        return Objects.equals(getEmpleado(), that.getEmpleado()) && Objects.equals(getValidacionesVacacionesDTOList(), that.getValidacionesVacacionesDTOList());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getEmpleado(), getValidacionesVacacionesDTOList());
    }

    @Override
    public String toString() {
        return "ValidacionesVacacionesGroupByEmpleadoDTO{" +
                "empleado=" + empleado +
                ", validacionesVacacionesDTOList=" + validacionesVacacionesDTOList +
                '}';
    }
}

