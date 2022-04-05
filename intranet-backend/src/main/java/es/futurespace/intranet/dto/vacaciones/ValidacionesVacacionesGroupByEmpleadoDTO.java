package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.dto.SelectorEmpleadosDTO;

import java.util.List;
import java.util.Objects;

public class ValidacionesVacacionesGroupByEmpleadoDTO {

    private SelectorEmpleadosDTO empleado;
    private List<ValidacionesVacacionesDTO> validacionesVacacionesDTOList;

    public SelectorEmpleadosDTO getEmpleado() {
        return empleado;
    }

    public void setEmpleado(SelectorEmpleadosDTO empleado) {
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

