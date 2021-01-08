import { AXIOS } from '@/plugins/axios'

export const fichajesOnlineService = {
    empleadoLogueado,
    newfichaje,
    statusEmpleado,
    horaEmpleado,
    tiempoConexion
}

// executes the request to get employee logged
function empleadoLogueado () {
    return AXIOS({
        method: 'get',
        url: 'api/empleados/logeado',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to save signing
function newfichaje () {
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