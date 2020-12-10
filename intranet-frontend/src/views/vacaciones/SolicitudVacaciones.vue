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
                    <v-icon>event</v-icon>
                    <v-card-title>
                      Listado de solicitudes
                  </v-card-title>
                  <v-spacer></v-spacer>
                  <v-btn 
                    right 
                    color="primary"
                    @click="requestVacation()"
                    >
                    <v-icon medium>mdi-plus</v-icon>
                    SOLICITAR
                  </v-btn>
                </v-card-title>
                <v-divider></v-divider>
                <v-data-table
                  :headers="headers"
                  :items="elements"
                  :loading="this.elements.length === 0?true:false"
                  :loading-text="$t('lLoading')"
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
                Dias consumidos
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
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      headers: [
        { text: this.$t('lStartDate'), value: 'fechaInicio'},
        { text: this.$t('lEndDate'), value: 'fechaFin'},
        { text: this.$t('lDescription'), value: 'descripción'},
        { text: this.$t('lState'), value: 'estado', sortable: false, filterable: false, width: '10%' }
      ],
      showCalendar: false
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
          this.elements = response.data
          console.log(this.elements)
        })
        .catch((error) => {
          console.log(error)
          this.showErrorMessage()
        })
    }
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
