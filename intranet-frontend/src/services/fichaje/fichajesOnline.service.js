import { AXIOS } from '@/plugins/axios'

export const fichajesOnlineService = {
    newFichaje,
    statusEmpleado,
    horaEmpleado,
    tiempoConexion
}

// executes the request to save signing
function newFichaje () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajeOnline',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to get employee status
function statusEmpleado () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/estadoConexion',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to get employee status
function horaEmpleado () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/horaConexion',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}


function tiempoConexion () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/tiempoConexion',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}