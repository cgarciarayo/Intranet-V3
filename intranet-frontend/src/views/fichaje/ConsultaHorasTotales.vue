<template>
  <div id="consulta-horas-totales">
    <load-spinner
        :dialogLoadSpinner="dialogLoadSpinner"
        :message="message"
    />
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
        :flag-button-cancel-or-reject="buttonAccpetOrReject"
        :flag-text-area="flagTextArea"
        :text-area-validation="textAreaValidation"
        :text-area-label="labelTextArea"
        :persistent="isPersistent"
    >
    </dialog-avisos>
    <v-form ref="form" lazy-validation>
      <componente-cabecera ref="componenteCabecera"
                           :page-title="pageTitle"
                           :flag-initial-date="true"
                           :flag-final-date="true"
                           :flag-selector-employee="true"
                           :flag-desglose="true"
                           :export-function="confirmExport"
                           :search-function="searchHorasTotales"
      />

      <v-card v-if="employeesSelected" elevation="0" color="background3" class="rounded-xl mt-5 mx-3">
        <v-card elevation="0" color="background3" class="pa-4 mx-2 rounded-xl" tile>
          <!--      V_Tab para mostrar cada empleado seleccionado-->
          <v-tabs v-model="tab"
                  class="pb-2 mb-2 rounded-lg"
                  hide-slider
                  centered
                  background-color="background1"
                  active-class="active-tab">
                  
            <v-tab v-for="emp in empleadosFichajesMap" :key="emp.idCiaEmpleado" class=" ml-3" @click="selEmpleado(emp)">
              {{ emp.idCiaEmpleado }} - {{ emp.nombreCompleto }}
              <!--botón para eliminar el empleado de la selección-->
              <v-btn icon small plain @click="removeEmpleado(emp)">
                <v-icon>mdi-close</v-icon>
              </v-btn>
            </v-tab>
          </v-tabs>
        </v-card>
        <v-tabs-items v-model="tab">
          <!--relaciono el contenido de cada empleadosFichajeMap (items) con el data iterator-->
          <v-tab-item v-for="items in empleadosFichajesMap" :key="items.idCiaEmpleado">
            <!-- Horas totales -->
            <v-row class="mt-6 ml-6">
              <h3>{{ $t('lTotalTime') }} - {{ secondsToHms(items.tiempoTotal) }}</h3>
              <p class="pl-5"></p>
            </v-row>
            <!-- data table con meses de cada empleado-->
            <componente-tabla v-if="!showDes" :elements="listaFinal" :headers="headersFinal"/>
            <componente-tabla v-if="showDes" :elements="items.tiempoDia" :headers="headers"/>
          </v-tab-item>
        </v-tabs-items>
      </v-card>
    </v-form>
  </div>
</template>

<script>
import validations from "@/mixins/validations";
import {consultasHorasTotales} from "@/services/fichaje/consultasHorasTotales.service";
import componenteTabla from "@/components/ComponenteTabla";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "../../components/ComponenteCabecera.vue";
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";



export default {
  name: "ConsultaHorasTotales",
  mixins: [dateFormatting],
  components: {
    componenteTabla,
    ComponenteCabecera,
    LoadSpinner,
    dialogAvisos
  },
  data() {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,


      page: 1,
      pageCount: 0,
      itemsPerPage: 10,
      itemsPerPageList: [5, 10, 15, 20],
      //Load Spinner
      dialogLoadSpinner: false,
      message: '',
      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',
      // Checkbox desglose
      desglose: false,
      // Boolean representar desglose
      showDes: false,
      // Dialog of empleadoSelector
      dialogEmpleadoSelector: false,
      // Empleado seleccionado
      empleadoSeleccionado: null,
      // Ids of selected employees
      selectedIds: [],
      // Rules of validation
      rules: {
        val: validations
      },

      //Mapa que relaciona empleados on fichajes
      empleadosFichajesMap: [],
      // Boolean to model the v-card
      employeesSelected: false,
      // Objeto que modela las tabulaciones
      tab: null,

      //Headers of the data table
      headers: [
        {text: this.$t('lSigningDate'), value: 'fechaJornada', sortable: true, width: 'auto', align: 'left'},
        {text: this.$t('lConnectionTime'), value: 'tiempoTotal', width: 'auto', align: 'left'},
        {text: this.$t('lState'), value: 'estado', width: 'auto', align: 'left'},
      ],

      // DataTable loading
      loading: false,

      // Model of the excel loading
      loadingExcel: false,

    }
  },
  methods: {
    activarSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivarSpinner() {
      this.dialogLoadSpinner = false
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp() : ''
    },
    getArrayNumPages(value) {
      let range = (start, stop, step) => Array.from({length: (stop - start) / step + 1}, (_, i) => start + (i * step));
      return range(1, value, 1);
    },
    deshabilitarPaginacion(pageCount) {
      return pageCount !== 1;
    },
    /**
     * Mét0do que envia una petición al back para recoger los mét0dos de un empleado
     */
    searchHorasTotales() {
      /**Para acceder a variables del hijo */
      this.selectedIds = this.$refs.componenteCabecera.selectedIdsEmployees
      this.fechaInicio = this.$refs.componenteCabecera.filterInitialDate
      this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
      this.desglose = this.$refs.componenteCabecera.desglose

      if (this.$refs.form.validate()) {
        //activamos el LoadSpinner
        this.message = this.$t('lPerformingSearch')

        this.loading = true
        consultasHorasTotales.getAllHorasTotalesByIdList(this.selectedIds.toString(), this.fechaInicio, this.fechaFin, this.desglose)
            .then((response) => {
              this.empleadosFichajesMap = []
              
              this.empleadosFichajesMap = response.data
              console.log(this.empleadosFichajesMap[0].tiempoDia[0].fechaJornada)
              console.log(new Date(this.empleadosFichajesMap[0].tiempoDia[0].fechaJornada).toLocaleDateString())
              if (this.selectedIds.length === 0)
                this.selectedIds = this.empleadosFichajesMap.map(x => {
                  return x.idCiaEmpleado
                })

              if (this.empleadoSeleccionado === null)
                this.empleadoSeleccionado = this.selectedIds[0]

              this.showDes = this.desglose
              this.employeesSelected = true
              this.loading = false
            })
            .catch((error) => {
              this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false);
            })
            .finally(()=>{
              this.desactivarSpinner()
            })
      }
    },
    openDialogEmpleados() {
      this.dialogEmpleadoSelector = true
      this.empleadosFichajesMap = []
    },

    selEmpleado(emp) {
      this.empleadoSeleccionado = emp
    },

    /**
     * Mét0do que elimina un empleado de la lista de empleados seleccionados
     * @param empleado empleado que se va a eliminar
     */
    removeEmpleado(empleado) {
      let indexEmpleadoRemove = this.empleadosFichajesMap.indexOf(empleado)
      this.empleadosFichajesMap.splice(indexEmpleadoRemove, 1)
      let i = this.selectedIds.indexOf(empleado.idCiaEmpleado)
      this.selectedIds.splice(i, 1)
    },

    confirmExport() {
      /**Para acceder a variables del hijo */
      this.selectedIds = this.$refs.componenteCabecera.selectedIdsEmployees
      if (this.selectedIds.length === 0) {
        this.gestionAvisos('question', this.$t('tExportSigning'), this.$t('lExportSigning'),
            true, true)
        this.$refs.modalDialog.popUpPromise()
            .then((result) => {
              if (result.isConfirmed) {
                this.exportHorasTotales()
              }
            })
      } else {
        this.exportHorasTotales()
      }

    },

    /**
     * Mét0do que envía el mapa de fichajes por empleados que se esta manejando en el front para enviarlo al back
     * y que este devuelve la exportación a excel
     */
    exportHorasTotales() {
      /**Para acceder a variables del hijo */
      this.fechaInicio = this.$refs.componenteCabecera.filterInitialDate
      this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
      this.desglose = this.$refs.componenteCabecera.desglose

      if (this.$refs.form.validate()) {
        //activamos el LoadSpinner
        this.activarSpinner()
        this.message = this.$t('lProcessingExcel')

        consultasHorasTotales.exportHorasTotalesEmpleados(this.selectedIds.toString(), this.fechaInicio, this.fechaFin, this.desglose)
            .then((response) => {
              this.loadingExcel = false
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', `ConsultaHorasTotales.${this.fechaInicio}_${this.fechaFin}.xlsx`);
              document.body.appendChild(link);
              link.click();


            }).catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["errorKey"]), false, false)

        })
            .finally(() => {
              this.desactivarSpinner()
            })
      }
    },

    /**
     * Mét0do que convierte segundos a minutos y horas. Además incrementa una variable
     * con las horas totales
     * @param d segundos de un día
     * @returns {string} Cadena con horas y minutos
     */
    secondsToHms(d) {
      d = Number(d)
      let h = Math.floor(d / 3600)
      let m = Math.floor((d % 3600) / 60)
      if (h === 0 && m === 0) {
        return '--'
      } else {
        if (h < 10) {
          h = "0" + h
        }
        if (m < 10) {
          m = "0" + m
        }
        return h + ':' + m
      }
    },




  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
    headersFinal() {
      let header = []
      let pos = this.selectedIds.indexOf(this.empleadoSeleccionado.idCiaEmpleado)
      if (this.empleadosFichajesMap[pos] === null || pos === -1) {
        pos = 0
      }
      this.empleadosFichajesMap[pos].tiempoMes.forEach(function (x) {
        let o = {
          text: x.first,
          value: x.first
        }
        header.push(o)
      })
      return header;
    },
    listaFinal() {
      let ob = {}
      let lista = []
      let pos = this.selectedIds.indexOf(this.empleadoSeleccionado.idCiaEmpleado)
      if (this.empleadosFichajesMap[pos] === null || pos === -1) {
        pos = 0
      }
      for (let x of this.empleadosFichajesMap[pos].tiempoMes) {
        ob[x.first] = this.secondsToHms(x.second)
      }
      lista.push(ob)
      return lista
    },
  }
}
</script>