import { AXIOS } from '@/plugins/axios'

export const oficinasService = {
    getAllOffices,
    getOfficeById,
}

// executes the request to get all employees actives
function  getAllOffices (originView) {
    return AXIOS({
        method: 'get',
        url: '/api/oficinas',
        params: {vistaOrigen: originView},
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function  getOfficeById (idOficina) {
    console.log(idOficina)
    return AXIOS({
        method: 'get',
        url: '/api/oficinas/getOficina',
        params: {idOficina: idOficina},
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}