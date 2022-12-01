import { AXIOS } from '@/plugins/axios'

export const rentabilidadService = {
    integracionIAsRentabilidad,
    updateRentabilidadActualFinal,
    rentabilidadProyectosPadre,
}

// Calculates the imputations of the selected projects, according to the AIs in the specified range and fills the results in the corresponding fields of executions
function integracionIAsRentabilidad (filter) {
    return AXIOS({
        method: 'get',
        url: '/api/batchIntegracionIAsRentabilidad',
        params: {
            fechaInicioRango: filter.fechaInicioRango.toString()+"-01",
            fechaFinRango: filter.fechaFinRango.toString()+"-01",
            idsProyecto: filter.idsProyecto.toString(),
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// Calculates the percentage of profitability of the project based on the execution data found in BDD
function updateRentabilidadActualFinal (idsProyecto) {
    return AXIOS({
        method: 'get',
        url: '/api/batchUpdateRentabilidadActualFinal',
        params: { idsProyecto: idsProyecto },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// Calculates the percentage of profitability of the parent project based on the profitability data of its child projects
function rentabilidadProyectosPadre () {
    return AXIOS({
        method: 'get',
        url: '/api/batchRentabilidadProyectosPadre',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}