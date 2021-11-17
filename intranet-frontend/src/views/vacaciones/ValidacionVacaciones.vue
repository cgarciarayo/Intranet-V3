<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >

      <!-- Card de las tabs donde aparecen los proyectos y sus solicitudes de vacaciones -->
      <v-card v-if="vistaSolicitudes" tile elevation="4">
        <v-card-title>
          <v-text-field
              v-model="search"
              class="mr-6"
              append-icon="mdi-magnify"
              :label="$t('lFilter')"
              single-line
              hide-details
          ></v-text-field>
        </v-card-title>
            <v-card elevation="0">
              <v-card-title>{{'Validaciones a revisar'}}</v-card-title>
              <v-list disabled>
                <v-list-item-group
                    v-model="vistaSolicitudes"
                    color="primary"
                >
                  <v-list-item
                      v-for="(item, i) in validacionPL"
                      :key="i"
                  >
                    <v-list-item-content>
                      <v-list-item-title v-text="item.key.idProyecto">{{ item.key.nombre}} </v-list-item-title>
                      <v-data-table
                          :headers="headers"
                          :items="item.value"
                          :search="search"
                          :loading="loadingData"
                          :loading-text="$t('lLoading')"
                          sort-by="fechaAlta"
                          :footer-props="footerProps"
                      >
                        <!--          Personalización de columna de acciones con los botones de edición y baja-->
                        <template v-slot:[`item.empleado.nombre`]="{item}">
                          {{ item.empleado.nombre}} {{ item.empleado.primerApellido}} {{ item.empleado.segundoApellido}}
                        </template>

                        <template v-slot:[`item.fechaInicio`]="{item}">
                          {{ new Date(item.fechaInicio).toLocaleDateString()}}
                          -
                          {{ new Date(item.fechaFin).toLocaleDateString()}}
                        </template>
                        <template v-slot:[`item.actions`]="{ }">
                          <v-tooltip top>
                            <template v-slot:activator="{ on, attrs }">
                              <v-btn
                                  right
                                  hide-details
                                  color="primary"
                                  @click="revisarSolicitud()"
                              ><v-icon
                                  color="white"
                                  class="mr-2"
                                  v-bind="attrs"
                                  v-on="on"
                              >
                                mdi-pencil
                              </v-icon>{{ $t('tReview') }}
                              </v-btn>
                            </template>
                          </v-tooltip>
                        </template>
                      </v-data-table>
                    </v-list-item-content>
                  </v-list-item>
                </v-list-item-group>
              </v-list>
            </v-card>
      </v-card>

      <!-- Card de calendario para solicitar los días de vacaciones -->
      <v-card v-show="vistaCalendario" tile>

        <v-card-text>
          <v-row>
            <v-col class="ma-5 mt-0">
              <Calendar
                  :data-source="dataSourceCalendar"
                  :language="$i18n.locale"
                  :min-date="new Date(new Date().getFullYear(),0,1)"
                  :max-date="new Date(new Date().getFullYear(),11,31)"
                  :disabled-week-days="[0,6]"
                  render-style="custom"
                  :custom-day-renderer="customDayRenderer"
              >
              </Calendar>
            </v-col>
          </v-row>
          <v-row>
            <v-col class="col-12 text-right">
              <v-btn
                  class="ma-5"
                  color="secondary"
                  @click="cancelReview"
              >
                {{ $t('bCancel') }}
              </v-btn>
              <v-btn
                  class="ma-5"
                  color="primary"
              >
                {{ $t('bSave') }}
              </v-btn>
            </v-col>
          </v-row>
        </v-card-text>
      </v-card>
    </div>
  </div>
</template>

<script>

import { vacacionesService } from '@/services/vacaciones/vacaciones.service'
import '@/views/mantenimiento/calendario/CalendarioLanguage'
import {
  gestionarErrores,
  mostrarSolicitudConfirmarOperacion,
  mostrarSolicitudConfirmarOperacionButtonStyle
} from "@/mixins/gestionAvisos";
import Calendar from "v-year-calendar";

/* Constantes de calendario */
const DIA_CADUCIDAD = "Caducidad"
const DIA_FUTURE = "Dia Future"
const DIA_FESTIVO = "Dia Festivo"
const DIA_SELECCIONADO = "Seleccionado"

/* Constantes comunes */
const PRESENT = "Presnte"

const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"
const ESTADO_DISFRUTADA = "Disfrutada"
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente"

export default {
  components: {
    Calendar,
  },
  data () {
    return {
      validacionPL: [],
      validacionManager: [],
      validacionRRHH: [],
      search: '',
      language: "es",
      prSeleccionado: null,
      vistaSolicitudes: true,
      vistaCalendario: false,

      // Calendario
      dataSourceCalendar: [],
      calendarItemsList: [],

      estadosVacaciones:{
        pendientePL:{
          id: 10,
          descripcion: "Pendiente Validacion Pl",
          estado: ESTADO_PENDIENTE,
          color: '#F4D03F'
        },
        pendienteManager:{
          id: 11,
          descripcion: "Pendiente Validacion Manager",
          estado: ESTADO_PENDIENTE,
          color: '#F4D03F'
        },
        pendienteRRHH:{
          id: 12,
          descripcion: "Pendiente Validacion RRHH",
          estado: ESTADO_PENDIENTE,
          color: '#F4D03F'
        },
        rechazadaPL:{
          id: 13,
          descripcion: "Rechazada por Pl",
          estado: ESTADO_RECHAZADA,
          color: 'red'
        },
        rechazadaManager:{
          id: 14,
          descripcion: "Rechazada por Manager",
          estado: ESTADO_RECHAZADA,
          color: 'red'
        },
        rechazadaRRHH:{
          id: 15,
          descripcion: "Rechazada por RRHH",
          estado: ESTADO_RECHAZADA,
          color: 'red'
        },
        validada:{
          id: 16,
          descripcion: "Validada",
          estado: ESTADO_VALIDADA,
          color: '#2ECC71'
        },
        cancelada:{
          id: 17,
          descripcion: "Cancelada por el usuario",
          estado: ESTADO_CANCELADA,
          color: '#E3DAF7'
        },
        disfrutada:{
          id: 18,
          descripcion: "Disfrutada",
          estado: ESTADO_DISFRUTADA,
          color: '#2ECC71'
        },
        disfrutadaPendiente:{
          id: 19,
          descripcion: "Disfrutada pendiente de validacion",
          estado: ESTADO_DISFRUTADA_PENDIENTE,
          color: '#A5CE53'
        },
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      headers: [
        { text: this.$t('lCode'), value: 'empleado.idCiaEmpleado', align: 'left'},
        { text: this.$t('lEmployeeCompleteName'), value: 'empleado.nombre'},
        { text: this.$t('lPeriod'), value: 'fechaInicio'},
        { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width: '25%' }

      ],
      loadingData: false,
      showCalendar: false,
    }
  },
  methods: {
    getValidateByPL () {
      this.validacionPL = []
      this.loadingData = true
      vacacionesService.getValidateByPL()
        .then((response) => {
          this.validacionPL = response.data
          this.prSeleccionado = this.validacionPL[0].key
          this.loadingData = false
          console.log("Validacion por el project leader: " + this.validacionPL)
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },

    selProyecto(pr){
      this.prSeleccionado = pr.key
      let index = this.validacionPL.findIndex(item =>
          item.key.idProyecto === this.prSeleccionado.idProyecto)

      for(let elem of this.validacionPL[index].value){
        let dataSourceItem = {
          startDate: new Date(elem.fechaInicio),
          endDate: new Date(elem.fechaFin),
          name: ESTADO_PENDIENTE
        }
        this.dataSourceCalendar.push(dataSourceItem)
      }
    },

    /**
     * Mét0do que se ejecuta al pulsar el botón de revisar solicitud
     * Carga las solicitudes correspondientes al proyecto que está seleccionado
     */
    revisarSolicitud(){
      this.loadVacationCalendar()
      let index = this.validacionPL.findIndex(item =>
          item.key.idProyecto === this.prSeleccionado.idProyecto)

      for(let elem of this.validacionPL[index].value) {
        let dataSourceItem = {
          startDate: new Date(elem.fechaInicio),
          endDate: new Date(elem.fechaFin),
          name: ESTADO_PENDIENTE
        }
        this.dataSourceCalendar.push(dataSourceItem)
      }
      this.vistaSolicitudes = false
      this.vistaCalendario = true
    },

    confirmarAceptacion(item){
      mostrarSolicitudConfirmarOperacionButtonStyle('question',this.$t('tHolidaysValidation'),this.$t('lHolidaysValidationAccept'),
          this.$t('bCancel').toUpperCase(),this.$t('bAccept').toUpperCase(),
          'swal-button-cancel','swal-button-accept-primary').then((result) => {
        if (result.isConfirmed) {
          this.aceptarSolicitud(item)
        }
      })
    },
    aceptarSolicitud(item, prSeleccionado){
      console.log("aceptar " + item.idSolicitudVacaciones + " prSeleccionado: " + prSeleccionado.idProyecto)
      //vacacionesService.acceptRequest(item.idSolicitud)
    },
    confirmarRechazo(item){
      mostrarSolicitudConfirmarOperacion('question',this.$t('tHolidaysValidation'),this.$t('lHolidaysValidationReject'),
          this.$t('bCancel').toUpperCase(),this.$t('bConfirm').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.rechazarSolicitud(item)
        }
      })
    },
    rechazarSolicitud(item, prSeleccionado){
      console.log("aceptar " + item.idSolicitudVacaciones + " prSeleccionado: " + prSeleccionado.idProyecto)
      //vacacionesService.rejectRequest(item.idSolicitud)
    },
    showSuccessMessage (message) {
      this.$swal({
        icon: 'success',
        title: this.$t('tOkAlert'),
        text: message
      })
    },

    cancelReview(){
      this.vistaCalendario = false
      this.vistaSolicitudes = true
      this.dataSourceCalendar = []
      this.fetchVacationCalendar()
    },
    /**
     * Mét0do que renderiza el contenido del array de días para pintar cada uno del color que
     * corresponde
     */
    customDayRenderer: function(element,  date){
      let today = new Date()
      let isWeekend = date.getDay() === 0 || date.getDay() === 6
      let workdayDaysBetweenToday = this.calculateWorkdaysBetweenDates(date, today)

      let eventsList = this.dataSourceCalendar.filter(item =>
          new Date(item.startDate).setHours(0) <= new Date(date).setHours(0)
          && new Date(date).setHours(0) <= new Date(item.endDate).setHours(0))

      for(let i of eventsList){
        let dataSourceItem = i

        if(dataSourceItem.name === ESTADO_PENDIENTE){
          element.parentElement.style.backgroundColor = this.estadosVacaciones.pendientePL.color;
          element.parentElement.className = "day disabled"
        }
        if(dataSourceItem.name === ESTADO_DISFRUTADA || dataSourceItem.name === ESTADO_VALIDADA
            || dataSourceItem.name === ESTADO_DISFRUTADA_PENDIENTE){
          element.parentElement.style.backgroundColor = this.estadosVacaciones.disfrutada.color;
          element.parentElement.className = "day disabled"
        }
        if(dataSourceItem.name === DIA_FESTIVO){
          element.parentElement.style.backgroundColor = '#D98880';
          element.parentElement.className = "day disabled"
        }
        if(dataSourceItem.name === DIA_FUTURE) {
          element.parentElement.style.backgroundColor = '#5DADE2';
          element.parentElement.className = "day disabled"
        }
        if(dataSourceItem.name === DIA_CADUCIDAD){
          element.parentElement.style.border = 'solid #546E7A'
        }
        if(dataSourceItem.name === DIA_SELECCIONADO){
          element.parentElement.style.backgroundColor = '#9E9E9E';
        }
      }

      if(isWeekend){
        element.parentElement.style.backgroundColor = '#E8F2F9'
      }

      if(workdayDaysBetweenToday > 10){
        element.parentElement.className = "day disabled"
      }
    },

    /**
     * Mét0do que carga los días festivos y dias future, entre otros, en el array de días
     * que se utiliza para renderizar el calendario
     */
    loadVacationCalendar(){
      this.vistaCalendario = false
      this.dataSourceCalendar = []

      this.dataSourceCalendar = this.dataSourceCalendar
          .concat( this.calendarItemsList.map(calendarItem => {
            return {
              startDate: new Date(calendarItem.key),
              endDate: new Date(calendarItem.key),
              name: calendarItem.value
            }})
          )

      this.fechaCaducidad = new Date(this.calendarItemsList.find(calendarItem => calendarItem.value === DIA_CADUCIDAD).key)
      this.fechaCaducidad.setHours(0)

      this.vistaCalendario = true
    },
    calculateWorkdaysBetweenDates(startDate, endDate){
      let specialDaysInRange = this.dataSourceCalendar.filter(item => (item.name === DIA_FUTURE || item.name === DIA_FESTIVO)
          && (startDate.setHours(0) <= item.endDate.setHours(0) && endDate.setHours(0) >= item.startDate.setHours(0))).length
      let daysBetweenDateAndToday = Math.round((endDate.setHours(0) - startDate.setHours(0))/(1000*60*60*24)) + 1
      let weekendDays = 0

      let datePointer = new Date(startDate)
      while(datePointer.setHours(0) <= endDate.setHours(0)){
        if(datePointer.getDay() === 0 || datePointer.getDay() === 6){
          weekendDays ++
        }
        datePointer.setDate(datePointer.getDate()+1)
      }
      return daysBetweenDateAndToday - (specialDaysInRange + weekendDays)
    },
    fetchVacationCalendar () {
      vacacionesService.getVacationCalendar(new Date().getFullYear())
          .then((response) => {
            this.calendarItemsList = response.data
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    }
  },
  mounted () {
      this.getValidateByPL()
      // this.getValidateByManager()
      // this.getValidateByRRHH()
  },
  created (){
    this.fetchVacationCalendar()
  }
}
</script>
<style>

</style>
