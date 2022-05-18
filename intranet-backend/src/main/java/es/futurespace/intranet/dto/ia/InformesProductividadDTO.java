package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import java.util.List;
import java.util.Objects;

public class InformesProductividadDTO {

    private EmEmpleados empleado;

    private List<EstadosMesDTO> estados;

    private List<ImputacionesSemanalesDTO> imputacionesSemanales;

    public EmEmpleados getEmpleado() {
        return empleado;
    }

    public void setEmpleado(EmEmpleados empleado) {
        this.empleado = empleado;
    }

    public List<EstadosMesDTO> getEstados() {
        return estados;
    }

    public void setEstados(List<EstadosMesDTO> estados) {
        this.estados = estados;
    }

    public List<ImputacionesSemanalesDTO> getImputacionesSemanales() {
        return imputacionesSemanales;
    }

    public void setImputacionesSemanales(List<ImputacionesSemanalesDTO> imputacionesSemanales) {
        this.imputacionesSemanales = imputacionesSemanales;
    }

    @Override
    public String toString() {
        return "InformesProductividadDTO{" +
                "empleado=" + empleado +
                ", estados=" + estados +
                ", imputacionesSemanales=" + imputacionesSemanales +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InformesProductividadDTO that = (InformesProductividadDTO) o;
        return Objects.equals(getEmpleado(), that.getEmpleado()) && Objects.equals(getEstados(), that.getEstados()) && Objects.equals(getImputacionesSemanales(), that.getImputacionesSemanales());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getEmpleado(), getEstados(), getImputacionesSemanales());
    }
}
