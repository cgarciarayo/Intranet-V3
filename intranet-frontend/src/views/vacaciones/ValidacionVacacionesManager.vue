<template>
  <div>
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />
    <v-card elevation="0" color="background3" class="rounded-xl">
      <v-row class=" px-10">
        <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
      </v-row>
      <v-row class="mb-5 px-10" justify="center">
        <v-text-field v-model="search" outlined
                      class="text-field-class mr-6" append-icon="mdi-magnify"
                      :label="$t('lFilterCiaCode')">
        </v-text-field>
      </v-row>
    </v-card>

    <div class="ma-5" >
      <v-card elevation="4" tile>
        <v-card-title>{{$t('lValidation2Review')}}</v-card-title>
        <v-list v-for="(item,index) in validacionManager"
                :key="index">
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
                    show-expand
                    item-key="solicitudesVacaciones.idSolicitudVacaciones"
                    @click:row="(item, slot) => slot.expand(!slot.isExpanded)"
                >
                  <template v-slot:[`item.solicitudesVacaciones.fechaAlta`]="{item}">
                      {{getFechaConFormato(item.solicitudesVacaciones.fechaAlta)}}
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

                  <template v-slot:expanded-item="{ item }">
                    <td :colspan="headers.length">
                      <div class="row">
                        <div class="col m1">
                          <h3>{{ $t('lVacationPeriods') }}</h3>
                          <div v-for="(periodo, index ) in item.periodosVacaciones" :key="index">
                            {{new Date(periodo.fechaInicio).toLocaleDateString()}} -  {{new Date(periodo.fechaFin).toLocaleDateString()}}
                          </div>
                        </div>
                        <div class="col m1">
                          <h3>{{ $t('lVacationTotalDays') }}</h3>
                          <div>{{item.solicitudesVacaciones.diasPresenteConsumidos+item.solicitudesVacaciones.diasPasadoConsumidos}}</div>
                        </div>
                        <div class="col m1"></div>
                        <div class="col m1"></div>
                        <div class="col m1"></div>
                      </div>
                    </td>
                  </template>
                </v-data-table>
              </v-list-item-content>
            </v-list-item>
        </v-list>
      </v-card>
    </div>
  </div>
</template>

<script>

import { vacacionesService } from '@/services/vacaciones/vacaciones.service'
import '@/views/mantenimiento/calendario/CalendarioLanguage'
import LoadSpinner from "@/components/LoadSpinner";
import {
  gestionarAvisos,
  gestionarErrores,
  mostrarSolicitudConfirmarOperacion, mostrarSolicitudConfirmarOperacionConTextArea,
} from "@/mixins/gestionAvisos";


export default {
  components: {
    LoadSpinner,
  },
  data () {
    return {
      validacionManager: [],
      search: '',
      dialogLoadSpinner: false,
      progressColor: 'blue',

      footerProps: {
        'page-text': "{0}-{1} " + this.$t('lFooterOf') + " {2}",
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      headers: [
        { text: this.$t('lCodeRequest'), value: 'solicitudesVacaciones.idSolicitudVacaciones', align: 'left'},
        { text: this.$t('lDateRequest'), value: 'solicitudesVacaciones.fechaAlta', align: 'left'},
        { text: this.$t('lNumPeriod'), value: 'periodosVacaciones.length', align: 'left',sortable: false, filterable: false},
        { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width:'350px'},
        { text: '', value: 'data-table-expand', align: 'center', sortable: false, filterable: false },

      ],
    }
  },
  methods: {
    getValidations () {
      this.validacionManager = []
      vacacionesService.getValidateByManager()
        .then((response) => {
          this.validacionManager = response.data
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
      this.dialogLoadSpinner=true
      vacacionesService.responseValidationRequestFormManager(
          item.solicitudesVacaciones.idSolicitudVacaciones,true,'')
          .then(() => {
            gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
            this.getValidations()
            this.dialogLoadSpinner=false
          }).catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
                this.dialogLoadSpinner=false
          })
    },
    rejectSolicitud(item,comment){
      this.dialogLoadSpinner=true
      vacacionesService.responseValidationRequestFormManager(
          item.solicitudesVacaciones.idSolicitudVacaciones,false,comment)
          .then(() => {
            gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
            this.getValidations()
            this.dialogLoadSpinner=false
          }).catch((error) => {
        gestionarErrores(error,'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            this.dialogLoadSpinner=false
      })
    },
  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    },
    message: function (){
      return this.$t('tProcessingValidationResponse')
    }
  },
  mounted () {
      this.getValidations()
  },
}
</script>
