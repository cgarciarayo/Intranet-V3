import { AXIOS } from '@/plugins/axios'

export const tipoRentabilidadService = {
    getAllTiposRentabilidad,
    getAllTiposRentabilidadProyecto,
    getAllTiposRentabilidadProyectoPlanning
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
function getAllTiposRentabilidadProyecto (idProyecto) {
    return AXIOS({
        method: 'get',
        url: '/api/tipoRentabilidad/' + idProyecto,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function getAllTiposRentabilidadProyectoPlanning (idProyecto) {
    return AXIOS({
        method: 'get',
        url: '/api/tipoRentabilidad/planning/' + idProyecto,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
