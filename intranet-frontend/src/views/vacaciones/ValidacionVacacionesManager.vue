<template>
  <div>
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />
    <componente-cabecera  :page-title="pageTitle"
                          :search="search"
                          :filter-search-function="filterSearchFunction"
                          :flag-search="true">
    </componente-cabecera>

    <v-card v-if="validacionManager.length !== 0" elevation="0" color="background3" class="rounded-xl mt-5 mx-2 px-5">
      <v-list v-for="(item,index) in validacionManager" :key="index" color="background3" class="mb-5">
        <v-list-item v-if="searchFunction(item)" class="pa-0">
          <v-list-item-content>
            <h3 class="pl-1">{{getFullName(item.empleado)}}</h3>
            <componente-tabla-expandible :elements="item.validacionesVacacionesDTOList" :call-accept="confirmarAceptacion"
                                         :call-reject="confirmarRechazo" :headers="headers" :search="search"
                                         key-table="solicitudesVacaciones.idSolicitudVacaciones">
            </componente-tabla-expandible>
          </v-list-item-content>
        </v-list-item>
      </v-list>
    </v-card>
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
import ComponenteCabecera from "@/components/ComponenteCabecera";
import componenteTablaExpandible from "@/components/componenteTablaExpandible";


export default {
  components: {
    LoadSpinner,
    ComponenteCabecera,
    componenteTablaExpandible,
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
        { value: 'actions', align: 'right', sortable: false, filterable: false, width:'350px'},
        { text: '', value: 'data-table-expand', align: 'left', sortable: false, filterable: false },

      ],
    }
  },
  methods: {
    getFullName(empleado){
      return empleado.idCiaEmpleado + ' - ' + empleado.nombre + ' ' + empleado.primerApellido + ' ' + empleado.segundoApellido
    },
    filterSearchFunction(search) {
      this.search = search
    },
    getValidations () {
      this.validacionManager = []
      vacacionesService.getValidateByManager()
        .then((response) => {
          this.validacionManager = response.data
          if(this.validacionManager.length === 0){
            gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoHolidaysValidation'))
          }
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },

    confirmarAceptacion(item){
      mostrarSolicitudConfirmarOperacion('question',this.$t('tHolidaysValidation'),this.$t('lHolidaysValidationAccept'),
          this.$t('bCancel'), this.$t('bAccept')).then((result) => {
        if (result.isConfirmed) {
          this.validateSolicitud(item)
        }
      })
    },

    confirmarRechazo(item){
      mostrarSolicitudConfirmarOperacionConTextArea('question',this.$t('tHolidaysReject'),this.$t('lHolidaysValidationReject'),
          this.$t('lVacationRefuseTextAreaMessage'),this.$t('lVacationRefuseTextAreaMessageCanNotBeEmpty'),
          this.$t('bCancel'),this.$t('bReject')).then((result) => {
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
