import { AXIOS } from '@/plugins/axios'

export const equipoDeTrabajo = {
    getAllEquiposDeTrabajoEmpleado,
    exportEquiposDeTrabajoEmpleado,
}

function exportEquiposDeTrabajoEmpleado(equipoDeTrabajoEmpleadoList){
    return AXIOS({
        method: 'post',
        url: '/api/empleadosEquipo/exportarEquipo',
        data: equipoDeTrabajoEmpleadoList,
        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getAllEquiposDeTrabajoEmpleado (idCiaEmpleado, fechaInicio, fechaFin, filterActive) {
    return AXIOS({
        method: 'get',
        url: '/api/empleadosEquipo/getAllEquiposDeTrabajoEmpleado',
        params: {
            idCiaEmpleado: idCiaEmpleado,
            fechaInicio: fechaInicio,
            fechaFin: fechaFin,
            filterActive:filterActive,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}