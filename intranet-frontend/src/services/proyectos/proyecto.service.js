import { AXIOS } from '@/plugins/axios'

export const ProyectoService = {
    retrieveProjectInfo
}

function retrieveProjectInfo (idProyecto) {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/getPanelProyectoDTO',
        params: {idProyecto:idProyecto},
        headers: {
            'Access-Control-Allow-Origin': '*',
            'Access-Control-Allow-Methods': 'GET, POST, OPTIONS, PUT, PATCH, DELETE',
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
