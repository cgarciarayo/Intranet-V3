<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >
      <v-card v-show="vistaSolicitudes" tile elevation="4">
        <v-card-title>
          <v-text-field
              v-model="search"
              class="mr-6"
              append-icon="mdi-magnify"
              :label="$t('lFilter')"
              single-line
              hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-card-title>

        <v-list v-for="(item,index) in validacion"
                :key="index">
          <v-list-item
              v-if="searchFunction(item)"
          >
            <v-list-item-content>
              <v-list-item-title v-text="item.empleado.idCiaEmpleado + ' - ' +
                item.empleado.nombre + ' ' + item.empleado.primerApellido + ' ' + item.empleado.segundoApellido">
              </v-list-item-title>
              <v-data-table
                  :headers="headers"
                  :items="item.validacionesVacacionesDTOList"
                  sort-by="fechaAlta"
                  :footer-props="footerProps"
                  show-expand
                  @click:row="(item, slot) => slot.expand(!slot.isExpanded)"
              >
                <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
                  {{getFechaConFormato(item.solicitudesVacaciones.fechaAlta)}}
                </template>

                <template v-slot:[`item.actions`]="{item}">
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-btn
                          right
                          hide-details
                          color="primary"
                          @click="reviewValidate(item)"
                          style="margin-right: 6px"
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
                    <span>{{ $t('tReview') }}</span>
                  </v-tooltip>
                </template>

                <template v-slot:expanded-item="{ item }">
                  <td :colspan="headers.length">
                    <div class="row">
                      <div class="col m1">
                        <h3>{{ $t('lVacationPeriods') }}</h3>
                        <div v-for="(periodo, index ) in item.periodosVacaciones" :key="index">
                          {{new Date(periodo.fechaInicio).toLocaleDateString()}} -  {{new Date(periodo.fechaFin).toLocaleDateString()}}
                        </div>
                      </div>
                      <div class="col m1">
                        <h3>{{ $t('lVacationTotalDays') }}</h3>
                        <div>{{item.solicitudesVacaciones.diasPresenteConsumidos+item.solicitudesVacaciones.diasPasadoConsumidos}}</div>
                      </div>
                      <div class="col m1"></div>
                      <div class="col m1"></div>
                      <div class="col m1"></div>
                    </div>
                  </td>
                </template>
              </v-data-table>
            </v-list-item-content>
          </v-list-item>
        </v-list>
      </v-card>
      <v-card v-show="vistaCalendario" tile>

        <v-card-text>
          <v-row>
            <v-data-table
                :headers="headersSolape"
                :items="conflictoList"
                :footer-props="footerProps"
            >
              <template v-slot:[`item.conflicto`]="{item}">
                {{getSolape(item.conflicto)}}
              </template>

            </v-data-table>
          </v-row>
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
            <template>
              <v-item-group mandatory>
                <v-container>
                  <v-row>
                    <v-col
                        v-for="n in 3"
                        :key="n"
                        cols="12"
                        md="4"
                    >
                      <v-item v-slot="{ active, toggle }">
                        <v-card
                            :color="active ? 'primary' : ''"
                            class="d-flex align-center"
                            dark
                            height="200"
                            @click="toggle"
                        >
                          <v-scroll-y-transition>
                            <div
                                v-if="active"
                                class="text-h2 flex-grow-1 text-center"
                            >
                              Active
                            </div>
                          </v-scroll-y-transition>
                        </v-card>
                      </v-item>
                    </v-col>
                  </v-row>
                </v-container>
              </v-item-group>
            </template>
          </v-row>
          <v-row>
            <v-col class="col-12 text-left">
              <v-btn
                  class="ma-5"
                  color="secondary"
                  @click="cancelReview"
              >
                {{ $t('bCancel') }}
              </v-btn>
            </v-col>
            <v-col class="col-12 text-right">
              <v-btn
                  class="ma-5"
                  color="secondary"
              >
                {{ $t('bReject') }}
              </v-btn>
              <v-btn
                  class="ma-5"
                  color="primary"
              >
                {{ $t('bValidate') }}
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
      validacion: [],
      search: '',
      language: "es",
      prSeleccionado: null,
      vistaSolicitudes: true,
      vistaCalendario: false,

      // Calendario
      dataSourceCalendar: [],
      calendarItemsList: [],
      conflictoList: [],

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
        { text: this.$t('lCodeRequest'), value: 'solicitudesVacaciones.idSolicitudVacaciones', align: 'left'},
        { text: this.$t('lDateRequest'), value: 'solicitudesVacaciones.fechaAlta', align: 'left'},
        { text: this.$t('lNumPeriod'), value: 'periodosVacaciones.length', align: 'left',sortable: false, filterable: false},
        { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width:'350px'},
        { text: '', value: 'data-table-expand', align: 'center', sortable: false, filterable: false },
      ],

      headersSolape: [
        { text: this.$t('lCode'), value: 'proyecto.idProyecto', align: 'left'},
        { text: 'Solape', value: 'conflicto', align: 'center'},
      ],

      loading: false,
      showCalendar: false,
    }
  },
  methods: {
    getValidate () {
      this.validacion = []
      this.loading =true
      vacacionesService.getValidateByPL()
          .then((response) => {
            this.validacion = response.data
            this.loading=false
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    /**
     * Mét0do que se ejecuta al pulsar el botón de revisar solicitud
     * Carga las solicitudes correspondientes al proyecto que está seleccionado
     */
    reviewValidate(item){
      console.log("Conflictos: "+item.validacionesVacacionesConflictoDTOList)
      this.loadVacationCalendar()

      for(let periodo of item.periodosVacaciones) {
        let dataSourceItem = {
          startDate: new Date(periodo.fechaInicio),
          endDate: new Date(periodo.fechaFin),
          name: ESTADO_PENDIENTE
        }
        this.dataSourceCalendar.push(dataSourceItem)
      }
      this.conflictoList = item.validacionesVacacionesConflictoDTOList
      this.vistaSolicitudes = false
      this.vistaCalendario = true
    },

    getFechaConFormato(date){
      if(date === null){
        return null
      }
      let dateObject = new Date(date)

      return dateObject.toLocaleDateString(this.$t('lDateStringFormat').toString())
    },

    searchFunction(item){
      let field2Filter = item.empleado.idCiaEmpleado + ' - ' +
          item.empleado.nombre + ' ' + item.empleado.primerApellido + ' ' + item.empleado.segundoApellido

      return (field2Filter + '').toLowerCase().includes(this.search !== null ? this.search.toLowerCase() : '')
    },

    /////////////////////// VISTA CALENDARIO ////////////////////////////////////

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
    getSolape(value){
      if(value === 1) {
        console.log("Si")
        return 'Si'
      }
      else {
        console.log('No')
        return 'No'
      }
    },
  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    }
  },
  mounted () {
      this.getValidate()
  },
  created (){
    this.fetchVacationCalendar()
  }
}
</script>
<style>

</style>
