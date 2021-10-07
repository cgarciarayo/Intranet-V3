import { AXIOS } from '@/plugins/axios'

export const ProyectoService = {
    retrieveProjectInfo,
    saveOrUpdateProject,
}

function retrieveProjectInfo (idProyecto) {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/getProyecto',
        params: {idProyecto:idProyecto},
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function saveOrUpdateProject (panelProyectoDTO) {
    return AXIOS({
        method: 'put',
        url: '/api/proyecto/saveOrUpdate',
        data: panelProyectoDTO,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
