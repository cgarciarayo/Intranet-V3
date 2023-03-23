import { AXIOS } from '@/plugins/axios'

export const tipoRentabilidadService = {
    getAllTiposRentabilidad
}

// executes the request to get all tipos de desarrollo
function getAllTiposRentabilidad () {
    return AXIOS({
        method: 'get',
        url: '/api/tipoRentabilidad',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
