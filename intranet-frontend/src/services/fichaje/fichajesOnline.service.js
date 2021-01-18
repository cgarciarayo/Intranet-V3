import { AXIOS } from '@/plugins/axios'

export const fichajesOnlineService = {
    newFichajeConexion,
    newFichajeDesconexion,
    newFichajePausa,
    statusEmpleado,
    horaEmpleado,
    horaPausa,
    tiemposPausa
}

// executes the request to save signing
function newFichajeConexion () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajeOnline/fichajeConexion',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to save signing
function newFichajeDesconexion () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajeOnline/fichajeDesconexion',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to save signing
function newFichajePausa () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajeOnline/fichajePausa',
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


function horaPausa () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/horaPausa',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function tiemposPausa () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/tiemposPausa',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}