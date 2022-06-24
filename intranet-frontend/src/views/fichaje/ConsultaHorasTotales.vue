<template>
  <div>
    <load-spinner 
            :dialogLoadSpinner="dialogLoadSpinner"
            :message="message"
            />
      <v-form ref="form" lazy-validation>
        <componente-cabecera  ref="componenteCabecera"
                              :page-title="pageTitle"
                              :flag-initial-date="true"
                              :flag-final-date="true"
                              :flag-selector-employee="true"
                              :flag-desglose="true"
                              :export-function="confirmExport"
                              :search-function="searchHorasTotales"
                              />

        <componente-tabla v-if="employeesSelected"
                          :elements="listaFinal" 
                          :headers="headersFinal"
                          />

        <v-card elevation="0" color="background3" class="rounded-xl mt-5 mr-3 ml-3 px-3">
          <v-card-text v-if="employeesSelected" v-model="employeesSelected" style="margin: 20px;">
            <!--      V_Tab para mostrar cada empleado seleccionado-->
            <v-tabs v-model="tab">
              <v-tab v-for="emp in selectedEmpleados" :key="emp.idCiaEmpleado" @click="selEmpleado(emp)">
                {{emp.idCiaEmpleado}} - {{emp.nombre + ' ' + emp.primerApellido + ' ' + emp.segundoApellido}}
              <!--botón para eliminar el empleado de la selección-->
                <v-btn icon small plain @click="removeEmpleado(emp)">
                  <v-icon>mdi-close</v-icon>
                </v-btn>
              </v-tab>
            </v-tabs>
            <v-tabs-items v-model="tab">
              <!--relaciono el contenido de cada empleadosFichajeMap (items) con el data iterator-->
              <v-tab-item v-for="items in empleadosFichajesMap" :key="items.idCiaEmpleado">
                <!-- Horas totales -->
                <v-card elevation="0" color="background3">
                  <v-row class="pa-5">
                      <h3>{{$t('lTotalTime')}}:</h3>
                      <p class="pl-5">{{secondsToHms(items.tiempoTotal)}}</p>
                  </v-row>
                  <v-row  class="pa-5">
                    <h3>Horas trabajadas por mes:</h3>
                  </v-row>
                  
                  <!-- data table con meses de cada empleado-->
                  <!-- data table con dias de cada empleado-->
                  <v-card elevation="0" v-if = showDes>
                    <v-card-title>{{'Horas trabajadas por día'}}</v-card-title>

                    <v-data-table :headers="headers" 
                                  :items="items.tiempoDia" 
                                  :loading="items.length === 0"
                                  :loading-text="$t('lLoading')" 
                                  sort-by="fechaJornada" 
                                  :page.sync="page"
                                  hide-default-footer   
                                  @page-count="pageCount = $event" 
                                  :items-per-page="itemsPerPage">
                      <!--       Fecha anterior new Date(Date.parse(item.fechaJornada)).toLocaleDateString()-->
                      <template v-slot:[`item.key.fechaJornada`]="{item}">
                        {{ new Date(Date.parse(item.key.fechaJornada)).toISOString().substring(0,10).split('-').reverse().join('.') }}
                      </template>
                      <template v-slot:[`item.key.estado`]="{item}">
                        <v-tooltip content-class="custom-tooltip" top>
                          <template v-slot:activator="{ on, attrs }">
                            <v-chip class="ma-2" v-bind="attrs" v-on="on">
                              {{(item.key.estado)}}
                            </v-chip>
                          </template>
                          <span>{{setDescripcionEstado(item.key.estado)}}</span>
                        </v-tooltip>
                      </template>
                      <template v-slot:[`item.key.tiempoTotal`]="{item}">
                        {{secondsToHms(item.key.tiempoTotal)}}
                      </template>
                      <template v-slot:[`item.value`]="{item}">
                            <v-chip class="ma-2" :color="setColorImputacion(item)">
                              {{setDescripcionImputacion(item.value)}}
                            </v-chip>
                      </template>
                      <!-- Personalización de footer de tabla para locale -->
                      <template v-slot:[`footer.page-text`]="props">
                        {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
                      </template>
                    </v-data-table>
                  </v-card>
                  <v-card color="background1" elevation="0" class="px-5">
                    <v-row class="mt-3 d-flex flex-row justify-space-between">
                      <v-col cols="auto">
                        <v-row>
                          <p class="mb-0 mt-3 pr-0">{{this.$t('lRowsPerPage')}}</p>
                          <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="px-3 mx-3 mt-2 py-0" style="max-width: 90px"></v-select>
                        </v-row>
                      </v-col>
                      <v-col cols="auto" class="custom-pagination" >
                        <v-pagination v-if="deshabilitarPaginacion(pageCount)"  v-model="page" :length="pageCount" :total-visible="5" class="mt-n2"></v-pagination>
                      </v-col>
                      <v-col cols="auto" md="auto" v-if="deshabilitarPaginacion(pageCount)" class="mr-0">
                        <v-row justify="end">
                          <p class="mb-0 mt-3 pr-0">{{this.$t('lGoToPage')}}</p>
                          <v-select v-model="page" :items="getArrayNumPages(pageCount)" class="px-3 mr-1 mt-2 py-0" style="max-width: 90px" ></v-select>
                        </v-row>
                      </v-col>
                    </v-row>
                  </v-card>
                </v-card>
                </v-tab-item>
              </v-tabs-items>
            </v-card-text>
        </v-card>
      </v-form>
    </div>
</template>

<script>
import validations from "@/mixins/validations";
import {consultasHorasTotales} from "@/services/fichaje/consultasHorasTotales.service";
import { gestionarErrores, mostrarSolicitudConfirmarOperacion } from "@/mixins/gestionAvisos";
import componenteTabla from "@/components/ComponenteTabla";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "../../components/ComponenteCabecera.vue";
import LoadSpinner from '../../components/LoadSpinner.vue'

const DAY_FUTURE          = 0
const DAY_FESTIVE         = 1
const MARRIAGE            = 2
const PATERNITY_MATERNITY = 3
const MEDICAL_DISCHARGE   = 4
const COMPENSATION_DAYS   = 5
const REGULATORY_PERMITS  = 6
const DISEASE             = 7
const HOLIDAYS            = 8

const VALIDO        = 'Válido'
const NO_VALIDO     = 'No válido'
const INCONGRUENTE  = 'Incongruente'

export default {
  name: "ConsultaHorasTotales",
  mixins:[dateFormatting],
  components: {
    componenteTabla,
    ComponenteCabecera,
    LoadSpinner,
  },
  data() {
    return {
      page:1,
      pageCount:0,
      itemsPerPage:10,
      itemsPerPageList:[5,10,15,20],
      //Load Spinner
      dialogLoadSpinner: false,
      message: '',
      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',
      // Checkbox desglose
      desglose: false,
      // Boolean representar desglose
      showDes: false,
      // Dialog of empleadoSelector
      dialogEmpleadoSelector: false,
      //Employees selected
      selectedEmpleados: [],
      // Empleado seleccionado
      empleadoSeleccionado: null,
      // Ids of selected employees
      selectedIds: [],
      // Rules of validation
      rules: {
        val: validations
      },

      //Mapa que relaciona empleados on fichajes
      empleadosFichajesMap: [],
      // Boolean to model the v-card
      employeesSelected: false,
      // Objeto que modela las tabulaciones
      tab: null,

      //Headers of the data table
      headers: [
        {text: this.$t('lSigningDate'), value: 'key.fechaJornada', sortable: true, width: 100, align: 'left'},
        {text: this.$t('lConnectionTime'), value: 'key.tiempoTotal', width: 100, align: 'left'},
        {text: this.$t('lState'), value: 'key.estado', width: 100, align: 'left'},
        {text: this.$t('lActivityAllocation'), value: 'value', cellClass: 'text-truncate truncate-config', width: 100, align: 'left'},
      ],

      // Properties for the footer of the data table
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },

      // DataTable loading
      loading: false,

      // Model of the excel loading
      loadingExcel: false,

    }
  },
  methods: {
    getArrayNumPages(value){
      let range = (start, stop, step) => Array.from({ length: (stop - start) / step + 1}, (_, i) => start + (i * step));
      return range(1, value, 1);
    },
    deshabilitarPaginacion(pageCount){
      if(pageCount==1){
        return false
      } else
      return true
    },
    /**
     * Mét0do que envia una petición al back para recoger los mét0dos de un empleado
     */
    searchHorasTotales(){
      /**Para acceder a variables del hijo */
      this.selectedEmpleados = this.$refs.componenteCabecera.selectedEmpleados
      this.selectedIds = this.$refs.componenteCabecera.selectedIdsEmployees
      this.fechaInicio = this.$refs.componenteCabecera.filterInitialDate
      this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
      this.desglose = this.$refs.componenteCabecera.desglose

      if(this.$refs.form.validate()) {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')

        this.loading = true
        consultasHorasTotales.getAllHorasTotalesByIdList(this.selectedIds.toString(), this.fechaInicio, this.fechaFin, this.desglose)
            .then((response) => {
              this.empleadosFichajesMap = [];
              this.empleadosFichajesMap = response.data
              
              if (this.empleadoSeleccionado === null){
                this.empleadoSeleccionado = this.selectedEmpleados[0]
              }
              this.dialogLoadSpinner = false
              this.showDes = this.desglose;
              this.employeesSelected = true
              this.loading = false
              
            })
            .catch((error) => {
              this.dialogLoadSpinner = false
              gestionarErrores(error,"error",this.$t("tErrorAlert"),this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"]));
              
        });
      }
    },
    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista de empleados.
     * Mete la lista en una variable y sus ids en otra
     * @param empleados los empleados seleccionados
     */
    saveEmpleadoSelector(empleados){
      this.selectedIds = []
      this.selectedEmpleados = empleados
      for(let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado)
      }
      this.dialogEmpleadoSelector = false
    },

    openDialogEmpleados(){
      this.dialogEmpleadoSelector = true
      this.empleadosFichajesMap = null
    },

    selEmpleado(emp){
      this.empleadoSeleccionado = emp
    },

    /**
     * Mét0do que elimina un empleado de la lista de empleados seleccionados
     * @param empleado empleado que se va a eliminar
     */
    removeEmpleado(empleado){
      let i = this.selectedIds.indexOf( empleado.idCiaEmpleado )
      let j = this.selectedEmpleados.indexOf( empleado );

      if ( i !== -1 ) {
        this.selectedIds.splice( i, 1 );
        if(this.selectedIds.length !== 0){
          this.searchHorasTotales();
        } else {
          this.employeesSelected = false
        }
      }
      if ( j !== -1 ) {
        this.selectedEmpleados.splice( j, 1 );
        if (this.selectedEmpleados.length !== 0) {
          this.empleadoSeleccionado = this.selectedEmpleados[j]
        }
      }
    },

    confirmExport(){
      /**Para acceder a variables del hijo */
      this.selectedIds=this.$refs.componenteCabecera.selectedIdsEmployees
      if(this.selectedIds.length===0){
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportSigning'),this.$t('lExportSigning'),
            this.$t('bCancel'),this.$t('bExport')).then((result) => {
          if (result.isConfirmed) {
            this.exportHorasTotales()
          }
        })
      }else{
        this.exportHorasTotales()
      }

    },

    /**
     * Mét0do que envía el mapa de fichajes por empleados que se esta manejando en el front para enviarlo al back
     * y que este devuelve la exportación a excel
     */
    exportHorasTotales(){
      /**Para acceder a variables del hijo */
      this.selectedIds = this.$refs.componenteCabecera.selectedIdsEmployees
      this.fechaInicio = this.$refs.componenteCabecera.filterInitialDate
      this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
      this.desglose = this.$refs.componenteCabecera.desglose

      if(this.$refs.form.validate()) {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lProcessingExcel')

        consultasHorasTotales.exportHorasTotalesEmpleados(this.selectedIds.toString(), this.fechaInicio, this.fechaFin, this.desglose)
            .then((response) => {
              this.loadingExcel = false
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', `ConsultaHorasTotales ${this.fechaInicio} ${this.fechaFin}.xlsx`);
              document.body.appendChild(link);
              link.click();
              this.dialogLoadSpinner = false

            }).catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
              this.dialogLoadSpinner = false
        })
      }
    },

    /**
     * Mét0do que convierte segundos a minutos y horas. Además incrementa una variable
     * con las horas totales
     * @param d segundos de un día
     * @returns {string} Cadena con horas y minutos
     */
    secondsToHms(d) {
      d = Number(d);
      let h = Math.floor(d / 3600)
      let m = Math.floor(d % 3600 / 60)
      if(h===0 && m === 0){
        return '--'
      } else {
        if(h<10)
          h = "0" + h;
        if(m<10)
          m = "0" + m;
        return h + ':' + m
      }

    },
    setColorStatus(item){
      switch(item.estado){
        case VALIDO: return '#7DCEA0'
      }
    },

    setColorImputacion(item) {

      switch (item.value) {
        case DAY_FUTURE: return '#5DADE2';
        case DAY_FESTIVE: return '#D98880';
        case MARRIAGE: return '#FBA001'
        case PATERNITY_MATERNITY: return '#ED01FB'
        case MEDICAL_DISCHARGE: return '#FB0101'
        case COMPENSATION_DAYS: return '#72E733'
        case REGULATORY_PERMITS: return '#F8FB01'
        case DISEASE: return '#FF96E2'
        case HOLIDAYS: return '#0064CB'
        default: return '#FFFFFF'
      }
    },

    setDescripcionEstado(estado){
      switch(estado){
        case VALIDO: return this.$t('lValidSigning')
        case NO_VALIDO: return this.$t('lInvalidSigning')
        case INCONGRUENTE: return this.$t('lIncongrousSigning')
        default: return "No existe información sobre el estado de este registro"
      }
    },

    setDescripcionImputacion(imputacion){
      switch (imputacion) {
        case DAY_FUTURE: return this.$t('lDayFuture')
        case DAY_FESTIVE: return this.$t('lDayFestive')
        case MARRIAGE: return this.$t('lMarriage')
        case PATERNITY_MATERNITY: return this.$t('lPaternityMaternity')
        case MEDICAL_DISCHARGE: return this.$t('lMedicalDischarge')
        case COMPENSATION_DAYS: return this.$t('lCompensationDays')
        case REGULATORY_PERMITS: return this.$t('lRegulatoryPermits')
        case DISEASE: return this.$t('lDisease')
        case HOLIDAYS: return this.$t('tHolidays')
        default: return 'Normal'
      }
    },

  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    },

    headersFinal() {
      let header = []
      let pos = this.selectedIds.indexOf( this.empleadoSeleccionado.idCiaEmpleado )
      if(this.empleadosFichajesMap[pos] === null || pos === -1) {
        pos = 0
      }
      this.empleadosFichajesMap[pos].tiempoMes.forEach(function (x) {
        let o = {
          text: x.key,
          value: x.key
        }
        header.push(o)
      })

      return header;
    },
    listaFinal() {
      let ob = {};
      let lista = []
      let pos = this.selectedIds.indexOf( this.empleadoSeleccionado.idCiaEmpleado )

      if(this.empleadosFichajesMap[pos] === null || pos === -1) {
        pos = 0
      }
      this.empleadosFichajesMap[pos].tiempoMes.forEach(function (x) {
        let t;
        let h = Math.floor(x.value / 3600)
        let m = Math.floor(x.value % 3600 / 60)
        if(h===0 && m === 0){
          t = '--'
        } else {
          if(h<10)
            h = "0" + h;
          if(m<10)
            m = "0" + m;
          t = h + ':' + m
        }
        ob[x.key] = t;
      })
      lista.push(ob);

      return lista;
    },

  }
}
</script>

<style>
.card-consultas{
  padding-right: 20px;
  padding-left: 20px;
}
</style>