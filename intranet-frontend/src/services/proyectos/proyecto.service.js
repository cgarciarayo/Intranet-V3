import { AXIOS } from '@/plugins/axios'

export const proyectoService = {
    retrieveProjectInfo,
    retrieveProjectInfoIA,
    saveNewProject,
    updateProject,
    getEmpleadosCanBeValidators,
    getSonProjects,
    retrieveProjectWorkTeamInfo,
    pasarActividad,
    getNumDaysTeamWork,
    exportWorkteam,
    deleteEmployeeOfWorkTeam,
    editEmployeeOfWorkTeam,
    cancelWorkTeam,
    deleteValidator,
    addValidator,
    getProjectIdByName
}

function getProjectIdByName (nombre){
    return AXIOS({
        method: 'get',
        url: '/api/idProjectByName/' + nombre,
        params:{
            nombre: nombre
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
          }
    })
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

function deleteEmployeeOfWorkTeam (deleteEmpleados, idProyecto) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto/deleteEmployeeOfWorkteam/' + idProyecto,
        params: {
            idCiaEmpleado: deleteEmpleados.idCiaEmpleado
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}



function editEmployeeOfWorkTeam (idCiaEmpleado, fechaInicioOld, fechaFinOld, fechaInicioNew, fechaFinNew, dedicationPorcentageEdit, idProyecto) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto/editEmployeeOfWorkteam/' + idProyecto,
        params: {
            idCiaEmpleado: idCiaEmpleado,
            fechaInicioOld: fechaInicioOld,
            fechaFinOld: fechaFinOld,
            fechaInicioNew: fechaInicioNew,
            fechaFinNew: fechaFinNew,
            dedicationPorcentageEdit: dedicationPorcentageEdit
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function cancelWorkTeam (equipo, idProyecto) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto/cancelWorkteam',
        data: equipo,
        params:{
            idProyecto: idProyecto
        },
        headers: {
            "Content-Type": "application/json",
            Authorization: sessionStorage.getItem("token"),
        },
    })
}

function deleteValidator (idCiaEmpleado, idProyecto) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto/deleteValidator',
        params:{
            idCiaEmpleado: idCiaEmpleado,
            idProyecto: idProyecto
        },
        headers: {
            "Content-Type": "application/json",
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function addValidator (validadores, idProyecto) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto/addValidator',
        data: validadores,
        params:{
            idProyecto: idProyecto
        },
        headers: {
            "Content-Type": "application/json",
            Authorization: sessionStorage.getItem('token')
        }
    })
}
