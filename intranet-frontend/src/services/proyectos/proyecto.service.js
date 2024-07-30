import { AXIOS } from '@/plugins/axios'

export const proyectoService = {
    retrieveProjectInfo,
    retrieveProjectInfoIA,
    saveNewProject,
    updateProject,
    updateFechaBaja,
    getEmpleadosCanBeValidators,
    getSonProjects,
    retrieveProjectWorkTeamInfo,
    pasarActividad,
    getNumDaysTeamWork,
    exportWorkteam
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

function retrieveProjectWorkTeamInfo (idProyecto) {
    return AXIOS({
        method: 'get',
        url: '/api/proyectoEquipo/' + idProyecto,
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

function pasarActividad (idProyectoPadre) {
    return AXIOS({
        method: 'get',
        url: `/api/proyecto/${idProyectoPadre}`,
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

//Dar fecha de baja
function updateFechaBaja (idProyecto) {
    return AXIOS({
        method: 'put',
        url: '/api/proyecto/updateFechaBaja/' + idProyecto,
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

function getNumDaysTeamWork(){
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/getDaysTeamWork',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function saveNewProject (panelProyectoDTO, pasarActividad, migrarImputaciones) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto/create-and-migrate',
        data: JSON.stringify(panelProyectoDTO),
        params: {
            pasarActividad: pasarActividad,
            migrarImputaciones: migrarImputaciones
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function exportWorkteam(workteam){
    return AXIOS({
        method: "post",
        url: "/api/proyecto/exportarEquipoTrabajo",
        data: workteam,
        responseType: 'blob',
        headers: {
          "Content-Type": "application/json",
          Authorization: sessionStorage.getItem("token"),
        },
      });
}
