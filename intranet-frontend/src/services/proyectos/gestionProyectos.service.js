import { AXIOS } from '@/plugins/axios'

export const gestionProyectosService = {
    retrieveProjects,
    getAllActiveProjects,
}

// executes the request to get all contacts
function retrieveProjects (filterActive, pagination,unidadesEjecucion,
                           searchByCode, searchByName, filterStartDateStart, filterStartDateEnd,
                           filterEndDateStart, filterEndDateEnd, estados, clientesSelectedIds,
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
            filterStartDateStart: filterStartDateStart,
            filterStartDateEnd: filterStartDateEnd,
            filterEndDateStart: filterEndDateStart,
            filterEndDateEnd: filterEndDateEnd,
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