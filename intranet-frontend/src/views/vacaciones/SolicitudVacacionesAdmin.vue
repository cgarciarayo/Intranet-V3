<template>

  <div>
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />
    
    <componente-cabecera  :page-title="pageTitle"
                          :flag-selector-employee="!isCalendarLoaded"
                          :flag-single-selection="true"
                          @saveEmpleados="saveEmpleadoSelector">
    </componente-cabecera>

    <!-- Card cabecera de solicitud de vacaciones -->




    <cabecera-solicitud-vacaciones v-if="selectedEmpleados" :info-vacaciones="infoHolidays ? infoHolidays: ''"
                                   :add-request-function="!isCalendarLoaded && isVacationRequestListLoaded ? loadVacationCalendar : null"
                                   :fecha-caducidad="this.fechaCaducidad" ></cabecera-solicitud-vacaciones>

            <!-- Card del listado de solicitud de vacaciones -->
    <componente-tabla
        v-show="isVacationRequestListLoaded"
        :elements="vacationRequestsList"
        :call-delete="cancelVacationRequest"
        :headers="headers"
        :flag-search-by-state="true"
        :flag-historial-solicitudes-vacaciones="true"
        :flag-historial-vacaciones="true"
        :card-title="this.$t('lRecordHolidays')"
        :flag-title="true"
        :loading-data="!isVacationRequestListLoaded"
    ></componente-tabla>

    <v-row>
      <v-col cols="12">
        <CalendarioSolicitudVacaciones
            :user="selectedEmpleados"
            id="calendarLight"
            @dataFromCalendar="updateParentWidthChildrenData"
            v-show="isCalendarLoaded && !isDark"
            :custom-day-render="customDayRendererLight"
            :data-source-calendar="this.dataSourceCalendar"
            :info-days="infoDias"
            :fecha-caducidad="this.fechaCaducidad"
            :id-cia-empleado="this.idCiaEmpleado"
            :year-margin="1"
            :flag-solicitud-vacaciones="true">
        </CalendarioSolicitudVacaciones>
        <CalendarioSolicitudVacaciones
            :user="selectedEmpleados"
            id="calendarDark"
            @dataFromCalendar="updateParentWidthChildrenData"
            v-show="isCalendarLoaded && isDark"
            :custom-day-render="customDayRendererDark"
            :data-source-calendar="this.dataSourceCalendar"
            :info-days="infoDias"
            :fecha-caducidad="this.fechaCaducidad"
            :id-cia-empleado="this.idCiaEmpleado"
            :year-margin="1"
            :flag-solicitud-vacaciones="true">
        </CalendarioSolicitudVacaciones>
      </v-col>
    </v-row>
    <v-row>
      <v-col cols="12" sm="12" md="9">



        <!-- Card de calendario para solicitar los días de vacaciones -->
        <v-card v-show="isCalendarLoaded" color="background3" class="rounded-xl mt-5 mx-3" tile elevation="0">
          <v-card-title class="justify-center">
            <h3 class="ma-4">{{ $t('lTypeOfDay')}}</h3>
          </v-card-title>
          <v-card-subtitle class="mx-4 mb-4">
            <v-row>
              <v-col class="text-center " align-self="end">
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
            <v-row>
              <v-col class= "text-center pa-3 e red--text" >
                {{ $t('lMsgVacationRange') }}
              </v-col>
            </v-row>
          </v-card-subtitle>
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
                    @click-day="clickDay"
                >
                </Calendar>
              </v-col>
            </v-row>
          </v-card-text>
          <v-card-actions class="px-8 pb-8">
            <v-row no-gutters>
              <v-col class="col-12">
                <v-btn color="primary" class="mr-5" @click="saveVacationRequests(idCiaEmpleado)">{{ $t('bSave') }}</v-btn>
                <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="cancelCalendarSelection">{{ $t('bCancel') }}</v-btn>
              </v-col>
            </v-row>
          </v-card-actions>
        </v-card>

      </v-col>

    </v-row>


    

  </div>


</template>



<script>
import cabeceraSolicitudVacaciones from '../../components/Vacaciones/CabeceraSolicitudVacaciones.vue';
import { vacacionesService } from '@/services/vacaciones/vacaciones.service'
import { empleadosService } from '@/services/mantenimiento/empleados.service'
import LoadSpinner from "@/components/LoadSpinner";
import Calendar from 'v-year-calendar'
import componenteTabla from "@/components/ComponenteTabla";
import '@/views/mantenimiento/calendario/CalendarioLanguage'
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import {proyectoService} from "@/services/proyectos/proyecto.service";
//import componenteTablaExpandible from "@/components/componenteTablaExpandible";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import CalendarioSolicitudVacaciones from "@/components/Vacaciones/CalendarioSolicitudVacaciones";

/* Constantes de calendario */
const DIA_CADUCIDAD = "Caducidad"
const DIA_FUTURE = "Dia Future"
const DIA_FESTIVO = "Dia Festivo"
const DIA_SELECCIONADO = "Seleccionado"

/* Constantes comunes */
const PAST = "Pasado"
const PRESENT = "Presnte"
const DAY_SELECTED = "Seleccionado"

const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"
const ESTADO_DISFRUTADA = "Disfrutada"
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente"

var isDaySelectedPast;

export default {
  components: {
    Calendar,
    LoadSpinner,
    //componenteTablaExpandible,
    componenteTabla,
    cabeceraSolicitudVacaciones,
    ComponenteCabecera,
    CalendarioSolicitudVacaciones,
  },
  data () {
    return {
      dialogLoadSpinner: false,
      selectedId: [],
      selectedEmpleados: null,
      empleadoAdmin: false,
      idCiaEmpleado: -1,
      message: null,
      progressColor: 'blue',
      isCalendarLoaded: false,
      isVacationRequestListLoaded: false,
      vacationRequestsList: [],
      calendarItemsList: [],
      selectedDatesList: [],
      dataSourceCalendar: [],
      infoDias: {},
      fechaCaducidad: null,
      diasVacacionesPasado: -1,
      diasVacacionesPasadoTotal: -1,
      diasVacacionesPasadoCaducan: true,
      diasVacacionesPresente: -1,
      diasVacacionesPresenteTotal: -1,
      diasVacacionesSobreEsfuerzo:-1,
      diasVacacionesSobreEsfuerzoTotal:-1,
      diasVacacionesTotal: -1,
      estadosVacaciones:{
        pendientePL:{
          id: 10,
          descripcion: "Pendiente Validacion Pl",
          estado: ESTADO_PENDIENTE,
          color: '#AED6F1'
        },
        pendienteManager:{
          id: 11,
          descripcion: "Pendiente Validacion Manager",
          estado: ESTADO_PENDIENTE,
          color: '#AED6F1'
        },
        pendienteRRHH:{
          id: 12,
          descripcion: "Pendiente Validacion RRHH",
          estado: ESTADO_PENDIENTE,
          color: '#AED6F1'
        },
        rechazadaPL:{
          id: 13,
          descripcion: "Rechazada por Pl",
          estado: ESTADO_RECHAZADA,
          color: '#F5B7B1'
        },
        rechazadaManager:{
          id: 14,
          descripcion: "Rechazada por Manager",
          estado: ESTADO_RECHAZADA,
          color: '#F5B7B1'
        },
        rechazadaRRHH:{
          id: 15,
          descripcion: "Rechazada por RRHH",
          estado: ESTADO_RECHAZADA,
          color: '#F5B7B1'
        },
        validada:{
          id: 16,
          descripcion: "Validada",
          estado: ESTADO_VALIDADA,
          color: '#7DCEA0'
        },
        cancelada:{
          id: 17,
          descripcion: "Cancelada",
          estado: ESTADO_CANCELADA,
          color: '#C44437'
        },
        disfrutada:{
          id: 18,
          descripcion: "Disfrutada",
          estado: ESTADO_DISFRUTADA,
          color: '#F0F081'
        },
        disfrutadaPendiente:{
          id: 19,
          descripcion: "Disfrutada pendiente de validacion",
          estado: ESTADO_DISFRUTADA_PENDIENTE,
          color: '#A5CE53'
        },
      },
      search: '',
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      headers: [
        { text: this.$t('lJoiningDateVacationRequest'), value: 'solicitudesVacaciones.fechaAlta',class: "headerTableColor"},
        { text: this.$t('lDescription'), value: 'solicitudesVacaciones.descripcion',class: "headerTableColor"},
        { text: this.$t('lNumPeriod'), value: 'periodosVacaciones',align: 'left',class: "headerTableColor"},
        { text: this.$t('lState'), value: 'solicitudesVacaciones.estadoVacaciones.estado', sortable: false,class: "headerTableColor" },
        {text: this.$t('lActions'),value: 'actions', align: 'right', sortable: false, filterable: false,class: "headerTableColor" },
      ],
    }
  },
  methods: {
    clickDay(event){
      let date = new Date(event.date)
      let isDateSelected = this.selectedDatesList.find(item => item.setHours(0) === date.setHours(0)) !== undefined
      let dataSourceItem = {
        startDate: date,
        endDate: date,
        name: DIA_SELECCIONADO
      }

      // Solo se guardan los dias si se han actualizado los contadores correctamente
      if(this.updateCounters(date, !isDateSelected)) {
        if (!isDateSelected) {              // Operacion de SELECCION
          this.selectedDatesList.push(date)
          this.dataSourceCalendar.push(dataSourceItem)
        }
        else {                             // Operacion de DESELECCION
          this.selectedDatesList.splice(this.selectedDatesList.findIndex(item =>
              item.setHours(0) === date.setHours(0)),
              1)
          this.dataSourceCalendar.splice(this.dataSourceCalendar.findIndex(item =>
              item.name === DIA_SELECCIONADO && item.startDate.setHours(0) === date.setHours(0)),
              1)
        }
      }
      /* Compruebo si el primer días seleccionado es a pasado o a futuro para impedir que se seleccionen días a pasado y a futuro en la misma solicitud */
      if (this.selectedDatesList.length === 1){
        this.isFirstDaySelectedPast(date)
      }

      if (this.selectedDatesList.length === 0){
        globalThis.isDaySelectedPast = undefined
      }

    },
    updateParentWidthChildrenData(v1, v2){
      this.isCalendarLoaded = v1
      this.selectedDatesList = v2
      this.fetchVacationRequests(this.idCiaEmpleado)
      this.fetchUserVacationData(this.idCiaEmpleado)
      this.fetchVacationCalendar(this.idCiaEmpleado)
    },
    updateCounters(selectedDate, isSubtraction){
      let daysConsumedBeforeExpiration = this.selectedDatesList.filter(item =>
          item.setHours(0) <= this.fechaCaducidad.setHours(0)).length
      let count = isSubtraction ? -1: 1

      /* OPERACION DE SELECCION, RESTA DE CONTADORES*/
      if(count < 0) {
        if (selectedDate.setHours(0) > this.fechaCaducidad.setHours(0)) {   // Dia seleccionado es POSTERIOR a la fecha de caducidad
          if (this.diasVacacionesPasadoCaducan) {                          // Dias a pasado SI caducan
            if (this.diasVacacionesSobreEsfuerzo > 0) {                     // SI quedan dias de sobreesfuerzo
              this.diasVacacionesSobreEsfuerzo +=count
              return true
            } else if (this.diasVacacionesPresente > 0) {                   // SI quedan dias pendientes PRESENTE
              this.diasVacacionesPresente += count
              return true
            }
            else {                                                    // NO quedan dias pendientes PRESENTE
              gestionarAvisos('error', this.$t('tErrorAlert'), this.$t('e1253') + ' ' + this.fechaCaducidad.toLocaleDateString())
              return false
            }
          }
          else {                                                  // Dias a pasado NO caducan
            if (this.diasVacacionesPasado > 0) {                        // SI quedan dias pendientes PASADO
              this.diasVacacionesPasado += count
              return true
            } else if (this.diasVacacionesSobreEsfuerzo > 0) {                     // SI quedan dias de sobreesfuerzo
              this.diasVacacionesSobreEsfuerzo += count
              return true
            }else if (this.diasVacacionesPresente > 0) {                       // SI quedan dias pendientes PRESENTE
              this.diasVacacionesPresente += count
              return true
            } else {                                                    // NO quedan dias pendientes PRESENTE
              gestionarAvisos('error', this.$t('tErrorAlert'), this.$t('e1249'))
              return false
            }
          }
        }
        else {                                                // Dia seleccionado es ANTERIOR o IGUAL a la fecha de caducidad
          if (this.diasVacacionesPasado > 0) {                        // SI quedan dias pendientes PASADO
            this.diasVacacionesPasado += count
            return true
          } else if (this.diasVacacionesSobreEsfuerzo > 0) {                     // SI quedan dias de sobreesfuerzo
            this.diasVacacionesSobreEsfuerzo += count
            return true
          } else if (this.diasVacacionesPresente > 0) {                       // SI quedan dias pendientes PRESENTE
            this.diasVacacionesPresente += count
            return true
          }
          else {                                                    // NO quedan dias pendientes PRESENTE
            gestionarAvisos('error', this.$t('tErrorAlert'), this.$t('e1249'))
            return false
          }
        }
      }
      /* OPERACION DE DESELECCION, SUMA DE CONTADORES*/
      else if(count > 0){
        if (selectedDate.setHours(0) > this.fechaCaducidad.setHours(0)) {   // Dia deseleccionado es POSTERIOR a la fecha de caducidad
          if (this.diasVacacionesPasadoCaducan) {                          // Dias a pasado SI caducan
            if (this.diasVacacionesPresenteTotal > this.diasVacacionesPresente) { // NO se ha llegado al máximo de dias a PRESENTE
              this.diasVacacionesPresente += count
              return true
            } else {
              this.diasVacacionesSobreEsfuerzo += count
              return true
            }
          }
          else {                                                  // Dias a pasado NO caducan
            if(this.diasVacacionesPasadoTotal > this.diasVacacionesPasado){   // NO se ha llegado al maximo de dias a pasado
              this.diasVacacionesPasado += count
              return true
            } else if (this.diasVacacionesPresenteTotal > this.diasVacacionesPresente) { // NO se ha llegado al máximo de dias a PRESENTE
              this.diasVacacionesPresente += count
              return true
            }
            else{                                                     // SI se ha llegado al maximo de dias a pasado
              this.diasVacacionesSobreEsfuerzo += count
              return true
            }
          }
        }
        else {                                               // Dia deseleccionado es ANTERIOR o IGUAL a la fecha de caducidad
          if(this.diasVacacionesPasadoTotal >= daysConsumedBeforeExpiration){   // NO se han consumido todos los dias PASADO que pueden usarse como PASADO
            this.diasVacacionesPasado += count
            return true
          }
          // SI se han consumido todos los dias PASADO que pueden usarse como PASADO
          else if (this.diasVacacionesPresenteTotal > this.diasVacacionesPresente) { // NO se ha llegado al máximo de dias a PRESENTE
            this.diasVacacionesPresente += count
            return true
          }
          else{
            this.diasVacacionesSobreEsfuerzo += count
            return true
          }
        }
      }
      else return false
    },
    cancelCalendarSelection(){
      this.isCalendarLoaded = false
      this.selectedDatesList = []

      this.diasVacacionesPasado = this.diasVacacionesPasadoTotal
      this.diasVacacionesPresente = this.diasVacacionesPresenteTotal
      this.diasVacacionesSobreEsfuerzo = this.diasVacacionesSobreEsfuerzoTotal
    },
    getAdminUser(){
      proyectoService.getAdminUser().then((response) => {
        this.empleadoAdmin = response.data
        this.empleadoAdmin = this.empleadoAdmin !== '';
      })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    saveEmpleadoSelector(empleados){
      this.selectedEmpleados = empleados[0]
      if (typeof empleados[0].idCiaEmpleado !== "undefined") {
        this.selectedId = (empleados[0].idCiaEmpleado.toString() + ' - ' + empleados[0].nombre + ' ' + empleados[0].primerApellido + ' ' + empleados[0].segundoApellido)
        this.idCiaEmpleado = empleados[0].idCiaEmpleado
        this.fetchVacationRequests(empleados[0].idCiaEmpleado)
        this.fetchUserVacationData(empleados[0].idCiaEmpleado)
        this.fetchVacationCalendar(empleados[0].idCiaEmpleado)
      }
    },

    saveVacationRequests(idCiaEmpleado){
      if(this.selectedDatesList.length === 0) return
      this.dialogLoadSpinner = true
      this.message = 'Procesando solicitud de vacaciones'
      vacacionesService.saveVacationRequests(this.selectedDatesList, idCiaEmpleado)
          .then(() => {
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
            this.selectedDatesList = []
            this.fetchVacationRequests(idCiaEmpleado)
            this.fetchUserVacationData(idCiaEmpleado)
            this.fetchVacationCalendar(idCiaEmpleado)
            this.isCalendarLoaded = false
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            this.selectedDatesList = []
            this.fetchVacationRequests(idCiaEmpleado)
            this.fetchUserVacationData(idCiaEmpleado)
            this.fetchVacationCalendar(idCiaEmpleado)
            this.isCalendarLoaded = false
            this.dialogLoadSpinner = false
          })
    },
    cancelVacationRequest(idSolicitudVacaciones, idCiaEmpleado){
      this.dialogLoadSpinner = true
      this.message = 'Procesando cancelación de vacaciones'
      vacacionesService.cancelVacationRequest(idSolicitudVacaciones, idCiaEmpleado)
          .then(() => {
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'))
            this.fetchVacationRequests(idCiaEmpleado)
            this.fetchUserVacationData(idCiaEmpleado)
            this.fetchVacationCalendar(idCiaEmpleado)
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            this.fetchVacationRequests(idCiaEmpleado)
            this.fetchUserVacationData(idCiaEmpleado)
            this.fetchVacationCalendar(idCiaEmpleado)
            this.dialogLoadSpinner = false
          })
    },
    cancelVacationRequestDialog (item) {
      mostrarSolicitudConfirmarOperacion('question',this.$t('tCancelRequest'),this.$t('lCancelRequest'),
          this.$t('bCancel'),this.$t('bAccept')).then((result) => {
        if (result.isConfirmed) {
          this.cancelVacationRequest(item.solicitudesVacaciones.idSolicitudVacaciones, this.idCiaEmpleado)
        } else if (result.isDismissed) {
          this.closeDelete()
        }
      })
    },
    loadVacationCalendar(){
      this.isCalendarLoaded = false
      this.selectedDatesList = []
      this.dataSourceCalendar = []

      this.vacationRequestsList.forEach(vacationRequest => {
        this.dataSourceCalendar = this.dataSourceCalendar.concat(
            vacationRequest.periodosVacaciones.map(periodo => {
              return {
                startDate: new Date(periodo.fechaInicio),
                endDate: new Date(periodo.fechaFin),
                name: vacationRequest.solicitudesVacaciones.estadoVacaciones.estado
              }
            }))
      })

      this.dataSourceCalendar = this.dataSourceCalendar.concat( this.calendarItemsList.map(calendarItem => {
        return {
          startDate: new Date(calendarItem.key),
          endDate: new Date(calendarItem.key),
          name: calendarItem.value
        }})
      )
      this.isCalendarLoaded = true
    },

    fetchVacationRequests (idCiaEmpleado) {
      vacacionesService.getVacationRequest(idCiaEmpleado)
          .then((response) => {
            this.vacationRequestsList = response.data
            this.isVacationRequestListLoaded = true
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    fetchUserVacationData(idCiaEmpleado) {
        empleadosService.getEmployeesByIdCia(idCiaEmpleado)
            .then((response) => {
              this.diasVacacionesPasado = response.data.diasVacacionesPasado
              this.diasVacacionesPresente = response.data.diasVacacionesPresente
              this.diasVacacionesSobreEsfuerzo = response.data.diasSobreesfuerzo
              this.diasVacacionesTotal = response.data.diasVacacionesTotal
              this.diasVacacionesPasadoTotal = response.data.diasVacacionesPasado
              this.diasVacacionesPresenteTotal = response.data.diasVacacionesPresente
              this.diasVacacionesSobreEsfuerzoTotal = response.data.diasSobreesfuerzo
              this.diasVacacionesPasadoCaducan = !response.data.vacacionesPasadoNoCaducan

              this.infoDias = {
                diasVacacionesPasado : this.diasVacacionesPasado,
                diasVacacionesPresente : this.diasVacacionesPresente,
                diasVacacionesSobreEsfuerzo : this.diasVacacionesSobreEsfuerzo,
                diasVacacionesTotal : this.diasVacacionesTotal,
                diasVacacionesPasadoTotal : this.diasVacacionesPasadoTotal,
                diasVacacionesPresenteTotal : this.diasVacacionesPresenteTotal,
                diasVacacionesSobreEsfuerzoTotal : this.diasVacacionesSobreEsfuerzoTotal,
                diasVacacionesPasadoCaducan : this.diasVacacionesPasadoCaducan,
              }

              if(this.diasVacacionesPasado + this.diasVacacionesPresente + this.diasVacacionesSobreEsfuerzo > this.diasVacacionesTotal ||
                  this.diasVacacionesPasado < 0 || this.diasVacacionesPresente < 0 || this.diasVacacionesSobreEsfuerzo<0 || this.diasVacacionesTotal < 0 ){
                gestionarAvisos('warning', this.$t('tOkAlert'), this.$t('lInconsistentVacationDays'))
              }
            })
            .catch((error) => {
              gestionarErrores(error,'error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
    },

    fetchVacationCalendar (idCiaEmpleado) {
      vacacionesService.getVacationCalendar(new Date().getFullYear(), idCiaEmpleado)
          .then((response) => {
            this.calendarItemsList = response.data
            this.fechaCaducidad = new Date(this.calendarItemsList.find(calendarItem => calendarItem.value === DIA_CADUCIDAD).key)
            this.fechaCaducidad.setHours(0)

            if(this.fechaCaducidad.getTime() < new Date().getTime()){
              vacacionesService.getVacationCalendar(new Date().getFullYear() + 1 , idCiaEmpleado)
                  .then((response) => {
                    this.fechaCaducidad = new Date( response.data.find(calendarItem => calendarItem.value === DIA_CADUCIDAD).key)
                    this.fechaCaducidad.setHours(0)
                  })
            }
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })

      vacacionesService.getVacationCalendar(/*this.currentYear == null ? new Date().getFullYear() : this.currentYear*/new Date().getFullYear() -1 , idCiaEmpleado)
          .then((response) => {
            let datesInfo = response.data
            datesInfo.forEach(element => this.globalCalendarItemsList.push(element))
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })

      vacacionesService.getVacationCalendar(/*this.currentYear == null ? new Date().getFullYear() : this.currentYear*/new Date().getFullYear()  + 1 , idCiaEmpleado)
          .then((response) => {

            let datesInfo = response.data
            datesInfo.forEach(element => this.globalCalendarItemsList.push(element))

          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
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

    isFirstDaySelectedPast(daySelected){
      let today = new Date()

      globalThis.isDaySelectedPast = daySelected <= today;

    },

    customDayRenderer: function(element,  date){
      let today = new Date()
      let isWeekend = date.getDay() === 0 || date.getDay() === 6
      let workdayDaysBetweenToday = this.calculateWorkdaysBetweenDates(date, today)

      let eventsList = this.dataSourceCalendar.filter(item =>
          new Date(item.startDate).setHours(0) <= new Date(date).setHours(0)
          && new Date(date).setHours(0) <= new Date(item.endDate).setHours(0))

      for(let i=0; i<eventsList.length; i++){
        let dataSourceItem = eventsList[i]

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
        element.className = "red--text"
      }

      if(workdayDaysBetweenToday > 10){
        element.parentElement.className = "day disabled"
      }

      if (globalThis.isDaySelectedPast){
        if (date > today){
          element.parentElement.className = "day disabled"
        }
      }

      if (globalThis.isDaySelectedPast === false){
        if (date <= today){
          element.parentElement.className = "day disabled"
        }
      }
    },
    customDayRendererLight: function(element,  date){
      let today = new Date()
      let isWeekend = date.getDay() === 0 || date.getDay() === 6
      let intensiveWorkingDay = date.getMonth() === 6 || date.getMonth() === 7
      let workdayDaysBetweenToday = this.calculateWorkdaysBetweenDates(date, today)

      let eventsList = this.dataSourceCalendar.filter(item =>
          new Date(item.startDate).setHours(0) <= new Date(date).setHours(0)
          && new Date(date).setHours(0) <= new Date(item.endDate).setHours(0))

      element.style.color = '#000000';

      if(intensiveWorkingDay){
        element.parentElement.style.backgroundColor= '#F3F7FB'
      }

      for(let i=0; i<eventsList.length; i++){
        let dataSourceItem = eventsList[i]

        if(dataSourceItem.name === ESTADO_PENDIENTE){
          element.parentElement.style.backgroundColor = 'rgb(255, 241, 118, 0.1)'
          element.style.color = '#FAE743'
          element.parentElement.className = "day disabled"
        }
        if(dataSourceItem.name === ESTADO_DISFRUTADA || dataSourceItem.name === ESTADO_VALIDADA
            || dataSourceItem.name === ESTADO_DISFRUTADA_PENDIENTE){
          element.parentElement.style.backgroundColor = 'rgb(5, 148, 79, 0.1)'
          element.style.color = '#05944F';
          element.parentElement.className = "day disabled"
        }
        if(dataSourceItem.name === DIA_FESTIVO){
          element.parentElement.style.backgroundColor = 'rgb(245, 32, 124, 0.1)';
          element.style.color = '#F5207C';
          element.parentElement.className = "day disabled"
        }
        if(dataSourceItem.name === DIA_FUTURE) {
          element.parentElement.style.backgroundColor = 'rgb(2, 111, 193,0.12)';
          element.style.color = '#026fc1';
          element.parentElement.className = "day disabled"
        }
        if(dataSourceItem.name === DIA_CADUCIDAD){
          element.parentElement.style.backgroundColor = '#909090'
          element.parentElement.style.color = '#000000'
        }
        if(dataSourceItem.name === DIA_SELECCIONADO){
          element.style.backgroundColor = '#9E9E9E';
        }
      }



      if(isWeekend){
        //element.style.color = 'red'
        element.style.backgroundColor='rgb(196, 196, 196, 0.1)'
      }

      if(workdayDaysBetweenToday > 10){
        element.parentElement.className = "day disabled"
      }

      if (globalThis.isDaySelectedPast){
        if (date > today){
          element.parentElement.className = "day disabled"
        }
      }

      if (globalThis.isDaySelectedPast === false){
        if (date <= today){
          element.parentElement.className = "day disabled"
        }
      }
    },
    customDayRendererDark: function(element,  date){
      let today = new Date()
      let isWeekend = date.getDay() === 0 || date.getDay() === 6
      let intensiveWorkingDay = date.getMonth() === 6 || date.getMonth() === 7
      let workdayDaysBetweenToday = this.calculateWorkdaysBetweenDates(date, today)

      let eventsList = this.dataSourceCalendar.filter(item =>
          new Date(item.startDate).setHours(0) <= new Date(date).setHours(0)
          && new Date(date).setHours(0) <= new Date(item.endDate).setHours(0))

      element.style.color = '#ffffff';

      if(intensiveWorkingDay){
        element.style.backgroundColor= '#123142'
      }


      for(let i=0; i<eventsList.length; i++){
        let dataSourceItem = eventsList[i]

        if(dataSourceItem.name === ESTADO_PENDIENTE){
          element.parentElement.style.backgroundColor = 'rgb(255, 241, 118, 0.1)'
          element.style.color = '#FAE743'
          element.parentElement.className = "day disabled"
        }
        if(dataSourceItem.name === ESTADO_DISFRUTADA || dataSourceItem.name === ESTADO_VALIDADA
            || dataSourceItem.name === ESTADO_DISFRUTADA_PENDIENTE){
          element.parentElement.style.backgroundColor = 'rgb(5, 148, 79, 0.4)'
          element.style.color = '#97C04C';
          element.parentElement.className = "day disabled"
        }
        if(dataSourceItem.name === DIA_FESTIVO){
          element.parentElement.style.backgroundColor = 'rgb(245, 32, 124, 0.4)';
          element.style.color = 'rgb(245, 32, 124)'
          element.parentElement.className = "day disabled"
        }
        if(dataSourceItem.name === DIA_FUTURE) {
          element.parentElement.style.backgroundColor = 'rgb(2, 140, 245, 0.4)';
          element.style.color = '#C2E5FF';
          element.parentElement.className = "day disabled"
        }
        if(dataSourceItem.name === DIA_CADUCIDAD){
          element.parentElement.style.backgroundColor = '#909090'
          element.parentElement.style.color = '#000000'
        }
        if(dataSourceItem.name === DIA_SELECCIONADO){
          element.parentElement.style.backgroundColor = '#9E9E9E';
        }
      }


      if(isWeekend){
        //element.style.color = 'red'
        element.style.backgroundColor= '#0A1A26'
      }

      if(workdayDaysBetweenToday > 10){
        element.parentElement.className = "day disabled"
      }

      if (globalThis.isDaySelectedPast){
        if (date > today){
          element.parentElement.className = "day disabled"
        }
      }

      if (globalThis.isDaySelectedPast === false){
        if (date <= today){
          element.parentElement.className = "day disabled"
        }
      }
    },
    statusColorRenderer: function (status){
      switch (status.estado){
        case ESTADO_CANCELADA: return this.estadosVacaciones.cancelada.color
        case ESTADO_VALIDADA: return this.estadosVacaciones.validada.color
        case ESTADO_DISFRUTADA: return this.estadosVacaciones.disfrutada.color
        case ESTADO_RECHAZADA: return this.estadosVacaciones.rechazadaPL.color
        case ESTADO_PENDIENTE: return this.estadosVacaciones.pendientePL.color
        case ESTADO_DISFRUTADA_PENDIENTE: return this.estadosVacaciones.disfrutadaPendiente.color
      }
    },
  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
    infoHolidays(){
      return {
        vacacionesPasado: this.diasVacacionesPasado ,
        vacacionesPresente: this.diasVacacionesPresente,
        vacacionesSobreesfuerzo: this.diasVacacionesSobreEsfuerzo ,
        vacacionesTotal: this.diasVacacionesTotal ,
        vacacionesPasadoTotal: this.diasVacacionesPasadoTotal ,
        vacacionesPresenteTotal: this.diasVacacionesPresenteTotal ,
        vacacionesSobreesfuerzoTotal: this.diasVacacionesSobreEsfuerzoTotal ,
        vacacionesPasadoCaducan: this.diasVacacionesPasadoCaducan ,
      }
    },

  },
  created () {
    this.getAdminUser()
  },

}
</script>
<style>
.calendar table.month td.disabled, .calendar table.month td.disabled:hover {
  color: inherit;
}
</style>