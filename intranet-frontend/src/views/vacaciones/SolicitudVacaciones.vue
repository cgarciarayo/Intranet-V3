<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >
      <!-- Registro de las vacaciones -->
      <v-container fluid v-show="!showCalendar">
        <v-row>
          <v-col cols="12" md="9">
            <v-card tile elevation="4">
              <v-row>
                <v-col>
                  <div class="ma-5">
                    <v-card-title>
                      <v-icon large>event</v-icon>
                      <v-card-title style="font-size:3ex">
                        <span>{{ $t('tListRequests') }}</span>
                      </v-card-title>
                      <v-spacer></v-spacer>
                      <v-btn
                          right
                          color="primary"
                          @click="showCalendar = true"
                      >
                        <v-icon medium>mdi-plus</v-icon>
                        <span>{{ $t('bRequest') }}</span>
                      </v-btn>
                    </v-card-title>
                    <v-card-title>
                      <v-text-field
                          v-model="search"
                          class="mr-6"
                          append-icon="mdi-magnify"
                          :label="$t('lFilterRequest')"
                          single-line
                          hide-details
                      ></v-text-field>
                      <v-spacer></v-spacer>
                      <v-spacer></v-spacer>
                    </v-card-title>
                    <v-divider></v-divider>
                    <v-data-table
                        :headers="headers"
                        :items="elements"
                        :search="search"
                        :loading="loadingData"
                        :loading-text="$t('lLoading')"
                        sort-by="fechaAlta"
                        :footer-props="footerProps"
                    >
                    </v-data-table>
                  </div>
                </v-col>
              </v-row>
            </v-card>
          </v-col>
          <v-col cols="12" md="3">
            <v-card tile elevation="4">
              <v-card-title>
                <v-card-text align="center" style="font-size:3ex">
                  <span>{{ $t('tDaysConsumed') }}</span>
                </v-card-text>
              </v-card-title>
              <v-card-text align="center">
                <template v-if="this.totalDays==-1">
                  <v-progress-circular justify="center"
                                       :size="60"
                                       color="primary"
                                       indeterminate
                  ></v-progress-circular>
                </template>
                <template v-else>
                <span style="color:black">
                  <span style="font-size:10ex">{{ this.consumedDays }}</span>
                </span>
                  <span style="font-size:5ex">/{{ this.totalDays }}</span>
                </template>
              </v-card-text>
            </v-card>
          </v-col>
        </v-row>
      </v-container>

      <!-- Calendario para solicitar los días de vacaciones -->
      <v-card v-show="showCalendar">
        <v-card-text>
          <v-row>
            <v-col cols="3">
              <v-text-field
                  type="text"
                  readonly
                  outlined
                  :value="$t('lPendingVacationsPast') + ': ' +  consumedDays"
              >
              </v-text-field>
              <v-text-field
                  :label="$t('lPendingVacationsPresent')"
                  type="text"
                  readonly
                  outlined
                  :value="consumedDays"
              >
              </v-text-field>
            </v-col>
            <v-col cols="9">
              <v-row>
                <v-col align-self="center">
                  <div class="ma-5" style="font-size:3ex" align="center">
                    <span>{{ $t('tDaySpecial')}}</span>
                  </div>
                </v-col>
              </v-row>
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
            </v-col>
          </v-row>
          <v-row>
            <v-col class="ma-5 mt-0">
              <v-card elevation="5">
                <Calendar
                    style="height: 500px"
                    :data-source="dataSource"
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
              </v-card>
            </v-col>
          </v-row>
          <v-row>
            <v-col class="col-12 text-right">
              <v-btn
                  class="ma-5"
                  @click="cancelarSolicitud"
              >
                {{ $t('bCancel') }}
              </v-btn>
              <v-btn
                  class="ma-5"
                  color="primary"
                  @click="guardarSolicitud"
              >
                {{ $t('bSave') }}
              </v-btn>
            </v-col>
          </v-row>
        </v-card-text>
      </v-card>
    </div>
  </div>
</template>


<script>

import { solicitudVacacionesService } from '@/services/vacaciones/solicitudVacaciones.service'
import Calendar from 'v-year-calendar'
import '@/views/mantenimiento/calendario/CalendarioLanguage'

var currentYear = new Date().getFullYear();

export default {
  components: {
    Calendar
  },
  data () {
    return {
      elements: [],
      loadingData: true,
      dataSource: [],
      peticionesVacacionesArray: [],
      totalDays: -1,
      consumedDays: -1,
      peticionVacacionesItem: {
        idPeticionesVacaciones: -1,
        idCiaEmpleado: null,
        idEstadoVacaciones: null,
        fechaInicio: null,
        fechaFin: null,
        descripcion: '',
      },
      peticionVacacionesItemDefault: {
        idPeticionesVacaciones: -1,
        idCiaEmpleado: null,
        idEstadoVacaciones: null,
        fechaInicio: null,
        fechaFin: null,
        descripcion: '',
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
        { text: this.$t('lState'), value: 'estadoVacaciones.descripcion', width: '30%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' }

      ],
      showCalendar: false,
    }
  },
  methods: {
    clickDay(event){

      let item = {}

      this.peticionVacacionesItem.fechaInicio = event.date
      this.peticionVacacionesItem.fechaFin = event.date
      Object.assign(item, this.peticionVacacionesItem)

      this.peticionesVacacionesArray.push(item)

      let day = {
            startDate: event.date,
            endDate: event.date,
            color: "#9E9E9E",
      }
      this.dataSource.push(day)



    },
    cancelarSolicitud(){
      this.showCalendar = false

    },
    guardarSolicitud(){
      this.showCalendar = false

      solicitudVacacionesService.saveRequests(this.peticionesVacacionesArray)
          .then((response) => {
            this.showCalendar = false
            this.peticionesVacacionesArray = []
            this.dataSource = []
            this.elements = response.data()
          })
          .catch((error) => {
            this.showErrorMessage()
          })
    },
    obtenerSolicitudes () {
      this.elements = []
      solicitudVacacionesService.getRequests()
        .then((response) => {
          this.elements = response.data
          this.loadingData = false
        })
        .catch((error) => {
          this.showErrorMessage()
        })
    },
    transformData (list) {
      this.peticionesVacacionesArray = []
      for (let dates of list) {
        dates.fechaInicio = dates.fechaInicio.split('-').reverse().join('/')
        dates.fechaFin = dates.fechaFin.split('-').reverse().join('/')
        this.peticionesVacacionesArray.push(dates)
      }
      return this.peticionesVacacionesArray
    },
    getTotalVacations () {
      this.totalDays = -1
      solicitudVacacionesService.getTotalVacations()
        .then((response) => {
          console.log('totalVacations:' + this.totalDays + 'response:' + response)
          this.totalDays = response.data
        })
        .catch((error) => {
          console.log(error)
          this.showErrorMessage()
        })
    },
    getConsumedVacations () {
      this.consumedDays = -1
      solicitudVacacionesService.getConsumedVacations()
        .then((response) => {
          console.log('consumedVacations:' + this.consumedDays + 'response:' + response)
          this.consumedDays = response.data
        })
        .catch((error) => {
          console.log(error)
          this.showErrorMessage()
        })
    },
    showErrorMessage () {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
      })
    },
  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    }
  },
  mounted () {
      this.obtenerSolicitudes()
      //this.getTotalVacations()
      //this.getConsumedVacations()
  }
}
</script>