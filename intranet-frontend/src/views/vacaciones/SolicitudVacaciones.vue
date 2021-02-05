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
                    :items="vacationRequestsOld"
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
                                color="primary"
                                v-bind="attrs"
                                v-on="on"
                        >
                          {{item.estadoVacaciones.estado}}
                        </v-chip>
                      </template>
                      <span>{{item.estadoVacaciones.descripcion}}</span>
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
                          :data-source="calendarDays"
                          :language="$i18n.locale"
                          :min-date="new Date(new Date().getFullYear()-1,0,1)"
                          :max-date="new Date(new Date().getFullYear()+1,11,31)"
                          :disabled-week-days="[0,6]"
                          :enable-range-selection="true"
                          render-style="background"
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
                        @click="cancelVacationRequest"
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

          <v-col>

            <!-- Cards de contadores de vacaciones -->
            <v-card class="text-center">
              <v-card-title style="font-size:3ex" class="justify-center">
                <span>{{ $t('tDaysConsumed') }}</span>
              </v-card-title>
              <v-card-text style="color:black" v-show="totalVacationDays>=0">
                <span style="font-size:10ex">{{ this.expentVacationDays }}</span>
                <span style="font-size:5ex; color:gray">/{{ this.totalVacationDays }}</span>
              </v-card-text>
              <v-progress-circular
                  v-show="totalVacationDays==-1"
                  justify="center"
                  :size="60"
                  color="primary"
                  indeterminate
              >
              </v-progress-circular>
            </v-card>
            <v-card class="text-center">
              <v-card-title style="font-size:3ex" class="justify-center ma-3">
                <span>{{ $t('lPendingDays') + (new Date().getFullYear()-1)}}</span>
              </v-card-title>
              <v-card-text style="color:black" v-show="totalVacationDays>=0">
                <span style="font-size:10ex">{{ expentVacationDays }}</span>
              </v-card-text>
              <v-progress-circular
                  v-show="totalVacationDays==-1"
                  justify="center"
                  :size="60"
                  color="primary"
                  indeterminate
              >
              </v-progress-circular>
            </v-card>
            <v-card class="text-center">
              <v-card-title style="font-size:3ex" class="justify-center ma-3">
                <span>{{ $t('lPendingDays') + (new Date().getFullYear())}}</span>
              </v-card-title>
              <v-card-text style="color:black" v-show="totalVacationDays>=0">
                <span style="font-size:10ex">{{ expentVacationDays }}</span>
              </v-card-text>
              <v-progress-circular
                  v-show="totalVacationDays==-1"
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

import { solicitudVacacionesService } from '@/services/vacaciones/solicitudVacaciones.service'
import Calendar from 'v-year-calendar'
import '@/views/mantenimiento/calendario/CalendarioLanguage'
import {gestionarErrores} from "@/mixins/gestionAvisos";

export default {
  components: {
    Calendar
  },
  data () {
    return {
      vacationRequestsOld: [],
      vacationRequestsNew: [],
      loadingData: true,
      calendarDays: [],
      totalVacationDays: -1,
      expentVacationDays: -1,
      vacationRequestItem: {
        idPeticionesVacaciones: -1,
        idCiaEmpleado: null,
        idEstadoVacaciones: null,
        fechaInicio: null,
        fechaFin: null,
        descripcion: null,
        nombre: null,
      },
      vacationRequestItemDefault: {
        idPeticionesVacaciones: -1,
        idCiaEmpleado: null,
        idEstadoVacaciones: null,
        fechaInicio: null,
        fechaFin: null,
        descripcion: null,
        nombre: null,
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
        { text: this.$t('lState'), value: 'estadoVacaciones', width: '30%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' }

      ],
      showCalendar: false,
    }
  },
  methods: {
    clickDay(event){
      let item = {}

      debugger
      this.vacationRequestItem.fechaInicio = event.date
      this.vacationRequestItem.fechaFin = event.date
      Object.assign(item, this.vacationRequestItem)

      this.vacationRequestsNew.push(item)

      let day = {
            startDate: event.date,
            endDate: event.date,
            color: "#9E9E9E",
      }
      this.calendarDays.push(day)

    },
    cancelVacationRequest(){
      this.showCalendar = false

    },
    saveVacationRequests(){
      if (this.vacationRequestsNew.length === 0) return

      solicitudVacacionesService.saveRequests(this.vacationRequestsNew)
          .then((response) => {
            this.showSuccessMessage("Peticion de vacaciones guardada correctamente")
            this.getVacationRequests()
            this.showCalendar = false
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    deleteVacationRequest(){
      solicitudVacacionesService.deleteRequest(this.vacationRequestItem.idPeticionesVacaciones)
          .then(() => {
            Object.assign(this.vacationRequestItem, this.vacationRequestItemDefault)
            this.showSuccessMessage("Peticion de vacaciones borrada correctamente")
            this.getVacationRequests()
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    getVacationRequests () {
      this.vacationRequestsOld = []
      solicitudVacacionesService.getRequests()
        .then((response) => {
          this.vacationRequestsOld = response.data
          this.loadingData = false
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    getTotalVacationDays () {
      this.totalVacationDays = -1
      solicitudVacacionesService.getTotalVacations()
        .then((response) => {
          this.totalVacationDays = response.data
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    getExpentVacationDays () {
      this.expentVacationDays = -1
      solicitudVacacionesService.getConsumedVacations()
        .then((response) => {
          console.log('consumedVacations:' + this.expentVacationDays + 'response:' + response)
          this.expentVacationDays = response.data
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    getVacationCalendar () {
      solicitudVacacionesService.getVacationCalendar()
          .then((response) => {
            this.paintVacationCalendar(response.data, this.vacationRequestsOld)
            this.showCalendar = true
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    paintVacationCalendar(diasFestivos, solicitudesVacaciones){
      let day= {
        startDate: null,
        endDate: null,
        color: null,
      }

      for (let i = 0; i < diasFestivos['listaDias'].length; i++) {
        if (diasFestivos['listaDias'][i].nombre === "Dia Future") {
          day.color = '#5DADE2'
          day.startDate = new Date(diasFestivos['listaDias'][i].fechaInicio)
          day.endDate = new Date(diasFestivos['listaDias'][i].fechaFin)
          this.calendarDays.push(day)
          day = Object.assign({},{})
        }
        if (diasFestivos['listaDias'][i].nombre === "Dia Festivo") {
          day.color = '#D98880'
          day.startDate = new Date(diasFestivos['listaDias'][i].fechaInicio)
          day.endDate = new Date(diasFestivos['listaDias'][i].fechaFin)
          this.calendarDays.push(day)
          day = Object.assign({},{})
        }
      }
      for (let i = 0; i < diasFestivos['listaDias'].length; i++) {
        if (diasFestivos['listaDias'][i].nombre === "Caducidad") {
          day.color = '#546E7A'
          day.startDate = new Date(diasFestivos['listaDias'][i].fechaInicio)
          day.endDate = new Date(diasFestivos['listaDias'][i].fechaFin)
          this.calendarDays.push(day)
          day = Object.assign({},{})
        }
      }
      for (let i = 0; i < solicitudesVacaciones.length; i++) {
        if (solicitudesVacaciones[i].estadoVacaciones.estado[0] === "V" ||
            solicitudesVacaciones[i].estadoVacaciones.estado[0] === "D") {
          day.color = '#2ECC71'
          day.startDate = new Date(solicitudesVacaciones[i].fechaInicio)
          day.endDate = new Date(solicitudesVacaciones[i].fechaFin)
          this.calendarDays.push(day)
          day = Object.assign({},{})
        }
        if (solicitudesVacaciones[i].estadoVacaciones.estado[0] === "P") {
          day.color = '#F4D03F'
          day.startDate = new Date(solicitudesVacaciones[i].fechaInicio)
          day.endDate = new Date(solicitudesVacaciones[i].fechaFin)
          this.calendarDays.push(day)
          day = Object.assign({},{})
        }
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
          this.deleteVacationRequest()
        } else if (result.isDismissed) {
          Object.assign(this.vacationRequestItem, this.vacationRequestItemDefault)
        }
      })
    },
    showSuccessMessage (message) {
      this.$swal({
        icon: 'success',
        title: this.$t('tOkAlert'),
        text: message
      })
    },
  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    }
  },
  mounted () {
      this.getVacationRequests()
      this.getTotalVacationDays()
      this.getExpentVacationDays()
  }
}
</script>
<style>
.month-container{
  margin-bottom: 40px;
}
</style>
