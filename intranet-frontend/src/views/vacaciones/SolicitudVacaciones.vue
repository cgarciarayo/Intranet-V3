<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >
      <!-- Registro de las vacaciones -->
      <template v-if="!this.showCalendar">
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
                    @click="requestVacation()"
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
                  :loading="this.elements.length === 0?true:false"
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
      </template>
      <!-- Calendario para solicitar los días de vacaciones -->
      <template v-else>
        <v-row>
          <v-col cols="12" md="12">
            <v-card tile elevation="4" align="right">
              <div class="ma-5" style="font-size:3ex" align="center">
                <span>{{ "Días especiales" }}</span>
              </div>
              <v-row style="width:100%; margin:auto" align="center">
                <v-col class="text-center pa-3">
                  Días Validados/Disfrutados
                  <span style="background-color:#2ECC71; padding-left:19px; margin-left:5px"></span>
                </v-col>
                <v-col class="text-center pa-3">
                  Días solicitados
                  <span style="background-color:#F4D03F; padding-left:19px; margin-left:5px"></span>
                </v-col>
                <v-col class="text-center pr-0">
                  Días Future
                  <span style="background-color:#5DADE2;  padding-left:19px; margin-left:5px"></span>
                </v-col>
                <v-col  class="text-center pl-0 pr-0">
                  Días Festivos
                  <span style="background-color:#D98880; padding-left:19px; margin-left:5px"></span>
                </v-col>
                <v-col class="text-center pl-0 pr-0">
                  Caducidad
                  <span id="span" style="background-color:white; border: 1px solid #000000; padding-left:19px; margin-left:5px" ></span>
                </v-col>
              </v-row>
              <div class="ma-5 mt-0">
                <v-card elevation="5">
                  <div v-show="oficina === '1'">
                    <div class="text-h5 pa-3">Madrid</div>
                      <Calendar
                        style="height: 500px"
                        :data-source="dataSourceMadrid"
                        :language="language"
                        :min-date="minDate"
                        :max-date="maxDate"
                        :enable-range-selection="true"
                        render-style="background"
                        :round-range-limits="true"
                        :enable-context-menu="true"
                        @click-day="diaSeleccionado"
                      >
                      </Calendar>
                  </div>
                  <div v-show="oficina === '2'">
                    <div class="text-h5 pa-3">Cuenca</div>
                      <Calendar
                        style="height: 500px"
                        :data-source="dataSourceCuenca"
                        :language="language"
                        :min-date="minDate"
                        :max-date="maxDate"
                        render-style="background"
                        :round-range-limits="true"
                        @click-day="diaSeleccionado"
                      >
                      </Calendar>
                  </div>
                </v-card>
              </div>
            </v-card>
          </v-col>
        </v-row>
      </template>
      <v-card>
        <!-- Personalización de footer de tabla para locale -->
        <template v-slot:[`footer.page-text`]="props">
          {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
        </template>
      </v-card>
    </div>
  </div>
</template>

<script>

import { solicitudVacacionesService } from '@/services/vacaciones/solicitudVacaciones.service'

export default {
  data () {
    return {
      elements: [],
      datesArray: [],
      totalDays: -1,
      consumedDays: -1,
      search: '',
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      headers: [
        { text: this.$t('lStartDate'), value: 'fechaInicio'},
        { text: this.$t('lEndDate'), value: 'fechaFin'},
        { text: this.$t('lDescription'), value: 'descripcion'},
        { text: this.$t('lState'), value: 'estadoVacaciones.descripcion', width: '30%' }
      ],
      showCalendar: false,
    }
  },
  methods: {
    requestVacation () {
      this.showCalendar = true
    },
    getRequest () {
      this.elements = []
      solicitudVacacionesService.getRequest()
        .then((response) => {
          this.elements = this.transformData(response.data)
        })
        .catch((error) => {
          this.showErrorMessage()
        })
    },
    transformData (list) {
      this.datesArray = [] 
      for (let dates of list) {
        dates.fechaInicio = dates.fechaInicio.split('-').reverse().join('/')
        dates.fechaFin = dates.fechaFin.split('-').reverse().join('/')
        this.datesArray.push(dates)
      }
      return this.datesArray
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
      this.getRequest()
      this.getTotalVacations()
      this.getConsumedVacations()
  }
}
</script>