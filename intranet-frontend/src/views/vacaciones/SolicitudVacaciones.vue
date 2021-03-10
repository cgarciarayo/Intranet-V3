<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >
      <v-container fluid>
        <v-row>
          <v-col cols="9">

            <!-- Card del listado de solicitud de vacaciones -->
            <v-card v-show="!showCalendar" tile>
              <v-card-title style="font-size:3ex">
                <v-container fluid>
                  <v-row>
                    <span>{{ $t('tListRequests') }}</span>
                    <v-icon large>event</v-icon>
                    <v-spacer></v-spacer>
                    <v-btn
                        right
                        color="primary"
                        @click="getVacationCalendar"
                    >
                      <v-icon medium>mdi-plus</v-icon>
                      <span>{{ $t('bRequest') }}</span>
                    </v-btn>
                  </v-row>
                  <v-row>
                    <v-col cols="5">
                      <v-text-field
                          v-model="search"
                          class="mr-6"
                          append-icon="mdi-magnify"
                          :label="$t('lFilter')"
                          single-line
                          hide-details
                      ></v-text-field>
                    </v-col>
                  </v-row>
                </v-container>
              </v-card-title>
              <v-card-text>
                <v-data-table
                    :headers="headers"
                    :items="vacationRequestsList"
                    :search="search"
                    :loading="loadingData"
                    :loading-text="$t('lLoading')"
                    sort-by="fechaAlta"
                    :footer-props="footerProps"
                >
                  <!-- Personalización de columna de acciones con el boton de baja-->
                  <template v-slot:[`item.actions`]="{ item }">
                    <v-tooltip top>
                      <template v-slot:activator="{ on, attrs }">
                        <v-icon
                            color="error"
                            class="mr-2"
                            v-bind="attrs"
                            v-on="on"
                            @click="deleteItem(item)"
                            :disabled="item.estadoVacaciones.estado !== 'Pendiente' &&
                                        item.estadoVacaciones.estado !== 'Validada'"
                        >
                          mdi-delete
                        </v-icon>
                      </template>
                      <span>{{ $t('ttDeactivate') }}</span>
                    </v-tooltip>
                  </template>

                  <!-- template para mostrar FechaInicio con formato DD/MM/AAAA-->
                  <template v-slot:[`item.fechaInicio`]="{item}">
                    {{ new Date(item.fechaInicio).toLocaleDateString()}}
                  </template>

                  <!-- template para mostrar FechaFin con formato DD/MM/AAAA-->
                  <template v-slot:[`item.fechaFin`]="{item}">
                    {{ new Date(item.fechaFin).toLocaleDateString()}}
                  </template>

                  <!-- template para mostrar Estado con formato de chip coloreado segun el estado-->
                  <template v-slot:[`item.estadoVacaciones`]="{item}">
                    <v-tooltip top>
                      <template v-slot:activator="{ on, attrs }">
                        <v-chip class="ma-2"
                                :color="statusColorRenderer(item.estadoVacaciones)"
                                v-bind="attrs"
                                v-on="on"
                        >
                          {{item.estadoVacaciones.estado}}
                        </v-chip>
                      </template>
                      <span>
                        {{item.estadoVacaciones.descripcion}}
                        <br>
                        {{item.listaPLFaltaValidar}}
                      </span>
                    </v-tooltip>
                  </template>
                </v-data-table>
              </v-card-text>
            </v-card>

            <!-- Card de calendario para solicitar los días de vacaciones -->
            <v-card v-show="showCalendar" tile>
              <v-card-title class="justify-center">
                    <span style="color: black; font-size:3ex" class="ma-4">
                      {{ $t('lTypeOfDay')}}
                    </span>
              </v-card-title>
              <v-card-subtitle class="ma-4">
                <v-row>
                  <v-col class="text-center pa-3" align-self="end">
                    {{  $t('lDayValidateEnjoy') }}
                    <span style="background-color:#2ECC71; padding-left:19px; margin-left:5px"></span>
                  </v-col>
                  <v-col class="text-center pa-3" align-self="end">
                    {{  $t('lDayRequest') }}
                    <span style="background-color:#F4D03F; padding-left:19px; margin-left:5px"></span>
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
                    <span style="background-color:#546E7A; padding-left:19px; margin-left:5px" ></span>
                  </v-col>
                </v-row>
              </v-card-subtitle>
              <v-card-text>
                <v-row>
                  <v-col class="ma-5 mt-0">
                      <Calendar
                          style="height: 800px"
                          :data-source="dataSourceCalendar"
                          :language="$i18n.locale"
                          :min-date="new Date(new Date().getFullYear()-1,0,1)"
                          :max-date="new Date(new Date().getFullYear()+1,11,31)"
                          :disabled-week-days="[0,6]"
                          render-style="custom"
                          :custom-data-source-renderer="customDayRenderer"
                          :enable-context-menu="true"
                          @click-day="clickDay"
                      >
                      </Calendar>
                  </v-col>
                </v-row>
                <v-row>
                  <v-col class="col-12 text-right">
                    <v-btn
                        class="ma-5"
                        color="secondary"
                        @click="cancelCalendarSelection"
                    >
                      {{ $t('bCancel') }}
                    </v-btn>
                    <v-btn
                        class="ma-5"
                        color="primary"
                        @click="saveVacationRequests"
                    >
                      {{ $t('bSave') }}
                    </v-btn>
                  </v-col>
                </v-row>
              </v-card-text>
            </v-card>

          </v-col>

          <v-col cols="3">

            <!-- Cards de contadores de vacaciones -->
            <v-card class="text-center">
              <v-card-title style="font-size:3ex" class="justify-center">
                <span>{{ $t('tDaysConsumed') }}</span>
              </v-card-title>
              <v-tooltip top :max-width="300">
                <template v-slot:activator="{ on, attrs }">
                  <v-card-text
                      style="color:black"
                      v-show="totalVacationDays>=0 && totalVacationDays>=(presentVacationDays + pastVacationDays)"
                      v-bind="attrs"
                      v-on="on"
                  >
                    <span style="font-size:10ex">{{ totalVacationDays - (presentVacationDays + pastVacationDays) }}</span>
                    <span style="font-size:5ex; color:gray">/{{ totalVacationDays }}</span>
                  </v-card-text>
                </template>
                <span>{{ $t('lVacationDaysExplanation') }}</span>
              </v-tooltip>
              <v-progress-circular
                  v-show="totalVacationDays<0 || totalVacationDays<(presentVacationDays + pastVacationDays)"
                  justify="center"
                  :size="60"
                  color="primary"
                  indeterminate
              >
              </v-progress-circular>
            </v-card>
            <v-card class="text-center">
              <v-card-title style="font-size:3ex" class="justify-center ma-3">
                <span>{{ $t('lPendingDays')  + ' ' + (new Date().getFullYear()-1)}}</span>
              </v-card-title>
              <v-card-text style="color:black" v-show="totalVacationDays>=0">
                <span style="font-size:10ex">{{ pastVacationDays }}</span>
              </v-card-text>
              <v-progress-circular
                  v-show="pastVacationDays<0"
                  justify="center"
                  :size="60"
                  color="primary"
                  indeterminate
              >
              </v-progress-circular>
            </v-card>
            <v-card class="text-center">
              <v-card-title style="font-size:3ex" class="justify-center ma-3">
                <span>{{ $t('lPendingDays') + ' ' + (new Date().getFullYear())}}</span>
              </v-card-title>
              <v-card-text style="color:black" v-show="totalVacationDays>=0">
                <span style="font-size:10ex">{{ presentVacationDays }}</span>
              </v-card-text>
              <v-progress-circular
                  v-show="presentVacationDays<0"
                  justify="center"
                  :size="60"
                  color="primary"
                  indeterminate
              >
              </v-progress-circular>
            </v-card>
          </v-col>
        </v-row>
      </v-container>

    </div>
  </div>
</template>

<script>

import { vacacionesService } from '@/services/vacaciones/vacaciones.service'
import Calendar from 'v-year-calendar'
import '@/views/mantenimiento/calendario/CalendarioLanguage'
import {gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos";

/* Constantes de calendario */
const EXPIRATION = "Caducidad"
const FUTURE = "Future"
const HOLIDAY = "Festivo"
const SELECTED = "Seleccionado"
const VALIDATED_ENJOYED = "Validado_Disfrutado"
const WORKDAY = "Jornada"

/* Constantes estado solicitud */
const REJECTED = "Rechazada"
const VALIDATED = "Validada"
const ENJOYED = "Disfrutada"
const CANCELLED = "Cancelada"
const EJOYED_PENDING = "Disfrutada/Pendiente"

/* Constantes comunes */
const PENDING = "Pendiente"
const PAST = "Pasado"
const PRESENT = "Presnte"

export default {
  components: {
    Calendar
  },
  data () {
    return {
      showCalendar: false,
      loadingData: true,
      vacationRequestsList: [],
      dataSourceCalendar: [],
      selectedDays: [],
      expirationDate: null,
      expirationPastDays: true,
      pastVacationDays: -1,
      presentVacationDays: -1,
      totalPastVacationDays: -1,
      totalPresentVacationDays: -1,
      totalVacationDays: -1,
      vacationRequestItem: {
        idSolicitudVacaciones: -1,
        idCiaEmpleado: null,
        idEstadoVacaciones: null,
        fechaInicio: null,
        fechaFin: null,
        diasPasadoConsumidos: null,
        diasPresenteConsumidos: null,
        descripcion: null,
      },
      vacationRequestItemDefault: {
        idSolicitudVacaciones: -1,
        idCiaEmpleado: null,
        idEstadoVacaciones: null,
        fechaInicio: null,
        fechaFin: null,
        diasPasadoConsumidos: null,
        diasPresenteConsumidos: null,
        descripcion: null,
      },
      search: '',
      language: "es",
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      headers: [
        { text: this.$t('lStartDate'), value: 'fechaInicio'},
        { text: this.$t('lEndDate'), value: 'fechaFin'},
        { text: this.$t('lDescription'), value: 'descripcion'},
        { text: this.$t('lState'), value: 'estadoVacaciones', sortable: false, width: '30%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' }

      ],
    }
  },
  methods: {
    clickDay(event){

      let calendarDayEvents = event.events
      let calendarDay = calendarDayEvents.find(item => item.name === SELECTED)
      let date = new Date(event.date)

      if(calendarDay === undefined){    // Operaciones de SELECCION de dia

        /* Comprobamos que el dia seleccionado es valido*/
        if(!this.validateSelectedDay(calendarDayEvents, date)) return

        /* Creacion del dia */
        calendarDay = {
          startDate: date,
          endDate: date,
          name: SELECTED,
        }

        /* Introducimos dia y restamos contadores */
        if(!this.validateCounterUpdate(date, -1)) return

        this.dataSourceCalendar.push(calendarDay)
        this.selectedDays.push(calendarDay)

      }
      else{                             // Operaciones de DESELECCION de dia

        /* Quitamos dia de las listas y sumamos contadores */
        if(!this.validateCounterUpdate(date, 1)) return

        this.dataSourceCalendar.splice(this.dataSourceCalendar.indexOf(calendarDay), 1)
        this.selectedDays.splice(this.selectedDays.indexOf(calendarDay),1)

      }
    },
    validateCounterUpdate(date, count){
      let selectedDay = new Date(date).setHours(0,0,0,0)
      let daysConsumedBeforeExpiration = this.selectedDays.filter(item =>
          item.startDate.setHours(0,0,0,0) <=
          this.expirationDate.setHours(0,0,0,0)).length

      /* OPERACION DE SELECCION, RESTA DE CONTADORES*/
      if(count < 0) {
        if (selectedDay > this.expirationDate.setHours(0,0,0,0)) {   // Dia seleccionado es POSTERIOR a la fecha de caducidad
          if (this.expirationPastDays) {                          // Dias a pasado SI caducan
            if (this.presentVacationDays > 0) {                       // SI quedan dias pendientes PRESENTE
              this.presentVacationDays += count
              return true
            }
            else {                                                    // NO quedan dias pendientes PRESENTE
              gestionarAvisos('error', this.$t('tErrorAlert'), this.$t('e1253') + ' ' + this.expirationDate.toLocaleDateString())
              return false
            }
          }
          else {                                                  // Dias a pasado NO caducan
            if (this.pastVacationDays > 0) {                        // SI quedan dias pendientes PASADO
              this.pastVacationDays += count
              return true
            }
            else {                                                  // NO quedan dias pendientes PASADO
              if (this.presentVacationDays > 0) {                       // SI quedan dias pendientes PRESENTE
                this.presentVacationDays += count
                return true
              }
              else {                                                    // NO quedan dias pendientes PRESENTE
                gestionarAvisos('error', this.$t('tErrorAlert'), this.$t('e1249'))
                return false
              }
            }
          }
        }
        else {                                                // Dia seleccionado es ANTERIOR o IGUAL a la fecha de caducidad
          if (this.pastVacationDays > 0) {                        // SI quedan dias pendientes PASADO
            this.pastVacationDays += count
            return true
          }
          else {                                                  // NO quedan dias pendientes PASADO
            if (this.presentVacationDays > 0) {                       // SI quedan dias pendientes PRESENTE
              this.presentVacationDays += count
              return true
            }
            else {                                                    // NO quedan dias pendientes PRESENTE
              gestionarAvisos('error', this.$t('tErrorAlert'), this.$t('e1249'))
              return false
            }
          }
        }
      }
      /* OPERACION DE DESELECCION, SUMA DE CONTADORES*/
      else if(count > 0){
        if (selectedDay > this.expirationDate.setHours(0,0,0,0)) {   // Dia deseleccionado es POSTERIOR a la fecha de caducidad
          if (this.expirationPastDays) {                          // Dias a pasado SI caducan
            this.presentVacationDays += count
            return true
          }
          else {                                                  // Dias a pasado NO caducan
            if(this.totalPastVacationDays > this.pastVacationDays){   // NO se ha llegado al maximo de dias a pasado
              this.pastVacationDays += count
              return true
            }
            else{                                                     // SI se ha llegado al maximo de dias a pasado
              this.presentVacationDays += count
              return true
            }
          }
        }
        else {                                               // Dia deseleccionado es ANTERIOR o IGUAL a la fecha de caducidad
          if(this.totalPastVacationDays >= daysConsumedBeforeExpiration){   // NO se han consumido todos los dias PASADO que pueden usarse como PASADO
            this.pastVacationDays += count
            return true
          }
          else{                                                             // SI se han consumido todos los dias PASADO que pueden usarse como PASADO
            this.presentVacationDays += count
            return true
          }
        }
      }
      else return false

    },
    validateSelectedDay(events, date){
      let today = new Date().setHours(0,0,0,0)
      let selectedDay = new Date(date).setHours(0,0,0,0)
      let diff = (today - selectedDay)/(1000*60*60*24)
      let valid = true

      /* Dia seleccionado no puede ser anterior a 10 dias de la fecha actual */
      if(diff>10) {
        valid = false
        gestionarAvisos('error', this.$t('tErrorAlert'), this.$t('e1250'))
      }

      /* Dia seleccionado debe ser jornada */
      if(events.length === 0){
        valid = false
        gestionarAvisos('error', this.$t('tErrorAlert'), this.$t('e1251'))
      }

      /* Dia seleccionado solo puede ser jornada o seleccionado*/
      for(let i=0; i<events.length && valid; i++){
        if((events[i].name !== WORKDAY &&
            events[i].name !== SELECTED &&
            events[i].name !== EXPIRATION)){
          valid = false
          gestionarAvisos('error', this.$t('tErrorAlert'), this.$t('e1251'))
        }
      }

      /* Debe quedar algun dia disponible al seleccionar dia */
      if(this.pastVacationDays === 0 && this.presentVacationDays === 0){
        valid = false
        gestionarAvisos('error',this.$t('tErrorAlert'), this.$t('e1249'))
      }

      return valid

    },
    generateVacationRequests(daysRequested, consumedPastDays, consumedPresentDays){
      if (daysRequested.length === 0) return

      let vacationList = []
      let itemAux

      if(daysRequested.length !== (consumedPastDays + consumedPresentDays)){
        gestionarAvisos('error',this.$t('tErrorAlert'), this.$t('e1252'))
        return undefined
      }

      daysRequested.sort(function compare( a, b ) {
            if ( a.startDate < b.endDate ) return -1;
            if ( a.startDate > b.endDate ) return 1;
            return 0;
          }
      )

      /* Recorremos la lista de dias seleccionados para generar las peticiones correspondientes */
      while(daysRequested.length > 0){
        let day = daysRequested.shift()

        if(this.vacationRequestItem.fechaInicio === null ||
            this.vacationRequestItem.fechaFin === null){

          this.vacationRequestItem.fechaInicio = day.startDate
          this.vacationRequestItem.fechaFin = day.endDate
          if(consumedPastDays > 0) {
            consumedPastDays --
            this.vacationRequestItem.diasPasadoConsumidos ++
          }
          else{
            consumedPresentDays --
            this.vacationRequestItem.diasPresenteConsumidos ++
          }
        }
        else{
          /* Calculamos los dias de diferencia entre el dia solicitado y la fecha fin de la solicitud */
          let diffDaysEndDate = (day.startDate.setHours(0,0,0,0) -
              this.vacationRequestItem.fechaFin.setHours(0,0,0,0))
              /(1000*60*60*24)

          /* Calculamos los dias de diferencia entre el dia solicitado y la fecha actual */
          let diffDaysCurrentDate = (day.startDate.setHours(0,0,0,0) -
              new Date().setHours(0,0,0,0))
              /(1000*60*60*24)

          /* Si el dia solicitado NO es consecutivo al que hay en la solicitud, o es el dia posterior a la fecha actual
           se guarda la solicitud y crea otra nueva con el dia seleccionado */
          if(diffDaysEndDate !== 1 || diffDaysCurrentDate === 1){
            itemAux = Object.assign({},this.vacationRequestItem)
            vacationList.push(itemAux)
            Object.assign(this.vacationRequestItem, this.vacationRequestItemDefault)

            this.vacationRequestItem.fechaInicio = day.startDate
            this.vacationRequestItem.fechaFin = day.endDate
            if(consumedPastDays > 0) {
              consumedPastDays --
              this.vacationRequestItem.diasPasadoConsumidos ++
            }
            else{
              consumedPresentDays --
              this.vacationRequestItem.diasPresenteConsumidos ++
            }
          }

          /* Si el dia solicitado SI es consecutivo al que hay en la solicitud, se incluye en la misma */
          else{
            this.vacationRequestItem.fechaFin = day.endDate
            if(consumedPastDays > 0) {
              consumedPastDays --
              this.vacationRequestItem.diasPasadoConsumidos ++
            }
            else{
              consumedPresentDays --
              this.vacationRequestItem.diasPresenteConsumidos ++
            }
          }
        }
      }

      itemAux = Object.assign({},this.vacationRequestItem)
      vacationList.push(itemAux)
      Object.assign(this.vacationRequestItem, this.vacationRequestItemDefault)

      return vacationList
    },
    cancelCalendarSelection(){
      this.showCalendar = false
      this.selectedDays = []
      this.getVacationData()
      this.getVacationRequests()
    },
    saveVacationRequests(){
      let vacationList = this.generateVacationRequests(this.selectedDays,
          this.totalPastVacationDays - this.pastVacationDays,
        this.totalPresentVacationDays - this.presentVacationDays)

      if(vacationList === undefined) {
        this.getVacationData()
        this.getVacationCalendar()
        this.selectedDays = []
        return
      }

      if(vacationList.length === 0) return

      vacacionesService.saveRequests(vacationList)
          .then(() => {
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
            this.selectedDays = []

            this.getVacationRequests()
            this.getVacationData()
            this.showCalendar = false
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))

            this.selectedDays = []
            this.getVacationRequests()
            this.getVacationData()
            this.showCalendar = false
          })
    },
    cancelVacationRequest(){
      vacacionesService.cancelVacationRequest(this.vacationRequestItem.idSolicitudVacaciones)
          .then(() => {
            Object.assign(this.vacationRequestItem, this.vacationRequestItemDefault)
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'))
            this.getVacationRequests()
            this.getVacationData()
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            Object.assign(this.vacationRequestItem, this.vacationRequestItemDefault)
            this.getVacationRequests()
            this.getVacationData()
          })
    },
    getVacationRequests () {
      this.vacationRequestsList = []
      vacacionesService.getRequests()
        .then((response) => {

          this.vacationRequestsList = response.data.map(function (item){
            let vacationRequest
            let plNames = item.listaPLFaltaValidar.map(function(plList) {
              return plList['nombre'] + ' ' + plList['primerApellido'] + ' ' + plList['segundoApellido']
            })
            vacationRequest = item.solicitudVacaciones
            vacationRequest.listaPLFaltaValidar = plNames.length === 0? "" : plNames.join('; ')
            return vacationRequest
          })

          this.loadingData = false
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    getVacationData() {
      this.totalVacationDays = -1
      this.pastVacationDays = -1
      this.presentVacationDays = -1
      this.totalVacationDays = -1
      this.totalPastVacationDays = -1
      this.totalPresentVacationDays = -1
      this.expirationPastDays = true
      vacacionesService.getUserVacationData()
        .then((response) => {
          this.pastVacationDays = response.data.diasVacacionesPasado
          this.presentVacationDays = response.data.diasVacacionesPresente
          this.totalVacationDays = response.data.diasVacacionesTotal
          this.totalPastVacationDays = response.data.diasVacacionesPasado
          this.totalPresentVacationDays = response.data.diasVacacionesPresente
          this.expirationPastDays = !response.data.vacacionesPasadoNoCaducan

          if(this.pastVacationDays + this.presentVacationDays > this.totalVacationDays ||
            this.pastVacationDays < 0 || this.presentVacationDays < 0 || this.totalVacationDays < 0 ){
            gestionarAvisos('warning', this.$t('tOkAlert'), this.$t('lInconsistentVacationDays'))
          }

        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    getVacationCalendar () {
      this.dataSourceCalendar = []
      vacacionesService.getVacationCalendar()
          .then((response) => {
            this.setVacationCalendar(response.data, this.vacationRequestsList)
            this.showCalendar = true
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    setVacationCalendar(calendario, solicitudesVacaciones){
      let day= {
        startDate: null,
        endDate: null,
        name: null
      }

      for (let i = 0; i < calendario['listaJornadas'].length; i++) {
        day.startDate = new Date(calendario['listaJornadas'][i].fechaInicio)
        day.endDate = new Date(calendario['listaJornadas'][i].fechaFin)
        day.name = WORKDAY

        this.dataSourceCalendar.push(day)
        day = Object.assign({},{})
      }

      for (let i = 0; i < calendario['listaDias'].length; i++) {
        if (calendario['listaDias'][i].nombre === "Dia Future") {
          day.startDate = new Date(calendario['listaDias'][i].fechaInicio)
          day.endDate = new Date(calendario['listaDias'][i].fechaFin)
          day.name = FUTURE

          this.dataSourceCalendar.push(day)
          day = Object.assign({},{})
        }
        if (calendario['listaDias'][i].nombre === "Dia Festivo") {
          day.startDate = new Date(calendario['listaDias'][i].fechaInicio)
          day.endDate = new Date(calendario['listaDias'][i].fechaFin)
          day.name = HOLIDAY

          this.dataSourceCalendar.push(day)
          day = Object.assign({},{})
        }
      }
      for (let i = 0; i < calendario['listaDias'].length; i++) {
        if (calendario['listaDias'][i].nombre === EXPIRATION) {
          day.startDate = new Date(calendario['listaDias'][i].fechaInicio)
          day.endDate = new Date(calendario['listaDias'][i].fechaFin)
          day.name = EXPIRATION

          this.expirationDate = new Date(calendario['listaDias'][i].fechaInicio)
          this.dataSourceCalendar.push(day)
          day = Object.assign({},{})
        }
      }
      for (let i = 0; i < solicitudesVacaciones.length; i++) {
        if (solicitudesVacaciones[i].estadoVacaciones.estado[0] === "V" ||
            solicitudesVacaciones[i].estadoVacaciones.estado[0] === "D") {
          day.startDate = new Date(solicitudesVacaciones[i].fechaInicio)
          day.endDate = new Date(solicitudesVacaciones[i].fechaFin)
          day.name = VALIDATED_ENJOYED

          this.dataSourceCalendar.push(day)
          day = Object.assign({},{})
        }
        if (solicitudesVacaciones[i].estadoVacaciones.estado[0] === "P") {
          day.startDate = new Date(solicitudesVacaciones[i].fechaInicio)
          day.endDate = new Date(solicitudesVacaciones[i].fechaFin)
          day.name = PENDING

          this.dataSourceCalendar.push(day)
          day = Object.assign({},{})
        }
      }
    },
    customDayRenderer: function(element, date, calendarDayEvents){
      let dominantEvent = false;
      let event = null;

      for( let i=0; i<calendarDayEvents.length && !dominantEvent; i++){
        event = calendarDayEvents[i]

        switch (event.name){
          case WORKDAY:
            element.parentElement.style.backgroundColor = '#E3DAF7';
            break

          case FUTURE:
            element.parentElement.style.backgroundColor = '#5DADE2';
            element.parentElement.className = "day disabled"
            break

          case HOLIDAY:
            element.parentElement.style.backgroundColor = '#D98880';
            element.parentElement.className = "day disabled"
            break

          case EXPIRATION:
            element.parentElement.style.backgroundColor = '#546E7A';
            break

          case PENDING:
            element.parentElement.style.backgroundColor = '#F4D03F';
            element.parentElement.className = "day disabled"
            break

          case VALIDATED_ENJOYED:
            element.parentElement.style.backgroundColor = '#2ECC71';
            element.parentElement.className = "day disabled"
            break

          case SELECTED:
            element.parentElement.style.backgroundColor = '#9E9E9E';
            break
        }
      }
    },
    statusColorRenderer: function (status){

      switch (status.estado){
        case CANCELLED: return '#E3DAF7';
        case VALIDATED: return '#2ECC71'
        case ENJOYED: return '#2ECC71'
        case REJECTED: return 'red'
        case PENDING: return '#F4D03F'
        case EJOYED_PENDING: return '#A5CE53'

      }
    },
    deleteItem (item) {
      Object.assign(this.vacationRequestItem, item)

      this.$swal({
        title: this.$t('tDeleteItem'),
        text: this.$t('lDeleteItem'),
        icon: 'question',
        showCancelButton: true,
        cancelButtonText: this.$t('bCancel').toUpperCase(),
        confirmButtonText: this.$t('bAccept').toUpperCase(),
        buttonsStyling: false,
        reverseButtons: true,
        focusCancel: false,
        focusConfirm: false,
        allowEscapeKey: false,
        allowOutsideClick: false
      }).then((result) => {
        if (result.isConfirmed) {
          this.cancelVacationRequest()
        } else if (result.isDismissed) {
          Object.assign(this.vacationRequestItem, this.vacationRequestItemDefault)
        }
      })
    },
  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    },
  },
  created () {
    this.getVacationRequests()
    this.getVacationData()
  },

}
</script>
<style>
.month-container{
  margin-bottom: 35px !important;
}

.calendar table.month td.disabled, .calendar table.month td.disabled:hover {
  color: inherit;
}
</style>
