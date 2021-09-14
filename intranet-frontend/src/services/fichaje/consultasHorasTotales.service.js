import { AXIOS } from '@/plugins/axios'

export const consultasHorasTotales = {
    getAllHorasTotalesByIdList,
    exportHorasTotalesEmpleados
}

function getAllHorasTotalesByIdList (listaIds, fechaInicio, fechaFin) {
    return AXIOS({
        method: 'get',
        url: '/api/fichajes/horasTotales/',
        params: {
            listaIds: listaIds,
            fechaInicio: fechaInicio,
            fechaFin: fechaFin
        },
        //data: JSON.stringify(listaIds),
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function exportHorasTotalesEmpleados(mapaEmpleados){
    return AXIOS({
        method: 'post',
        url: '/api/fichajes/horasTotales/exportarInforme',
        data: JSON.stringify(mapaEmpleados),
        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}