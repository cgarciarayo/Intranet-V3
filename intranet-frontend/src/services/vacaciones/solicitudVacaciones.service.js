import { AXIOS } from '@/plugins/axios'

export const solicitudVacacionesService = {
    getRequest,
    getTotalVacations,
    getConsumedVacations,
}

function getRequest () {
    return AXIOS({
        method: 'get',
        url: '/api/peticionesVacaciones',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getTotalVacations () {
    return AXIOS({
        method: 'get',
        url: '/api/empleados/vacacionesDisponibles',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getConsumedVacations () {
    return AXIOS({
        method: 'get',
        url: '/api/empleados/vacacionesConsumidas',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}