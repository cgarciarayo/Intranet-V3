<template>
  <div>
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />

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
                  item-key="solicitudesVacaciones.idSolicitudVacaciones"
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
                :key="calendarKey"
                :headers="headersSolape"
                :items="conflictoList"
                :footer-props="footerProps"
                show-expand
                item-key="proyecto.idProyecto"
                @click:row="(item, slot) => slot.expand(!slot.isExpanded)"
            >
              <template v-slot:[`item.proyecto`]="{item}">
                {{item.proyecto.idProyecto}} - {{item.proyecto.nombre}}
              </template>
              <template v-slot:[`item.conflicto`]="{item}">
                {{getSolape(item.conflicto)}}
              </template>
              <template v-slot:expanded-item="{item}">
                <td :colspan="headersSolape.length">
                  <div class="row" v-for="(empleadoPeriodo, index ) in item.empleadoPeriodoList" :key="index">
                    <div class="col m4">
                      <h3>{{ $t('lName') }}</h3>
                      <div>{{empleadoPeriodo.key.nombre+' '+empleadoPeriodo.key.primerApellido+' '+empleadoPeriodo.key.segundoApellido}}</div>
                    </div>
                    <div class="col m4">
                      <h3>{{ $t('lVacationPeriods') }}</h3>
                      <div>
                        {{new Date(empleadoPeriodo.value.fechaInicio).toLocaleDateString()}} -  {{new Date(empleadoPeriodo.value.fechaFin).toLocaleDateString()}}
                      </div>
                    </div>
                    <div class="col m2">
                      <h3>{{ $t('lSee') }}</h3>
                      <div>
                        <template>
                          <v-container
                              class="px-0"
                              fluid
                          >
                            <v-checkbox
                                v-model="empleadoPeriodo.showSolape"
                                @click="setSolape(empleadoPeriodo)"
                            ></v-checkbox>
                          </v-container>
                        </template>
                      </div>
                    </div>
                  </div>
                </td>
              </template>
            </v-data-table>
          </v-row>
          <v-card-subtitle class="ma-4">
            <v-row>
              <v-col class="text-center pa-3" align-self="end">
                {{  $t('lDayValidateEnjoy') }}
                <span style="background-color:#F0F081; padding-left:19px; margin-left:5px"></span>
              </v-col>
              <v-col class="text-center pa-3" align-self="end">
                {{  $t('lDayRequest') }}
                <span style="background-color:#AED6F1; padding-left:19px; margin-left:5px"></span>
              </v-col>
              <v-col class="text-center pr-0" align-self="end">
                {{ $t('lDayFuture') }}
                <span style="background-color:#5DADE2;  padding-left:19px; margin-left:5px"></span>
              </v-col>
              <v-col class="text-center pl-0 pr-0" align-self="end">
                {{ $t('lDayFestive') }}
                <span style="background-color:#D98880; padding-left:19px; margin-left:5px"></span>
              </v-col>
              <v-col class="text-center pl-0 pr-0" align-self="end">
                {{ $t('lExpiration') }}
                <span style="border:solid #546E7A; padding-left:19px; margin-left:5px" ></span>
              </v-col>

            </v-row>
          </v-card-subtitle>
          <v-row>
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
          </v-row>
          <v-row>
            <template>
              <div class="col m4">
                <v-select
                    v-model="solicitudesTWSeleccionado"
                    :items="solicitudesTW"
                    item-value="empleado.idCiaEmpleado"
                    :item-text="item => item.empleado.nombre +' '+ item.empleado.primerApellido+' '+item.empleado.segundoApellido"
                    label="Seleccionar empleado"
                    persistent-hint
                    return-object
                    @change="this.showDaysEmployee"
                >
                </v-select>
              </div>
            </template>
          </v-row>
          <v-row>
            <v-btn
                class="ma-5"
                color="secondary"
                @click="cancelReview"
            >
              {{ $t('bCancel') }}
            </v-btn>
            <v-spacer></v-spacer>
            <v-btn
                class="ma-5"
                color="secondary"
                @click="confirmarRechazo(solicitudesTWSeleccionado)"
            >
              {{ $t('bReject') }}
            </v-btn>
            <v-btn
                class="ma-5"
                color="primary"
                @click="confirmarAceptacion(solicitudesTWSeleccionado)"
            >
              {{ $t('bValidate') }}
            </v-btn>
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
  gestionarAvisos,
  gestionarErrores,
  mostrarSolicitudConfirmarOperacion,
  mostrarSolicitudConfirmarOperacionButtonStyle, mostrarSolicitudConfirmarOperacionConTextArea
} from "@/mixins/gestionAvisos";
import Calendar from "v-year-calendar";
import LoadSpinner from "@/components/LoadSpinner";
import Vue from "vue";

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
const ESTADO_VALIDADA_EXTERNA = "ValidadaExterna"
const ESTADO_SOLICITUD_COMP = "Compañero"

export default {
  components: {
    Calendar,
    LoadSpinner,
  },
  data () {
    return {
      validacion: [],
      search: '',
      language: "es",
      prSeleccionado: null,
      vistaSolicitudes: true,
      vistaCalendario: false,
      currentIdSolicitud: -1,
      dialogLoadSpinner: false,
      progressColor: 'blue',

      // Calendario
      calendarKey: 0,
      dataSourceCalendar: [],
      calendarItemsList: [],
      conflictoList: [],
      showSolape: false,
      solicitudesTW: [],
      solicitudesTWSeleccionado: null,
      empleadoSeleccionado: 0,
      empleadoComparadoAnterior: 0,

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
        validadaExterna:{
          id: 20,
          descripcion: "Validada de otro empleado",
          estado: ESTADO_VALIDADA_EXTERNA,
          color: '#FB79FF'
        },
        solicitudComp:{
          id: 21,
          descripcion: "Solicitud de otro compañero",
          estado: ESTADO_SOLICITUD_COMP,
          color: '#85DC6F'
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
        { text: 'Proyecto', value: 'proyecto', align: 'left'},
        { text: 'Solape', value: 'conflicto', align: 'center'},
        { text: 'Ver conflictos', value: 'data-table-expand', align: 'center', sortable: false, filterable: false },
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
     * Método que se ejecuta al pulsar el botón de revisar solicitud
     * Carga las solicitudes correspondientes al proyecto que está seleccionado
     */
    reviewValidate(item){
      this.loadVacationCalendar()
      this.getSolicitudesTeamWork()
      this.showSolape = false
      this.currentIdSolicitud = item.solicitudesVacaciones.idSolicitudVacaciones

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

    getSolicitudesTeamWork(){
      this.solicitudesTW = []
      vacacionesService.getSolicitudesTeamWork()
          .then((response) => {
            this.solicitudesTW = response.data
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    getFechaConFormato(date){
      if(date === null) return null
      let dateObject = new Date(date)
      return dateObject.toLocaleDateString(this.$t('lDateStringFormat').toString())
    },

    searchFunction(item){
      let field2Filter = item.empleado.idCiaEmpleado + ' - ' +
          item.empleado.nombre + ' ' + item.empleado.primerApellido + ' ' + item.empleado.segundoApellido

      return (field2Filter + '').toLowerCase().includes(this.search !== null ? this.search.toLowerCase() : '')
    },

    /////////////////////// VISTA CALENDARIO ////////////////////////////////////
    showDaysEmployee(solicitud){

      // if (this.empleadoComparadoAnterior===0){
      //   this.dataSourceCalendar=[]
      //   this.empleadoComparadoAnterior=1
      // }else{
      //   this.dataSourceCalendar = this.dataSourceCalendar
      //       .concat( this.calendarItemsList.map(calendarItem => {
      //         return {
      //           startDate: new Date(calendarItem.key),
      //           endDate: new Date(calendarItem.key),
      //           name: calendarItem.value
      //         }})
      //       )
      //   this.empleadoComparadoAnterior=0
      // }

      // this.dataSourceCalendar=[]
      // this.dataSourceCalendar = this.dataSourceCalendar
      //     .concat( this.calendarItemsList.map(calendarItem => {
      //       return {
      //         startDate: new Date(calendarItem.key),
      //         endDate: new Date(calendarItem.key),
      //         name: calendarItem.value
      //       }})
      //     )

      this.empleadoSeleccionado = solicitud.empleado


      if(this.empleadoSeleccionado !== 0){
        let solicitudEmpleado = this.solicitudesTW.find(element => element.empleado.idCiaEmpleado === this.empleadoSeleccionado.idCiaEmpleado);
        let empleadoAnterior = this.empleadoComparadoAnterior;

        // this.dataSourceCalendar = this.dataSourceCalendar.filter(function(periodData) {
        //   return periodData.idCiaEmpleado !== empleadoAnterior;
        // });
        // if (this.empleadoComparadoAnterior!==0){
        //   this.dataSourceCalendar.splice(-1,1)
        // }
        let newDays= []
        solicitudEmpleado.validacionesVacacionesDTOList.forEach((dtoOld) => {
          dtoOld.periodosVacaciones.forEach((periodoOld) => {
            let dataSourceItem = {
              startDate: new Date(periodoOld.fechaInicio),
              endDate: new Date(periodoOld.fechaFin),
              name: ESTADO_SOLICITUD_COMP,
              idPeriodoVacaciones: periodoOld.idPeriodoVacaciones,
              idCiaEmpleado: solicitudEmpleado.empleado.idCiaEmpleado,
            }
            this.dataSourceCalendar.splice(-1,1,dataSourceItem)
            newDays.push(dataSourceItem);
          })
        })
        this.empleadoComparadoAnterior = solicitudEmpleado.empleado.idCiaEmpleado
      }
      this.calendarKey = this.calendarKey + 1

    },

    setSolape(empleadoPeriodo){
      let dataSourceItem = {
        startDate: new Date(empleadoPeriodo.value.fechaInicio),
        endDate: new Date(empleadoPeriodo.value.fechaFin),
        name: ESTADO_VALIDADA_EXTERNA,
        idPeriodoVacaciones: empleadoPeriodo.value.idPeriodoVacaciones
      }
      let found = this.dataSourceCalendar.find(element => element.idPeriodoVacaciones === dataSourceItem.idPeriodoVacaciones);
      if(typeof found === 'undefined' && empleadoPeriodo.showSolape){
        this.showSolape = true;
        this.dataSourceCalendar.push(dataSourceItem)
      }
      else {
        this.dataSourceCalendar.splice( this.dataSourceCalendar.indexOf( found ), 1 );
      }

    },

    confirmarAceptacion(item){
      mostrarSolicitudConfirmarOperacionButtonStyle('question',this.$t('tHolidaysValidation'),this.$t('lHolidaysValidationAccept'),
          this.$t('bCancel').toUpperCase(),this.$t('bAccept').toUpperCase(),
          'swal-button-cancel','swal-button-accept-primary').then((result) => {
        if (result.isConfirmed) {
          this.aceptarSolicitud()
        }
      })
    },
    aceptarSolicitud(){
      vacacionesService.responseValidationRequestFormPL(this.currentIdSolicitud,true,null).
      then(() => {
        gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lValidated'))
      })
      .catch((error) => {
        gestionarErrores(error,'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      })
      this.getValidate()
      this.vistaCalendario = false
      this.vistaSolicitudes = true
      this.dataSourceCalendar = []
      this.fetchVacationCalendar()
    },
    confirmarRechazo(item){
      mostrarSolicitudConfirmarOperacionConTextArea('question',this.$t('tHolidaysReject'),this.$t('lHolidaysValidationReject'),
          this.$t('lVacationRefuseTextAreaMessage'),this.$t('lVacationRefuseTextAreaMessageCanNotBeEmpty'),
          this.$t('bCancel').toUpperCase(),this.$t('bReject').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.rechazarSolicitud(result.value)
        }
      })
    },
    rechazarSolicitud(comentario){
      vacacionesService.responseValidationRequestFormPL(this.currentIdSolicitud,false,comentario).
      then(() => {
        gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRejected'))
      })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
      this.getValidate()
      this.vistaCalendario = false
      this.vistaSolicitudes = true
      this.dataSourceCalendar = []
      this.fetchVacationCalendar()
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

      for(let dataSourceItem of eventsList){

        switch(dataSourceItem.name){
          case ESTADO_PENDIENTE:
            element.parentElement.style.backgroundColor = this.estadosVacaciones.pendientePL.color;
            element.parentElement.className = "day disabled"
            break;
          case ESTADO_DISFRUTADA:
          case ESTADO_VALIDADA:
          case ESTADO_DISFRUTADA_PENDIENTE:
            element.parentElement.style.backgroundColor = this.estadosVacaciones.disfrutada.color;
            element.parentElement.className = "day disabled"
            break;
          case DIA_FESTIVO:
            element.parentElement.style.backgroundColor = '#D98880';
            element.parentElement.className = "day disabled"
            break;
          case DIA_FUTURE:
            element.parentElement.style.backgroundColor = '#5DADE2';
            element.parentElement.className = "day disabled"
            break;
          case DIA_CADUCIDAD:
            element.parentElement.style.border = 'solid #546E7A'
            break;
          case DIA_SELECCIONADO:
            element.parentElement.style.backgroundColor = '#9E9E9E';
            break;
          case ESTADO_VALIDADA_EXTERNA:
            element.parentElement.style.backgroundColor = '#FB79FF';
            break;
          case ESTADO_SOLICITUD_COMP:
            element.parentElement.style.border = 'solid #85DC6F';
            break;
          default:
            break;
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
      vacacionesService.getVacationCalendar(new Date().getFullYear(), -1)
          .then((response) => {
            this.calendarItemsList = response.data
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    getSolape(value){
      if(value === 1) return 'Si'
      else return 'No'
    },

  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    },
    message: function (){
      return this.$t('lFilter')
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
