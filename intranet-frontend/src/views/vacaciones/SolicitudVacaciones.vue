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
                      <span>{{ $t('tListRequests') }} - {{this.elements[0].idCiaEmpleado}}</span>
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
            <v-progress-circular justify="center"
                  :size="60"
                  color="primary"
                  indeterminate
            ></v-progress-circular>
            </v-card-text>
          </v-card>
        </v-col>
      </v-row>
      </template>
      <!-- Calendario para solicitar los días de vacaciones -->
      <template v-else>
        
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
          console.log(this.elements)
        })
        .catch((error) => {
          console.log(error)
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
  }
}
</script>
