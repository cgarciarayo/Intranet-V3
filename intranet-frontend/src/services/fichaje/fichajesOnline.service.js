// fichajeOnline.service.js
import { AXIOS } from '@/plugins/axios'

export const fichajesOnlineService = {
    newFichajeConexion,
    newFichajeDesconexion,
    newFichajePausa,
    statusEmpleado,
    firstConnection,
    lastConnection,
    lastPausa,
    tiemposPausa,
    getDatabaseCurrentTimestamp,
    getConnectionTimestamp
}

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

function newFichajePausa () {
    return AXIOS({
        method: 'put',
        url: '/api/fichajesOnline/fichajePausa'
    })
}

function statusEmpleado() {
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/estadoConexion'
    })
}

function firstConnection () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/ultimoFichajePorTipo',
        params: {
            connectionType: 0
        }
    })
}

function lastConnection () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/ultimoFichajePorTipo',
        params: {
            connectionType: 1
        }
    })
}

function lastPausa () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/ultimoFichajePorTipo',
        params: {
            connectionType: 2
        }
    })
}

function tiemposPausa () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/tiemposPausa'
    })
}

function getDatabaseCurrentTimestamp(){
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/horaActualBBDD'
    })
}

function getConnectionTimestamp () {
    return AXIOS({
        method: 'get',
        url: '/api/fichajesOnline/tiempoConexion'
    })
}