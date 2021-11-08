import { AXIOS } from '@/plugins/axios'

export const gestionProyectosService = {
    retrieveProjects,
}

// executes the request to get all contacts
function retrieveProjects (filterActive, search, pagination, filterOption, unidadesEjecucion,
                           searchByCode, searchByName, filterStartDateStart, filterStartDateEnd,
                           filterEndDateStart, filterEndDateEnd, estados, clientesSelectedIds) {
    return AXIOS({
        method: 'get',
        url: '/api/gestionProyectos/getProyectosPageable',
        params: {
            page:pagination.page,
            size:pagination.itemsPerPage,
            sort:pagination.sorting,
            activos: filterActive,
            filterOption:filterOption,
            unidadesEjecucion: unidadesEjecucion.toString(),
            searchByCode: searchByCode,
            searchByName: searchByName,
            filterStartDateStart: filterStartDateStart,
            filterStartDateEnd: filterStartDateEnd,
            filterEndDateStart: filterEndDateStart,
            filterEndDateEnd: filterEndDateEnd,
            estados: estados.toString(),
            clientesSelectedIds: clientesSelectedIds.toString()
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
