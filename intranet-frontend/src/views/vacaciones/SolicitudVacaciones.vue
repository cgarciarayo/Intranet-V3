<template>
  <div>
    <LoadSpinner :dialogLoadSpinner.sync="dialogLoadSpinner" :message.sync="message"
      :progressColor.sync="progressColor" />

    <dialog-avisos ref="modalDialog" :string="stringAviso" :title="titleAviso" :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon">
    </dialog-avisos>

    <cabecera-solicitud-vacaciones class="my-10" :info-vacaciones="infoHolidays ? infoHolidays : ''"
      :add-request-function="!isCalendarLoaded ? loadVacationCalendar : null" :page-title="pageTitle"
      :fecha-caducidad="this.fechaCaducidad" :flag-show-button="showButton"></cabecera-solicitud-vacaciones>
    <componente-tabla ref="componenteTabla" class="mb-8" :flag-search-by-state="true"
      :flag-historial-solicitudes-vacaciones="true" :elements="vacationRequestsList" :headers="headers"
      :searchFunction="searchVacations" :itemsEstadoVacaciones="estadosArray" :call-delete="cancelVacationRequestDialog"
      :flag-title="true" :card-title="this.$t('lRecordHolidays')" :flag-historial-vacaciones="true">
    </componente-tabla>
    <v-row ref="rowCalendar">
      <v-col cols="12">
        <CalendarioSolicitudVacaciones :key="calendarKey" :user="user" :id="!isDark ? 'calendarLight' : 'calendarDark'"
          @dataFromCalendar="updateParentWidthChildrenData" v-show="isCalendarLoaded"
          :custom-day-render="themeRendererFuntion" :data-source-calendar="this.dataSourceCalendar" :info-days="infoDias"
          :fecha-caducidad="this.fechaCaducidad" :id-cia-empleado="this.idCiaEmpleado" :year-margin="obtenerMaxDate()"
          :flag-solicitud-vacaciones="true" :calendar-items-list="calendarItemsList">
        </CalendarioSolicitudVacaciones>
      </v-col>
    </v-row>

  </div>
</template>


<script>

import { vacacionesService } from '@/services/vacaciones/vacaciones.service'
import { empleadosService } from '@/services/mantenimiento/empleados.service'
import LoadSpinner from "@/components/LoadSpinner";
import DialogAvisos from "@/components/Avisos/Dialog";
import cabeceraSolicitudVacaciones from '../../components/Vacaciones/CabeceraSolicitudVacaciones.vue';
import ComponenteTabla from "@/components/ComponenteTabla";
import CalendarioSolicitudVacaciones from "@/components/Vacaciones/CalendarioSolicitudVacaciones";
import { calendarioService } from "@/services/mantenimiento/calendario.service";

/* Constantes de calendario */
const DIA_CADUCIDAD = "Caducidad"
const DIA_FUTURE = "Dia Future"
const DIA_FESTIVO = "Dia Festivo"
const DIA_SELECCIONADO = "Seleccionado"

/* Constantes comunes */
/*const PAST = "Pasado"
const PRESENT = "Presnte"
const DAY_SELECTED = "Seleccionado"*/

const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_PENDIENTE_PL = "Pendiente PL"
const ESTADO_PENDIENTE_MANAGER = "Pendiente Manager"
const ESTADO_PENDIENTE_RRHH = "Pendiente RRHH"
const ESTADO_RECHAZADA_PL = "Rechazada PL"
const ESTADO_RECHAZADA_MANAGER = "Rechazada Manager"
const ESTADO_RECHAZADA_RRHH = "Rechazada RRHH"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"
const ESTADO_DISFRUTADA = "Disfrutada"
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente"
const JORNADA_ESPECIAL = "Jornada Especial"


export default {
  name: 'solicitudVacaciones',
  components: {
    //Calendar,
    LoadSpinner,
    cabeceraSolicitudVacaciones,
    ComponenteTabla,
    CalendarioSolicitudVacaciones,
    DialogAvisos
  },
  data() {
    return {
      calendarKey: 0,
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      comprobarDatos: [],
      empleado: [],
      buttonYesOrNo: false,
      selectEstadoVacaciones: '',
      showButton: true,
      dialogLoadSpinner: false,
      selectedId: [],
      selectedEmpleados: [],
      empleadoAdmin: false,
      idCiaEmpleado: -1,
      message: null,
      progressColor: 'blue',
      isCalendarLoaded: false,
      avisoNotificacion: false,
      isVacationRequestListLoaded: false,
      vacationRequestsList: [],
      dataTable: [],
      calendarItemsList: [],
      selectedDatesList: [],
      dataSourceCalendar: [],
      globalCalendarItemsList: [],
      fechaCaducidad: null,
      diasVacacionesPasado: -1,
      diasVacacionesPasadoTotal: -1,
      diasVacacionesPasadoCaducan: true,
      diasVacacionesPresente: -1,
      diasVacacionesPresenteTotal: -1,
      diasVacacionesFuturo: -1,
      diasVacacionesFuturoTotal: -1,
      diasVacacionesSobreEsfuerzo: -1,
      diasVacacionesSobreEsfuerzoTotal: -1,
      diasVacacionesTotal: -1,
      infoDias: {},
      currentYear: null,
      search: '',
      selectEstado: "",
      // Array de estados
      estadosArray: [
        ESTADO_CANCELADA, ESTADO_DISFRUTADA, ESTADO_DISFRUTADA_PENDIENTE, ESTADO_PENDIENTE_MANAGER, ESTADO_PENDIENTE_PL, ESTADO_PENDIENTE_RRHH, ESTADO_RECHAZADA_MANAGER, ESTADO_RECHAZADA_PL, ESTADO_RECHAZADA_RRHH, ESTADO_VALIDADA
      ],
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      headers: [
        {
          text: this.$t('lJoiningDateVacationRequest'),
          value: 'solicitudesVacaciones.fechaAlta',
          width: '20%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lNumPeriod'),
          value: 'periodosVacaciones',
          align: 'left',
          width: '20%',
          class: "headerTableColor"
        },
        { text: this.$t('lNumDaysHolidays'), value: 'diasTotalesPeriodo', width: '10%', class: "headerTableColor" },
        {
          text: this.$t('lState'),
          value: 'solicitudesVacaciones.estadoVacaciones',
          width: '15%',
          class: "headerTableColor"
        },
        { text: this.$t('lActions'), value: 'actions', filterable: false, width: '5%', class: "headerTableColor" },
      ],
      user: {}
    }
  },
  methods: {
    
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      !this.buttonYesOrNo ?
        this.$refs.modalDialog.popUp() : ''
    },

    //Metodos de este script
    updateParentWidthChildrenData(v1, v2) {
      this.showButton = true
      this.isCalendarLoaded = v1
      this.selectedDatesList = v2
      this.fetchVacationRequests(this.idCiaEmpleado)
      this.fetchUserVacationData(this.idCiaEmpleado)
      this.fetchVacationCalendar(this.idCiaEmpleado)
    },
    searchVacations() {
      // Activamos el LoadSpinner
      this.message = this.$t('lPerformingSearch')
      this.getDatosFromCabecera()

      const estados = {
        "Pendiente PL": 10,
        "Pendiente Manager": 11,
        "Pendiente RRHH": 12,
        "Rechazada PL": 13,
        "Rechazada Manager": 14,
        "Rechazada RRHH": 15,
        "Validada": 16,
        "Cancelada": 17,
        "Disfrutada": 18,
        "Disfrutada/Pendiente": 19
      };

      this.idEstadoVacaciones = estados[this.selectEstado] || null;

      if (typeof this.selectEstado === "undefined") this.selectEstado = "";

      this.dialogLoadSpinner = true;

      const handleResponse = (response) => {
        this.vacationRequestsList = response.data;
        this.isVacationRequestListLoaded = true;
        this.dialogLoadSpinner = false;
      };

      const handleError = (error) => {
        this.gestionAvisos('error', this.$t('tErrorAlert'),
          this.$t('e' + error.response.headers["errorKey"]), false, false);
        this.dialogLoadSpinner = false;
      };

      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      if (this.idEstadoVacaciones !== null) {
        vacacionesService.getVacationRequestEstado(this.idCiaEmpleado, this.idEstadoVacaciones,userLogged)
          .then(handleResponse)
          .catch(handleError);
      } else {
        vacacionesService.getVacationRequest(this.idCiaEmpleado,userLogged)
          .then(handleResponse)
          .catch(handleError);
      }
    },
    obtenerMaxDate() {
      let idCiaEmpleadoLogged=JSON.parse(this.$store.getters.user).idCiaEmpleado;
      empleadosService.getEmployeesByIdCia(this.idCiaEmpleado,idCiaEmpleadoLogged)
        .then((response) => {
          this.empleado = response.data
          calendarioService.getWorkdayHoursByIdOfficeAndYear(this.empleado.idOficina, new Date().getFullYear() + 1)
            .then((responseCalendario) => {
              this.comprobarDatos = responseCalendario.data
            })
          if (this.comprobarDatos.length != 0) {
            return 1
          } else {
            return 0
          }
        })

    },
    
    clickDay(event) {
      let date = new Date(event.date)
      let isDateSelected = this.selectedDatesList.find(item => item.setHours(0) === date.setHours(0)) !== undefined
      let dataSourceItem = {
        startDate: date,
        endDate: date,
        name: DIA_SELECCIONADO
      }


      // Solo se guardan los dias si se han actualizado los contadores correctamente
      if (this.updateCounters(date, !isDateSelected)) {
        if (!isDateSelected) {              // Operacion de SELECCION
          this.selectedDatesList.push(date)
          this.dataSourceCalendar.push(dataSourceItem)
        } else {                             // Operacion de DESELECCION
          this.selectedDatesList.splice(this.selectedDatesList.findIndex(item =>
            item.setHours(0) === date.setHours(0)),
            1)
          this.dataSourceCalendar.splice(this.dataSourceCalendar.findIndex(item =>
            item.name === DIA_SELECCIONADO && item.startDate.setHours(0) === date.setHours(0)),
            1)
        }
      }
      /* Compruebo si el primer días seleccionado es a pasado o a futuro para impedir que se seleccionen días a pasado y a futuro en la misma solicitud */
      if (this.selectedDatesList.length === 1) {
        this.isFirstDaySelectedPast(date)
      }

      else {
        globalThis.isDaySelectedPast = undefined
      }

    },
    //Metodo para mostrar aviso de cancelacion de solicitud de vacaciones
    cancelVacationRequestDialog(item) {
      this.gestionAvisos('question', this.$t('tCancelRequest'), this.$t('lCancelRequest'), true, true)
      this.$refs.modalDialog.popUpPromise()
        .then((result) => {
          if (result.isConfirmed) {
            this.cancelVacationRequest(item.solicitudesVacaciones.idSolicitudVacaciones, this.idCiaEmpleado)
          } else if (result.isDismissed) {
            this.closeDelete()
          }
        })
    },
    //Metodo que cancela las vacaciones
    cancelVacationRequest(idSolicitudVacaciones, idCiaEmpleado) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.dialogLoadSpinner = true
      this.message = 'Procesando cancelación de vacaciones'
      vacacionesService.cancelVacationRequest(idSolicitudVacaciones, idCiaEmpleado,userLogged)
        .then(() => {
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'), false, false)
          this.fetchVacationRequests(idCiaEmpleado)
          this.fetchUserVacationData(idCiaEmpleado)
          this.fetchVacationCalendar(idCiaEmpleado)
          this.dialogLoadSpinner = false
        })
        .catch((error) => {
          if(error.response.data.errorKey == '1215' && error.response.data.message == 'Unauthorized cancellation of vacation period'){
            this.gestionAvisos('error', this.$t('e1215'), this.$t('lCancelVacationRequest'), false, false);
          } else{
            this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false);
          }
          this.fetchVacationRequests(idCiaEmpleado)
          this.fetchUserVacationData(idCiaEmpleado)
          this.fetchVacationCalendar(idCiaEmpleado)
          this.dialogLoadSpinner = false
        })
    },
    loadVacationCalendar() {
      this.showButton = false
      this.isCalendarLoaded = false
      this.selectedDatesList = []
      this.dataSourceCalendar = []

      //document.body.scrollIntoView({ behavior: 'smooth', inline: 'end', block: 'end' });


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

      this.dataSourceCalendar = this.dataSourceCalendar.concat(this.globalCalendarItemsList.map(calendarItem => {
        return {
          startDate: new Date(calendarItem.first),
          endDate: new Date(calendarItem.first),
          name: calendarItem.second
        }
      })
      )


      this.isCalendarLoaded = true
      let options = { duration: 2000 }
      if (this.$refs.componenteTabla.historial) {
        this.$vuetify.goTo(1200, options)
      }
      else {
        this.$vuetify.goTo(450, options)
      }


    },
    updateVacationCalendar() {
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

      this.dataSourceCalendar = this.dataSourceCalendar.concat(this.calendarItemsList.map(calendarItem => {
        return {
          startDate: new Date(calendarItem.first),
          endDate: new Date(calendarItem.first),
          name: calendarItem.second
        }
      })
      )
    },
    calculateWorkdaysBetweenDates(startDate, endDate) {
      let specialDaysInRange = this.dataSourceCalendar.filter(item => (item.name === DIA_FUTURE || item.name === DIA_FESTIVO)
        && (startDate.setHours(0) <= item.endDate.setHours(0) && endDate.setHours(0) >= item.startDate.setHours(0))).length
      let daysBetweenDateAndToday = Math.round((endDate.setHours(0) - startDate.setHours(0)) / (1000 * 60 * 60 * 24)) + 1
      let weekendDays = 0

      let datePointer = new Date(startDate)
      while (datePointer.setHours(0) <= endDate.setHours(0)) {
        if (datePointer.getDay() === 0 || datePointer.getDay() === 6) {
          weekendDays++
        }
        datePointer.setDate(datePointer.getDate() + 1)
      }
      return daysBetweenDateAndToday - (specialDaysInRange + weekendDays)
    },

    customDayRendererLight: function (element, date) {
      let today = new Date()
      let isWeekend = date.getDay() === 0 || date.getDay() === 6
      //let intensiveWorkingDay = date.getMonth() === 6 || date.getMonth() === 7
      let workdayDaysBetweenToday = this.calculateWorkdaysBetweenDates(date, today)

      let eventsList = this.dataSourceCalendar.filter(item =>
        new Date(item.startDate).setHours(0) <= new Date(date).setHours(0)
        && new Date(date).setHours(0) <= new Date(item.endDate).setHours(0))

      element.style.color = '#000000';

      eventsList.forEach(item => {
        if (item.name === "Jornada Especial") {
          element.parentElement.style.backgroundColor = '#F3F7FB'
        }
      });

      /**************
      Comportamiento para intensiveWorkingDay comentado, ya que todas 
      las jornadas especiales se tratan en el for que recorre eventsList

      if (intensiveWorkingDay) {
        element.parentElement.style.backgroundColor = '#F3F7FB'
      }
      ***************/
      

      for (let i = 0; i < eventsList.length; i++) {
        let dataSourceItem = eventsList[i]

        if (dataSourceItem.name === JORNADA_ESPECIAL) {
          element.parentElement.style.backgroundColor = '#F3F7FB'
        }

        if (dataSourceItem.name === ESTADO_PENDIENTE) {
          element.parentElement.style.backgroundColor = 'rgb(255, 241, 118, 0.1)'
          element.style.color = '#FAE743'
          element.className = 'bold'
          element.parentElement.className = "day disabled"
        }
        if (dataSourceItem.name === ESTADO_DISFRUTADA || dataSourceItem.name === ESTADO_VALIDADA
          || dataSourceItem.name === ESTADO_DISFRUTADA_PENDIENTE) {
          element.parentElement.style.backgroundColor = 'rgb(5, 148, 79, 0.1)'
          element.style.color = '#05944F';
          element.className = 'bold'
          element.parentElement.className = "day disabled"
        }
        if (dataSourceItem.name === DIA_FESTIVO) {
          element.parentElement.style.backgroundColor = 'rgb(245, 32, 124, 0.1)';
          element.style.color = '#F5207C';
          element.className = 'bold'
          element.parentElement.className = "day disabled"
        }
        if (dataSourceItem.name === DIA_FUTURE) {
          element.parentElement.style.backgroundColor = 'rgb(2, 111, 193,0.12)';
          element.style.color = '#026fc1';
          element.className = 'bold'
          element.parentElement.className = "day disabled"
        }
        if (dataSourceItem.name === DIA_CADUCIDAD) {
          element.parentElement.style.backgroundColor = '#909090'
          //element.style.color = '#FFFFFF'
          //element.className = 'bold'
        }
        if (dataSourceItem.name === DIA_SELECCIONADO) {

          //Se ha modificado el color cada vez que se selecciona un día en el calendario.

          element.parentElement.style.backgroundColor = '#C4C4C4';
          element.parentElement.style.borderRadius = '5px'
          element.style.color = '#000000';
        }
      }


      if (isWeekend) {
        element.style.backgroundColor = '#F9F9F9'
        element.parentElement.className = 'day disabled'
      }

      if (workdayDaysBetweenToday > 10) {
        element.parentElement.className = "day disabled"
      }

      if (globalThis.isDaySelectedPast) {
        if (date > today) {
          element.parentElement.className = "day disabled"
        }
      }

      if (globalThis.isDaySelectedPast === false) {
        if (date <= today) {
          element.parentElement.className = "day disabled"
        }
      }
    },
    customDayRendererDark: function (element, date) {
      let today = new Date()
      let isWeekend = date.getDay() === 0 || date.getDay() === 6
      //let intensiveWorkingDay = date.getMonth() === 6 || date.getMonth() === 7
      let workdayDaysBetweenToday = this.calculateWorkdaysBetweenDates(date, today)

      let eventsList = this.dataSourceCalendar.filter(item =>
        new Date(item.startDate).setHours(0) <= new Date(date).setHours(0)
        && new Date(date).setHours(0) <= new Date(item.endDate).setHours(0))

      element.style.color = '#ffffff';


      /*eventsList.forEach(item => {
        if (item.name === "Jornada Especial") {
          element.parentElement.style.backgroundColor = '#123142'
        }
      });*/
      
      /**************
      Comportamiento para intensiveWorkingDay comentado, ya que todas 
      las jornadas especiales se tratan en el for que recorre eventsList

      if (intensiveWorkingDay) {
        element.parentElement.style.backgroundColor = '#123142'
      }
      ***************/


      for (let i = 0; i < eventsList.length; i++) {
        let dataSourceItem = eventsList[i]

        if (dataSourceItem.name === JORNADA_ESPECIAL) {
          element.parentElement.style.backgroundColor = '#123142'
        }

        if (dataSourceItem.name === ESTADO_PENDIENTE) {
          element.parentElement.style.backgroundColor = 'rgb(255, 241, 118, 0.1)'
          element.style.color = '#FAE743'
          element.className = 'bold'
          element.parentElement.className = "day disabled"
        }
        if (dataSourceItem.name === ESTADO_DISFRUTADA || dataSourceItem.name === ESTADO_VALIDADA
          || dataSourceItem.name === ESTADO_DISFRUTADA_PENDIENTE) {

          element.parentElement.style.backgroundColor = 'rgb(5, 148, 79, 0.4)'
          element.style.color = '#97C04C';
          element.className = 'bold'
          element.parentElement.className = "day disabled"
        }
        if (dataSourceItem.name === DIA_FESTIVO) {
          element.parentElement.style.backgroundColor = 'rgb(245, 32, 124, 0.4)';
          element.style.color = '#F5207C';
          element.className = 'bold'
          element.parentElement.className = "day disabled"
        }
        if (dataSourceItem.name === DIA_FUTURE) {
          element.parentElement.style.backgroundColor = 'rgb(2, 140, 245, 0.4)';
          element.style.color = '#C2E5FF';
          element.className = 'bold'
          element.parentElement.className = "day disabled"
        }
        if (dataSourceItem.name === DIA_CADUCIDAD) {
          element.parentElement.style.backgroundColor = '#909090'
          //element.style.color = '#FFFFFF'
          //element.className = 'semibold'
        }
        if (dataSourceItem.name === DIA_SELECCIONADO) {

          //Se ha modificado el color cada vez que se selecciona un día en el calendario.

          element.parentElement.style.backgroundColor = '#F0F0F0';
          element.parentElement.style.borderRadius = '5px'       
          element.style.color = '#026fc1';
        }
      }


      if (isWeekend) {
        //element.style.color = 'red'
        element.style.backgroundColor = '#0A1A26'
      }

      if (workdayDaysBetweenToday > 10) {
        element.parentElement.className = "day disabled"
      }

      if (globalThis.isDaySelectedPast) {
        if (date > today) {
          element.parentElement.className = "day disabled"
        }
      }

      if (globalThis.isDaySelectedPast === false) {
        if (date <= today) {
          element.parentElement.className = "day disabled"
        }
      }
    },
    calculateDays() {
      this.dataTable = []

      for (let i = 0; i < this.vacationRequestsList.length; i++) {
        let diasPeriodo = 0
        let object = this.vacationRequestsList[i]
        for (let j = 0; j < this.vacationRequestsList[i].periodosVacaciones.length; j++) {
          let fechaInicio = new Date(this.vacationRequestsList[i].periodosVacaciones[j].fechaInicio)
          let fechaFin = new Date(this.vacationRequestsList[i].periodosVacaciones[j].fechaFin)
          let diferenciaTiempo = fechaFin - fechaInicio
          let diferenciaDias = diferenciaTiempo / (1000 * 60 * 60 * 24) + 1
          diasPeriodo += diferenciaDias
        }
        object['diasTotalesPeriodo'] = diasPeriodo
        this.dataTable.push(object)
      }
    },
    getAdminUser() {
      this.empleadoAdmin = JSON.parse(this.$store.getters.user).roles.filter(role => role.nombre === "ROLE_ADMIN").length > 0 ? true : null
    },
    cancelCalendarSelection() {
      this.isCalendarLoaded = false
      this.selectedDatesList = []

      this.diasVacacionesPasado = this.diasVacacionesPasadoTotal
      this.diasVacacionesPresente = this.diasVacacionesPresenteTotal
      this.diasVacacionesFuturo = this.diasVacacionesFuturoTotal
      this.diasVacacionesSobreEsfuerzo = this.diasVacacionesSobreEsfuerzoTotal
    },
    getUserIdCia() {
      this.idCiaEmpleado = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.user = JSON.parse(this.$store.getters.user)
    },
    fetchVacationRequests(idCiaEmpleado) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      vacacionesService.getVacationRequest(idCiaEmpleado,userLogged)
        .then((response) => {
          this.vacationRequestsList = response.data
            .sort((a, b) => new Date(b.solicitudesVacaciones.fechaAlta) - new Date(a.solicitudesVacaciones.fechaAlta));
          this.calculateDays()
          this.isVacationRequestListLoaded = true
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    fetchUserVacationData(idCiaEmpleado) {
      let idCiaEmpleadoLogged=JSON.parse(this.$store.getters.user).idCiaEmpleado;
      empleadosService.getEmployeesByIdCia(idCiaEmpleado,idCiaEmpleadoLogged)
        .then((response) => {
          this.diasVacacionesPasado = response.data.diasVacacionesPasado
          this.diasVacacionesPresente = response.data.diasVacacionesPresente
          this.diasVacacionesFuturo = response.data.diasVacacionesFuturo
          this.diasVacacionesSobreEsfuerzo = response.data.diasSobreesfuerzo
          this.diasVacacionesTotal = response.data.diasVacacionesTotal
          this.diasVacacionesPasadoTotal = response.data.diasVacacionesPasado
          this.diasVacacionesPresenteTotal = response.data.diasVacacionesPresente
          this.diasVacacionesFuturoTotal = response.data.diasVacacionesFuturo
          this.diasVacacionesSobreEsfuerzoTotal = response.data.diasSobreesfuerzo
          this.diasVacacionesPasadoCaducan = !response.data.vacacionesPasadoNoCaducan

          this.infoDias = {
            diasVacacionesPasado: this.diasVacacionesPasado,
            diasVacacionesPresente: this.diasVacacionesPresente,
            diasVacacionesFuturo: this.diasVacacionesFuturo,
            diasVacacionesSobreEsfuerzo: this.diasVacacionesSobreEsfuerzo,
            diasVacacionesTotal: this.diasVacacionesTotal,
            diasVacacionesPasadoTotal: this.diasVacacionesPasadoTotal,
            diasVacacionesPresenteTotal: this.diasVacacionesPresenteTotal,
            diasVacacionesFuturoTotal: this.diasVacacionesFuturoTotal,
            diasVacacionesSobreEsfuerzoTotal: this.diasVacacionesSobreEsfuerzoTotal,
            diasVacacionesPasadoCaducan: this.diasVacacionesPasadoCaducan,
          }

          if (this.diasVacacionesPasado + this.diasVacacionesPresente + this.diasSobreesfuerzo + this.diasVacacionesFuturo > this.diasVacacionesTotal ||
            this.diasVacacionesPasado < 0 || this.diasVacacionesPresente < 0 || this.diasVacacionesSobreEsfuerzo < 0
            || this.diasVacacionesFuturo < 0 || this.diasVacacionesTotal < 0) {

            this.gestionAvisos('warning', this.$t('tOkAlert'), this.$t('lInconsistentVacationDays'), false, false)
          }

        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    fetchVacationCalendar(idCiaEmpleado) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      vacacionesService.getVacationCalendar(/*this.currentYear == null ? new Date().getFullYear() : this.currentYear*/new Date().getFullYear(), idCiaEmpleado,userLogged)
        .then((response) => {
          this.calendarItemsList = response.data
          this.fechaCaducidad = new Date(this.calendarItemsList.find(calendarItem => calendarItem.second === DIA_CADUCIDAD).first)
          this.fechaCaducidad.setHours(0)

          this.calendarItemsList.forEach(element => this.globalCalendarItemsList.push(element))

          if (this.fechaCaducidad.getTime() < new Date().getTime()) {
            vacacionesService.getVacationCalendar(new Date().getFullYear(), idCiaEmpleado,userLogged)
              .then((response) => {
                if (response.data.length !== 0) {
                  this.fechaCaducidad = new Date(response.data.find(calendarItem => calendarItem.second === DIA_CADUCIDAD).first)
                }
                this.fechaCaducidad.setHours(0)
              })
          }
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })

      vacacionesService.getVacationCalendar(/*this.currentYear == null ? new Date().getFullYear() : this.currentYear*/new Date().getFullYear() - 1, idCiaEmpleado,userLogged)
        .then((response) => {
          let datesInfo = response.data
          datesInfo.forEach(element => this.globalCalendarItemsList.push(element))
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })

        vacacionesService.getVacationCalendar(/*this.currentYear == null ? new Date().getFullYear() : this.currentYear*/new Date().getFullYear() + 1, idCiaEmpleado,userLogged)
        .then((response) => {
          let datesInfo = response.data
          datesInfo.forEach(element => this.globalCalendarItemsList.push(element))
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
      if (this.obtenerMaxDate() == 1) {
        vacacionesService.getVacationCalendar(/*this.currentYear == null ? new Date().getFullYear() : this.currentYear*/new Date().getFullYear() + this.obtenerMaxDate(), idCiaEmpleado,userLogged)
          .then((response) => {

            let datesInfo = response.data
            datesInfo.forEach(element => this.globalCalendarItemsList.push(element))

          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
      }
    },

    /*getCaducidadPorFecha(fechaSeleccionada) {
      const yearSeleccionado = new Date(fechaSeleccionada).getFullYear();

      const caducidad = this.calendarItemsList.find(item => {
        let fechaItem;
        if (typeof item.first === 'string' && item.first.includes('/')) {
          // Convierte DD/MM/YYYY a YYYY-MM-DD
          fechaItem = new Date(item.first.split('/').reverse().join('-'));
        } else {
          fechaItem = new Date(item.first);
        }
        return item.second === "Caducidad" && fechaItem.getFullYear() === yearSeleccionado;
      });

      if (caducidad) {
        if (typeof caducidad.first === 'string' && caducidad.first.includes('/')) {
          return new Date(caducidad.first.split('/').reverse().join('-'));
        } else {
          return new Date(caducidad.first);
        }
      }
      return null;
    },*/
    //Metodos que van dentro del componente

    isFirstDaySelectedPast(daySelected) {
      let today = new Date()

      globalThis.isDaySelectedPast = daySelected <= today;

    },
    getDatosFromCabecera() {
      /**Para acceder a variables del hijo */
      this.selectEstado = this.$refs.componenteTabla.selectEstadoVacaciones

    },
    saveVacationRequests(idCiaEmpleado) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      if (this.selectedDatesList.length === 0) return
      this.dialogLoadSpinner = true
      this.message = 'Procesando solicitud de vacaciones'
      vacacionesService.saveVacationRequests(this.selectedDatesList, idCiaEmpleado,userLogged)
        .then(() => {
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
          this.selectedDatesList = []
          this.fetchVacationRequests(idCiaEmpleado)
          this.fetchUserVacationData(idCiaEmpleado)
          this.fetchVacationCalendar(idCiaEmpleado)
          this.isCalendarLoaded = false
          this.dialogLoadSpinner = false
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
          this.selectedDatesList = []
          this.fetchVacationRequests(idCiaEmpleado)
          this.fetchUserVacationData(idCiaEmpleado)
          this.fetchVacationCalendar(idCiaEmpleado)
          this.isCalendarLoaded = false
          this.dialogLoadSpinner = false
        })
    },
  },
  watch: {
    isDark(n) {
      this.calendarKey += 1
    }
  },
  computed: {
    themeRendererFuntion() {
      if (this.isDark)
        return this.customDayRendererDark
      else
        return this.customDayRendererLight
    },
    pageTitle: function () {
      return this.$route.meta.title
    },
    infoHolidays() {
      return {
        vacacionesPasado: this.diasVacacionesPasado,
        vacacionesPresente: this.diasVacacionesPresente,
        vacacionesFuturo: this.diasVacacionesFuturo,
        vacacionesSobreesfuerzo: this.diasVacacionesSobreEsfuerzo,
        vacacionesTotal: this.diasVacacionesTotal,
        vacacionesPasadoTotal: this.diasVacacionesPasadoTotal,
        vacacionesPresenteTotal: this.diasVacacionesPresenteTotal,
        vacacionesFuturoTotal: this.diasVacacionesFuturoTotal,
        vacacionesSobreesfuerzoTotal: this.diasVacacionesSobreEsfuerzoTotal,
        vacacionesPasadoCaducan: this.diasVacacionesPasadoCaducan,
      }
    },
    isDark() {
      return this.$vuetify.theme.dark
    },
  },
  created() {
    this.getUserIdCia()
    this.getAdminUser()
    this.fetchVacationRequests(this.idCiaEmpleado)
    this.fetchUserVacationData(this.idCiaEmpleado)
    this.fetchVacationCalendar(this.idCiaEmpleado)
  },

  options() {
    return {
      duration: 450,
      offset: 0,
      easing: 'easeInOutCubic',
    }
  },

}
</script>
<style scoped>
.solid {
  font-weight: bold !important;
}
</style>