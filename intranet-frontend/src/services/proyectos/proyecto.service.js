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
    createAndMigrateProyecto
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
        method: 'delete',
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

function saveNewProject (panelProyectoDTO,pasarActividad) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto',
        data: panelProyectoDTO,
        params:{
            pasarActividad:pasarActividad,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function pasarActividad (idProyectoPadre) {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto',
        params:{
            idProyectoPadre:idProyectoPadre,
        },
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

function createAndMigrateProyecto(projectData) {
    //console.log("Datos del proyecto recibidos:", projectData);
    
    if (!projectData || !projectData.idCliente) {
        //console.error('Faltan campos necesarios en los datos del proyecto');
        return Promise.reject('Datos del proyecto inválidos');
    }

    const postData = JSON.stringify({
        idProyecto: projectData.idProyecto,
        nombre: projectData.nombre,
        fechaInicio: projectData.fechaInicio,
        fechaFin: projectData.fechaFin,
        fechaGarantia: projectData.fechaGarantia,
        fechaArranqueProyecto: projectData.fechaArranqueProyecto,
        lugar: projectData.lugar,
        observaciones: projectData.observaciones,
        idTipoProyecto: projectData.idTipoProyecto,
        idProyectoPadre: projectData.idProyectoPadre,
        idCliente: projectData.idCliente,
        idCompania: projectData.idCompania,
        idUnidadEjecucion: projectData.idUnidadEjecucion,
        idCiaRT: projectData.idCiaRT,
        idCiaSegundoRT: projectData.idCiaSegundoRT,
        idCiaRC: projectData.idCiaRC,
        idEstadoProyecto: projectData.idEstadoProyecto,
        idTipoDesarrollo: projectData.idTipoDesarrollo,
        idTipoGestorDocumental: projectData.idTipoGestorDocumental,
        nombreProyectoPadre: projectData.nombreProyectoPadre,
        
        //proyectoPadre: projectData.proyectoPadre
    });

    return AXIOS({
        method: 'post',
        url: '/api/proyecto/create-and-migrate',
        data: postData,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}


