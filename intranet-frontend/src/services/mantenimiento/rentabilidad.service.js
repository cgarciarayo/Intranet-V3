import { AXIOS } from '@/plugins/axios'

export const rentabilidadService = {
    nombreProvisional1,
    nombreProvisional2,
    nombreProvisional3,
}

// Calculates the imputations of the selected projects, according to the AIs in the specified range and fills the results in the corresponding fields of executions
function nombreProvisional1 (filterActive) {
    return AXIOS({
        method: 'get',
        url: '/api/alarmas',
        params: { filterActive: filterActive },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// Calculates the percentage of profitability of the project based on the execution data found in BDD
function nombreProvisional2 (filterActive) {
    return AXIOS({
        method: 'get',
        url: '/api/alarmas',
        params: { filterActive: filterActive },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// Calculates the percentage of profitability of the parent project based on the profitability data of its child projects
function nombreProvisional3 (filterActive) {
    return AXIOS({
        method: 'get',
        url: '/api/alarmas',
        params: { filterActive: filterActive },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}