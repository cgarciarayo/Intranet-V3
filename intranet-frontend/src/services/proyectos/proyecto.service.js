import { AXIOS } from '@/plugins/axios'

export const ProyectoService = {
    retrieveProjectInfo,
    saveNewProject,
    updateProject,
    getDTOTemplate,
}

function retrieveProjectInfo (idProyecto) {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/{' + idProyecto + '}',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function saveNewProyecto (panelProyectoDTO) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto',
        data: panelProyectoDTO,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function updateProyecto (idProyecto, panelProyectoDTO) {
    return AXIOS({
        method: 'put',
        url: '/api/proyecto/{' + idProyecto + '}',
        data: panelProyectoDTO,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getDTOTemplate () {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/template',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
