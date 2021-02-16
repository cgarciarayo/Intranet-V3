package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import java.util.List;

public class InformesProductividadDTO {

    private EmEmpleados empleado;

    private List<ImputacionesMesDTO> mesesImputados;

    public EmEmpleados getEmpleado() {
        return empleado;
    }

    public void setEmpleado(EmEmpleados empleado) {
        this.empleado = empleado;
    }

    public List<ImputacionesMesDTO> getMesesImputados() {
        return mesesImputados;
    }

    public void setMesesImputados(List<ImputacionesMesDTO> mesesImputados) {
        this.mesesImputados = mesesImputados;
    }

    @Override
    public String toString() {
        return "InformesProductividadDTO{" +
                "empleado=" + empleado +
                ", mesesImputados=" + mesesImputados +
                '}';
    }
}
