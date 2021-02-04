import { AXIOS } from '@/plugins/axios'

export const consultasFichajes = {
    getAllFichajesByIdList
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