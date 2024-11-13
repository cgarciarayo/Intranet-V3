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

function retrieveProjects (params, vistaOrigen,userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/gestionProyectos/getProyectosPageable',
        params: {
            userLogged:userLogged,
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


function getAllActiveProjects(userLogged){
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/getAllActiveProjects',
        params:{
            userLogged:userLogged
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getParentProjectsLimitedFromProjects(fromActiveProjects,userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/parentProjectsLimitedFromProjects',
        params:{
            userLogged:userLogged,
            fromActiveProjects:fromActiveProjects,
        },
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function exportProjects (params, vistaOrigen,userLogged) {
    return AXIOS({
        method: 'post',
        url: '/api/gestionProyectos/exportProjects',
        params: {
            userLogged:userLogged,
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

function getProjectsIdsByIdRT (idRT,userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/getProjectsIdsByRT',
        params: { 
            userLogged:userLogged,
            idCiaRT : idRT
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getProjectsByIdRT (idRT,userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/getAllProjectsByIdRT',
        params: { 
            userLogged:userLogged,
            idCiaRT : idRT
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getProjectsByIdRC (idRC,userLogged) {
  return AXIOS({
      method: 'get',
      url: '/api/proyecto/getAllProjectsByIdRC',
      params: { 
        idCiaRC : idRC,
        userLogged:userLogged
    },
      headers: {
          'Content-Type': 'application/json',
          Authorization: sessionStorage.getItem('token')
      }
  })
}

function getProjectsByIdsUE (idsUE,userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/proyecto/getAllProjectsByIdsUE',
    params: {
      idsUE : idsUE.toString(),
      userLogged:userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getProjectsByIdValidador (idValidador,userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/proyecto/getAllProjectsByIdValidador',
    params: {
      idCiaValidador : idValidador.toString(),
      userLogged     : userLogged,
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getProjectsByIdManager (idCiaManager,userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/proyecto/getAllProjectsByIdManager',
    params: {
      userLogged   : userLogged,
      idCiaManager : idCiaManager.toString(),
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getAllEmployeesIdsByProjects (projectsIds,userLogged) {
    return AXIOS({
        method: 'get',
        url: '/api/proyectos/getAllEmployeesIdsByProjects',
        params: { 
            projectsIds : projectsIds,
            userLogged : userLogged
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getSelectorProjects(params,userLogged){
    return AXIOS({
        method: 'get',
        url: '/api/proyecto/getSelectorProjects',
        params: {
            userLogged:userLogged,
            page: params.pageOptions.page,
            size: params.pageOptions.itemsPerPage,
            sort: params.pageOptions.sorting,
            userTextFilter: params.userTextFilter,
            activos: params.filterActive,
            originView: params.originView,
            idCiaEmpleado: params.idCiaEmpleadoSeleccionado,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    });
}

function updateFechaBaja (idProyecto,userLogged) {
    return AXIOS({
        method: 'put',
        url: '/api/proyecto/updateFechaBaja',
        data: idProyecto,
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function borrarFechaBaja (idProyecto,userLogged){
    return AXIOS({
        method: 'put',
        url: '/api/proyecto/borrarFechaBaja',
        data: idProyecto,
        params: {
            userLogged:userLogged,
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}