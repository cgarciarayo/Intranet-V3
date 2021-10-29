import { AXIOS } from '@/plugins/axios'

export const consultasHorasTotales = {
    getAllHorasTotalesByIdList,
    exportHorasTotalesEmpleados

}

function getAllHorasTotalesByIdList (listaIds, fechaInicio, fechaFin, desglose) {
    return AXIOS({
        method: 'get',
        url: '/api/fichajes/horasTotales/',
        params: {
            listaIds: listaIds,
            fechaInicio: fechaInicio,
            fechaFin: fechaFin,
            desglose: desglose
        },
        //data: JSON.stringify(listaIds),
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function exportHorasTotalesEmpleados(listaIds, fechaInicio, fechaFin, desglose){
    return AXIOS({
        method: 'post',
        url: '/api/fichajes/horasTotales/exportarInforme',
        params: {
            listaIds: listaIds,
            fechaInicio: fechaInicio,
            fechaFin: fechaFin,
            desglose: desglose
        },
        //data: JSON.stringify(mapaEmpleados),
        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}