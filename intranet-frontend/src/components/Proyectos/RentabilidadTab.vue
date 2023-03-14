<template>
    <div>
        <!-- <dialog-avisos
            ref="modalDialog"
            :string="stringAviso"
            :title="titleAviso"
            :flag-button-yes-or-no="buttonYesOrNo"
            :icon="icon"
            :flag-button-cancel-or-reject="buttonAccpetOrReject"
            :flag-text-area="flagTextArea"
            :text-area-validation="textAreaValidation"
            :text-area-label="labelTextArea"
            :persistent="isPersistent"
        >
        </dialog-avisos> -->
        <v-card color="background3" flat class="pa-4">
            <v-row class="mx-3 my-6"><h3>{{ $t('tCostEffectivenessState') }}</h3></v-row>
            <v-row id="rentabilidad-estados">
                <v-col cols="3">
                    <v-text-field
                        type="number"
                        class="boldCell"
                        v-model="estadoRentabilidad.valorOferta"
                        outlined
                        :label="$t('lOfferValue')"
                    />
                </v-col>
                <v-col cols="3">
                    <v-text-field
                        class="boldCell"
                        v-model="estadoRentabilidad.rentabilidadInicial"
                        outlined
                        :label="$t('lCostEffectivenessInitial')"
                    />
                </v-col>
                <v-col cols="3">
                    <v-text-field
                        class="boldCell"
                        v-model="estadoRentabilidad.rentabilidadMinimaObjetivo"
                        outlined
                        :label="$t('lCostEffectivenessMinimumTarget')"
                    />
                </v-col>
                <v-col cols="3">
                    <v-text-field
                        class="boldCell"
                        v-model="estadoRentabilidad.rentabilidadActualFinal"
                        :label="$t('lCostEffectivenessActual')"
                        readonly
                        outlined
                        filled
                        flat
                    />
                </v-col>
            </v-row>
            <v-row class="mx-3 my-3"><h3 class="mt-6">{{ $t('tEjecutionData') }}</h3></v-row>
            <v-row id="rentabilidad-tabla-ejecucion">
                <v-data-table
                    :class="{
                        rentabilidadTable: true
                    }"
                    :headers="headersEjecucion"
                    :items="itemsEjecucion"
                    :hide-default-footer="true"
                    disable-pagination
                    disable-sort
                >
                    <template v-slot:body="{ items, headers }">
                        <tbody>
                            <tr v-for="(item, idx) in items" :key="idx">
                                <td v-for="(header, key) in headers" :key="key">
                                    <v-text-field
                                        v-model="item[header.value].cellValue"
                                        :outlined="isOutlined(header)"
                                        :class="{
                                            boldCell: !isOutlined(header)
                                        }"
                                        :solo="!isOutlined(header)"
                                        :readonly="!item[header.value].isEditable"
                                        :filled="!item[header.value].isEditable"
                                        flat                                    
                                        dense
                                        @change="updateTable()"
                                        @blur="updateTable()"
                                    >
                                    </v-text-field>

                                </td>
                            </tr>
                        </tbody>
                    </template>
                </v-data-table>    
            </v-row>

        </v-card>
    </div>
</template>
<script>
    import validations from "@/mixins/validations";
    // import {consultasRentabilidadService} from "@/services/proyectos/consultasRentabilidad.service";
    // import {empleadosService} from "@/services/mantenimiento/empleados.service";
    // import dialogAvisos from "@/components/Avisos/Dialog"

    export default {
        name: 'RentabilidadTab',
            components: {
            // dialogAvisos
        },
        data() {
            return {
                serviceResponse: {},
                estadoRentabilidad: {
                    valorOferta: 102021,
		            rentabilidadInicial: 35,
		            rentabilidadMinimaObjetivo: 15,
		            rentabilidadActualFinal: 20
                },
                headersEjecucion: [
                    {text:"", value: "name", class: "header-description"},
                    {text:"2023 Marzo", value: "mar2023", },
                    {text:"2023 Abril", value: "abr2023"},
                    {text:"Total Proyecto", value: "total"}
                ],
                itemsEjecucion: [
                    {
                        idRow: 1,
                        name:  { cellValue: "Grado Avance", id: 0,isEditable: false },
                        mar2023: { cellValue: 15, id: 1, isEditable: false },
                        abr2023: { cellValue: 85, id: 1, isEditable: true },
                        total: { cellValue: 100, id: 1, isEditable: false },
                    },
                    {
                        idRow: 2,
                        name:  { cellValue: "Distribución Ingresos", id: null,isEditable: false },
                        mar2023: { cellValue: 10000, id: 1, isEditable: false },
                        abr2023: { cellValue: 10000, id: 1, isEditable: false },
                        total: { cellValue: 20000, id: 1, isEditable: false },
                    }, 
                    {                                       
                        idRow: 3,
                        name:  { cellValue: "Horas Total", id: null,isEditable: false },
                        mar2023: { cellValue: 40, id: 1, isEditable: false },
                        abr2023: { cellValue: 40, id: 1, isEditable: false },
                        total: { cellValue: 80, id: 1, isEditable: false },
                    },
                    {                                       
                        idRow: 4,
                        name:  { cellValue: "Horas Otros", id: null,isEditable: false },
                        mar2023: { cellValue: 0, id: 1, isEditable: false },
                        abr2023: { cellValue: 0, id: 1, isEditable: true },
                        total: { cellValue: 0, id: 1, isEditable: false },
                    },
                    {
                        idRow: 5,
                        name:  { cellValue: "Horas Project Leader", id: null,isEditable: false },
                        mar2023: { cellValue: 6, id: 1, isEditable: false },
                        abr2023: { cellValue: 6, id: 1, isEditable: true },
                        total: { cellValue: 12, id: 1, isEditable: false },                                                    
                    }, 
                    {
                        idRow: 6,
                        name:  { cellValue: "Horas Designer", id: null,isEditable: false },
                        mar2023: { cellValue: 4, id: 1, isEditable: false },
                        abr2023: { cellValue: 4, id: 1, isEditable: true },
                        total: { cellValue: 8, id: 1, isEditable: false },                                                    
                    }, 
                    {                                       
                        idRow: 7,
                        name:  { cellValue: "Horas Developer", id: null,isEditable: false },
                        mar2023: { cellValue: 7, id: 1, isEditable: false },
                        abr2023: { cellValue: 7, id: 1, isEditable: true },
                        total: { cellValue: 14, id: 1, isEditable: false }, 
                    }, 
                    {                                       
                        idRow: 8,
                        name:  { cellValue: "Horas Becario", id: null,isEditable: false },
                        mar2023: { cellValue: 23, id: 1, isEditable: false },
                        abr2023: { cellValue: 23, id: 1, isEditable: true },
                        total: { cellValue: 46, id: 1, isEditable: false }, 
                    }, 
                    {                                       
                        idRow: 9,
                        name:  { cellValue: "Otros Costes", id: null,isEditable: false },
                        mar2023: { cellValue: 0, id: 1, isEditable: true },
                        abr2023: { cellValue: 0, id: 1, isEditable: true },
                        total: { cellValue: 0, id: 1, isEditable: false }, 
                    }, 
                    {                                       
                        idRow: 10,
                        name:  { cellValue: "Coste Total", id: null,isEditable: false },
                        mar2023: { cellValue: 0, id: 1, isEditable: false },
                        abr2023: { cellValue: 0, id: 1, isEditable: false },
                        total: { cellValue: 0, id: 1, isEditable: false }, 
                    },  
                    {                                       
                        idRow: 11,
                        name:  { cellValue: "Margen Bruto", id: null,isEditable: false },
                        mar2023: { cellValue: 0, id: 1, isEditable: false },
                        abr2023: { cellValue: 0, id: 1, isEditable: false },
                        total: { cellValue: 0, id: 1, isEditable: false }, 
                    },  
                    {                                       
                        idRow: 12,
                        name:  { cellValue: "% Rentabilidad", id: null,isEditable: false },
                        mar2023: { cellValue: 0, id: 1, isEditable: false },
                        abr2023: { cellValue: 0, id: 1, isEditable: false },
                        total: { cellValue: 0, id: 1, isEditable: false }, 
                    },                 
                ],
            }
        },

        methods: {
            mapHeadersEjecucion(dataEjecucion) {
                // TODO
                // primer header es 'descripcion valores'
                // ultimo header es 'totales proyecto'
                // insertamos un header por mes
            },
            mapItemsEjecucion(dataEjecucion) {
                // TODO
                // vamos sacando cada row insertando valor y idEjecucion
            },
            isOutlined(header) {
                return header.value !== 'name' && header.value !== 'total'
            },
            isEditable(header, item) {               
                return !(header.value === 'mar2023' || !this.isOutlined(header) || item.idRow > 9) 
            },

            // UPDATES
            updateTable() {
                // TODO
                // actualizacióin de los valores computados tras cambio
                this.updateCostes()
                this.updateMargenes()
                // para actualizar el ultimo
                this.updateTotals()
            },

            // TODO
            updateCostes() {},
            updateMargenes() {},
            updateTotals() {
                if (this.itemsEjecucion.length > 0) {
                    for (let item of this.itemsEjecucion) {
                        let totalSum = 0
                        for ( let prop in item ) {
                            item[prop].cellValue
                            if (prop !== 'name' && prop !== 'idRow' && prop !== 'total') {
                                totalSum += +item[prop].cellValue
                            }
                        }
                        this.itemsEjecucion[this.itemsEjecucion.indexOf(item)].total.cellValue = totalSum

                    }
                }
                
            }

        },
        mounted() {
            // activamos spinner
            // llamamos al servicio y lo insertamos en data/serviceResponse
            // mapeamos headers e items desde serviceResponse
            // desactivamos spinner y pintamos
        }

    }
</script>
<style>
    #rentabilidad-estados input {
        margin-top: 0 !important;
        text-align: right;
        padding-right: 5px;
    }
    #rentabilidad-tabla-ejecucion .header-description {
       width: 250px !important;
    }
    #rentabilidad-tabla-ejecucion .header-description > span {
        display: none !important;
    }
    .boldCell {
        font-weight: 600 !important;
    }
    #rentabilidad-tabla-ejecucion .v-input__slot {
        font-size: 14px !important;
        min-height: 30px;
    }
    #rentabilidad-tabla-ejecucion .v-text-field__details {
        display: none !important;
    }
    #rentabilidad-tabla-ejecucion input {
        padding: 0 !important
    }
</style>