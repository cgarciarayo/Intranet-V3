import { AXIOS } from '@/plugins/axios'

export const plEquipoDeTrabajo = {
    getAllPLEquiposDeTrabajoEmpleado,
    exportPLEquiposDeTrabajoEmpleado,
}

function exportPLEquiposDeTrabajoEmpleado(equipoDeTrabajoEmpleadoList){
    return AXIOS({
        method: 'post',
        url: '/api/plEmpleadosEquipo/exportarEquipo',
        data: equipoDeTrabajoEmpleadoList,
        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getAllPLEquiposDeTrabajoEmpleado (idCiaEmpleado, fechaInicio, fechaFin) {
    return AXIOS({
        method: 'get',
        url: '/api/plEmpleadosEquipo/getAllPlEquiposDeTrabajoEmpleado',
        params: {
            idCiaEmpleado: idCiaEmpleado,
            fechaInicio: fechaInicio,
            fechaFin: fechaFin,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}