<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >

      <v-card tile elevation="4">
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
        <v-data-table
            :headers="headers"
            :items="validacionPL"
            :search="search"
            :loading="this.validacionPL.length === 0"
            :loading-text="$t('lLoading')"
            sort-by="fechaAlta"
            :footer-props="footerProps"
        >
          TODO comentar esta linea Personalización de columna de acciones con los botones de edición y baja
          <template v-slot:[`item.empleado.nombre`]="{item}">
            {{ item.empleado.nombre}} {{ item.empleado.primerApellido}} {{ item.empleado.segundoApellido}}
          </template>

          <template v-slot:[`item.fechaInicio`]="{item}">
            {{ new Date(item.fechaInicio).toLocaleDateString()}}
            -
            {{ new Date(item.fechaFin).toLocaleDateString()}}
          </template>
          <template v-slot:[`item.estadoVacaciones.estado`]="{item}">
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
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-btn
                    right
                    hide-details
                    color="primary"
                    @click="confirmarAceptacion(item)"
                ><v-icon
                    color="white"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                >
                  mdi-check
                </v-icon>{{ $t('tValidate') }}
                </v-btn>
                <v-btn
                    right
                    hide-details
                    color="error"
                    @click="confirmarRechazo(item)"
                ><v-icon
                    color="white"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                >
                  mdi-block-helper
                </v-icon>{{ $t('tReject') }}
                </v-btn>
              </template>
            </v-tooltip>
          </template>
        </v-data-table>
      </v-card>


      <!-- TODO Esto vale para validacion manager y rrhh
      <v-card tile elevation="4">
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
        <v-data-table
            :headers="headers"
            :items="validacionPL"
            :search="search"
            :loading="this.validacionPL.length === 0"
            :loading-text="$t('lLoading')"
            sort-by="fechaAlta"
            :footer-props="footerProps"
        >
           TODO comentar esta linea Personalización de columna de acciones con los botones de edición y baja
          <template v-slot:[`item.empleado.nombre`]="{item}">
            {{ item.empleado.nombre}} {{ item.empleado.primerApellido}} {{ item.empleado.segundoApellido}}
          </template>

          <template v-slot:[`item.fechaInicio`]="{item}">
            {{ new Date(item.fechaInicio).toLocaleDateString()}}
            -
            {{ new Date(item.fechaFin).toLocaleDateString()}}
          </template>
          <template v-slot:[`item.estadoVacaciones.estado`]="{item}">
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
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-btn
                    right
                    hide-details
                    color="primary"
                    @click="confirmarAceptacion(item)"
                ><v-icon
                    color="white"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                >
                  mdi-check
                </v-icon>{{ $t('tValidate') }}
                </v-btn>
                <v-btn
                    right
                    hide-details
                    color="error"
                    @click="confirmarRechazo(item)"
                ><v-icon
                    color="white"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                >
                  mdi-block-helper
                </v-icon>{{ $t('tReject') }}
                </v-btn>
              </template>
            </v-tooltip>
          </template>
        </v-data-table>
      </v-card>-->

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

export default {
  components: {

  },
  data () {
    return {
      validacionPL: [],
      validacionManager: [],
      validacionRRHH: [],
      search: '',
      language: "es",
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      headers: [
        { text: this.$t('lCode'), value: 'empleado.idCiaEmpleado', align: 'left'},
        { text: this.$t('lEmployeeCompleteName'), value: 'empleado.nombre'},
        { text: this.$t('lPeriod'), value: 'fechaInicio'},
        { text: this.$t('lState'), value: 'estadoVacaciones.estado', width: '30%', align: 'center' },
        { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width: '25%' }

      ],
      loadingData: false,
      showCalendar: false,
    }
  },
  methods: {
    getValidateByPL () {
      this.validacionPL = []
      vacacionesService.getValidateByPL()
        .then((response) => {
          this.validacionPL = response.data
          this.loadingData = false
          console.log("Validacion por el project leader: " + this.validacionPL)
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    getValidateByManager () {
      this.validacionManager = []
      vacacionesService.getValidateByManager()
        .then((response) => {
          this.validacionManager = response.data
          this.loadingData = false
          console.log("Validacion por el manager: "+this.validacionManager)
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    getValidateByRRHH () {
      this.validacionRRHH = []
      vacacionesService.getValidateByRRHH()
        .then((response) => {
          this.validacionRRHH = response.data
          this.loadingData = false
          console.log("Validacion por el rrhh: "+this.validacionRRHH)
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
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

    aceptarSolicitud(item){
      console.log("aceptar")
      vacacionesService.acceptRequest(item.idSolicitud)
    },

    confirmarRechazo(item){
      mostrarSolicitudConfirmarOperacion('question',this.$t('tHolidaysValidation'),this.$t('lHolidaysValidationReject'),
          this.$t('bCancel').toUpperCase(),this.$t('bConfirm').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.rechazarSolicitud(item)
        }
      })
    },
    rechazarSolicitud(item){
      console.log("rechazar")
      vacacionesService.rejectRequest(item.idSolicitud)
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
      // this.getValidateByManager()
      // this.getValidateByRRHH()
  }
}
</script>
<style>

</style>
