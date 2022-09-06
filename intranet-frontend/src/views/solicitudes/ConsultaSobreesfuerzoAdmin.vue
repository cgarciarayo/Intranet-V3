<template>
  <div>
    <ComponenteTablaPaginacionBack :headers="headers"
                                   :elements="validacion"
                                   :total-pages="totalPages"
                                   :total-items="totalItems"
                                    @updateData="fetchSolicitudesSobreesfuerzoValidacion"
    ></ComponenteTablaPaginacionBack>
  </div>
</template>

<script>
/* Constantes comunes */
import {solicitudesService} from "@/services/solicitudes/solicitudes.service";
import ComponenteTablaPaginacionBack from "@/components/ComponenteTablaPaginacionBack";
import {gestionarAvisos, gestionarErrores,
} from "@/mixins/gestionAvisos";

const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"

export default {
  components:{
    ComponenteTablaPaginacionBack
  },
  data() {
    return {
      validacion: [],
      vistaSolicitudes: false,
      search: '',
      totalPages: 0,
      totalItems: 0,
      headers: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', width: '80', align: 'left', class:'headerTableColor'},
        {text: this.$t('lEmployee'), value: 'empleado', width: '150', align: 'left', class:'headerTableColor'},
        {text: this.$t('hApplicant'), value: 'emSolicitor', width: '150', align: 'left', filterable: false, class:'headerTableColor'},
        {text: this.$t('lDaysNumber'), value: 'numeroDias', width: '100', align: 'left', filterable: false, class:'headerTableColor'},
        //{text: this.$t('hProjectCode'), value: 'codPro', width: '120', align: 'left', filterable: false, class:'headerTableColor'},
        {text: this.$t('hJustification'), value: 'justificacion', width: '220', align: 'left', filterable: false, class:'headerTableColor'},
        {text: this.$t('lState'), value: 'estadoSolicitud.estado', width: '80', align: 'left', filterable: false, class:'headerTableColor'},
      ],
      estadosSolicitudes: {
        pendiente: {
          id: 1,
          estado: ESTADO_PENDIENTE,
          color: '#AED6F1'
        },
        validada: {
          id: 2,
          estado: ESTADO_VALIDADA,
          color: '#7DCEA0'
        },
        rechazada: {
          id: 3,
          estado: ESTADO_RECHAZADA,
          color: '#F5B7B1'
        },
        cancelada: {
          id: 4,
          estado: ESTADO_CANCELADA,
          color: '#C44437'
        },
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },
    }
  },
  methods: {

    fetchSolicitudesSobreesfuerzoValidacion(pageOptions) {
      if(pageOptions == undefined)
        pageOptions ={
          page:1,
          itemsPerPage:10,
         }

      solicitudesService.retrieveSolicitudesSobreesfuerzoConsultaAdminPageable(pageOptions)
          .then((response) => {
            
            console.log(response.data.totalElements);
            this.validacion = response.data.content
            this.totalPages = response.data.totalPages
            this.totalItems = response.data.totalElements
            if (this.validacion.length === 0) {
              gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoSobreesfuerzoValidation'))
              this.vistaSolicitudes = false
            } else
              this.vistaSolicitudes = true
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    fetchValidarSolicitudSobreesfuerzo(solicitud, idEstado, motivo) {
      solicitudesService.validarSolicitudSobreesfuerzo(solicitud, idEstado, motivo)
          .then(() => {
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lValidationAlert'))
            this.fetchSolicitudesSobreesfuerzoValidacion()
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            this.fetchSolicitudesSobreesfuerzoValidacion()
          })
    },

    statusColorRenderer: function (status) {
      switch (status) {
        case ESTADO_CANCELADA:
          return this.estadosSolicitudes.cancelada.color
        case ESTADO_VALIDADA:
          return this.estadosSolicitudes.validada.color
        case ESTADO_RECHAZADA:
          return this.estadosSolicitudes.rechazada.color
        case ESTADO_PENDIENTE:
          return this.estadosSolicitudes.pendiente.color
      }
    },


    searchFunction(item) {
      let field2Filter = item.idCiaEmpleado
       /*TODO Ya no existe atributo emEmpleado en la entidad, 
       enviar nombre Y apellidos desde back mediante consulta SQL por idCIA del solicitor
      { { item.emSolicitor.nombre } } { { item.emSolicitor.primerApellido } }
      { { item.emSolicitor.segundoApellido } } + ' - ' + 
      item.empleado.nombre + ' ' + item.empleado.primerApellido + ' ' + item.empleado.segundoApellido*/
        
      return (field2Filter + '').toLowerCase().includes(this.search !== null ? this.search.toLowerCase() : '')
    },
  },


  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    },
    message: function () {
      return this.$t('lFilter')
    },
  },

  mounted() {
      this.fetchSolicitudesSobreesfuerzoValidacion()
  },


}

</script>
