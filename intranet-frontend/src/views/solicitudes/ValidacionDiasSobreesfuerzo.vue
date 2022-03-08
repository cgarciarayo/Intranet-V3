<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h2>{{this.pageTitle}}</h2>
    </div>

    <div class="ma-5" >
      <v-card v-show="vistaSolicitudes" tile elevation="4">
        <v-card-title>
          <v-text-field
              v-model="search"
              class="mr-6"
              append-icon="mdi-magnify"
              :label="$t('lFilter')"
              single-line
              hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-card-title>

        <v-data-table
            :headers=headersFinal
            :items=validacion
            sort-by=key
        >
          <template v-slot:body="{ items }">
            <tr v-for="item in items" :key="item.idCiaEmpleado" >
              <td v-for="header in headersFinal" class="text-center" :key="header.idCiaEmpleado" >
                <div v-if="searchFunction(item)">
                <div v-if="header.value==='codigo'">
                  {{ item.idCiaEmpleado }}
                </div>
                <div v-else-if="header.value==='empleado'">
                  {{ item.empleado.nombre }} {{ item.empleado.primerApellido }} {{ item.empleado.segundoApellido }}
                </div>
                <div v-else-if="header.value==='solicitante'">
                  {{ item.emSolicitor.nombre }} {{ item.emSolicitor.primerApellido }} {{ item.emSolicitor.segundoApellido }}
                </div>
                <div v-else-if="header.value==='numeroDias'">
                  {{ item.numeroDias }}
                </div>
                <div v-else-if="header.value==='justificacion'">
                  {{ item.justificacion }}
                </div>
                <div v-else-if="header.value==='estado'">
                  <v-chip class="ma-2" :color="statusColorRenderer( item.estadoSolicitud.estado)">
                    {{item.estadoSolicitud.estado}}
                  </v-chip>
                </div>
                <div v-else>
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-icon
                          :color="estadosSolicitudes.validada.color"
                          class="mr-2"
                          v-bind="attrs"
                          v-on="on"
                          @click="confirmarValidacion(item, estadosSolicitudes.validada.id)"
                      >
                        mdi-checkbox-marked-circle
                      </v-icon>
                    </template>
                    <span>{{ $t('tValidate') }}</span>
                  </v-tooltip>

                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-icon
                          :color="estadosSolicitudes.rechazada.color"
                          class="mr-2"
                          v-bind="attrs"
                          v-on="on"
                          @click="confirmarRechazo(item, estadosSolicitudes.rechazada.id)"
                      >
                        mdi-close-circle
                      </v-icon>
                    </template>
                    <span>{{ $t('bReject') }}</span>
                  </v-tooltip>
                </div>
                </div>
              </td>
            </tr>
          </template>
        </v-data-table>

        <!-- footer de la tabla-->
        <template v-slot:[`footer.page-text`]="props">
          {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
        </template>
      </v-card>

    </div>
  </div>
</template>

<script>

import {solicitudesService} from "@/services/solicitudes/solicitudes.service";
import {
  gestionarAvisos,
  gestionarErrores,
  mostrarSolicitudConfirmarOperacionButtonStyle,
  mostrarSolicitudConfirmarOperacionConTextArea,
} from "@/mixins/gestionAvisos";

/* Constantes comunes */
const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"

export default {
  data () {
    return {
      validacion: [],
      vistaSolicitudes: false,
      search: '',

      estadosSolicitudes:{
        pendiente:{
          id: 1,
          estado: ESTADO_PENDIENTE,
          color: '#AED6F1'
        },
        validada:{
          id: 2,
          estado: ESTADO_VALIDADA,
          color: '#7DCEA0'
        },
        rechazada:{
          id: 3,
          estado: ESTADO_RECHAZADA,
          color: '#F5B7B1'
        },
        cancelada:{
          id: 4,
          estado: ESTADO_CANCELADA,
          color: '#C44437'
        },
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },

    }
  },
  methods: {

    fetchSolicitudesSobreesfuerzoValidacion(){
      solicitudesService.retrieveSolicitudesSobreesfuerzoValidacion()
          .then((response) => {
            this.validacion = response.data
            if(this.validacion.length == 0) {
              gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoSobreesfuerzoValidation'))
              this.vistaSolicitudes = false
            }
            else
              this.vistaSolicitudes = true
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    fetchValidarSolicitudSobreesfuerzo(solicitud, idEstado, motivo){
      solicitudesService.validarSolicitudSobreesfuerzo(solicitud, idEstado, motivo)
          .then(() => {
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lValidationAlert'))
            this.fetchSolicitudesSobreesfuerzoValidacion()
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            this.fetchSolicitudesSobreesfuerzoValidacion()
          })
    },

    statusColorRenderer: function (status){
      switch (status){
        case ESTADO_CANCELADA: return this.estadosSolicitudes.cancelada.color
        case ESTADO_VALIDADA: return this.estadosSolicitudes.validada.color
        case ESTADO_RECHAZADA: return this.estadosSolicitudes.rechazada.color
        case ESTADO_PENDIENTE: return this.estadosSolicitudes.pendiente.color
      }
    },

    confirmarValidacion(solicitud, idEstado){
      mostrarSolicitudConfirmarOperacionButtonStyle('question',this.$t('tOverexertionDaysValidation'),this.$t('lHolidaysValidationAccept'),
        this.$t('bCancel').toUpperCase(),this.$t('bValidate').toUpperCase(),
        'swal-button-cancel','swal-button-accept-primary').then((result) => {
          if (result.isConfirmed) {
            this.fetchValidarSolicitudSobreesfuerzo(solicitud, idEstado, null)
          }
      })
    },

    confirmarRechazo(solicitud, idEstado) {
      mostrarSolicitudConfirmarOperacionConTextArea('question',this.$t('tOverexertionReject'),this.$t('lOverexertionValidationReject'),
          this.$t('lVacationRefuseTextAreaMessage'),this.$t('lVacationRefuseTextAreaMessageCanNotBeEmpty'),
          this.$t('bCancel').toUpperCase(),this.$t('bReject').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.fetchValidarSolicitudSobreesfuerzo(solicitud, idEstado, result.value)
        }
      })
    },

    searchFunction(item){
      let field2Filter = item.idCiaEmpleado + ' - ' +
          item.empleado.nombre + ' ' + item.empleado.primerApellido + ' ' + item.empleado.segundoApellido

      return (field2Filter + '').toLowerCase().includes(this.search !== null ? this.search.toLowerCase() : '')
    },
  },

  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    },
    message: function (){
      return this.$t('lFilter')
    },

    headersFinal() {
      let header = []
      let c = {
        text: 'Código',
        value: 'codigo',
        width: '25',
        align: 'center',
      }
      header.push(c)
      let p = {
        text: 'Empleado',
        value: 'empleado',
        width: '150',
        align: 'center',
      }
      header.push(p)
      let m = {
        text: 'Solicitante',
        value: 'solicitante',
        width: '150',
        align: 'center',
      }
      header.push(m)
      let n = {
        text: 'Número Días',
        value: 'numeroDias',
        width: '110',
        align: 'center',
      }
      header.push(n)
      let j = {
        text: 'Justificación',
        value: 'justificacion',
        width: '220',
        align: 'center',
      }
      header.push(j)
      let e = {
        text: 'Estado',
        value: 'estado',
        width: '100',
        align: 'center',
      }
      header.push(e)
      let a = {
        text: 'Acciones',
        value: 'accion',
        width: '100',
        align: 'center',
      }
      header.push(a)
      return header;
    },
  },
  mounted () {
    this.fetchSolicitudesSobreesfuerzoValidacion()
  },


}
</script>
