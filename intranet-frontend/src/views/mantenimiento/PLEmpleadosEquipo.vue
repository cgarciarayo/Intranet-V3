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
        <componente-cabecera ref="componenteCabecera" 
                             :page-title="pageTitle" 
                             :flagSelectorEmployeeWorkteam="true" 
                             :flagInitialDateWorkteam="true"
                             :flagFinalDateWorkteam="true" 
                             :flagExport="getFlagExport"
                             :export-function="confirmExport"
                             :searchFunctionWorkteam="searchEquipoDeTrabajo" 
                             :flag-filter-only-active="true"
                             :filter-active-function="toggleFilterCheckbox"/>
                             
          <componente-tabla v-if="mostrarLista" 
                            :elements="listaFinal"
                            :headers="TableHeaders" 
                            :search="search"
                            />
      </v-form>
    </div>
</template>

<script>
import validations from "@/mixins/validations";
import {plEquipoDeTrabajo} from "@/services/mantenimiento/plEquipoDeTrabajo.service";
import componenteTabla from "@/components/ComponenteTabla";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "../../components/ComponenteCabecera.vue";
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: "PLEmpleadosEquipo",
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
      mostrarLista:false,
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,
      filterActive:true,

      page:1,
      pageCount:0,
      itemsPerPage:10,
      itemsPerPageList:[5,10,15,20],
      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',

      //Employees selected
      selectedEmpleados: [],
      empleadoSeleccionado: null,
      // Ids of selected employees
      selectedId: 0,

      // Rules of validation
      rules: {
        val: validations
      },

      // Map for signing of employees
      equipoDeTrabajoEmpleadoList: [],
      // Objeto que modela las tabulaciones
      tab: null,

      // Boolean to model the v-card
      employeesSelected: false,
      TableHeaders: [
        {
          text: 'idEmpleado',
          value: 'idCiaEmpleado',
          width: 'auto',
          align: 'left',
          class: 'headerTableColor'
        },
        {
          text: 'Nombre Empleado',
          value: 'nombreEmpleado',
          cellClass: 'text-truncate truncate-config',
          width: 'auto',
          align: 'left',
          class: 'headerTableColor'
        },
        {
          text: 'Código Proyecto',
          value: 'idProyecto',
          cellClass: 'text-truncate truncate-config',
          width: 'auto',
          align: 'left',
          class: 'headerTableColor'
        },
        {
          text: 'Nombre Proyecto',
          value: 'nombreProyecto',
          cellClass: 'text-truncate truncate-config',
          width: 'auto',
          align: 'left',
          class: 'headerTableColor'
        },
        {
          text: '% Dedicación',
          value: 'dedicacion',
          cellClass: 'text-truncate truncate-config',
          width: 'auto',
          align: 'left',
          class: 'headerTableColor'
        },
        {
          text: 'Fecha Inicio Proyecto',
          value: 'fechaInicio',
          cellClass: 'text-truncate truncate-config',
          width: 'auto',
          align: 'left',
          class: 'headerTableColor'
        },
        {
          text: 'Fecha Fin Proyecto',
          value: 'fechaFin',
          cellClass: 'text-truncate truncate-config',
          width: 'auto',
          align: 'left',
          class: 'headerTableColor'
        }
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
     * Mét0do que envia una petición al back para recoger los equipos de trabajo de un empleado
     */
     searchEquipoDeTrabajo(){
      /**Para acceder a variables del hijo */
      this.selectedId = this.$refs.componenteCabecera.selectedIdsEmployees[0]
      this.selectedId = this.$refs.componenteCabecera.selectedIdsEmployees[0]
      this.fechaInicio = this.$refs.componenteCabecera.filterInitialDate
      this.fechaFin = this.$refs.componenteCabecera.filterFinalDate

      if (this.fechaInicio === '' || this.fechaInicio === null) {
        this.fechaInicio = null;
      }
      if (this.fechaFin === '' || this.fechaFin === null) {
        this.fechaFin = null;
      }

      if (this.$refs.form.validate()) {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')
      this.loading = true

        plEquipoDeTrabajo.getAllPLEquiposDeTrabajoEmpleado(this.selectedId, this.fechaInicio, this.fechaFin, this.filterActive,)
            .then((response) => {
              this.equipoDeTrabajoEmpleadoList = response.data
              if(this.equipoDeTrabajoEmpleadoList.length === 0){
              this.dialogLoadSpinner = false
              this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoWorkteamPlFound'), false, false)
              this.mostrarLista = false
            }
            else{
              this.mostrarLista = true
              this.dialogLoadSpinner = false
              this.employeesSelected = true
              this.loading = false
            }
              
            })
            .catch((error) => {
              this.gestionAvisos('error',  this.$t('tErrorAlert'),this.$t('e' + error.response.headers["errorKey"]),
                    false, false)
              this.dialogLoadSpinner = false
        })
      }

    },

   confirmExport(){
      /**Para acceder a variables del hijo */
      this.selectedId=this.$refs.componenteCabecera.selectedIdsEmployees[0]
      if(this.selectedId!=0){
        this.gestionAvisos('question',this.$t('tExportWorkteam1'),this.$t('tExportWorkteam2'),
        true, true)
            this.$refs.modalDialog.popUpPromise()
              .then((result) => {
                if (result.isConfirmed)  this.exportPLEquipoDeTrabajoEmpleado()
               })
      }
      else{
        this.exportPLEquipoDeTrabajoEmpleado()
      }

    },
    /**
     * Método que cambia de valor al filtro de ver activos 
     */
    toggleFilterCheckbox() {
      this.filterActive=this.$refs.componenteCabecera.filterOnlyActive
    },

    /**
     * Mét0do que envía el mapa de fichajes por empleados que se esta manejando en el front para enviarlo al back
     * y que este devuelve la exportación a excel
     */
     exportPLEquipoDeTrabajoEmpleado(){
      if(this.$refs.form.validate()) {

      this.dialogLoadSpinner = true
      this.message = this.$t('lProcessingExcel')

      plEquipoDeTrabajo.exportPLEquiposDeTrabajoEmpleado(this.equipoDeTrabajoEmpleadoList)
            .then((response) => {
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', `ProjectLeaderEquipoDeTrabajo.xlsx`);
              document.body.appendChild(link);
              link.click();
              this.dialogLoadSpinner = false

            }).catch((error) => {

              this.dialogLoadSpinner = false
              this.gestionAvisos( 'error', this.$t('tErrorAlert'),this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
      }
      
    },
  },

  
  computed: {
    getFlagExport(){
      return this.equipoDeTrabajoEmpleadoList.length > 0
    },
    pageTitle () {
      return this.$route.meta.title
    },

    listaFinal() {
      return this.equipoDeTrabajoEmpleadoList;
    },
    
  }
}
</script>

<style scoped>
.card-consultas{
  padding-right: 20px;
  padding-left: 20px;
}

</style>