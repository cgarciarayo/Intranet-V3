<template>
  <div>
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
        <componente-cabecera  ref="componenteCabecera"
                              :page-title="pageTitle"
                              :flag-initial-date="true"
                              :flag-final-date="true"
                              :flag-selector-employee="true"
                              :export-function="confirmExport"
                              :search-function="searchHorasTotales"
                              :flagMonthlyBreakdown="true"
                              />

        <v-card v-if="employeesSelected" elevation="0" color="background3" class="rounded-xl card-consultas mt-8 mx-3">         
        </v-card>
        <v-tabs-items v-model="tab">
          <v-tab-item v-for="items in empleadosFichajesMap" :key="items.idCiaEmpleado">
            <v-row class="mt-6 ml-6">
                <h3>{{$t('lTotalTime')}} - {{secondsToHms(items.tiempoTotal)}}</h3>
                <p class="pl-5"></p>
            </v-row>
            <v-row>
              <v-text-field v-if="employeesSelected"
                            v-model="search"
                            :loading="loading" 
                            :loading-text="$t('lLoading')"
                            class="mt-5 mx-6 text-field-class"
                            append-icon="mdi-magnify"
                            :label="$t('lFilterCiaCode')" 
                            outlined
                            >
              </v-text-field>
            </v-row>      
          </v-tab-item>
        </v-tabs-items>
          <componente-tabla v-if="empleadosFichajesMap && empleadosFichajesMap.length > 0" :elements="listaFinal"
                            :headers="headersFinal" 
                            :search="search"
                            />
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
  name: "DesgloseMensual",
  mixins:[dateFormatting],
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
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,

      page:1,
      pageCount:0,
      itemsPerPage:10,
      itemsPerPageList:[5,10,15,20],
      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',
      // Dialog of empleadoSelector
      dialogEmpleadoSelector: false,
      //Employees selected
      selectedEmpleados: [],
      empleadoSeleccionado: null,
      // Ids of selected employees
      selectedIds: [],

      // Rules of validation
      rules: {
        val: validations
      },

      // Map for signing of employees
      empleadosFichajesMap: [],
      // Objeto que modela las tabulaciones
      tab: null,

      // Boolean to model the v-card
      employeesSelected: false,
      headers: [
        {text: this.$t('lSigningDate'), value: 'fechaJornada', sortable: true, width: 'auto', align: 'left'},
        {text: this.$t('lConnectionTime'), value: 'tiempoTotal', width: 'auto', align: 'left'},
        {text: this.$t('lState'), value: 'estado', width: 'auto', align: 'left'},
      ],

      // String for search
      search: '',

      loading: false,
      loadingExcel: false,

      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',

      filteredElements: false,
    }
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    getArrayNumPages(value){
      let range = (start, stop, step) => Array.from({ length: (stop - start) / step + 1}, (_, i) => start + (i * step));
      return range(1, value, 1);
    },
    deshabilitarPaginacion(pageCount){
      return pageCount !== 1;
    },
    /**
     * Mét0do que envia una petición al back para recoger los mét0dos de un empleado
     */
    searchHorasTotales(){
      
      /**Para acceder a variables del hijo */
      this.selectedIds = this.$refs.componenteCabecera.selectedIdsEmployees
      this.fechaInicio = this.$refs.componenteCabecera.filterInitialDate
      this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
      if(this.$refs.form.validate()) {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')
      this.loading = true

        consultasHorasTotales.getAllHorasTotalesByIdList(this.selectedIds.toString(), this.fechaInicio, this.fechaFin, false)
            .then((response) => {
              this.empleadosFichajesMap = [];
              this.empleadosFichajesMap = response.data
              if (this.empleadosFichajesMap.length === 0) 
                this.selectedIds = this.empleadosFichajesMap.map(x => {return x.idCiaEmpleado})
              if (this.empleadoSeleccionado === null)
              this.empleadoSeleccionado = this.selectedIds[0]  
                this.dialogLoadSpinner = false
                this.employeesSelected = true
                this.loading = false
            })
            .catch((error) => {
              this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),this.$t('e' + error.response.headers["errorKey"]), false, false)
              this.dialogLoadSpinner = false
        })
      }

    },
    openDialogEmpleados(){
      this.dialogEmpleadoSelector = true
      this.empleadosFichajesMap = []
    },
   confirmExport(){
      /**Para acceder a variables del hijo */
      this.selectedIds=this.$refs.componenteCabecera.selectedIdsEmployees
      if(this.selectedIds.length===0){

        this.gestionAvisos('question',this.$t('tExportSigning'),this.$t('lExportSigning'),
        true, true)
            this.$refs.modalDialog.popUpPromise()
              .then((result) => {
                if (result.isConfirmed)  this.exportHorasTotales()
               })
      }else{
        this.exportHorasTotales()
      }

    },
    
    /**
     * Mét0do que envía el mapa de fichajes por empleados que se esta manejando en el front para enviarlo al back
     * y que este devuelve la exportación a excel
     */
    exportHorasTotales(){
      /**Para acceder a variables del hijo */
      this.fechaInicio=this.$refs.componenteCabecera.filterInitialDate
      this.fechaFin=this.$refs.componenteCabecera.filterFinalDate

      if(this.$refs.form.validate()) {

      this.dialogLoadSpinner = true
      this.message = this.$t('lProcessingExcel')

        consultasHorasTotales.exportHorasTotalesEmpleados(this.selectedIds.toString(), this.fechaInicio, this.fechaFin, false)
            .then((response) => {
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', `DesgloseMensual.${this.fechaInicio}_${this.fechaFin}.xlsx`);
              document.body.appendChild(link);
              link.click();
              this.dialogLoadSpinner = false

            }).catch((error) => {
              this.dialogLoadSpinner = false
              this.gestionAvisos( 'error', this.$t('tErrorAlert'),this.$t('e' + error.response.headers["errorKey"]), false, false)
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
      d = Number(d);
      let h = Math.floor(d / 3600)
      let m = Math.floor(d % 3600 / 60)
      if(h===0 && m === 0){
        return '--'
      } else {
        if(h<10)
          h = "0" + h;
        if(m<10)
          m = "0" + m;
        return h + ':' + m
      }
    },
  },

  computed: {
    pageTitle () {
      return this.$route.meta.title
    },

    // cambiar para que se visualicen todos los meses de la consulta
    headersFinal() {
      let header = []
      let p = {
        text: 'Código',
        value: 'idCiaEmpleado',
        width: 100,
        align: 'left',
        class: 'headerTableColor'
      }
      header.push(p)
      let n = {
        text: 'Nombre completo',
        value: 'nombreCompleto',
        cellClass: 'text-truncate truncate-config',
        width: 100,
        align: 'left',
        class: 'headerTableColor'
      }
      header.push(n)
      this.empleadosFichajesMap[0].tiempoMes.forEach(function (x) {
        let o = {
          text: x.first,
          value: x.first,
          width: 100,
          align: 'left',
          class: 'headerTableColor'
        }
        header.push(o)
      })
      return header;
    },
    listaFinal() {
      let lista = []
      this.empleadosFichajesMap.forEach(function (emp){
        let ob = {
          idCiaEmpleado: emp.idCiaEmpleado,
          nombreCompleto: emp.nombreCompleto
        };
        emp.tiempoMes.forEach(function (x){
          x.second = Number(x.second)
          let h = Math.floor(x.second / 3600)
          let m = Math.floor(x.second % 3600 / 60)
          if(h===0 && m === 0){
            ob[x.first] = '--'
          } else {
            if(h<10)
              h = "0" + h;
            if(m<10)
              m = "0" + m;
            ob[x.first] = h + ':' + m
          }
        })
        lista.push(ob)
      })
      return lista;
    },
  }
}
</script>

<style scoped>
.card-consultas{
  padding-right: 20px;
  padding-left: 20px;
}

/*Animation of loading excel*/
@-moz-keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
@-webkit-keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
@-o-keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
@keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>