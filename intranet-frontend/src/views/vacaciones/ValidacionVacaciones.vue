<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >
      <v-container fluid>
        <v-row>
          <v-col cols="12">

            <!-- Card del listado de validacion de vacaciones -->
            <v-card tile>
              <v-card-title style="font-size:3ex">
                <v-container fluid>
                  <v-row>

                  </v-row>
                </v-container>
              </v-card-title>
              <v-card-text>

              </v-card-text>
            </v-card>
          </v-col>
        </v-row>
      </v-container>

    </div>
  </div>
</template>

<script>

import { solicitudVacacionesService } from '@/services/vacaciones/vacaciones.service'
import Calendar from 'v-year-calendar'
import '@/views/mantenimiento/calendario/CalendarioLanguage'
import {gestionarErrores} from "@/mixins/gestionAvisos";

export default {
  components: {

  },
  data () {
    return {
      holidaysValidation: [],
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
    getValidateByPL () {
      this.holidaysValidation = []
      vacacionesService.getValidateByPL()
        .then((response) => {
          this.holidaysValidation = response.data
          this.loadingData = false
          console.log("**************************************"+this.holidaysValidation)
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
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
      this.getValidateByPL()
  }
}
</script>
<style>
.month-container{
  margin-bottom: 40px;
}
</style>
