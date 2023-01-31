import { AXIOS } from '@/plugins/axios'

export const oficinasService = {
    getAllOffices,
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
