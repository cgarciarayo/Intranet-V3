<template>
  <div>
    <componente-tabla :elements="validacion" :headers="headers" :card-title="this.pageTitle" :flag-title="true" :flag-validacion-vacaciones-manager="true"
    :call-accept="confirmarValidacion" :call-reject="confirmarRechazo"></componente-tabla>
  </div>
</template>

<script>

import {solicitudesService} from "@/services/solicitudes/solicitudes.service";
import componenteTabla from "@/components/ComponenteTabla";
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
  components:{
    componenteTabla
  },
  data () {
    return {
      validacion: [],
      vistaSolicitudes: false,
      search: '',

      headers:[
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left',sortable:true, class:'headerTableColor' },
        { text: this.$t('lEmployee'), value: 'empleado', align: 'left' ,sortable:true, class:'headerTableColor' },
        { text: this.$t('hApplicant'), value: 'emSolicitor', align: 'left', sortable:true , class:'headerTableColor'},
        { text: this.$t('lDaysNumber'), value: 'numeroDias',  align: 'left', sortable:true, class:'headerTableColor'},
        //{ text: this.$t('hProjectCode'), value: 'codPro', align: 'left', filterable:false, class:'headerTableColor' },
        { text: this.$t('hApplicant'), value: 'justificacion',  align: 'left', sortable:true, class:'headerTableColor' },
        { text: this.$t('lState'), value: 'estadoSolicitud',  align: 'left', sortable:true, class:'headerTableColor' },
        { text: this.$t('tValidate'), value: 'validar', align: 'left', sortable:true, class:'headerTableColor'}
      ],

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
            if(this.validacion.length === 0) {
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

    confirmarValidacion(solicitud){
      mostrarSolicitudConfirmarOperacionButtonStyle('question',this.$t('tOverexertionDaysValidation'),this.$t('lHolidaysValidationAccept'),
        this.$t('bCancel'),this.$t('bValidate'),
        'swal-button-cancel','swal-button-accept-primary').then((result) => {
          if (result.isConfirmed) {
            this.fetchValidarSolicitudSobreesfuerzo(solicitud, this.estadosSolicitudes.validada.id, null)
          }
      })
    },

    confirmarRechazo(solicitud) {
      mostrarSolicitudConfirmarOperacionConTextArea('question',this.$t('tOverexertionReject'),this.$t('lOverexertionValidationReject'),
          this.$t('lVacationRefuseTextAreaMessage'),this.$t('lVacationRefuseTextAreaMessageCanNotBeEmpty'),
          this.$t('bCancel'),this.$t('bReject')).then((result) => {
        if (result.isConfirmed) {
          this.fetchValidarSolicitudSobreesfuerzo(solicitud,  this.estadosSolicitudes.rechazada.id, result.value)
        }
      })
    },

    searchFunction(item){
      let field2Filter = item.idCiaEmpleado + ' - ' + item.empleado.nombre + ' ' + item.empleado.primerApellido + ' ' + item.empleado.segundoApellido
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
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },

  mounted () {
    this.fetchSolicitudesSobreesfuerzoValidacion()
  },


}
</script>
