import { AXIOS } from '@/plugins/axios'

export const tipoDesarrolloService = {
    getAllTiposDesarrollo,
    createTipoDesarrollo,
    dischargeTipoDesarrollo,
    updateTipoDesarrollo,
    activateTipoDesarrollo
}

// executes the request to get all tipos de desarrollo
function getAllTiposDesarrollo (filtroActivos) {
    return AXIOS({
        method: 'get',
        url: '/api/tipoDesarrollo',
        params: { filtroActivos: filtroActivos },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new tipo de desarrollo
function createTipoDesarrollo (tipoDesarrollo) {
    return AXIOS({
        method: 'post',
        url: '/api/tipoDesarrollo',
        data: JSON.stringify({ nombre: tipoDesarrollo.nombre }),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function activateTipoDesarrollo (tipoDesarrollo) {

    return AXIOS({
        method: 'put',
        url: '/api/activarTipoDesarrollo',
        data: tipoDesarrollo,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to delete a tipo de desarrollo
function dischargeTipoDesarrollo (idTipoDesarrollo) {
    return AXIOS({
        method: 'delete',
        url: '/api/tipoDesarrollo/' + idTipoDesarrollo,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to update a tipo de desarrollo
function updateTipoDesarrollo (tipoDesarrollo) {
    return AXIOS({
        method: 'put',
        url: '/api/tipoDesarrollo',
        data: JSON.stringify({ idTipoDesarrollo: tipoDesarrollo.idTipoDesarrollo, nombre: tipoDesarrollo.nombre }),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
