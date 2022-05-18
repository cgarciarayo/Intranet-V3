<template>

  <div>
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />
    <v-card elevation="0" color="background3" class="rounded-xl  card-consultas">
      <v-row class=" px-5">
        <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
      </v-row>
    </v-card>
    <v-card elevation="0" color="background3" class="rounded-xl  card-consultas my-5">

        <v-row>
          <v-col cols="12" sm="12" md="9">

            <!-- Card del listado de solicitud de vacaciones -->
            <v-card v-show="!isCalendarLoaded" tile>
              <v-card-title style="font-size:3ex">
                <v-container fluid>
                  <v-row>
                    <span>{{ $t('tListRequests') }}</span>
                    <v-icon large>event</v-icon>
                  </v-row>
                  <v-row>
                    <v-col cols="12">
                      <v-text-field
                          class="text-field-class"
                          outlined
                          :value="selectedId"
                          :label="$t('lEmployees')"
                          type="text"
                          readonly
                          append-icon="mdi-magnify"
                          @click="openDialogEmpleados()"
                          v-show="empleadoAdmin"
                      >
                      </v-text-field>
                      <empleado-selector
                          :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                          :empleadoSelected.sync="selectedEmpleados"
                          :singleSelection="true"
                          @cancel="dialogEmpleadoSelector = false;"
                          @save="saveEmpleadoSelector"
                          class="elevation-2"
                      />
                    </v-col>
                    <v-col cols="12">
                      <v-text-field
                          v-model="search"
                          class="text-field-class"
                          outlined
                          append-icon="mdi-magnify"
                          :label="$t('lFilter')"
                          single-line
                          hide-details
                      ></v-text-field>
                    </v-col>
                    <v-btn
                        v-show="isVacationRequestListLoaded"
                        right
                        color="primary"
                        @click="loadVacationCalendar"
                    >
                      <span>{{ $t('bRequest') }}</span>
                    </v-btn>
                  </v-row>
                </v-container>
              </v-card-title>
              <v-card-text v-show="isVacationRequestListLoaded">
                <v-data-table
                    :headers="headers"
                    :items="vacationRequestsList"
                    :search="search"
                    :loading="!isVacationRequestListLoaded"
                    :loading-text="$t('lLoading')"
                    sort-by="fechaAlta"
                    :footer-props="footerProps"
                    :no-results="vacationRequestsList.length===0"
                    :no-data-text="$t('tNoDataAvailable')"
                    show-expand
                    item-key="solicitudesVacaciones.idSolicitudVacaciones"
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
                            @click="cancelVacationRequestDialog(item, idCiaEmpleado)"
                            :disabled="item.solicitudesVacaciones.estadoVacaciones.estado !== 'Pendiente' &&
                                        item.solicitudesVacaciones.estadoVacaciones.estado !== 'Validada'"
                        >
                          mdi-delete
                        </v-icon>
                      </template>
                      <span>{{ $t('ttCancelRequest') }}</span>
                    </v-tooltip>
                  </template>

                  <!-- template para mostrar fechaAlta con formato DD/MM/AAAA-->
                  <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
                    {{ new Date(item.solicitudesVacaciones.fechaAlta).toLocaleDateString()}}
                  </template>

                  <!-- template para mostrar el número de períodos que contiene la solicitud-->
                  <template v-slot:[`item.periodosVacaciones`] = "{item}">
                    {{ item.periodosVacaciones.length}}
                  </template>

                  <!-- template para mostrar Estado con formato de chip coloreado segun el estado-->
                  <template v-slot:[`item.solicitudesVacaciones.estadoVacaciones`]="{item}">
                    <v-tooltip top>
                      <template v-slot:activator="{ on, attrs }">
                        <v-chip class="ma-2"
                                :color="statusColorRenderer(item.solicitudesVacaciones.estadoVacaciones)"
                                v-bind="attrs"
                                v-on="on"
                        >
                          {{item.solicitudesVacaciones.estadoVacaciones.estado}}
                        </v-chip>
                      </template>
                      <span>
                        {{item.solicitudesVacaciones.estadoVacaciones.descripcion}}
                        <br>
                        {{item.validadoresRestantesString}}
                      </span>
                    </v-tooltip>
                  </template>

                  <template v-slot:expanded-item="{ item }">
                    <td :colspan="headers.length">
                      <div class="row">
                        <div class="col">
                          <h3>{{ $t('lHolidaysPeriod') }}</h3>
                          <div v-for="(periodo, index ) in item.periodosVacaciones" :key="index">
                            {{new Date(periodo.fechaInicio).toLocaleDateString()}} -  {{new Date(periodo.fechaFin).toLocaleDateString()}}
                          </div>
                        </div>
                        <div class="col m1">
                          <h3>{{ $t('lVacationTotalDays') }}</h3>
                          <div>{{item.solicitudesVacaciones.diasPresenteConsumidos}}</div>
                        </div>
                        <div class="col m1"></div>
                        <div class="col m1"></div>
                      </div>
                    </td>

                  </template>

                  <!-- footer de la tabla-->
                  <template v-slot:[`footer.page-text`]="props">
                    {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
                  </template>

                </v-data-table>
              </v-card-text>
            </v-card>

            <!-- Card de calendario para solicitar los días de vacaciones -->
            <v-card v-show="isCalendarLoaded" tile>
              <v-card-title color="background3" class="justify-center">
                    <span style="font-size:3ex" class="ma-4">
                      {{ $t('lTypeOfDay')}}
                    </span>
              </v-card-title>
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
                <v-row>
                  <v-col class="col-12">
                    <v-btn
                        class="mb-4 mr-3"
                        right
                        color="secondary"
                        @click="cancelCalendarSelection"
                    >
                      {{ $t('bCancel') }}
                    </v-btn>
                    <v-btn
                        class="mb-4"
                        right
                        color="primary"
                        @click="saveVacationRequests(idCiaEmpleado)"
                    >
                      {{ $t('bSave') }}
                    </v-btn>
                  </v-col>
                </v-row>
              </v-card-text>
            </v-card>

          </v-col>

          <v-col cols="12" sm="12" md="3">

            <!-- Cards de contadores de vacaciones -->
            <v-card class="text-center" v-show="isVacationRequestListLoaded">
              <v-card-title style="font-size:2.2ex" class="justify-center">
                <span>{{ $t('tDaysConsumed') }}</span>
              </v-card-title>
              <v-tooltip top :max-width="300">
                <template v-slot:activator="{ on, attrs }">
                  <v-card-text
                      v-show="diasVacacionesTotal>=0 && diasVacacionesTotal>=(diasVacacionesPresente + diasVacacionesPasado + diasVacacionesSobreEsfuerzo)"
                      v-bind="attrs"
                      v-on="on"
                  >
                    <span style="font-size:7ex">{{ diasVacacionesTotal - (diasVacacionesPresente + diasVacacionesPasado + diasVacacionesSobreEsfuerzo) }}</span>
                    <span style="font-size:3ex; color:gray">/{{ diasVacacionesTotal }}</span>
                  </v-card-text>
                </template>
                <span>{{ $t('lVacationDaysExplanation') }}</span>
              </v-tooltip>
              <v-progress-circular
                  v-show="diasVacacionesTotal<0 || diasVacacionesTotal<(diasVacacionesPresente + diasVacacionesPasado + diasVacacionesSobreEsfuerzo)"
                  justify="center"
                  :size="60"
                  color="primary"
                  indeterminate
              >
              </v-progress-circular>
            </v-card>
            <v-card class="text-center" v-show="isVacationRequestListLoaded">
              <v-card-title style="font-size:2.2ex" class="justify-center ma-3">
                <span>{{ $t('lPendingDays')  + ' ' + (new Date().getFullYear()-1)}}</span>
              </v-card-title>
              <v-card-text  v-show="diasVacacionesTotal>=0">
                <span style="font-size:7ex">{{ diasVacacionesPasado }}</span>
              </v-card-text>
              <v-progress-circular
                  v-show="diasVacacionesPasado<0"
                  justify="center"
                  :size="60"
                  color="primary"
                  indeterminate
              >
              </v-progress-circular>
            </v-card>
            <v-card class="text-center" v-show="diasVacacionesSobreEsfuerzo>0">
              <v-card-title style="font-size:2.2ex" class="justify-center ma-3">
                <span>{{ $t('lPendingOverexertionDays')}}</span>
              </v-card-title>
              <v-card-text v-show="diasVacacionesTotal>=0">
                <span style="font-size:7ex">{{ diasVacacionesSobreEsfuerzo }}</span>
              </v-card-text>
              <v-progress-circular
                  v-show="diasVacacionesSobreEsfuerzo<0"
                  justify="center"
                  :size="60"
                  color="primary"
                  indeterminate
              >
              </v-progress-circular>
            </v-card>
            <v-card class="text-center" v-show="isVacationRequestListLoaded">
              <v-card-title style="font-size:3ex" class="justify-center ma-3">
                <span>{{ $t('lPendingDays') + ' ' + (new Date().getFullYear()) }}</span>
              </v-card-title>
              <v-card-text  v-show="diasVacacionesTotal>=0">
                <span style="font-size:7ex">{{ diasVacacionesPresente }}</span>
              </v-card-text>
              <v-progress-circular
                  v-show="diasVacacionesPresente<0"
                  justify="center"
                  :size="60"
                  color="primary"
                  indeterminate
              >
              </v-progress-circular>
            </v-card>
            <v-card class="text-center" v-if="fechaCaducidad!==null" v-show="isVacationRequestListLoaded">
              <v-card-title style="font-size:2.2ex" class="justify-center ma-3">
                <span>{{ $t('lExpiration') }} {{ fechaCaducidad.getFullYear() }}</span>
              </v-card-title>
              <v-card-text v-show="fechaCaducidad>=0">
                <span style="font-size:7ex">{{ fechaCaducidad.getDate() }}/{{ fechaCaducidad.getMonth() + 1 }}</span>
              </v-card-text>
              <v-progress-circular
                  v-show="!fechaCaducidad<0"
                  justify="center"
                  :size="60"
                  color="primary"
                  indeterminate
              >
              </v-progress-circular>
            </v-card>
          </v-col>
        </v-row>


    </v-card>

  </div>


</template>



<script>

import { vacacionesService } from '@/services/vacaciones/vacaciones.service'
import { empleadosService } from '@/services/mantenimiento/empleados.service'
import LoadSpinner from "@/components/LoadSpinner";
import Calendar from 'v-year-calendar'
import '@/views/mantenimiento/calendario/CalendarioLanguage'
import EmpleadoSelector from "@/components/EmpleadoSelector";
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import {proyectoService} from "@/services/proyectos/proyecto.service";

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
    EmpleadoSelector,
  },
  data () {
    return {
      dialogLoadSpinner: false,
      dialogEmpleadoSelector: false,
      selectedId: [],
      selectedEmpleados: [],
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
          descripcion: "Cancelada por el usuario",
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
        { text: this.$t('lJoiningDateVacationRequest'), value: 'solicitudesVacaciones.fechaAlta', width: '20%'},
        { text: this.$t('lDescription'), value: 'solicitudesVacaciones.descripcion', width: '25%'},
        { text: this.$t('lNumPeriod'), value: 'periodosVacaciones',align: 'center', width: '15%'},
        { text: this.$t('lState'), value: 'solicitudesVacaciones.estadoVacaciones', sortable: false, width: '20%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' },
        { text: '', value: 'data-table-expand', align: 'center', sortable: false, filterable: false }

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

    openDialogEmpleados(){
      this.dialogEmpleadoSelector = true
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
      this.dialogEmpleadoSelector = false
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
          this.$t('bCancel').toUpperCase(),this.$t('bAccept').toUpperCase()).then((result) => {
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

      this.dataSourceCalendar = this.dataSourceCalendar
          .concat( this.vacationRequestsList.map(vacationRequest => {
            return {
              startDate: new Date(vacationRequest.periodosVacaciones[0].fechaInicio),
              endDate: new Date(vacationRequest.periodosVacaciones[0].fechaFin),
              name: vacationRequest.solicitudesVacaciones.estadoVacaciones.estado
            }})
          )
          .concat( this.calendarItemsList.map(calendarItem => {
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