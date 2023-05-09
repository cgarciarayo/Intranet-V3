import { AXIOS } from '@/plugins/axios'

export const fichajesOnlineService = {
    newFichajeConexion,
    newFichajeDesconexion,
    newFichajePausa,
    statusEmpleado,
    lastConnection,
    lastPausa,
    tiemposPausa,
    getDatabaseCurrentTimestamp,
    getConnectionTimestamp
}

// executes the request to save signing
function newFichajeConexion () {
    return AXIOS({
        method: 'put',
        url: '/api/fichajesOnline/fichajeConexion',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to save signing
function newFichajeDesconexion () {
    return AXIOS({
        method: 'put',
        url: '/api/fichajesOnline/fichajeDesconexion',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to save signing
function newFichajePausa () {
    return AXIOS({
        method: 'put',
        url: '/api/fichajesOnline/fichajePausa',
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

// executes the request to get last connection register
function lastConnection () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/ultimoFichajePorTipo',
        params: {
            connectionType: 0
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to get last pause register
function lastPausa () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/ultimoFichajePorTipo',
        params: {
            connectionType: 2
        },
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

function getDatabaseCurrentTimestamp(){
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/horaActualBBDD',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getConnectionTimestamp () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/tiempoConexion',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
