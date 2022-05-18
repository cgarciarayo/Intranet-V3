import { AXIOS } from '@/plugins/axios'

export const tipoGestorDocumentacionService = {
    getAllTiposGestorDocumentacion,
}

// executes the request to get all tipos de desarrollo
function getAllTiposGestorDocumentacion () {
    return AXIOS({
        method: 'get',
        url: '/api/tipoGestorDocumentacion',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

