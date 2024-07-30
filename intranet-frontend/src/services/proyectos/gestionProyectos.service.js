import { AXIOS } from '@/plugins/axios'

export const gestionProyectosService = {
    retrieveProjects,
    getAllActiveProjects,
    getParentProjectsLimitedFromProjects,
    exportProjects,
    getProjectsIdsByIdRT,
    getProjectsByIdRT,
    getProjectsByIdRC,
    getProjectsByIdsUE,
    getProjectsByIdValidador,
    getProjectsByIdManager,
    getAllEmployeesIdsByProjects,
    getSelectorProjects,
    updateFechaBaja,
    borrarFechaBaja
}

// executes the request to get all contacts
function retrieveProjects (params, vistaOrigen) {
    return AXIOS({
        method: 'get',
        url: '/api/gestionProyectos/getProyectosPageable',
        params: {
            page:params.pagination.page,
            size:params.pagination.itemsPerPage,
            sort:params.pagination.sorting,
            activos: params.activos,
            unidadesEjecucion: params.unidadesEjecucion.toString(),
            searchByCode: params.searchByCode,
            searchByName: params.searchByName,
            proyectosPadreSelectedIds:params.proyectosPadreSelectedIds,
            filterStartDateDesde: params.filterStartDateDesde,
            filterStartDateHasta: params.filterStartDateHasta,
            filterEndDateDesde: params.filterEndDateDesde,
            filterEndDateHasta: params.filterEndDateHasta,
            estados: params.estados.toString(),
            clientesSelectedIds: params.clientesSelectedIds.toString(),
            rtsSelectedIds: params.rtsSelectedIds.toString(),
            rcsSelectedIds: params.rcsSelectedIds.toString(),
            filterWarrantyDateDesde: params.filterWarrantyDateDesde,
            filterWarrantyDateHasta: params.filterWarrantyDateHasta,
            filterKickOffDate: params.filterKickOffDate,
            filterEquipoTrabajo: params.filterEquipoTrabajo,
            filterOferta: params.filterOferta,
            filterPedido: params.filterPedido,
            vistaOrigen: vistaOrigen
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}


// Get all active projects
function getAllActiveProjects(){
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/getAllActiveProjects',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

//Get parent proyects of active or all proyectos
function getParentProjectsLimitedFromProjects(fromActiveProjects) {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/parentProjectsLimitedFromProjects',
        params:{
            fromActiveProjects:fromActiveProjects,
        },
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function exportProjects (params, vistaOrigen) {
    return AXIOS({
        method: 'post',
        url: '/api/gestionProyectos/exportProjects',
        params: {
            page:params.pagination.page,
            size:params.pagination.itemsPerPage,
            sort:params.pagination.sorting,
            activos: params.activos,
            unidadesEjecucion: params.unidadesEjecucion.toString(),
            searchByCode: params.searchByCode,
            searchByName: params.searchByName,
            proyectosPadreSelectedIds:params.proyectosPadreSelectedIds.toString(),
            filterStartDateDesde: params.filterStartDateDesde,
            filterStartDateHasta: params.filterStartDateHasta,
            filterEndDateDesde: params.filterEndDateDesde,
            filterEndDateHasta: params.filterEndDateHasta,
            estados: params.estados.toString(),
            clientesSelectedIds: params.clientesSelectedIds.toString(),
            rtsSelectedIds: params.rtsSelectedIds.toString(),
            rcsSelectedIds: params.rcsSelectedIds.toString(),
            filterWarrantyDateDesde: params.filterWarrantyDateDesde,
            filterWarrantyDateHasta: params.filterWarrantyDateHasta,
            filterKickOffDate: params.filterKickOffDate,
            filterEquipoTrabajo: params.filterEquipoTrabajo,
            filterOferta: params.filterOferta,
            filterPedido: params.filterPedido,
            vistaOrigen: vistaOrigen
        },
        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getProjectsIdsByIdRT (idRT) {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/getProjectsIdsByRT',
        params: { idCiaRT : idRT },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function getProjectsByIdRT (idRT) {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/getAllProjectsByIdRT',
        params: { idCiaRT : idRT },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getProjectsByIdRC (idRC) {
  return AXIOS({
      method: 'get',
      url: '/api/proyecto/getAllProjectsByIdRC',
      params: { idCiaRC : idRC },
      headers: {
          'Content-Type': 'application/json',
          Authorization: sessionStorage.getItem('token')
      }
  })
}
function getProjectsByIdsUE (idsUE) {
  return AXIOS({
    method: 'get',
    url: '/api/proyecto/getAllProjectsByIdsUE',
    params: {
      idsUE : idsUE.toString(),
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function getProjectsByIdValidador (idValidador) {
  return AXIOS({
    method: 'get',
    url: '/api/proyecto/getAllProjectsByIdValidador',
    params: {
      idCiaValidador : idValidador.toString(),
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getProjectsByIdManager (idCiaManager) {
  return AXIOS({
    method: 'get',
    url: '/api/proyecto/getAllProjectsByIdManager',
    params: {
      idCiaManager : idCiaManager.toString(),
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getAllEmployeesIdsByProjects (projectsIds) {
    return AXIOS({
        method: 'get',
        url: '/api/proyectos/getAllEmployeesIdsByProjects',
        params: { projectsIds : projectsIds },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// Get all projects
function getSelectorProjects(params){
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/getSelectorProjects',
        params:{
            page:params.pageOptions.page,
            size:params.pageOptions.itemsPerPage,
            sort:params.pageOptions.sorting,
            userTextFilter: params.userTextFilter,
            activos: params.filterActive,
            originView: params.originView,
            idCiaEmpleado: params.idCiaEmpleadoSeleccionado,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

//Añadir fecha de baja
function updateFechaBaja (idProyecto) {
    return AXIOS({
        method: 'put',
        url: '/api/proyecto/updateFechaBaja',
        data: idProyecto,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

//Eliminar fecha de baja
function borrarFechaBaja (idProyecto){
    return AXIOS({
        method: 'put',
        url: '/api/proyecto/borrarFechaBaja',
        data: idProyecto,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

