import { AXIOS } from '@/plugins/axios'

export const consultasFichajes = {
    getAllFichajesByIdList,
    exportFichajesEmpleados,
    getAllFichajesErroneos
}

function getAllFichajesByIdList (listaIds, fechaInicio, fechaFin) {
    return AXIOS({
        method: 'get',
        url: '/api/fichajes/ids/',
        params: {
            listaIds: listaIds,
            fechaInicio: fechaInicio,
            fechaFin: fechaFin,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function exportFichajesEmpleados(listaIds, fechaInicio, fechaFin){
    return AXIOS({
        method: 'post',
        url: '/api/fichajes/exportarInforme/',
        params: {
            fechaInicio: fechaInicio,
            fechaFin: fechaFin,
        },
        data: listaIds,
        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getAllFichajesErroneos (fechaInicio, fechaFin) {
    return AXIOS({
        method: 'get',
        url: '/api/fichajesErroneos/',
        params: {
            fechaInicio: fechaInicio,
            fechaFin: fechaFin,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}