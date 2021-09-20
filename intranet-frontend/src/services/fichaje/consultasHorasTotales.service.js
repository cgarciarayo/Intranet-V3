import { AXIOS } from '@/plugins/axios'

export const consultasHorasTotales = {
    getAllHorasTotalesByIdList,
    exportHorasTotalesEmpleados,
    getHorasTotalesByIdList,
    getHorasMesByIdList,
    getHorasDiaByIdList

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

function getHorasTotalesByIdList (listaIds, fechaInicio, fechaFin) {
    return AXIOS({
        method: 'get',
        url: '/api/fichajes/horasTotales/tiempoTotal',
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

function getHorasMesByIdList (listaIds, fechaInicio, fechaFin) {
    return AXIOS({
        method: 'get',
        url: '/api/fichajes/horasTotales/tiempoMes',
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

function getHorasDiaByIdList (listaIds, fechaInicio, fechaFin) {
    return AXIOS({
        method: 'get',
        url: '/api/fichajes/horasTotales/tiempoDia',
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