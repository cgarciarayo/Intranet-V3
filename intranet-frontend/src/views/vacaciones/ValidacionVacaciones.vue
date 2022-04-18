<template>
  <div>
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />

    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h2>{{this.pageTitle}}</h2>
    </div>
    <div class="ma-5" >
      <v-card v-show="vistaSolicitudes" tile elevation="4" color="background2">
        <v-card-title>
          <v-text-field
              outlined
              class="text-field-class"
              v-model="search"
              append-icon="mdi-magnify"
              :label="$t('lFilter')"
              single-line
              hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-card-title>

        <v-list v-for="(item,index) in validacion"
                :key="index" color="background2">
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
                  mobile-breakpoint="800"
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
                          @click="reviewValidation(item)"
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
                          {{new Date(periodo.fechaInicio).toLocaleDateString($t('lDateStringFormat').toString())}} -  {{new Date(periodo.fechaFin).toLocaleDateString($t('lDateStringFormat').toString())}}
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
      <v-card v-show="vistaCalendario" tile color="background2">
        <v-card-text>
          <v-row>
            <v-card-title>
              <h3>{{tituloRevisionSolicitud}}</h3>
            </v-card-title>
          </v-row>
          <v-row>
            <v-card-title>
              <h4>{{this.$t('lOverlap')}}</h4>
            </v-card-title>
          </v-row>
          <v-row>
            <v-col>
            <v-data-table

                :headers="headersSolape"
                :items="solapesList"
                :footer-props="footerProps"
                :no-data-text="$t('tNoOverlapsFound')"
                style="border: none !important;"
                show-expand
                item-key="idSolicitudVacaciones"
                mobile-breakpoint="700"
                @click:row="(item, slot) => slot.expand(!slot.isExpanded)"
            >
              <template v-slot:[`item.empleado`]="{item}">
                {{item.empleado.nombre}} {{item.empleado.primerApellido}}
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
                    </span>
                </v-tooltip>
              </template>

              <template v-slot:expanded-item="{ item }">
                <td colspan="2">

                  <h3>{{ $t('lVacationPeriods') }}</h3>
                  <div v-for="(periodo, index ) in item.periodosVacaciones" :key="index">
                    {{new Date(periodo.fechaInicio).toLocaleDateString($t('lDateStringFormat').toString())}} -  {{new Date(periodo.fechaFin).toLocaleDateString($t('lDateStringFormat').toString())}}
                  </div>
                </td>
                <td colspan="2">
                  <div class="col m1"></div>
                </td>
                <td>
                  <v-row>
                    <v-spacer></v-spacer>
                    <v-checkbox
                        v-model="item.showSolape"
                        @change="changeEmpleadoSeleccionadoSolapes(item)"
                    ></v-checkbox>
                    <v-spacer></v-spacer>
                  </v-row>
                </td>

              </template>
            </v-data-table>
            </v-col>
          </v-row>
          <v-card-subtitle class="ma-4">
            <v-row>
              <v-col class="text-center pa-3" align-self="end">
                {{  $t('lDayRequest') }}
                <span style="background-color:#F0F081; padding-left:19px; margin-left:5px"></span>
              </v-col>
              <v-col class="text-center pa-3" align-self="end">
                {{  $t('lDayRequestPartner') }}
                <span style="border-color: #F0F081; border-style: solid; padding-left:19px; margin-left:5px"></span>
              </v-col>
              <v-col class="text-center pa-3" align-self="end">
                {{  $t('lDayOverlap') }}
                <span style="background-color:#85DC6F; padding-left:19px; margin-left:5px"></span>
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
                :key="calendarKey"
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
            <v-card-title style="padding-bottom: 0; padding-top: 0">
              <h5>{{ this.$t('lDaysPartner') }}</h5>
            </v-card-title>
          </v-row>
          <v-row>
            <template>
              <div class="col m4" style="max-width: 700px">
                <v-select
                    outlined
                    class="text-field-class v-selector-class"
                    v-model="empleadoTWSeleccionado"
                    :items="empleadosTW"
                    item-value="empleado.idCiaEmpleado"
                    :item-text="item => item.empleado.nombre +' '+ item.empleado.primerApellido+' '+item.empleado.segundoApellido"
                    label="Seleccionar empleado"
                    persistent-hint
                    return-object
                    :clearable=true
                    @click:clear="clearDaysEmpleadoTW"
                    @change="showDaysEmployeeTW"
                >
                </v-select>
              </div>
            </template>
          </v-row>
          <v-row>
            <v-col>
            <v-btn
                class="ma-5"
                color="secondary"
                @click="recargarVistaSolicitudes"
            >
              {{ $t('bCancel') }}
            </v-btn>
            </v-col>
            <v-spacer></v-spacer>
            <v-col>
            <v-btn
                class="ma-5"
                color="secondary"
                @click="confirmarRechazo(empleadoTWSeleccionado)"
            >
              {{ $t('bReject') }}
            </v-btn>

            <v-btn
                class="ma-5"
                color="primary"
                @click="confirmarAceptacion(empleadoTWSeleccionado)"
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
  gestionarAvisos,
  gestionarErrores,
  mostrarSolicitudConfirmarOperacionButtonStyle, mostrarSolicitudConfirmarOperacionConTextArea
} from "@/mixins/gestionAvisos";
import Calendar from "v-year-calendar";
import LoadSpinner from "@/components/LoadSpinner";

/* Constantes de calendario */
const DIA_CADUCIDAD = "Caducidad"
const DIA_FUTURE = "Dia Future"
const DIA_FESTIVO = "Dia Festivo"

/* Constantes comunes */
const PRESENT = "Presente"

const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"
const ESTADO_DISFRUTADA = "Disfrutada"
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente"
const DIA_SOLICITADO = "Solicitado"
const ESTADO_SOLICITUD_COMP = "EmpleadoEquipo"

//Es muy importante que los colores en formato rgb(x, y, z) mantengan el mismo formato y los mismos espacios entre
// números para poder comparar el contenido de las variables
const COLOR_DIA_SOLICITADO = 'rgb(240, 240, 129)'
const COLOR_SOLICITUD_COMPANERO = 'solid rgb(240, 240, 129)'
const COLOR_DIA_COINCIDENTE = '#85DC6F'
const COLOR_DIA_FESTIVO = '#D98880'
const COLOR_DIA_FUTURE = '#5DADE2'

export default {
  components: {
    Calendar,
    LoadSpinner,
  },
  data () {
    return {
      validacion: [],
      search: '',
      vistaSolicitudes: true,
      vistaCalendario: false,
      currentIdSolicitud: -1,
      dialogLoadSpinner: false,
      progressColor: 'blue',
      currentSolicitud: null,

      // Calendario
      calendarKey: 0,
      dataSourceCalendar: [],
      calendarItemsList: [],
      solapesList: [],
      empleadosTW: [],
      empleadoTWSeleccionado: null,
      empleadoSeleccionado: 0,
      empleadoComparadoAnterior: 0,

      footerProps: {
        'page-text': "{0}-{1} " + this.$t('lFooterOf') + " {2}",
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
        { text: this.$t('lCodeRequest'), value: 'idSolicitudVacaciones',align: 'left'},
        { text: this.$t('lEmployee'), value:'empleado', align: 'left'},
        { text: this.$t('lState'), value:'estadoVacaciones', align: 'center'},
        { text: this.$t('tProjects'), value: 'idProyectos', align: 'left'},
        { text: this.$t('lPeriods'), value: 'data-table-expand',align: 'center', sortable: false, filterable: false },
      ],
      estadosVacaciones:{
        pendientePL:{
          id: 10,
          descripcion: "Pendiente Validacion Pl",
          estado: ESTADO_PENDIENTE,
          color: '#026FC1'
        },
        pendienteManager:{
          id: 11,
          descripcion: "Pendiente Validacion Manager",
          estado: ESTADO_PENDIENTE,
          color: '#026FC1'
        },
        pendienteRRHH:{
          id: 12,
          descripcion: "Pendiente Validacion RRHH",
          estado: ESTADO_PENDIENTE,
          color: '#026FC1'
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

    }
  },
  methods: {
    getValidations () {
      this.validacion = []
      vacacionesService.getValidateByPL()
          .then((response) => {
            this.validacion = response.data
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    /**
     * Función que se ejecuta al pulsar el botón de revisar solicitud
     * Carga las solicitudes correspondientes al proyecto que está seleccionado
     */
    reviewValidation(item){
      this.loadVacationCalendar()
      this.getSolicitudesTeamWork()
      this.currentIdSolicitud = item.solicitudesVacaciones.idSolicitudVacaciones
      this.currentSolicitud = item.solicitudesVacaciones
      this.getSolape(this.currentIdSolicitud)

      for(let periodo of item.periodosVacaciones) {
        let dataSourceItem = {
          startDate: new Date(periodo.fechaInicio),
          endDate: new Date(periodo.fechaFin),
          name: DIA_SOLICITADO
        }
        this.dataSourceCalendar.push(dataSourceItem)
      }

      this.vistaSolicitudes = false
      this.vistaCalendario = true
    },

    getSolicitudesTeamWork(){
      this.empleadosTW = []
      vacacionesService.getSolicitudesTeamWork()
          .then((response) => {
            this.empleadosTW = response.data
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
    showDaysEmployeeTW(solicitud){
      if(solicitud!==undefined){
        this.empleadoSeleccionado = solicitud.empleado.idCiaEmpleado
      }

      this.solapesList.forEach((solicitudSolape) => {
        if (solicitudSolape.showSolape){
          solicitudSolape.showSolape=false
          this.setSolape(solicitudSolape)
        }
      })

      if(this.empleadoSeleccionado !== 0){
        let solicitudEmpleado = this.empleadosTW.find(element => element.empleado.idCiaEmpleado === this.empleadoSeleccionado);
        let empleadoAnterior = this.empleadoComparadoAnterior;

        this.dataSourceCalendar = this.dataSourceCalendar.filter(function(periodData) {
          return periodData.idCiaEmpleado !== empleadoAnterior;
        });

        solicitudEmpleado.validacionesVacacionesDTOList.forEach((dtoOld) => {
          dtoOld.periodosVacaciones.forEach((periodoOld) => {
            let dataSourceItem = {
              startDate: new Date(periodoOld.fechaInicio),
              endDate: new Date(periodoOld.fechaFin),
              name: ESTADO_SOLICITUD_COMP,
              idPeriodoVacaciones: periodoOld.idPeriodoVacaciones,
              idCiaEmpleado: solicitudEmpleado.empleado.idCiaEmpleado,
            }
            this.dataSourceCalendar.splice(this.dataSourceCalendar.length,0,dataSourceItem)
          })
        })
        this.empleadoComparadoAnterior = solicitudEmpleado.empleado.idCiaEmpleado
      }
      this.calendarKey = this.calendarKey + 1
    },

    clearDaysEmpleadoTW(){
      this.empleadoSeleccionado=0
      let empleadoAnterior = this.empleadoComparadoAnterior;

      this.dataSourceCalendar = this.dataSourceCalendar.filter(function(periodData) {
        return periodData.idCiaEmpleado !== empleadoAnterior;
      });

      this.empleadoComparadoAnterior = 0
      this.calendarKey = this.calendarKey + 1
    },

    changeEmpleadoSeleccionadoSolapes(item){
      if (this.empleadoTWSeleccionado!==null){
        this.empleadoTWSeleccionado=null;
        this.clearDaysEmpleadoTW()
      }
      this.solapesList.forEach((solape)=>{
        if ((solape.idSolicitudVacaciones!==item.idSolicitudVacaciones)&&(solape.showSolape)){
          solape.showSolape=false
          this.setSolape(solape)
        }
      })
      this.setSolape(item)
    },

    setSolape(item){
      if(item.showSolape===false){
        this.dataSourceCalendar = this.dataSourceCalendar.filter(function(periodData) {
          return periodData.idSolicitudVacaciones !== item.idSolicitudVacaciones;
        });
      }else {
        item.periodosVacaciones.forEach((periodo) => {
          let dataSourceItem = {
            startDate: new Date(periodo.fechaInicio),
            endDate: new Date(periodo.fechaFin),
            name: ESTADO_SOLICITUD_COMP,
            idPeriodoVacaciones: periodo.idPeriodoVacaciones,
            idSolicitudVacaciones: item.idSolicitudVacaciones,
          }
          this.dataSourceCalendar.splice(this.dataSourceCalendar.length,0,dataSourceItem)
        })
      }
      this.calendarKey = this.calendarKey + 1

    },
    //////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    confirmarAceptacion(){
      mostrarSolicitudConfirmarOperacionButtonStyle('question',this.$t('tHolidaysValidation'),this.$t('lHolidaysValidationAccept'),
          this.$t('bCancel').toUpperCase(),this.$t('bAccept').toUpperCase(),
          'swal-button-cancel','swal-button-accept-primary').then((result) => {
        if (result.isConfirmed) {
          this.aceptarSolicitud()
        }
      })
    },
    aceptarSolicitud(){
      this.dialogLoadSpinner=true
      vacacionesService.responseValidationRequestFormPL(this.currentIdSolicitud,true,null).
      then(() => {
        this.dialogLoadSpinner=false
        gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lValidated'))
        this.recargarVistaSolicitudes()
      })
      .catch((error) => {
        this.dialogLoadSpinner=false
        gestionarErrores(error,'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        this.recargarVistaSolicitudes()
      })
    },
    confirmarRechazo(){
      mostrarSolicitudConfirmarOperacionConTextArea('question',this.$t('tHolidaysReject'),this.$t('lHolidaysValidationReject'),
          this.$t('lVacationRefuseTextAreaMessage'),this.$t('lVacationRefuseTextAreaMessageCanNotBeEmpty'),
          this.$t('bCancel').toUpperCase(),this.$t('bReject').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.rechazarSolicitud(result.value)
        }
      })
    },
    rechazarSolicitud(comentario){
      vacacionesService.responseValidationRequestFormPL(this.currentIdSolicitud,false, comentario).
      then(() => {
        this.dialogLoadSpinner=false
        gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRejected'))
        this.recargarVistaSolicitudes()
      })
      .catch((error) => {
        this.dialogLoadSpinner=false
        gestionarErrores(error,'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        this.recargarVistaSolicitudes()
      })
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
          case DIA_SOLICITADO:
            element.parentElement.style.backgroundColor = COLOR_DIA_SOLICITADO;
            element.parentElement.className = "day disabled";
            element.parentElement.dayTipe = DIA_SOLICITADO;
            break;
          case DIA_FESTIVO:
            element.parentElement.style.backgroundColor = COLOR_DIA_FESTIVO;
            element.parentElement.className = "day disabled";
            element.parentElement.dayTipe = DIA_FESTIVO;
            break;
          case DIA_FUTURE:
            element.parentElement.style.backgroundColor = COLOR_DIA_FUTURE;
            element.parentElement.className = "day disabled";
            element.parentElement.dayTipe = DIA_FUTURE;
            break;
          case DIA_CADUCIDAD:
            element.parentElement.style.border = 'solid #546E7A';
            element.parentElement.className = "day disabled";
            element.parentElement.dayTipe = DIA_CADUCIDAD;
            break;
          case ESTADO_SOLICITUD_COMP:
            if (element.parentElement.dayTipe === DIA_SOLICITADO){
              element.parentElement.style.backgroundColor = COLOR_DIA_COINCIDENTE;
            }else{
              element.parentElement.style.border = COLOR_SOLICITUD_COMPANERO;
            }
            element.parentElement.className = "day disabled"
            break;
          default:
            break;
        }
      }

      if(isWeekend){
        element.className = "red--text"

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
              name: calendarItem.value,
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
    getSolape(idSolicitud){
      vacacionesService.getOverlaps(idSolicitud)
          .then((response) => {
            this.solapesList = response.data
            this.solapesList.forEach(function (solape) {
              solape.showSolape = false
            })
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    recargarVistaSolicitudes(){
      this.getValidations()
      this.empleadoComparadoAnterior=0
      this.empleadoSeleccionado= 0
      this.empleadoTWSeleccionado = null
      this.vistaCalendario = false
      this.vistaSolicitudes = true
      this.dataSourceCalendar = []
      this.fetchVacationCalendar()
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
    message: function (){
      return this.$t('tProcessingValidationResponse')
    },
    tituloRevisionSolicitud: function () {
      if (this.currentSolicitud!=null){
        return this.$t("lRequest") + " " + this.currentSolicitud.idSolicitudVacaciones + " " + this.$t("lOfEmployee").toLowerCase() +
            " " +this.currentSolicitud.empleado.nombre + " " + this.currentSolicitud.empleado.primerApellido + " " +
            this.currentSolicitud.empleado.segundoApellido
      }else{
        return ""
      }
    },
  },
  mounted () {
      this.getValidations()
  },
  created (){
    this.fetchVacationCalendar()
  }
}
</script>
