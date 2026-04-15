<template>
  <div>
    <v-card color="background3" elevation="0" class="rounded-xl cabeceraStyle">
      <v-row class="mt-5 mb-5 ml-0">
        <div v-if="pageTitle">
          <h2>{{ pageTitle }}</h2>
        </div>
      </v-row>
      <v-row class="mt-5 mb-5 ml-0">
        <div :class="{ 'text_white': !isDark, 'text_black': isDark }">
          <p> {{ texto15Dias }}</p>
        </div>
      </v-row>
      <v-row class="mt-5 mb-5 ml-n3">
        <v-col cols="2" class="mx-2" style=" min-width: 325px !important;">
          <v-card height="130px" class="vacacionesPendientesPast mt-2"
            style="background-color: rgb(9, 203, 227, 0.6); min-width: 325px !important;" rounded="xl" elevation="0">
            <v-row class="mx-2">
              <v-btn icon elevation="1" class="mt-6 mr-2 ml-2"
                style="background-color: rgb(8, 161, 180, 0.5); color: white">
                <v-icon>
                  mdi-calendar
                </v-icon>
              </v-btn>
              <h3 style="font-size:18px!important; color: white" class="mt-8">{{ $t('lPendingDays') + ' ' + (new
                Date().getFullYear() - 1) }}</h3>
            </v-row>
            <v-row>
              <v-card-text v-show="infoVacaciones.vacacionesTotal >= 0">
                <span style="font-size:4ex; color: white" class="ml-4">{{ infoVacaciones.vacacionesPasado }}</span>
                <v-tooltip bottom v-if="fechaCaducidad != null && avisoNotificacion() && infoVacaciones.vacacionesPasado > 0"
                  content-class="custom-tooltip">
                  <template v-slot:activator="{ on, attrs }">
                    <v-btn x-small icon elevation="1" class="ml-3 mb-3" color="primary" dark v-bind="attrs" v-on="on"
                      style="background-color: red; color: white">
                      <v-icon small style="color: white">
                        mdi-bell
                      </v-icon>
                    </v-btn>
                  </template>
                  <span>Tiene pendiente {{ infoVacaciones.diasVacacionesPasado }} días del año pasado que caducarán en
                    {{ fechaCaducidad != null ? fechaCaducidadFormatted : '' }}</span>
                </v-tooltip>
              </v-card-text>
            </v-row>
            <v-row class="justify-center mt-4">
              <v-progress-circular v-show="infoVacaciones.vacacionesPasado < 0" justify="center" :size="30" color="primary"
                indeterminate>
              </v-progress-circular>
            </v-row>
          </v-card>
        </v-col>
        <v-col v-if="infoVacaciones.vacacionesSobreesfuerzo > 0" cols="2" class="mx-2"
          style="min-width: 325px !important;">
          <v-card height="130px" class="mt-2" style="background-color: rgb(21, 125, 212); min-width: 325px !important;"
            rounded="xl" elevation="0">
            <v-row class="mx-2">
              <v-btn icon elevation="1" class="mt-6 mr-2 ml-2" style="background-color: rgb(10, 40, 64); color: white">
                <v-icon>
                  mdi-calendar
                </v-icon>
              </v-btn>
              <h3 style="font-size:18px!important; color: white" class="mt-8">{{ $t('lPendingOverexertionDays') }}</h3>
            </v-row>
            <v-row>
              <v-card-text v-show="infoVacaciones.vacacionesSobreesfuerzo > 0">
                <span style="font-size:4ex; color: white" class="ml-4">{{ infoVacaciones.vacacionesSobreesfuerzo }}</span>
              </v-card-text>
            </v-row>
            <v-row class="justify-center mt-4">
              <v-progress-circular v-show="infoVacaciones.vacacionesSobreesfuerzo < 0" justify="center" :size="30"
                color="primary" indeterminate>
              </v-progress-circular>
            </v-row>
          </v-card>
        </v-col>
        <!-- -->
        <v-col v-if="infoVacaciones.vacacionesFuturo > 0" cols="2" class="mx-2"
          style="min-width: 325px !important;">
          <v-card height="130px" class="mt-2" style="background-color: rgb(136, 84, 24, 0.6); min-width: 325px !important;"
            rounded="xl" elevation="0">
            <v-row class="mx-2">
              <v-btn icon elevation="1" class="mt-6 mr-2 ml-2" style="background-color: rgb(65, 39, 9, 0.5); color: white">
                <v-icon>
                  mdi-calendar
                </v-icon>
              </v-btn>
              <h3 style="font-size:18px!important; color: white" class="mt-8">{{ $t('lPendingDays') + ' ' + (new
                Date().getFullYear() + 1) }}</h3>
            </v-row>
            <v-row>
              <v-card-text v-show="infoVacaciones.vacacionesFuturo > 0">
                <span style="font-size:4ex; color: white" class="ml-4">{{ infoVacaciones.vacacionesFuturo }}</span>
              </v-card-text>
            </v-row>
            <v-row class="justify-center mt-4">
              <v-progress-circular v-show="infoVacaciones.vacacionesFuturo < 0" justify="center" :size="30"
                color="primary" indeterminate>
              </v-progress-circular>
            </v-row>
          </v-card>
        </v-col>
        <!-- -->
        <v-col cols="2" class="mx-2" style="min-width: 325px !important;">
          <v-card height="130px" class="mt-2"
            style="background-color: rgb(81, 180, 78, 0.6); min-width: 325px !important;" rounded="xl" elevation="0">
            <v-row class="mx-2">
              <v-btn icon elevation="1" class="mt-6 mr-2 ml-2"
                style="background-color: rgb(5, 148, 79, 0.5); color: white">
                <v-icon>
                  mdi-weather-partly-cloudy
                </v-icon>
              </v-btn>
              <h3 style="font-size:18px!important; color: white" class="mt-8">{{ $t('lPendingDays') + ' ' + (new
                Date().getFullYear()) }}</h3>
            </v-row>
            <v-row>
              <v-card-text v-show="infoVacaciones.vacacionesTotal >= 0">
                <span style="font-size:4ex; color: white" class="ml-4">{{ infoVacaciones.vacacionesPresente }}</span>
              </v-card-text>
            </v-row>
            <v-row class="justify-center mt-4">
              <v-progress-circular v-show="infoVacaciones.vacacionesPresente < 0" justify="center" :size="30"
                color="primary" indeterminate>
              </v-progress-circular>
            </v-row>
          </v-card>
        </v-col>

        <v-col cols="2" class="mx-2" style="min-width: 325px !important;">
          <v-card height="130px" class="mt-2"
            style="background-color: rgb(250, 231, 67, 0.8); min-width: 325px !important;" rounded="xl" elevation="0">
            <v-row class="mx-2">
              <v-btn icon elevation="1" class="mt-6 mr-2 ml-2" style="background-color: #EDD81B; color: white">
                <v-icon>
                  mdi-check
                </v-icon>
              </v-btn>
              <h3 style="font-size:18px!important; color: white" class="mt-8">{{ $t('tDaysEnjoyed') }}</h3>
            </v-row>
            <v-row>
              <v-tooltip content-class="custom-tooltip" top :max-width="300">
                <template v-slot:activator="{ on, attrs }">
                  <v-card-text
                    v-show="infoVacaciones.vacacionesTotal >= 0 && infoVacaciones.vacacionesTotal >=
                      (infoVacaciones.vacacionesPresente + infoVacaciones.vacacionesPasado + infoVacaciones.vacacionesSobreesfuerzo)"
                    v-bind="attrs" v-on="on">
                    <span style="font-size:4ex; color: white" class="ml-4">{{ infoVacaciones.vacacionesTotal -
                      (infoVacaciones.vacacionesPresente + infoVacaciones.vacacionesPasado
                        + infoVacaciones.vacacionesSobreesfuerzo) }}</span>
                  </v-card-text>
                </template>
                <span>{{ $t('lVacationDaysExplanation') }}</span>
              </v-tooltip>
            </v-row>
            <v-row class="justify-center mt-4">
              <v-progress-circular v-show="infoVacaciones.vacacionesTotal < 0 || 0 > (infoVacaciones.vacacionesTotal < (infoVacaciones.vacacionesPresente
                + infoVacaciones.vacacionesPasado + infoVacaciones.vacacionesSobreesfuerzo))" justify="center"
                :size="30" color="primary" indeterminate>
              </v-progress-circular>
            </v-row>
          </v-card>
        </v-col>

        <v-col cols="2" class="mx-2" style="min-width: 325px !important;">
          <v-card height="130px" class="mt-2"
            style="background-color: rgb(247, 101, 101, 0.8); min-width: 325px !important;" rounded="xl" elevation="0">
            <v-row class="mx-2">
              <v-btn icon elevation="1" class="mt-6 mr-2 ml-2" style="background-color: red; color: white">
                <v-icon>
                  mdi-close
                </v-icon>
              </v-btn>
              <h3 style="font-size:18px!important; color: white" class="mt-8">{{ $t('lExpiration') }}</h3>
            </v-row>
            <v-row>
              <v-card-text v-show="fechaCaducidad >= 0">
                <span style="font-size:4ex; color: white" class="ml-4">{{ fechaCaducidad != null ? fechaCaducidadFormatted
                  : '' }}</span>
              </v-card-text>
            </v-row>
            <v-row class="justify-center mt-4">
              <v-progress-circular v-show="!fechaCaducidad < 0" justify="center" :size="30" color="primary" indeterminate>
              </v-progress-circular>
            </v-row>
          </v-card>
        </v-col>
      </v-row>
      <v-row v-if="flagShowButton" class="d-flex justificacion-botonera">
        <v-btn color="primary" @click="request" class="mr-7 mb-5 mt-5">{{ $t('bRequest') }}</v-btn>
      </v-row>
    </v-card>
  </div>
</template>
<script>

export default {
  name: 'infoVacaciones',
  props: {
    pageTitle: { type: String },
    infoVacaciones: { Type: Object, required: true },
    addRequestFunction: { type: Function },
    fechaCaducidad: { type: Date },
    flagSolicitudVacacionesAdmin: { type: Boolean },
    flagShowButton: { Type: Boolean },
  },
  data() {
    return {
      texto15Dias: this.$t('lTextCalendar')
    }
  },
  methods: {
    request() {
      this.addRequestFunction()
    }
  },
  computed: {
    isDark() {
      return this.$vuetify.theme.dark
    },
    fechaCaducidadFormatted() {

      let numMonth = this.fechaCaducidad.getMonth()
      let year = this.fechaCaducidad.getFullYear()
      let month = null;
      let day = this.fechaCaducidad.getDate()

      switch (numMonth) {
        case 0:
          month = "Ene";
          break;
        case 1:
          month = "Feb";
          break;
        case 2:
          month = "Mar";
          break;
        case 3:
          month = "Abr";
          break;
        case 4:
          month = "May";
          break;
        case 5:
          month = "Jun";
          break;
        case 6:
          month = "Jul";
          break;
        case 7:
          month = "Ago";
          break;
        case 8:
          month = "Sep";
          break;
        case 9:
          month = "Oct";
          break;
        case 10:
          month = "Nov";
          break;
        case 11:
          month = "Dic";
          break;
      }

      return day + ' de ' + month + ' ' + year
    },
    avisoNotificacion() {
      const numMonth = this.fechaCaducidad.getMonth()
      const day = this.fechaCaducidad.getDate()

      const today = new Date()
      const monthToday = today.getMonth()
      const dayToday = today.getDate()

      if (monthToday === numMonth) {
        const difference = day - dayToday
        return difference <= 10 && difference > 0
      } else {
        return false
      }
    }
  }
}

</script>

<style>
.left-align {
  display: block;
  color: rgb(0, 0, 0);
  width: 100%;
  padding-left: 35px;
  padding-top: 20px;
}

.text_white {
  color: black
}

.text_black {
  color: white
}
</style>