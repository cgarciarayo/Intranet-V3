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
                      v-for="(item,index) in validacionManager"
                      :key="index"
                  >
                    <v-list-item-content>
                      <v-list-item-title v-text="item.empleado.idCiaEmpleado + ' - ' +
                      item.empleado.nombre + ' ' + item.empleado.primerApellido + ' ' + item.empleado.segundoApellido">
                        </v-list-item-title>
                      <v-data-table
                          :headers="headers"
                          :items="item.validacionesVacacionesDTOList"
                          :search="search"
                          :loading="loadingData"
                          :loading-text="$t('lLoading')"
                          sort-by="fechaAlta"
                          :footer-props="footerProps"
                      >
                        <!--          Personalización de columna de acciones con los botones de edición y baja-->
                        <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
                            {{getFechaConFormato(item.solicitudesVacaciones.fechaAlta)}}
                        </template>

                        <template v-slot:[`item.periodosVacaciones`]="{item}" >
                          <v-list-item v-for="(periodo,indexPeriodo) in item.periodosVacaciones"
                                       :key="indexPeriodo" style="padding: 0 0 0 0;">
                            <v-list-item-content>
                              <span >
                                {{periodo.fechaInicio}} - {{ periodo.fechaFin}}
                              </span>
                            </v-list-item-content>
                          </v-list-item>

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
  data () {
    return {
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
        { text: this.$t('lCodeRequest'), value: 'solicitudesVacaciones.idSolicitudVacaciones', align: 'left'},
        { text: this.$t('lDateRequest'), value: 'solicitudesVacaciones.fechaAlta', align: 'left'},
        { text: this.$t('lPeriod'), value: 'periodosVacaciones', align: 'left'},
        { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width: '25%' }

      ],
      loadingData: false,
      showCalendar: false,
    }
  },
  methods: {
    getValidations () {
      this.validacionManager = []
      this.loadingData = true
      vacacionesService.getValidateByManager()
        .then((response) => {
          this.validacionManager = response.data
          this.loadingData = false
          console.log(this.validacionManager[0])
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },

    selProyecto(pr){
      this.prSeleccionado = pr.key
      let index = this.validacionManager.findIndex(item =>
          item.key.idProyecto === this.prSeleccionado.idProyecto)

      for(let elem of this.validacionManager[index].value){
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
      let index = this.validacionManager.findIndex(item =>
          item.key.idProyecto === this.prSeleccionado.idProyecto)

      for(let elem of this.validacionManager[index].value) {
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
    getFechaConFormato(date){
      if(date === null){
        return null
      }
      let dateObject = new Date(date)

      return dateObject.toLocaleDateString(this.$t('lDateStringFormat').toString())
    },

  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    },
  },
  mounted () {
      this.getValidations()
      // this.getValidateByManager()
      // this.getValidateByRRHH()
  },
}
</script>
<style>

</style>
