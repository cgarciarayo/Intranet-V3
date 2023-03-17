<template>
    <div class="mb-16">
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
        <v-card id="rentabilidad-tab" color="background3" flat class="pa-4">
            <v-row class="mx-3 my-6"><h3>{{ $t('tCostEffectivenessState') }}</h3></v-row>
            <v-row id="rentabilidad-estados" class="px-12">
                <v-col xs="12" sm="6" md="3" class="px-6">
                    <v-text-field
                        type="number"
                        class="boldCell"
                        v-model="estadoRentabilidad.valorOferta"
                        outlined
                        :label="$t('lOfferValue')"
                        @input="updateDistribucion(), updateTotals() "
                    />
                </v-col>
                <v-col xs="12" sm="6" md="3" class="px-6">
                    <v-text-field
                        type="number"
                        class="boldCell"
                        v-model="estadoRentabilidad.rentabilidadInicial"
                        outlined
                        :label="$t('lCostEffectivenessInitial')"
                    />
                </v-col>
                <v-col xs="12" sm="6" md="3"  class="px-6">
                    <v-text-field
                        type="number"
                        class="boldCell"
                        v-model="estadoRentabilidad.rentabilidadMinimaObjetivo"
                        outlined
                        :label="$t('lCostEffectivenessMinimumTarget')"
                    />
                </v-col>
                <v-col xs="12" sm="6" md="3" class="px-6">
                    <v-text-field
                        type="number"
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
                    :headers="headersEjecucion"
                    :items="itemsEjecucion"
                    :hide-default-footer="true"
                    disable-pagination
                    disable-sort
                    :class="{ rentabilidadTable: true, scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark}"
                >
                    <template v-slot:body="{ items, headers }">
                        <tbody>
                            <tr v-for="(item, idx) in items" :key="idx">
                                <td v-for="(header, key) in headers" :key="key">
                                    <v-text-field
                                        :type="getInputType(header)"
                                        v-model="item[header.value].cellValue"
                                        :outlined="isOutlined(header)"
                                        :class="{ boldCell: !isOutlined(header), danger: isAvanceOver100 }"
                                        :solo="!isOutlined(header)"
                                        :readonly="!item[header.value].isEditable"
                                        :filled="!item[header.value].isEditable"
                                        flat                                    
                                        dense
                                        @input="updateTable(item, header)"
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
    import data from "./respuesta_rentabilidad_mock.json"
    // import validations from "@/mixins/validations";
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
                estadoRentabilidad: data.estadoRentabilidad,
                ejecuciones: data.ejecuciones[0],
                headersEjecucion: [],
                itemsEjecucion: []
            }
        },
        computed: {
            isDark() {
                return this.$vuetify.theme.dark
            },
            isAvanceOver100() {
                return this.itemsEjecucion[0].total.cellValue !== 100
            }
        },
        methods: {
            /**
            * Maps  
            */
            mapHeadersEjecucion() {
                this.headersEjecucion.push({text:"", value: "name", class: "header-description", width: "220px"})
                let headerNames = Object.keys(this.ejecuciones)
                for (let name of headerNames) {
                    let header = {
                        text: name,
                        value: name[5]+name[6]+name[7]+name.substring(0,4),
                        width: "140",
                        align: "right"
                    }
                    this.headersEjecucion.push(header) 
                }
                this.headersEjecucion[this.headersEjecucion.length-1].text = "Total Proyecto"
                this.headersEjecucion[this.headersEjecucion.length-1].value = "total"
                this.headersEjecucion[this.headersEjecucion.length-1].width = "180"
            },
            mapItemsEjecucion() {
                let items = []
                for (let row of this.ejecuciones["Total Proyecto"]) {
                    items.push({ idRow: this.ejecuciones["Total Proyecto"].indexOf(row) + 1})                
                    items[this.ejecuciones["Total Proyecto"].indexOf(row)].name = { cellValue: row.descripcion, id: null, isEditable: false }
                }
                for (let month in this.ejecuciones) {
                    if (month !== 'Total Proyecto') {
                        for (let cell of this.ejecuciones[month]) {
                            for (let row of items) {
                                if (row.name.cellValue === cell.descripcion) {
                                    items[items.indexOf(row)][month[5]+month[6]+month[7]+month.substring(0,4)] = {
                                        cellValue: +cell.valor,
                                        id: +cell.idEjecucion,
                                        isEditable: cell.editable
                                    }
                                }
                            }
                        }
                    }
                    else {
                       for (let cell of this.ejecuciones[month]) {
                            for (let row of items) {
                                if (row.name.cellValue === cell.descripcion) {
                                    items[items.indexOf(row)].total = {
                                        cellValue: +cell.valor,
                                        id: +cell.idEjecucion,
                                        isEditable: cell.editable
                                    }
                                }
                            }                        
                        } 
                    }
                }
                this.itemsEjecucion = items            
            },
            /**
            * Cell configuration
            */
            isOutlined(header) {
                return header.value !== 'name' && header.value !== 'total'
            },
            getInputType(header) {
                if (header.value === 'name') return 'text'
                else return 'number'
            },
            /**
            * Updates
            */
            updateTable(item, header) {
                for (let month in this.ejecuciones) {
                    for ( let cell of this.ejecuciones[month]) {
                        if (cell.idEjecucion === item[header.value].id && cell.editable) cell.valor = item[header.value].cellValue
                    }
                }
                // actualización de los valores computados tras cambio
                this.updateDistribucion()
                this.updateHoras(header)
                this.updateCostes(header)
                this.updateMargenes(header)
                // ...para actualizar el último
                this.updateTotals()
            },
            updateDistribucion() {
                for (let month in this.ejecuciones) {
                    if (month !== 'Total Proyecto') {
                        this.itemsEjecucion[1][month[5]+month[6]+month[7]+month.substring(0,4)].cellValue = (this.estadoRentabilidad.valorOferta * this.itemsEjecucion[0][month[5]+month[6]+month[7]+month.substring(0,4)].cellValue) / 100
                    }
                }                                
            },
            updateHoras(header) { 
                if (this.itemsEjecucion.length > 0) {
                    let totalSum = 0
                    for (let item of this.itemsEjecucion) {
                        if ( item.idRow >= 4 && item.idRow <= 8 ) totalSum += +item[header.value].cellValue
                    }
                    this.itemsEjecucion[2][header.value].cellValue = totalSum
                }
            },
            updateCostes(header) { 
                //TODO
            },
            updateMargenes(header) {
                //TODO
            },
            updateTotals() {
                if (this.itemsEjecucion.length > 0) {
                    for (let item of this.itemsEjecucion) {
                        let totalSum = 0
                        for ( let prop in item ) {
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
            // llamamos al servicio y lo insertamos en el data
            // mapeamos headers e items desde data
                this.mapHeadersEjecucion()
                this.mapItemsEjecucion()
            // desactivamos spinner y pintamos            
        }
    }
</script>

<style>
/**
* To scss/_tables partial
*/
#rentabilidad-estados input {
    margin-top: 0 !important;
    text-align: right;
    padding-right: 5px;
}

#rentabilidad-tabla-ejecucion .header-description > span {
    display: none !important;
}
.boldCell {
    font-weight: 600 !important;
}
#rentabilidad-tabla-ejecucion th span {
    font-size: 16px !important;
    
}
#rentabilidad-tabla-ejecucion .v-input__slot  {
    font-size: 14px !important;
    min-height: 30px;
}
#rentabilidad-tabla-ejecucion tr  td:first-of-type .v-input__slot,
#rentabilidad-tabla-ejecucion tr  td:last-of-type .v-input__slot   {
    background: transparent !important;
}
#rentabilidad-tabla-ejecucion .v-text-field__details {
    display: none !important;
}
#rentabilidad-tabla-ejecucion input {
    padding: 0 !important;
    text-align: right;
}
#rentabilidad-tab input[type="number"] {
    -webkit-appearance: textfield;
    -moz-appearance: textfield;
    appearance: textfield;
}
#rentabilidad-tab input[type=number]::-webkit-inner-spin-button,
#rentabilidad-tab input[type=number]::-webkit-outer-spin-button {
    -webkit-appearance: none;
}
#rentabilidad-tabla-ejecucion tr:first-of-type .danger .v-text-field__slot input {
    color: #A4151E;
}

.theme--light #rentabilidad-tabla-ejecucion  table  tbody  tr  td:nth-child(1),
.theme--light #rentabilidad-tabla-ejecucion  table  thead  tr  th:nth-child(1) {
    position: sticky !important;
    position: -webkit-sticky !important;
    left: 0;
    z-index: 1;
    background: #ffffff;
    border-right: 1px solid lightgray !important;
}
.theme--dark #rentabilidad-tabla-ejecucion  table  tbody  tr  td:nth-child(1),
.theme--dark #rentabilidad-tabla-ejecucion  table  thead  tr  th:nth-child(1) {
    position: sticky !important;
    position: -webkit-sticky !important;
    left: 0;
    z-index: 1;
    background: #204051;
    border-right: 1px solid #204051 !important;
}
.theme--light #rentabilidad-tabla-ejecucion  table  thead  tr  th:nth-child(1),
.theme--dark #rentabilidad-tabla-ejecucion  table  thead  tr  th:nth-child(1) {
    z-index: 2;
}
.theme--light #rentabilidad-tabla-ejecucion  table  thead  tr  th:nth-child(1) {
    border-right: 1px solid white !important;
}
.theme--dark #rentabilidad-tabla-ejecucion  table  thead  tr  th:nth-child(1) {
    border-right: 1px solid #204051 !important;
}

</style>