import { AXIOS } from '@/plugins/axios'

export const clientesService = {
    getAllClientes,
    createCliente,
    updateCliente,
    getUbicaciones
}

function getUbicaciones () {
    return AXIOS({
        method: 'get',
        url: '/api/clientes/ubicaciones',
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function getAllClientes () {
    return AXIOS({
        method: 'get',
        url: '/api/clientes',
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function createCliente (cliente) {
    return AXIOS({
        method: 'post',
        url: '/api/clientes',
        data: JSON.stringify(cliente),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function updateCliente (cliente) {
    return AXIOS({
        method: 'put',
        url: '/api/clientes',
        data: JSON.stringify(cliente),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

