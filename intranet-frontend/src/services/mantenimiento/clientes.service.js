import { AXIOS } from '@/plugins/axios'

export const clientesService = {
    getAllClientes,
    createCliente,
    updateCliente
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

