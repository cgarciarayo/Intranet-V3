import { AXIOS } from '@/plugins/axios'

export const consultasFichajes = {
    getAllFichajesByIdList,
    exportFichajesEmpleados
}

function getAllFichajesByIdList (listaIds, fechaInicio, fechaFin) {
    return AXIOS({
        method: 'post',
        url: '/api/fichajes',
        params: {
            fechaInicio: fechaInicio,
            fechaFin: fechaFin
        },
        data: JSON.stringify(listaIds),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function exportFichajesEmpleados(mapaEmpleados){
    return AXIOS({
        method: 'post',
        url: '/api/fichajes/exportarInforme',
        data: JSON.stringify(mapaEmpleados),
        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}