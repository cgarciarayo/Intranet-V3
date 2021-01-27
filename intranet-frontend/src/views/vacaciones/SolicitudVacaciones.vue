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
                        :items="hollidayRequestOld"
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
                <template v-if="this.totalHollidays==-1">
                  <v-progress-circular justify="center"
                                       :size="60"
                                       color="primary"
                                       indeterminate
                  ></v-progress-circular>
                </template>
                <template v-else>
                <span style="color:black">
                  <span style="font-size:10ex">{{ this.expentHollidays }}</span>
                </span>
                  <span style="font-size:5ex">/{{ this.totalHollidays }}</span>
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
                  :value="$t('lPendingVacationsPast') + ': ' +  expentHollidays"
              >
              </v-text-field>
              <v-text-field
                  :label="$t('lPendingVacationsPresent')"
                  type="text"
                  readonly
                  outlined
                  :value="expentHollidays"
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
                  @click="cancelHollidayRequest"
              >
                {{ $t('bCancel') }}
              </v-btn>
              <v-btn
                  class="ma-5"
                  color="primary"
                  @click="saveHollidayRequests"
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
      hollidayRequestOld: [],
      hollidayRequestNew: [],
      loadingData: true,
      dataSource: [],
      totalHollidays: -1,
      expentHollidays: -1,
      hollidayRequestItem: {
        idPeticionesVacaciones: -1,
        idCiaEmpleado: null,
        idEstadoVacaciones: null,
        fechaInicio: null,
        fechaFin: null,
        descripcion: null,
      },
      hollidayRequestItemDefault: {
        idPeticionesVacaciones: -1,
        idCiaEmpleado: null,
        idEstadoVacaciones: null,
        fechaInicio: null,
        fechaFin: null,
        descripcion: null,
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

      this.hollidayRequestItem.fechaInicio = event.date
      this.hollidayRequestItem.fechaFin = event.date
      Object.assign(item, this.hollidayRequestItem)

      this.hollidayRequestNew.push(item)

      let day = {
            startDate: event.date,
            endDate: event.date,
            color: "#9E9E9E",
      }
      this.dataSource.push(day)



    },
    cancelHollidayRequest(){
      this.showCalendar = false

    },
    saveHollidayRequests(){
      if (this.hollidayRequestNew.length === 0) return

      this.showCalendar = false
      solicitudVacacionesService.saveRequests(this.hollidayRequestNew)
          .then((response) => {
            this.showSuccessMessage("Peticion de vacaciones borrada correctamente")
            this.getHollidayRequests()
          })
          .catch((error) => {
            this.showErrorMessage()
          })
    },

    deleteHollidayRequest(){
      solicitudVacacionesService.deleteRequest(this.hollidayRequestItem.idPeticionesVacaciones)
          .then(() => {
            Object.assign(this.hollidayRequestItem, this.hollidayRequestItemDefault)
            this.showSuccessMessage("Peticion de vacaciones borrada correctamente")
            this.getHollidayRequests()
          })
          .catch((error) => {
            this.showErrorMessage()
          })
    },
    getHollidayRequests () {
      this.hollidayRequestOld = []
      solicitudVacacionesService.getRequests()
        .then((response) => {
          this.hollidayRequestOld = response.data
          this.loadingData = false
        })
        .catch((error) => {
          this.showErrorMessage()
        })
    },

    getTotalHollidays () {
      this.totalHollidays = -1
      solicitudVacacionesService.getTotalVacations()
        .then((response) => {
          this.totalHollidays = response.data
        })
        .catch((error) => {
          console.log(error)
          this.showErrorMessage()
        })
    },
    getExpentHollidays () {
      this.expentHollidays = -1
      solicitudVacacionesService.getConsumedVacations()
        .then((response) => {
          console.log('consumedVacations:' + this.expentHollidays + 'response:' + response)
          this.expentHollidays = response.data
        })
        .catch((error) => {
          console.log(error)
          this.showErrorMessage()
        })
    },
    deleteItem (item) {
      Object.assign(this.hollidayRequestItem, item)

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
          this.deleteHollidayRequest()
        } else if (result.isDismissed) {
          Object.assign(this.hollidayRequestItem, this.hollidayRequestItemDefault)
        }
      })
    },
    showErrorMessage () {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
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
      this.getHollidayRequests()
      this.getTotalHollidays()
      this.getExpentHollidays()
  }
}
</script>