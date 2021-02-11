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
                <v-data-table
                    :headers="headers"
                    :items="holidaysValidation"
                    :search="search"
                    :loading="loadingData"
                    :loading-text="$t('lLoading')"
                    sort-by="fechaAlta"
                    :footer-props="footerProps"
                >

                  <!-- template para mostrar Nombre-->
                  <template v-slot:[`item.nombre`]="{item}">
                    {{ item.nombre}}
                  </template>

                  <!-- template para mostrar Apellidos-->
                  <template v-slot:[`item.apellidos`]="{item}">
                    {{ item.apellidos}}
                  </template>

                  <!-- template para mostrar FechaInicio con formato DD/MM/AAAA-->
                  <template v-slot:[`item.periodo`]="{item}">
                    {{ new Date(item.fechaInicio).toLocaleDateString()}}
-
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
              </v-card-text>
            </v-card>
          </v-col>
        </v-row>
      </v-container>

    </div>
  </div>
</template>

<script>

import { vacacionesService } from '@/services/vacaciones/vacaciones.service'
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
        { text: this.$t('lName'), value: 'nombre'},
        { text: this.$t('lSurnames'), value: 'apellidos'},
        { text: this.$t('lPeriod'), value: 'fechaInicio' + '-' + 'fechaFin'},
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
          console.log("Validacion por el project leader: "+this.holidaysValidation)
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    getValidateByManager () {
      this.holidaysValidation = []
      vacacionesService.getValidateByManager()
        .then((response) => {
          this.holidaysValidation = response.data
          this.loadingData = false
          console.log("Validacion por el manager: "+this.holidaysValidation)
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    getValidateByRRHH () {
      this.holidaysValidation = []
      vacacionesService.getValidateByRRHH()
        .then((response) => {
          this.holidaysValidation = response.data
          this.loadingData = false
          console.log("Validacion por el rrhh: "+this.holidaysValidation)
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
      this.getValidateByManager()
      this.getValidateByRRHH()
  }
}
</script>
<style>
.month-container{
  margin-bottom: 40px;
}
</style>
