import { AXIOS } from '@/plugins/axios'

export const gestionProyectosService = {
    retrieveProjects,
    getAllActiveProjects,
    getProjectsIdsByIdRT,
    getProjectsByIdRT,
    getAllEmployeesIdsByProjects,
}

// executes the request to get all contacts
function retrieveProjects (filterActive, pagination,unidadesEjecucion,
                           searchByCode, searchByName, filterStartDateDesde, filterStartDateHasta,
                           filterEndDateDesde, filterEndDateHasta, estados, clientesSelectedIds,
                           rtsSelectedIds,rcsSelectedIds) {
    return AXIOS({
        method: 'get',
        url: '/api/gestionProyectos/getProyectosPageable',
        params: {
            page:pagination.page,
            size:pagination.itemsPerPage,
            sort:pagination.sorting,
            activos: filterActive,
            unidadesEjecucion: unidadesEjecucion.toString(),
            searchByCode: searchByCode,
            searchByName: searchByName,
            filterStartDateDesde: filterStartDateDesde,
            filterStartDateHasta: filterStartDateHasta,
            filterEndDateDesde: filterEndDateDesde,
            filterEndDateHasta: filterEndDateHasta,
            estados: estados.toString(),
            clientesSelectedIds: clientesSelectedIds.toString(),
            rtsSelectedIds: rtsSelectedIds.toString(),
            rcsSelectedIds: rcsSelectedIds.toString(),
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