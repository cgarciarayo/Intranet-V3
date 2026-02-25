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
    getProjectIdByName,
    transparentSave,
    deleteProyectoVolverCancelar,
   	comprobarFechaImputaciones21, 
    comprobarNombre,
    comprobarSumaOferta,
    comprobarImputacionesProyecto,
    comprobarRangoMesesPlanning,
    getTamSdmCliente,
    tamEntradaProyectos,
    comprobarValoresPlanning,
    comprobarValoresEjecuciones,
    eliminarPlanningFueraFecha,
    exportEconomicReport,
}
  
 function comprobarFechaImputaciones21(fechaInicio, fechaFin, idProyectoPadre){  
    return AXIOS({  
        method: 'get',  
        url: '/api/comprobarFechaImputaciones21/',  
        params: {  
            fechaInicio: fechaInicio,  
            fechaFin: fechaFin,  
            idProyectoPadre: idProyectoPadre, 
         },  
        headers: { 
             'Content-Type': 'application/json',  
            Authorization: sessionStorage.getItem('token')  
        }  
    })  
 }  

 function comprobarNombre(nombre){
    return AXIOS({
        method: 'get',
        url: '/api/comprobarNombre/',
        params: {
            nombre: nombre,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
 }
  
 function comprobarSumaOferta(idProyectoPadre, idProyecto, valorOferta){  
    return AXIOS({  
        method: 'get',  
        url: '/api/comprobarSumaOferta/',  
        params: {  
            idProyectoPadre: idProyectoPadre,  
            idProyecto: idProyecto, 
             valorOferta: valorOferta, 
         },  
        headers: { 
             'Content-Type': 'application/json',  
            Authorization: sessionStorage.getItem('token')  
        }  
    })  
 } 

function getProjectIdByName (nombre,userLogged){
    return AXIOS({
        method: 'get',
        url: '/api/idProjectByName/' + nombre,
        params:{
            nombre: nombre,
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function retrieveProjectInfo (idProyecto,userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/' + idProyecto,
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function retrieveProjectWorkTeamInfo (idProyecto,userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/proyectoEquipo/' + idProyecto,
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function retrieveProjectInfoIA (idProyecto,userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/infoIA/' + idProyecto,
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}


function pasarActividad (idProyectoPadre,userLogged) {
    return AXIOS({
        method: 'get',
        url: `/api/proyecto/${idProyectoPadre}`,
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function updateProject (idProyecto, panelProyectoDTO,userLogged) {
    return AXIOS({
        method: 'put',
        url: '/api/proyecto/' + idProyecto,
        data: panelProyectoDTO,
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getEmpleadosCanBeValidators (userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/validadores',
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// Get all Son projects
function getSonProjects(idProyecto,userLogged){
  return AXIOS({
    method: 'get',
    url:`/api/proyecto/hijos/${idProyecto}`,
    params: {
        userLogged:userLogged,
    },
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

function saveNewProject (panelProyectoDTO, pasarActividad, migrarImputaciones,userLogged) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto/create-and-migrate',
        data: JSON.stringify(panelProyectoDTO),
        params: {
            pasarActividad: pasarActividad,
            migrarImputaciones: migrarImputaciones,
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function transparentSave (panelProyectoDTO, pasarActividad, migrarImputaciones) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto/transparentSave',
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

function exportWorkteam(workteam,userLogged){

    return AXIOS({
        method: "post",
        url: "/api/proyecto/exportarEquipoTrabajo",
        data: workteam,
        responseType: 'blob',
        params: {
            userLogged:userLogged,
        },
        headers: {
          "Content-Type": "application/json",
          Authorization: sessionStorage.getItem("token"),
        },
      });
}

function deleteEmployeeOfWorkTeam (deleteEmpleados, idProyecto,userLogged) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto/deleteEmployeeOfWorkteam/' + idProyecto,
        params: {
            idCiaEmpleado: deleteEmpleados.idCiaEmpleado,
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}



function editEmployeeOfWorkTeam (idCiaEmpleado, fechaInicioOld, fechaFinOld, fechaInicioNew, fechaFinNew, dedicationPorcentageEdit, idProyecto,userLogged) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto/editEmployeeOfWorkteam/' + idProyecto,
        params: {
            idCiaEmpleado: idCiaEmpleado,
            fechaInicioOld: fechaInicioOld,
            fechaFinOld: fechaFinOld,
            fechaInicioNew: fechaInicioNew,
            fechaFinNew: fechaFinNew,
            dedicationPorcentageEdit: dedicationPorcentageEdit,
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function cancelWorkTeam (equipo, idProyecto,userLogged) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto/cancelWorkteam',
        data: equipo,
        params:{
            idProyecto: idProyecto,
            userLogged:userLogged,
        },
        headers: {
            "Content-Type": "application/json",
            Authorization: sessionStorage.getItem("token"),
        },
    })
}

function deleteValidator (idCiaEmpleado, idProyecto,userLogged) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto/deleteValidator',
        params:{
            idCiaEmpleado: idCiaEmpleado,
            idProyecto: idProyecto,
            userLogged:userLogged,
        },
        headers: {
            "Content-Type": "application/json",
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function addValidator (validadores, idProyecto,userLogged) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto/addValidator',
        data: validadores,
        params:{
            idProyecto: idProyecto,
            userLogged:userLogged
        },
        headers: {
            "Content-Type": "application/json",
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function deleteProyectoVolverCancelar (idProyecto, userLogged) {
    return AXIOS({
        method: 'post',
        url: '/api/proyecto/deleteProyectoVolverCancelar/' + idProyecto,
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function comprobarImputacionesProyecto (idProyecto, userLogged){
    return AXIOS({
        method: 'get',
        url: '/api/comprobarImputacionesProyecto/' + idProyecto,
        params:{
            userLogged: userLogged
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function comprobarRangoMesesPlanning (idProyecto, userLogged){
    return AXIOS({
        method: 'get',
        url: '/api/comprobarMesesPlanning/' + idProyecto,
        params:{
            userLogged: userLogged
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function getTamSdmCliente(idProyecto,userLogged){
    return AXIOS({
        method: 'get',
        url: '/api/getTamSdmCliente',
        params: {
            idProyecto: idProyecto,
            userLogged: userLogged
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function tamEntradaProyectos(idCliente,userLogged){
    return AXIOS({
        method: 'get',
        url: '/api/tamEntradaProyectos',
        params: {
            idCliente: idCliente,
            userLogged: userLogged
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function comprobarValoresPlanning (idProyecto, fechaInicio, fechaFin){
    return AXIOS({
        method: 'get',
        url: '/api/comprobarValoresPlanning/' + idProyecto,
        params:{
            fechaInicio: fechaInicio,
            fechaFin: fechaFin
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function comprobarValoresEjecuciones (idProyecto, fechaInicio, fechaFin){
    return AXIOS({
        method: 'get',
        url: '/api/comprobarValoresEjecuciones/' + idProyecto,
        params:{
            fechaInicio: fechaInicio,
            fechaFin: fechaFin
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function eliminarPlanningFueraFecha (idProyecto, fechaInicio, fechaFin, userLogged){
    return AXIOS({
        method: 'post',
        url: '/api/eliminarValoresPlanningFueraFecha/' + idProyecto,
        params:{
            fechaInicio: fechaInicio,
            fechaFin: fechaFin,
            userLogged: userLogged
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
          }
    })
}

function exportEconomicReport(){
    return AXIOS({
        method: 'post',
        url: '/api/proyectos/informe-ingresos-anuales',
        responseType: 'blob',
        headers: {
          "Content-Type": "application/json",
          Authorization: sessionStorage.getItem("token"),
        },
      });
}


