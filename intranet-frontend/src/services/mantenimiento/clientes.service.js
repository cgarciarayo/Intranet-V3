import { AXIOS } from '@/plugins/axios'

export const clientesService = {
    getClientes
}

// executes the request to get all Clientes
function getClientes () {
    return AXIOS({
        method: 'get',
        url: '/api/clientes',
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}
