import { AXIOS } from '@/plugins/axios'

export const proyectoService = {
    retrieveProjectInfo,
    retrieveProjectInfoIA,
    saveNewProject,
    updateProject,
    getEmpleadosCanBeValidators,
    getAdminUser,
    getAllEmployeesByProjects,
    getSonProjects,
    getRTsByIdProjects,
    getRCsByIdProjects,
    // getClientesByIdProjects,
}

function retrieveProjectInfo (idProyecto) {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/' + idProyecto,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function retrieveProjectInfoIA (idProyecto) {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/infoIA/' + idProyecto,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function saveNewProject (panelProyectoDTO) {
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

function updateProject (idProyecto, panelProyectoDTO) {
    return AXIOS({
        method: 'put',
        url: '/api/proyecto/' + idProyecto,
        data: panelProyectoDTO,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getEmpleadosCanBeValidators () {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/validadores',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getAdminUser () {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/adminUser',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// Get all Son projects
function getSonProjects(idProyecto){
  return AXIOS({
    method: 'get',
    url:`/api/proyecto/hijos/${idProyecto}`,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
  }
  })
}
function getAllEmployeesByProjects (projectsIds) {
    return AXIOS({
        method: 'get',
        url: '/api/proyectos/getAllEmployeesByProjects',
        params: { projectsIds : projectsIds },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function getRTsByIdProjects (idProjects){
    return AXIOS({
        method: 'get',
        url: '/api/proyectos/getRTsByIdProjects',
        params: { projectsIds : idProjects.toString() },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function getRCsByIdProjects (idProjects){
    return AXIOS({
        method: 'get',
        url: '/api/proyectos/getRCsByIdProjects',
        params: { projectsIds : idProjects.toString() },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}