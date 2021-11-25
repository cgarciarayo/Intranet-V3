<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >
      <v-card elevation="4">
        <v-card-title>
          <v-text-field
              v-model="search"
              class="mr-6"
              append-icon="mdi-magnify"
              :label="$t('lFilterCiaCode')"
              single-line
              hide-details
              style="max-width: 500px"
          ></v-text-field>
        </v-card-title>

        <v-card-title>{{$t('lValidation2Review')}}</v-card-title>

        <v-list flat>
          <v-list-item-group
              v-for="(item,index) in validacionManager"
              :key="index"
          >
            <v-list-item
                v-if="searchFunction(item)"
            >
              <v-list-item-content>
                <v-list-item-title v-text="item.empleado.idCiaEmpleado + ' - ' +
                item.empleado.nombre + ' ' + item.empleado.primerApellido + ' ' + item.empleado.segundoApellido">
                  </v-list-item-title>
                <v-data-table
                    :headers="headers"
                    :items="item.validacionesVacacionesDTOList"
                    sort-by="fechaAlta"
                    :footer-props="footerProps"
                >
                  <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
                      {{getFechaConFormato(item.solicitudesVacaciones.fechaAlta)}}
                  </template>

                  <template v-slot:[`item.periodosVacaciones`]="{item}" >
                    <v-list-item v-for="(periodo,indexPeriodo) in item.periodosVacaciones"
                                 :key="indexPeriodo"
                                 style="padding: 0 0 0 0; min-height: min-content; height: min-content">
                      <v-list-item-content style="padding: 4px 0;">
                        <span>
                          {{periodo.fechaInicio}} - {{ periodo.fechaFin}}
                        </span>
                      </v-list-item-content>
                    </v-list-item>

                  </template>
                  <template v-slot:[`item.actions`]="{item}">
                    <v-tooltip top>
                      <template v-slot:activator="{ on, attrs }">
                        <v-btn
                            right
                            hide-details
                            color="primary"
                            @click="confirmarAceptacion(item)"
                            style="margin-right: 6px"
                        ><v-icon
                            color="white"
                            class="mr-2"
                            v-bind="attrs"
                            v-on="on"
                        >
                          mdi-check
                        </v-icon>{{ $t('tValidate') }}
                        </v-btn>
                      </template>
                      <span>{{ $t('tValidate') }}</span>
                    </v-tooltip>
                    <v-tooltip top>
                      <template v-slot:activator="{ on, attrs }">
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
                      <span>{{ $t('tReject') }}</span>
                    </v-tooltip>
                  </template>

                </v-data-table>
              </v-list-item-content>
            </v-list-item>
          </v-list-item-group>
        </v-list>
      </v-card>
    </div>
  </div>
</template>

<script>

import { vacacionesService } from '@/services/vacaciones/vacaciones.service'
import '@/views/mantenimiento/calendario/CalendarioLanguage'
import {
  gestionarAvisos,
  gestionarErrores,
  mostrarSolicitudConfirmarOperacion, mostrarSolicitudConfirmarOperacionConTextArea,
} from "@/mixins/gestionAvisos";


export default {
  data () {
    return {
      validacionManager: [],
      search: '',

      footerProps: {
        'page-text': "{0}-{1} " + this.$t('lFooterOf') + " {2}",
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      headers: [
        { text: this.$t('lCodeRequest'), value: 'solicitudesVacaciones.idSolicitudVacaciones', align: 'left'},
        { text: this.$t('lDateRequest'), value: 'solicitudesVacaciones.fechaAlta', align: 'left'},
        { text: this.$t('lPeriod'), value: 'periodosVacaciones', align: 'left',sortable: false, filterable: false},
        { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width:'350px'}

      ],
    }
  },
  methods: {
    getValidations () {
      this.validacionManager = []
      this.loadingData = true
      vacacionesService.getValidateByManager()
        .then((response) => {
          this.validacionManager = response.data
          this.loadingData = false
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },

    confirmarAceptacion(item){
      mostrarSolicitudConfirmarOperacion('question',this.$t('tHolidaysValidation'),this.$t('lHolidaysValidationAccept'),
          this.$t('bCancel').toUpperCase(), this.$t('bAccept').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.validateSolicitud(item)
        }
      })
    },

    confirmarRechazo(item){
      mostrarSolicitudConfirmarOperacionConTextArea('question',this.$t('tHolidaysReject'),this.$t('lHolidaysValidationReject'),
          this.$t('lVacationRefuseTextAreaMessage'),this.$t('lVacationRefuseTextAreaMessageCanNotBeEmpty'),
          this.$t('bCancel').toUpperCase(),this.$t('bReject').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.rejectSolicitud(item,result.value)
        }
      })
    },
    getFechaConFormato(date){
      if(date === null){
        return null
      }
      let dateObject = new Date(date)

      return dateObject.toLocaleDateString(this.$t('lDateStringFormat').toString())
    },

    searchFunction(item){
      let field2Filter = item.empleado.idCiaEmpleado + ' - ' +
      item.empleado.nombre + ' ' + item.empleado.primerApellido + ' ' + item.empleado.segundoApellido

      return (field2Filter + '').toLowerCase().includes(this.search !== null ? this.search.toLowerCase() : '')
    },

    validateSolicitud(item){
      vacacionesService.responseValidationRequestFormManager(
          item.solicitudesVacaciones.idSolicitudVacaciones,true,'')
          .then(() => {
            gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
            this.getValidations()
          }).catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    rejectSolicitud(item,comment){
      vacacionesService.responseValidationRequestFormManager(
          item.solicitudesVacaciones.idSolicitudVacaciones,false,comment)
          .then(() => {
            gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
            this.getValidations()
          }).catch((error) => {
        gestionarErrores(error,'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      })
    },
  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    },
  },
  mounted () {
      this.getValidations()
  },
}
</script>
