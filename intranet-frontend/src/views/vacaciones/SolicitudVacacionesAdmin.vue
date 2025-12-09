<template>
  <div>
    <LoadSpinner :dialogLoadSpinner.sync="dialogLoadSpinner" :message.sync="message"
      :progressColor.sync="progressColor" />
    <dialog-avisos ref="modalDialog" :string="stringAviso" :title="titleAviso" :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon" :flag-button-cancel-or-reject="buttonAccpetOrReject" :flag-text-area="flagTextArea"
      :text-area-validation="textAreaValidation" :text-area-label="labelTextArea" :persistent="isPersistent">
    </dialog-avisos>

    <componente-cabecera v-if="!isCalendarLoaded" :page-title="pageTitle" :flag-selector-employee="!isCalendarLoaded"
      :flag-single-selection="true" @saveEmpleados="saveEmpleadoSelector" @clearEmployee="clearEmployee">
    </componente-cabecera>

    <!-- Card cabecera de solicitud de vacaciones -->
    <cabecera-solicitud-vacaciones class="mt-5" v-if="selectedEmpleados"
      :info-vacaciones="infoHolidays ? infoHolidays : ''"
      :add-request-function="!isCalendarLoaded && isVacationRequestListLoaded ? loadVacationCalendar : null"
      :fecha-caducidad="this.fechaCaducidad" :flag-show-button="showButton"></cabecera-solicitud-vacaciones>

    <!-- Card del listado de solicitud de vacaciones -->
    <componente-tabla ref="componenteTabla" v-show="isVacationRequestListLoaded && selectedEmpleados"
      :elements="vacationRequestsList" :call-delete="cancelVacationRequestDialog" :headers="headers"
      :flag-search-by-state="true" :searchFunction="searchVacations" :itemsEstadoVacaciones="estadosArray"
      :flag-historial-solicitudes-vacaciones="true" :flag-historial-vacaciones="true"
      :card-title="this.$t('lRecordHolidays')" :flag-title="true"
      :loading-data="!isVacationRequestListLoaded"></componente-tabla>

    <v-row>
      <v-col cols="12">
        <CalendarioSolicitudVacaciones class="mt-3" :user="selectedEmpleados" id="calendarLight"
          @dataFromCalendar="updateParentWidthChildrenData" v-show="isCalendarLoaded && !isDark"
          :custom-day-render="customDayRendererLight" :data-source-calendar="this.dataSourceCalendar"
          :info-days="infoDias" :fecha-caducidad="this.fechaCaducidad" :id-cia-empleado="this.idCiaEmpleado"
          :year-margin="1" :flag-solicitud-vacaciones="true" :view-solicitud="this.$route.name"
          :calendar-items-list="calendarItemsList">
        </CalendarioSolicitudVacaciones>
        <CalendarioSolicitudVacaciones class="mt-3" :user="selectedEmpleados" id="calendarDark"
          @dataFromCalendar="updateParentWidthChildrenData" v-show="isCalendarLoaded && isDark"
          :custom-day-render="customDayRendererDark" :data-source-calendar="this.dataSourceCalendar" :info-days="infoDias"
          :fecha-caducidad="this.fechaCaducidad" :id-cia-empleado="this.idCiaEmpleado" :year-margin="1"
          :flag-solicitud-vacaciones="true" :view-solicitud="this.$route.name" :calendar-items-list="calendarItemsList">
        </CalendarioSolicitudVacaciones>
      </v-col>
    </v-row>
  </div>
</template>

<script>
import dialogAvisos from "@/components/Avisos/Dialog";
import cabeceraSolicitudVacaciones from '../../components/Vacaciones/CabeceraSolicitudVacaciones.vue';
import { vacacionesService } from '@/services/vacaciones/vacaciones.service'
import { empleadosService } from '@/services/mantenimiento/empleados.service'
import LoadSpinner from "@/components/LoadSpinner";
import componenteTabla from "@/components/ComponenteTabla";
import '@/views/mantenimiento/calendario/CalendarioLanguage'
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
const ESTADO_RECHAZADA = "Rechazada"


var isDaySelectedPast;

export default {
  components: {
    LoadSpinner,
    componenteTabla,
    cabeceraSolicitudVacaciones,
    ComponenteCabecera,
    CalendarioSolicitudVacaciones,
    dialogAvisos
  },
  data() {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,
      selectEstadoVacaciones: '',
      selectEstado: "",
      // Array de estados
      estadosArray: [
        ESTADO_CANCELADA, ESTADO_DISFRUTADA, ESTADO_DISFRUTADA_PENDIENTE, ESTADO_PENDIENTE_MANAGER, ESTADO_PENDIENTE_PL, ESTADO_PENDIENTE_RRHH, ESTADO_RECHAZADA_MANAGER, ESTADO_RECHAZADA_PL, ESTADO_RECHAZADA_RRHH, ESTADO_VALIDADA
      ],
      showButton: true,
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
      globalCalendarItemsList: [],
      infoDias: {},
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
      estadosVacaciones: {
        pendientePL: {
          id: 10,
          descripcion: "Pendiente Validacion Pl",
          estado: ESTADO_PENDIENTE,
          color: '#AED6F1'
        },
        pendienteManager: {
          id: 11,
          descripcion: "Pendiente Validacion Manager",
          estado: ESTADO_PENDIENTE,
          color: '#AED6F1'
        },
        pendienteRRHH: {
          id: 12,
          descripcion: "Pendiente Validacion RRHH",
          estado: ESTADO_PENDIENTE,
          color: '#AED6F1'
        },
        rechazadaPL: {
          id: 13,
          descripcion: "Rechazada por Pl",
          estado: ESTADO_RECHAZADA,
          color: '#F5B7B1'
        },
        rechazadaManager: {
          id: 14,
          descripcion: "Rechazada por Manager",
          estado: ESTADO_RECHAZADA,
          color: '#F5B7B1'
        },
        rechazadaRRHH: {
          id: 15,
          descripcion: "Rechazada por RRHH",
          estado: ESTADO_RECHAZADA,
          color: '#F5B7B1'
        },
        validada: {
          id: 16,
          descripcion: "Validada",
          estado: ESTADO_VALIDADA,
          color: '#7DCEA0'
        },
        cancelada: {
          id: 17,
          descripcion: "Cancelada",
          estado: ESTADO_CANCELADA,
          color: '#C44437'
        },
        disfrutada: {
          id: 18,
          descripcion: "Disfrutada",
          estado: ESTADO_DISFRUTADA,
          color: '#F0F081'
        },
        disfrutadaPendiente: {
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
        {
          text: this.$t('lJoiningDateVacationRequest'),
          width: '15%',
          value: 'solicitudesVacaciones.fechaAlta',
          class: "headerTableColor"
        },
        {
          text: this.$t('lNumPeriod'),
          width: '20%',
          value: 'periodosVacaciones',
          align: 'left',
          class: "headerTableColor"
        },
        {
          text: this.$t('lState'),
          width: '20%',
          value: 'solicitudesVacaciones.estadoVacaciones',
          sortable: false,
          class: "headerTableColor"
        },
        { text: this.$t('lActions'), width: '5%', value: 'actions', filterable: false, class: "headerTableColor" },
      ],
    }
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
        this.$refs.modalDialog.popUp() : ''
    },
    getDatosFromCabecera() {
      /**Para acceder a variables del hijo */
      this.selectEstado = this.$refs.componenteTabla.selectEstadoVacaciones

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
    clearEmployee(clear) {
      this.selectedEmpleados = clear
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

      if (this.selectedDatesList.length === 0) {
        globalThis.isDaySelectedPast = undefined
      }

    },
    updateParentWidthChildrenData(v1, v2) {
      this.showButton = true
      this.isCalendarLoaded = v1
      this.selectedDatesList = v2
      this.fetchVacationRequests(this.idCiaEmpleado)
      this.fetchUserVacationData(this.idCiaEmpleado)
      this.fetchVacationCalendar(this.idCiaEmpleado)
    },
    updateCounters(selectedDate, isSubtraction) {
      let daysConsumedBeforeExpiration = this.selectedDatesList.filter(item =>
        item.setHours(0) <= this.fechaCaducidad.setHours(0)).length
      let count = isSubtraction ? -1 : 1

      /* OPERACION DE SELECCION, RESTA DE CONTADORES*/
      if (count < 0) {
        if (selectedDate.setHours(0) > this.fechaCaducidad.setHours(0)) {   // Dia seleccionado es POSTERIOR a la fecha de caducidad
          if (this.diasVacacionesPasadoCaducan) {                          // Dias a pasado SI caducan
            if (this.diasVacacionesSobreEsfuerzo > 0) {                     // SI quedan dias de sobreesfuerzo
              this.diasVacacionesSobreEsfuerzo += count
              return true
            } else if (this.diasVacacionesPresente > 0) {                       // SI quedan dias pendientes PRESENTE
              this.diasVacacionesPresente += count
              return true
            } else if (this.diasVacacionesFuturo > 0) {                       // SI quedan dias pendientes FUTURO
              this.diasVacacionesFuturo += count
              return true
            } else {                                                    // NO quedan dias pendientes PRESENTE/FUTURO
              this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1253') + ' ' + this.fechaCaducidad.toLocaleDateString(this.$t('lDateStringFormat').toString()), false, false)
              return false
            }
          } else {                                                  // Dias a pasado NO caducan
            if (this.diasVacacionesPasado > 0) {                        // SI quedan dias pendientes PASADO
              this.diasVacacionesPasado += count
              return true
            } else if (this.diasVacacionesSobreEsfuerzo > 0) {                     // SI quedan dias de sobreesfuerzo
              this.diasVacacionesSobreEsfuerzo += count
              return true
            } else if (this.diasVacacionesPresente > 0) {                       // SI quedan dias pendientes PRESENTE
              this.diasVacacionesPresente += count
              return true
            } else if (this.diasVacacionesFuturo > 0) {                       // SI quedan dias pendientes FUTURO
              this.diasVacacionesFuturo += count
              return true
            } else {                                                    // NO quedan dias pendientes PRESENTE
              this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1249'), false, false)
              return false
            }

          }
        } else {                                                // Dia seleccionado es ANTERIOR o IGUAL a la fecha de caducidad
          if (this.diasVacacionesPasado > 0) {                        // SI quedan dias pendientes PASADO
            this.diasVacacionesPasado += count
            return true
          } else if (this.diasVacacionesSobreEsfuerzo > 0) {                     // SI quedan dias de sobreesfuerzo
            this.diasVacacionesSobreEsfuerzo += count
            return true
          } else if (this.diasVacacionesPresente > 0) {                       // SI quedan dias pendientes PRESENTE
            this.diasVacacionesPresente += count
            return true
          } else if (this.diasVacacionesFuturo > 0) {                       // SI quedan dias pendientes FUTURO
            this.diasVacacionesFuturo += count
            return true
          } else {                                                    // NO quedan dias pendientes PRESENTE

            this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1249'), false, false)
            return false
          }

        }
      }
      /* OPERACION DE DESELECCION, SUMA DE CONTADORES*/
      else if (count > 0) {
        if (selectedDate.setHours(0) > this.fechaCaducidad.setHours(0)) {   // Dia deseleccionado es POSTERIOR a la fecha de caducidad
          if (this.diasVacacionesPasadoCaducan) {                          // Dias a pasado SI caducan
            if (this.diasVacacionesFuturoTotal > this.diasVacacionesFuturo) { // NO se ha llegado al máximo de dias a FUTURO
              this.diasVacacionesFuturo += count
              return true
            } else if (this.diasVacacionesPresenteTotal > this.diasVacacionesPresente) { // NO se ha llegado al máximo de dias a PRESENTE
              this.diasVacacionesPresente += count
              return true
            } else {
              this.diasVacacionesSobreEsfuerzo += count
              return true
            }
          } else {                                                  // Dias a pasado NO caducan
            if (this.diasVacacionesPasadoTotal > this.diasVacacionesPasado) {   // NO se ha llegado al maximo de dias a pasado
              this.diasVacacionesPasado += count
              return true
            } else if (this.diasVacacionesFuturoTotal > this.diasVacacionesFuturo) { // NO se ha llegado al máximo de dias a FUTURO
              this.diasVacacionesFuturo += count
              return true
            } else if (this.diasVacacionesPresenteTotal > this.diasVacacionesPresente) { // NO se ha llegado al máximo de dias a PRESENTE
              this.diasVacacionesPresente += count
              return true
            } else {                                                     // SI se ha llegado al maximo de dias a pasado
              this.diasVacacionesSobreEsfuerzo += count
              return true
            }
          }
        } else {                                               // Dia deseleccionado es ANTERIOR o IGUAL a la fecha de caducidad
          if (this.diasVacacionesPasadoTotal >= daysConsumedBeforeExpiration) {   // NO se han consumido todos los dias PASADO que pueden usarse como PASADO
            this.diasVacacionesPasado += count
            return true
          }
          // SI se han consumido todos los dias PASADO que pueden usarse como PASADO
          else if (this.diasVacacionesFuturoTotal > this.diasVacacionesFuturo) { // NO se ha llegado al máximo de dias a FUTURO
            this.diasVacacionesFuturo += count
            return true
          }
          else if (this.diasVacacionesPresenteTotal > this.diasVacacionesPresente) { // NO se ha llegado al máximo de dias a PRESENTE
            this.diasVacacionesPresente += count
            return true
          } else {
            this.diasVacacionesSobreEsfuerzo += count
            return true
          }
        }
      } else return false
    },
    cancelCalendarSelection() {
      this.isCalendarLoaded = false
      this.selectedDatesList = []

      this.diasVacacionesPasado = this.diasVacacionesPasadoTotal
      this.diasVacacionesPresente = this.diasVacacionesPresenteTotal
      this.diasVacacionesFuturo = this.diasVacacionesFuturoTotal
      this.diasVacacionesSobreEsfuerzo = this.diasVacacionesSobreEsfuerzoTotal
    },
    getAdminUser() {
      this.empleadoAdmin = JSON.parse(this.$store.getters.user).roles.filter(role => role.nombre === "ROLE_ADMIN").length > 0 ? true : null
    },

    saveEmpleadoSelector(empleados) {
      this.selectedEmpleados = empleados[0]
      if (typeof empleados[0].idCiaEmpleado !== "undefined") {
        this.selectedId = (empleados[0].idCiaEmpleado.toString() + ' - ' + empleados[0].nombre + ' ' + empleados[0].primerApellido + ' ' + empleados[0].segundoApellido)
        this.idCiaEmpleado = empleados[0].idCiaEmpleado
        this.fetchVacationRequests(empleados[0].idCiaEmpleado)
        this.fetchUserVacationData(empleados[0].idCiaEmpleado)
        this.fetchVacationCalendar(empleados[0].idCiaEmpleado)
      }
    },

    saveVacationRequests(idCiaEmpleado) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      if (this.selectedDatesList.length === 0) return
      this.dialogLoadSpinner = true
      this.message = 'Procesando solicitud de vacaciones'
      vacacionesService.saveVacationRequests(this.selectedDatesList, idCiaEmpleado,userLogged)
        .then(() => {
          this.isCalendarLoaded = false
          this.dialogLoadSpinner = false
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
          this.selectedDatesList = []
          this.fetchVacationRequests(idCiaEmpleado)
          this.fetchUserVacationData(idCiaEmpleado)
          this.fetchVacationCalendar(idCiaEmpleado)
        })
        .catch((error) => {
          /*this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)*/
          this.selectedDatesList = []
          this.fetchVacationRequests(idCiaEmpleado)
          this.fetchUserVacationData(idCiaEmpleado)
          this.fetchVacationCalendar(idCiaEmpleado)
          this.isCalendarLoaded = false
          this.dialogLoadSpinner = false
        })
    },
    cancelVacationRequest(idSolicitudVacaciones, idCiaEmpleado) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.dialogLoadSpinner = true
      this.message = 'Procesando cancelación de vacaciones'
      vacacionesService.cancelVacationRequest(idSolicitudVacaciones, idCiaEmpleado,userLogged)
        .then(() => {
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'))
          this.fetchVacationRequests(idCiaEmpleado)
          this.fetchUserVacationData(idCiaEmpleado)
          this.fetchVacationCalendar(idCiaEmpleado)
          this.dialogLoadSpinner = false
        })
        .catch((error) => {
          if(error.response.data.errorKey == 1201){
                  this.gestionAvisos('error', this.$t('tErrorRejectHollidays'),
                  this.$t('e1201a'), false, false)
          }else{
            this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
          }
          this.fetchVacationRequests(idCiaEmpleado)
          this.fetchUserVacationData(idCiaEmpleado)
          this.fetchVacationCalendar(idCiaEmpleado)
          this.dialogLoadSpinner = false
        })
    },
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
    loadVacationCalendar() {
      this.showButton = false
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
      this.$vuetify.goTo(350, options)
    },

    fetchVacationRequests(idCiaEmpleado) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      vacacionesService.getVacationRequest(idCiaEmpleado,userLogged)
        .then((response) => {
          this.vacationRequestsList = response.data.sort((a, b) => {
            return new Date(b.solicitudesVacaciones.fechaAlta) - new Date(a.solicitudesVacaciones.fechaAlta);
          });
          this.isVacationRequestListLoaded = true;
        })
        .catch((error) => {
          this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false);
        });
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
            this.gestionAvisos('warning', this.$t('tOkAlert'), this.$t('lInconsistentVacationDays'))
          }
        })
        .catch((error) => {
          this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },

    fetchVacationCalendar(idCiaEmpleado) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      vacacionesService.getVacationCalendar(new Date().getFullYear(), idCiaEmpleado,userLogged)
        .then((response) => {
          this.calendarItemsList = response.data

          this.fechaCaducidad = new Date(this.calendarItemsList.find(calendarItem => calendarItem.second === DIA_CADUCIDAD).first)

          this.fechaCaducidad.setHours(0)

          this.calendarItemsList.forEach(element => this.globalCalendarItemsList.push(element))

          /*if (this.fechaCaducidad.getTime() < new Date().getTime()) {
            vacacionesService.getVacationCalendar(new Date().getFullYear() + 1, idCiaEmpleado,userLogged)
              .then((response) => {
                if (response.data.length != 0) {
                  this.fechaCaducidad = new Date(response.data.find(calendarItem => calendarItem.second === DIA_CADUCIDAD).first)
                  this.fechaCaducidad.setHours(0)
                }
              })
          }*/
        })
        .catch((error) => {
          this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })

      vacacionesService.getVacationCalendar(/*this.currentYear == null ? new Date().getFullYear() : this.currentYear*/new Date().getFullYear() - 1, idCiaEmpleado,userLogged)
        .then((response) => {
          let datesInfo = response.data
          datesInfo.forEach(element => this.globalCalendarItemsList.push(element))
        })
        .catch((error) => {
          this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })

      vacacionesService.getVacationCalendar(/*this.currentYear == null ? new Date().getFullYear() : this.currentYear*/new Date().getFullYear() + 1, idCiaEmpleado,userLogged)
        .then((response) => {

          let datesInfo = response.data
          datesInfo.forEach(element => this.globalCalendarItemsList.push(element))

        })
        .catch((error) => {
          this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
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

    isFirstDaySelectedPast(daySelected) {
      let today = new Date()

      globalThis.isDaySelectedPast = daySelected <= today;

    },

    /* 
    ******************************** 29/04/2025 customDayRenderer ********************************
    De momento dejo comentada la función customDayRenderer, ya que parece que sólo se están usando
    las funciones customDayRendererLight y customDayRendererDark
    **********************************************************************************************
                  
    
    customDayRenderer: function (element, date) {
      let today = new Date()
      let isWeekend = date.getDay() === 0 || date.getDay() === 6
      let workdayDaysBetweenToday = this.calculateWorkdaysBetweenDates(date, today)

      let eventsList = this.dataSourceCalendar.filter(item =>
        new Date(item.startDate).setHours(0) <= new Date(date).setHours(0)
        && new Date(date).setHours(0) <= new Date(item.endDate).setHours(0))

      for (let i = 0; i < eventsList.length; i++) {
        let dataSourceItem = eventsList[i]

        if (dataSourceItem.name === ESTADO_PENDIENTE) {
          element.parentElement.style.backgroundColor = this.estadosVacaciones.pendientePL.color;
          element.parentElement.className = "day disabled"
        }
        if (dataSourceItem.name === ESTADO_DISFRUTADA || dataSourceItem.name === ESTADO_VALIDADA
          || dataSourceItem.name === ESTADO_DISFRUTADA_PENDIENTE) {
          element.parentElement.style.backgroundColor = this.estadosVacaciones.disfrutada.color;
          element.parentElement.className = "day disabled"
        }
        if (dataSourceItem.name === DIA_FESTIVO) {
          element.parentElement.style.backgroundColor = '#D98880';
          element.parentElement.className = "day disabled"
        }
        if (dataSourceItem.name === DIA_FUTURE) {
          element.parentElement.style.backgroundColor = '#5DADE2';
          element.parentElement.className = "day disabled"
        }
        if (dataSourceItem.name === DIA_CADUCIDAD) {
          element.parentElement.style.border = 'solid #546E7A'
        }
        if (dataSourceItem.name === DIA_SELECCIONADO) {

          //Se ha modificado el color cada vez que se selecciona un día en el calendario.

          //element.parentElement.style.backgroundColor = '#9E9E9E';
          element.parentElement.style.backgroundColor = '#F0F0F0';
          element.style.color = '#026fc1';
        }
      }

      if (isWeekend) {
        element.className = "red--text"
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
    },*/
    customDayRendererLight: function (element, date) {
      let today = new Date()
      let isWeekend = date.getDay() === 0 || date.getDay() === 6
      let intensiveWorkingDay = date.getMonth() === 6 || date.getMonth() === 7
      let workdayDaysBetweenToday = this.calculateWorkdaysBetweenDates(date, today)

      let eventsList = this.dataSourceCalendar.filter(item =>
        new Date(item.startDate).setHours(0) <= new Date(date).setHours(0)
        && new Date(date).setHours(0) <= new Date(item.endDate).setHours(0))

      element.style.color = '#000000';

      if (intensiveWorkingDay) {
        element.parentElement.style.backgroundColor = '#F3F7FB'
      }

      for (let i = 0; i < eventsList.length; i++) {
        let dataSourceItem = eventsList[i]

        if (dataSourceItem.name === ESTADO_PENDIENTE) {
          element.parentElement.style.backgroundColor = 'rgb(255, 241, 118, 0.1)'
          element.style.color = '#FAE743'
          element.parentElement.className = "day disabled bold"
        }
        if (dataSourceItem.name === ESTADO_DISFRUTADA || dataSourceItem.name === ESTADO_VALIDADA
          || dataSourceItem.name === ESTADO_DISFRUTADA_PENDIENTE) {
          element.parentElement.style.backgroundColor = 'rgb(5, 148, 79, 0.1)'
          element.style.color = '#05944F';
          element.parentElement.className = "day disabled bold"
        }
        if (dataSourceItem.name === DIA_FESTIVO) {
          element.parentElement.style.backgroundColor = 'rgb(245, 32, 124, 0.1)';
          element.style.color = '#F5207C';
          element.parentElement.className = "day disabled bold"
        }
        if (dataSourceItem.name === DIA_FUTURE) {
          element.parentElement.style.backgroundColor = 'rgb(2, 111, 193,0.12)';
          element.style.color = '#026fc1';
          element.parentElement.className = "day disabled bold"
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

      if (workdayDaysBetweenToday > 10 && !this.empleadoAdmin) {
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
      let intensiveWorkingDay = date.getMonth() === 6 || date.getMonth() === 7
      let workdayDaysBetweenToday = this.calculateWorkdaysBetweenDates(date, today)

      let eventsList = this.dataSourceCalendar.filter(item =>
        new Date(item.startDate).setHours(0) <= new Date(date).setHours(0)
        && new Date(date).setHours(0) <= new Date(item.endDate).setHours(0))

      element.style.color = '#ffffff';

      if (intensiveWorkingDay) {
        element.parentElement.style.backgroundColor = '#123142'
      }


      for (let i = 0; i < eventsList.length; i++) {
        let dataSourceItem = eventsList[i]

        if (dataSourceItem.name === ESTADO_PENDIENTE) {
          element.parentElement.style.backgroundColor = 'rgb(255, 241, 118, 0.1)'
          element.style.color = '#FAE743'
          element.parentElement.className = "day disabled bold"
        }
        if (dataSourceItem.name === ESTADO_DISFRUTADA || dataSourceItem.name === ESTADO_VALIDADA
          || dataSourceItem.name === ESTADO_DISFRUTADA_PENDIENTE) {
          element.parentElement.style.backgroundColor = 'rgb(5, 148, 79, 0.4)'
          element.style.color = '#97C04C';
          element.parentElement.className = "day disabled bold"
        }
        if (dataSourceItem.name === DIA_FESTIVO) {
          element.parentElement.style.backgroundColor = 'rgb(245, 32, 124, 0.4)';
          element.style.color = 'rgb(245, 32, 124)'
          element.parentElement.className = "day disabled bold"
        }
        if (dataSourceItem.name === DIA_FUTURE) {
          element.parentElement.style.backgroundColor = 'rgb(2, 140, 245, 0.4)';
          element.style.color = '#C2E5FF';
          element.parentElement.className = "day disabled bold"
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
        element.style.backgroundColor = '#0A1A26'
      }

      if (workdayDaysBetweenToday > 10 && !this.empleadoAdmin) {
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
    statusColorRenderer: function (status) {
      switch (status.estado) {
        case ESTADO_CANCELADA:
          return this.estadosVacaciones.cancelada.color
        case ESTADO_VALIDADA:
          return this.estadosVacaciones.validada.color
        case ESTADO_DISFRUTADA:
          return this.estadosVacaciones.disfrutada.color
        case ESTADO_RECHAZADA:
          return this.estadosVacaciones.rechazadaPL.color
        case ESTADO_PENDIENTE:
          return this.estadosVacaciones.pendientePL.color
        case ESTADO_DISFRUTADA_PENDIENTE:
          return this.estadosVacaciones.disfrutadaPendiente.color
      }
    },
  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    },
    isDark() {
      return this.$vuetify.theme.dark;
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

  },
  created() {
    this.getAdminUser()
  },

}
</script>
<style>
.calendar table.month td.disabled,
.calendar table.month td.disabled:hover {
  color: inherit;
}
</style>