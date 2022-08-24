<template>
  <div>
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
        :flag-button-cancel-or-reject="buttonAccpetOrReject"
        :flag-text-area="flagTextArea"
        :text-area-validation="textAreaValidation"
        :text-area-label="labelTextArea"
        :persistent="isPersistent"
    >
    </dialog-avisos>
    <!--
    <v-list v-show="vistaSolicitudes" v-for="(item,index) in validacion" :key="index" class="py-0 transparent">
      <v-list-item v-if="validacion.length !== 0 && searchFunction(item)" class="pa-0">
        <v-list-item-content class="py-0 mb-5">
          <componente-tabla-expandible :elements="item.validacionesVacacionesDTOList" :call-check="reviewValidation"
                                       :headers="headers" :search="search" :loading="dialogLoadSpinner"
                                       key-table="solicitudesVacaciones.idSolicitudVacaciones"
                                       :title-table="getFullName(item.empleado)">
          </componente-tabla-expandible>
        </v-list-item-content>
      </v-list-item>
    </v-list>-->

    <v-list v-show="vistaSolicitudes" v-for="(item,index) in elementsTable" :key="index" class="py-0 transparent">
      <v-list-item v-if="validacion.length !== 0 && searchFunction(item)" class="pa-0">
        <v-list-item-content class="py-0 mb-5">
          <componente-tabla :elements="item.validacionesVacacionesDTOList" :headers="headers" :flag-empleado-data="true"
          :empleado-data="getDataEmpleado(item.empleado)" :loading-data="dialogLoadSpinner" :call-check="reviewValidation"
          :flag-title="true" :card-title="pageTitle" :flag-validacion-vacaciones-p-l="true"></componente-tabla>
        </v-list-item-content>
      </v-list-item>
    </v-list>


    <div v-show="vistaCalendario" class="transparent mt-3">

      <v-row v-if="solapesList.length!==0">
        <v-col cols="12">
          <componente-tabla :elements="elementsOverflow" :headers="headersSolape " :call-show-solape="changeEmpleadoSeleccionadoSolapes"
                            :loading-data="dialogLoadSpinner" :card-title="tituloRevisionSolicitud" :flag-title="true"
          :message-overlaps="true"></componente-tabla>
        </v-col>
      </v-row>
      <!--
       <v-card elevation="0" color="background3" class="rounded-xl mb-5 mt-7 mx-3 pa-5">
         <v-card-title class="pa-0">
           <v-row class="mx-0">
                 <h2>{{tituloRevisionSolicitud}}</h2>
           </v-row>
         </v-card-title>
       </v-card>

       <v-row class="mx-0" v-if="solapesList.length!==0">
         <v-col class="px-0 pt-0">
           <componente-tabla-expandible :elements="solapesList" :headers="headersSolape" class="mt-n5"
                                        :call-show-solape="changeEmpleadoSeleccionadoSolapes" :search="search"
                                        :loading="dialogLoadSpinner" key-table="idSolicitudVacaciones"
                                        :title-table="this.$t('lOverlap')" >
           </componente-tabla-expandible>
         </v-col>
       </v-row>-->



      <v-card elevation="0" color="background3" class="rounded-xl  mx-3 pa-5 mt-3">
        <!--
        <v-card-subtitle class="my-4 px-0">
          <v-row class="justify-lg-space-between mx-0">
            <v-col cols="12" sm="6" md="4" lg="2" class="text-center px-0">
              {{  $t('lDayRequest') }}
              <span style="background-color:#F0F081; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col cols="12" sm="6" md="4" lg="2" class="text-center px-0">
              {{  $t('lDayRequestPartner') }}
              <span style="border-color: #F0F081; border-style: solid; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col cols="12" sm="6" md="4" lg="2" class="text-center px-0">
              {{  $t('lDayOverlap') }}
              <span style="background-color:#85DC6F; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col cols="12" sm="6" md="4" lg="2" class="text-center px-0">
              {{ $t('lDayFuture') }}
              <span style="background-color:#5DADE2;  padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col cols="12" sm="6" md="4" lg="2" class="text-center px-0">
              {{ $t('lDayFestive') }}
              <span style="background-color:#D98880; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col cols="12" sm="6" md="4" lg="2" class="text-center px-0">
              {{ $t('lExpiration') }}
              <span style="border:solid #546E7A; padding-left:19px; margin-left:5px" ></span>
            </v-col>
          </v-row>
        </v-card-subtitle>
        <v-card-text>
          <v-row class="mx-0">
            <Calendar
                :key="calendarKey"
                :data-source="dataSourceCalendar"
                :language="$i18n.locale"
                :min-date="new Date(new Date().getFullYear(),0,1)"
                :max-date="new Date(new Date().getFullYear(),11,31)"
                :disabled-week-days="[0,6]"
                render-style="custom"
                :custom-day-renderer="customDayRenderer"
                class="pa-0"
            >
            </Calendar>
          </v-row>
          <v-row class="mx-0">
              <h3>{{ this.$t('lDaysPartner') }}</h3>
          </v-row>
          <v-row class="mx-0">
            <template>
              <div class="col m4 px-0" style="max-width: 700px">
                <v-select
                    outlined
                    class="text-field-class v-selector-class px-0"
                    v-model="empleadoTWSeleccionado"
                    :items="empleadosTW"
                    item-value="empleado.idCiaEmpleado"
                    :item-text="item => item.empleado.nombre +' '+ item.empleado.primerApellido+' '+item.empleado.segundoApellido"
                    :label="$t('lEmployee')"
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
          <v-row class="mx-0">
            <v-btn
                class="mr-5 mt-5"
                color="primary"
                @click="confirmarAceptacion(empleadoTWSeleccionado)"
            >
              {{ $t('bValidate') }}
            </v-btn>
            <v-btn
                class="mr-5 mt-5"
                color="secondary"
                @click="confirmarRechazo(empleadoTWSeleccionado)"
            >
              {{ $t('bReject') }}
            </v-btn>
            <v-btn
                class="mt-5"
                color="secondary"
                @click="recargarVistaSolicitudes"
            >
              {{ $t('bCancel') }}
            </v-btn>
          </v-row>
        </v-card-text>
        -->
        <v-row class="ml-2 mt-4">
          <h3 class="font-weight-bold" style="font-size:3ex">{{ this.$t('lDaysPartner') }}</h3>
        </v-row>
        <v-row class="ml-0">
            <v-col cols="12" sm="3">
              <v-select
                  outlined
                  class="text-field-class v-selector-class px-0"
                  v-model="empleadoTWSeleccionado"
                  :items="empleadosTW"
                  item-value="empleado.idCiaEmpleado"
                  :item-text="item => item.empleado.nombre +' '+ item.empleado.primerApellido+' '+item.empleado.segundoApellido"
                  :label="$t('lEmployee')"
                  persistent-hint
                  return-object
                  :clearable=true
                  @click:clear="clearDaysEmpleadoTW"
                  @change="showDaysEmployeeTW"
              >
              </v-select>
            </v-col>
        </v-row>

        <v-row>
          <v-col cols="12">
            <CalendarioSolicitudVacaciones
                v-show="!isDark"
                id="calendarLight"
                :custom-day-render="customDayRendererLight"
                :data-source-calendar="dataSourceCalendar"
                :calendar-key="calendarKey"
                :year-margin="0"
                :flag-validacion-vacaciones="true"
            >
            </CalendarioSolicitudVacaciones>
            <CalendarioSolicitudVacaciones
                v-show="isDark"
                id="calendarDark"
                :custom-day-render="customDayRendererDark"
                :data-source-calendar="dataSourceCalendar"
                :calendar-key="calendarKey"
                :year-margin="0"
                :flag-validacion-vacaciones="true"
            >
            </CalendarioSolicitudVacaciones>
          </v-col>
        </v-row>
        <v-row class="ml-2 mb-4">
          <v-btn
              class="mr-5 mt-5"
              color="primary"
              @click="confirmarAceptacion(empleadoTWSeleccionado)"
          >
            {{ $t('bValidate') }}
          </v-btn>
          <v-btn
              class="mr-5 mt-5"
              :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
              @click="confirmarRechazo(empleadoTWSeleccionado)"
          >
            {{ $t('bReject') }}
          </v-btn>
          <v-btn
              class="mt-5"
              :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
              @click="recargarVistaSolicitudes"
          >
            {{ $t('bCancel') }}
          </v-btn>
        </v-row>


      </v-card>
    </div>
  </div>
</template>

<script>

import dialogAvisos from "@/components/Avisos/Dialog";
import { vacacionesService } from '@/services/vacaciones/vacaciones.service'
import '@/views/mantenimiento/calendario/CalendarioLanguage'
import LoadSpinner from "@/components/LoadSpinner";
import componenteTabla from "@/components/ComponenteTabla.vue";
import CalendarioSolicitudVacaciones from "@/components/Vacaciones/CalendarioSolicitudVacaciones";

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

//Colores de fondo con transparencia
const COLOR_DIA_SOLICITADO = 'rgb(250, 231, 67, 0.1)'
const COLOR_SOLICITUD_COMPANERO = 'rgb(237, 138, 0, 0.1)'
const COLOR_DIA_COINCIDENTE = 'rgb(9, 203, 227, 0.1)'
const COLOR_DIA_FESTIVO = 'rgb(245, 32, 124, 0.1)'
const COLOR_DIA_FUTURE = 'rgb(2, 111, 193,0.1)'
const COLOR_DIA_CADUCIDAD='#909090'

export default {
  components: {
    //Calendar,
    LoadSpinner,
    componenteTabla,
    CalendarioSolicitudVacaciones,
    dialogAvisos
  },
  data () {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,

      validacion: [],
      allElementsMapped:[],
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
        { text: this.$t('lCodeRequest'), value: 'solicitudesVacaciones.idSolicitudVacaciones', align: 'left',class: "headerTableColor"},
        { text: this.$t('lDateRequest'), value: 'solicitudesVacaciones.fechaAlta', align: 'left',class: "headerTableColor"},
        { text: this.$t('lNumPeriod'), value: 'periodosVacaciones', align: 'left', filterable: false,class: "headerTableColor"},
        { text: this.$t('lVacationTotalDays'), value: 'diasTotalesConsumidos' , align: 'start', filterable: false,class: "headerTableColor"},
        { text: this.$t('tValidate'),value: 'validar', align: 'left', filterable: false,class: "headerTableColor"},

      ],

      headersSolape: [
        { text: this.$t('lCodeEmployee'), value: 'empleado.idCiaEmpleado',align: 'left',class: "headerTableColor"},
        { text: this.$t('lEmployee'), value:'empleado', align: 'left',class: "headerTableColor"},
        { text: this.$t('lVacationPeriod'),value: 'periodosVacaciones', align: 'left',class: "headerTableColor"},
        { text: this.$t('lVacationTotalDays'),value: 'diasTotalesConsumidos' , align: 'left',class: "headerTableColor"},
        { text: this.$t('lState'), value:'estadoVacaciones', align: 'left',class: "headerTableColor"},
        { text: this.$t('tProjects'), value: 'idProyectos', align: 'left',class: "headerTableColor"},
        { text: this.$t('lOverlap'), value:'showSolape', align: 'left',class: "headerTableColor"},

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

    }
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    confirmaOperacionConTextArea(icon, title, message, label, textAreaValidation,textArea, persistent, buttonAcceptOrReject){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.labelTextArea = label
      this.flagTextArea = textArea
      this.textAreaValidation = textAreaValidation
      this.isPersistent = persistent
      this.buttonAccpetOrReject = buttonAcceptOrReject
      this.buttonYesOrNo = false
    },

    getFullName(empleado){
      return empleado.idCiaEmpleado + ' - ' + empleado.nombre + ' ' + empleado.primerApellido + ' ' + empleado.segundoApellido
    },
    getDataEmpleado(empleado){
      return{
        idCiaEmpleado: empleado.idCiaEmpleado,
        nombreCompleto: empleado.nombre + ' ' + empleado.primerApellido + ' ' + empleado.segundoApellido
      }
    },
    filterSearchFunction(search) {
      this.search = search
    },
    getValidations () {
      this.validacion = []
      vacacionesService.getValidateByPL()
          .then((response) => {
            try{
              this.validacion = response.data
              if(this.validacion.length === 0){
                this.gestionAvisos('warning',  this.$t('tInfoAlert'), this.$t('lNoHolidaysValidation'),
                    false, false)
              }
            }catch (e) {
              console.log(e)
            }

          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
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
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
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
      if(solicitud!==null){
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
      /*mostrarSolicitudConfirmarOperacionButtonStyle('question',this.$t('tHolidaysValidation'),this.$t('lHolidaysValidationAccept'),
          this.$t('bCancel'),this.$t('bAccept'),
          'swal-button-cancel','swal-button-accept-primary')*/
          this.gestionAvisos('question', this.$t('tHolidaysValidation'),this.$t('lHolidaysValidationAccept'),
          true, true)
          this.$refs.modalDialog.popUpPromise()
            .then((result) => {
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
        //gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lValidated'))
        this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lValidated'), false, false)
        this.recargarVistaSolicitudes()
      })
      .catch((error) => {
        this.dialogLoadSpinner=false
        this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        this.recargarVistaSolicitudes()
      })
    },
    confirmarRechazo(){
      /*mostrarSolicitudConfirmarOperacionConTextArea('question',this.$t('tHolidaysReject'),this.$t('lHolidaysValidationReject'),
          this.$t('lVacationRefuseTextAreaMessage'),this.$t('lVacationRefuseTextAreaMessageCanNotBeEmpty'),
          this.$t('bCancel'),this.$t('bReject'))*/
          this.confirmaOperacionConTextArea('question', this.$t('tHolidaysReject'), this.$t('lHolidaysValidationReject'),
               this.$t('lVacationRefuseTextAreaMessage'),this.$t('lVacationRefuseTextAreaMessageCanNotBeEmpty'),
              true, true, true)

          this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            //Reseteo parámetros dialog
            this.textAreaValidation = ''
            this.flagTextArea = false
            this.buttonAccpetOrReject = false

            if (result.isConfirmed) {
              this.rechazarSolicitud(result.value)
            }
          })
    },
    rechazarSolicitud(comentario){
      this.dialogLoadSpinner = true
      vacacionesService.responseValidationRequestFormPL(this.currentIdSolicitud,false, comentario).
      then(() => {
        this.dialogLoadSpinner=false
        //gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRejected'))
        this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRejected'), false, false)
        this.recargarVistaSolicitudes()
      })
      .catch((error) => {
        this.dialogLoadSpinner=false
        this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        this.recargarVistaSolicitudes()
      })
    },


    /**
     * Mét0do que renderiza el contenido del array de días para pintar cada uno del color que
     * corresponde
     */
    customDayRendererLight: function(element,  date){
      let today = new Date()
      let isWeekend = date.getDay() === 0 || date.getDay() === 6
      let workdayDaysBetweenToday = this.calculateWorkdaysBetweenDates(date, today)
      let intensiveWorkingDay = date.getMonth() === 6 || date.getMonth() === 7
      let eventsList = this.dataSourceCalendar.filter(item =>
          new Date(item.startDate).setHours(0) <= new Date(date).setHours(0)
          && new Date(date).setHours(0) <= new Date(item.endDate).setHours(0))

      element.style.color = '#000000';

      if(intensiveWorkingDay){
        element.parentElement.style.backgroundColor= '#F3F7FB'
      }

      for(let dataSourceItem of eventsList){

        switch(dataSourceItem.name){
          case DIA_SOLICITADO:
            element.parentElement.style.backgroundColor = COLOR_DIA_SOLICITADO;
            element.style.color = '#FAE743'
            element.parentElement.className = "day disabled";
            element.parentElement.dayTipe = DIA_SOLICITADO;
            break;
          case DIA_FESTIVO:
            element.parentElement.style.backgroundColor = COLOR_DIA_FESTIVO;
            element.style.color = 'rgb(245, 32, 124)'
            element.parentElement.className = "day disabled";
            element.parentElement.dayTipe = DIA_FESTIVO;
            break;

          case ESTADO_DISFRUTADA || ESTADO_DISFRUTADA_PENDIENTE || ESTADO_VALIDADA:
            element.parentElement.style.backgroundColor = 'rgb(5, 148, 79, 0.4)'
            element.style.color = '#97C04C';
            element.parentElement.className = "day disabled"
                break;
          case DIA_FUTURE:
            element.parentElement.style.backgroundColor = COLOR_DIA_FUTURE;
            element.style.color = 'rgb(2, 111, 193)';
            element.parentElement.className = "day disabled";
            element.parentElement.dayTipe = DIA_FUTURE;
            break;
          case DIA_CADUCIDAD:
            element.parentElement.style.backgroundColor = COLOR_DIA_CADUCIDAD;
            element.style.color = 'rgb(0,0,0)'
            element.parentElement.className = "day disabled";
            element.parentElement.dayTipe = DIA_CADUCIDAD;
            break;
          case ESTADO_SOLICITUD_COMP:
            if (element.parentElement.dayTipe === DIA_SOLICITADO){
              element.parentElement.style.backgroundColor = COLOR_DIA_COINCIDENTE;
              element.style.color = 'rgb(9, 203, 227)'
            }else{
              element.parentElement.style.backgroundColor = COLOR_SOLICITUD_COMPANERO;
              element.style.color = '#ED8A00'
            }
            element.parentElement.className = "day disabled"
            break;
          default:
            break;
        }
      }

      if(isWeekend){
        //element.style.color = 'red'
        element.style.backgroundColor='rgb(196, 196, 196, 0.1)'
      }

      if(workdayDaysBetweenToday > 10){
        element.parentElement.className = "day disabled"
      }
    },
    customDayRendererDark: function(element,  date){
      let today = new Date()
      let isWeekend = date.getDay() === 0 || date.getDay() === 6
      let workdayDaysBetweenToday = this.calculateWorkdaysBetweenDates(date, today)
      let intensiveWorkingDay = date.getMonth() === 6 || date.getMonth() === 7

      let eventsList = this.dataSourceCalendar.filter(item =>
          new Date(item.startDate).setHours(0) <= new Date(date).setHours(0)
          && new Date(date).setHours(0) <= new Date(item.endDate).setHours(0))

      element.style.color = '#ffffff';

      if(intensiveWorkingDay){
        element.style.backgroundColor= '#123142'
      }

      for(let dataSourceItem of eventsList){

        switch(dataSourceItem.name){
          case DIA_SOLICITADO:
            element.parentElement.style.backgroundColor = COLOR_DIA_SOLICITADO;
            element.style.color = 'rgb(250, 231, 67)'
            element.parentElement.className = "day disabled";
            element.parentElement.dayTipe = DIA_SOLICITADO;
            break;
          case DIA_FESTIVO:
            element.parentElement.style.backgroundColor = 'rgb(245, 32, 124, 0.4)';
            element.style.color = 'rgb(245, 32, 124)'
            element.parentElement.className = "day disabled";
            element.parentElement.dayTipe = DIA_FESTIVO;
            break;
          case DIA_FUTURE:
            element.parentElement.style.backgroundColor = 'rgb(2, 140, 245, 0.4)';
            element.style.color = '#C2E5FF';
            element.parentElement.className = "day disabled";
            element.parentElement.dayTipe = DIA_FUTURE;
            break;
          case DIA_CADUCIDAD:
            element.parentElement.style.backgroundColor = COLOR_DIA_CADUCIDAD;
            element.style.color = 'rgb(255,255,255)'
            element.parentElement.className = "day disabled";
            element.parentElement.dayTipe = DIA_CADUCIDAD;
            break;
          case ESTADO_SOLICITUD_COMP:
            if (element.parentElement.dayTipe === DIA_SOLICITADO){
              element.parentElement.style.backgroundColor = COLOR_DIA_COINCIDENTE;
              element.style.color = 'rgb(9, 203, 227)'
            }else{
              element.parentElement.style.backgroundColor = COLOR_SOLICITUD_COMPANERO;
              element.style.color = '#ED8A00'
            }
            element.parentElement.className = "day disabled"
            break;
          default:
            break;
        }
      }



      if(isWeekend){
        element.style.backgroundColor= '#0A1A26'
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
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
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
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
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
    elementsTable(){
      let elements = []

      this.validacion.forEach(function(item){
        let object = {empleado: item.empleado}
        let solicitudes = []
        item.validacionesVacacionesDTOList.forEach(function(solicitud){
          solicitud['diasTotalesConsumidos'] =
              solicitud.solicitudesVacaciones.diasPasadoConsumidos +
              solicitud.solicitudesVacaciones.diasPresenteConsumidos +
              solicitud.solicitudesVacaciones.diasSobreEsfuerzoConsumidos
          solicitudes.push(solicitud)
        })
        object['validacionesVacacionesDTOList']=solicitudes
        elements.push(object)
      }
      )
      return elements
    },
    elementsOverflow(){
      let elements = []
      this.solapesList.forEach(function (item){
        let days = 0
        item.periodosVacaciones.forEach(function(periodo){
          let fechaInicio = new Date(periodo.fechaInicio)
          let fechaFin = new Date(periodo.fechaFin)
          let diferencia = fechaFin - fechaInicio
          days = Math.floor(diferencia /(1000 * 60 * 60 * 24) + 1)
        })
        let object = {
          empleado: item.empleado,
          estadoVacaciones: item.estadoVacaciones,
          idProyectos: item.idProyectos,
          idSolicitudVacaciones: item.idSolicitudVacaciones,
          showSolape: item.showSolape,
          periodosVacaciones: item.periodosVacaciones,
          diasTotalesConsumidos: days,
        }
        elements.push(object)

      })
      return elements
    },
    isDark(){
      return this.$vuetify.theme.dark
    }
  },
  mounted () {
      this.getValidations()
  },
  created (){
    this.fetchVacationCalendar()
  }
}
</script>
