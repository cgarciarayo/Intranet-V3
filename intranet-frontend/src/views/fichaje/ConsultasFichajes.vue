<template>
 
  <div id="consultas-fichajes">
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
    <load-spinner
        :dialogLoadSpinner="dialogLoadSpinner"
        :message="message"
    />
    <componente-cabecera
                ref="componenteCabecera"
                :pageTitle="this.pageTitle"
                :flagInitialMonth="true"
                :flagFinalMonth="true"
                :flagSelectorEmployee="true"
                :flagExport="flagExport"
                :searchFunction="searchFichajes"
                :exportFunction="confirmExport"
                />

    <v-card v-model="employeesSelected" v-if="employeesSelected" elevation="0" class="rounded-xl mx-3 my-5" color="background3">
      <v-card color="background3" elevation="0" class="pa-3 rounded-xl">
      <v-tabs class="my-3 rounded-lg" v-if="employeesSelected"
              v-model="tabDif"
              hide-slider
              background-color="background1"
              centered
              active-class="active-tab">
        <v-tab  @click="isRight = true">{{$t('menu.others.administrationRrhh.signing.correctsignig')}}</v-tab>
        <v-tab  @click="isRight = false">{{$t('menu.others.administrationRrhh.signing.errorSigning')}}</v-tab>
      </v-tabs>
      </v-card>
      <v-tabs-items v-model="tabDif">
        <v-card color="background3" elevation="0" class="pa-4 mx-2 rounded-xl">
        <v-tabs v-if="employeesSelected && isRight"
                class="pb-2 mb-2 rounded-lg"
                v-model="tab"
                hide-slider
                centered
                background-color="background1"
                active-class="active-tab">
          <v-tab class="ml-3" v-for="(value, index) in empleadosFichajesList" :key="index">
            {{value.first.first}} - {{value.first.second}}
            <v-divider></v-divider>
            <!--botón para eliminar el empleado de la selección-->
            <v-btn icon small plain @click="removeEmpleado(value)">
              <v-icon>mdi-close</v-icon>
            </v-btn>
          </v-tab>
        </v-tabs>
        </v-card>
        <v-tabs-items v-model="tab">
          <v-tab-item v-for="(value) in empleadosFichajesList" :key="value.idCiaEmpleado">
            <v-card v-if="isRight" tile elevation="0" color="background3" class="rounded-xl">
              <v-row class="px-5 pt-5">
              </v-row>
              <componente-tabla 
                v-if="value.second && value.second.length > 0" 
                :elements="value.second" 
                :headers="headers" 
                :flagSearch2="true"
                :search="search">
              </componente-tabla>
              <componente-tabla 
                v-else 
                :elements="elements" 
                :headers="headers" 
                :flagSearch2="true"
                :search="search">
              </componente-tabla>
            </v-card>
          </v-tab-item>
        </v-tabs-items>
        <v-card v-if="!isRight" elevation="0" color="background3" class="rounded-xl">  
          <v-row class="px-5 pt-5">
          </v-row>
          <componente-tabla  
            :elements="wrongSignings" 
            :headers="headers" 
            :flagSearch2="true" 
            :search="search">
          </componente-tabla>
        </v-card>

      </v-tabs-items>

    </v-card>
  </div>
</template>

<script>
import validations from '@/mixins/validations'
import { consultasFichajes } from '@/services/fichaje/consultasFichajes.service'
import componenteTabla from "@/components/ComponenteTabla";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: "ConsultasFichajes",
  mixins:[dateFormatting],
  components: {
    ComponenteCabecera,
    componenteTabla,
    LoadSpinner,
    dialogAvisos
  },
  data(){
    return {
      flagExport: false,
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
      elements: [],
      empleados : [],
      list: [],
      // Validation variable
      validFechas: false,
      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',

      // Modal para la carga de datos
      dialogLoadSpinner: false,
      message: '',

      // Modals of time
      modalInit: false,
      modalFin: false,

      // Dialog of empleadoSelector
      dialogEmpleadoSelector: false,

      //Employees to be shown in the tabs
      selectedEmpleadosTab: [],

      //Employees selected in the component of selecting employees
      selectedEmpleados: [],

      // Ids of selected employees
      selectedIds: [],

      // Rules of validation
      rules:{
        val: validations,
        maxlength10Inclusive: [val =>
            (val.split(",").length)<=10 || 'Máximo 10 empleados',]
      },

      //List of the relations between the clocks of an employee and its id
      empleadosFichajesList: [],

      // Boolean to model the v-card
      employeesSelected: false,

      // Object to model tabs
      tabDif: null,
      wrongSignings : [],
      isRight: true,
      tab: null,

      //Headers of the data table
      headers: [
        {text: this.$t('lType'), value: 'acTipoFichaje.nombre', align: 'left', class: 'headerTableColor'},
        {text: this.$t('lSigningDate'), value: 'horaFichaje', sortable: true, align: 'left', class: 'headerTableColor'},
        {text: this.$t('lProcedence'), value: 'acTipoProcedencia.nombre', align: 'left', class: 'headerTableColor'},
        {text: this.$t('lCard'), value: 'tarjeta', cellClass: 'text-truncate truncate-config', width: 100, align: 'left', class: 'headerTableColor'}
      ],

      // String for searching
      search: '',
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
      if (!this.buttonYesOrNo) {
        this.$refs.modalDialog.popUp();
      }
    },
    searchFichajes(){
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')
      //establecemos las variables accediendo a los valores del componente hijo
      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
      this.selectedIds = this.$refs.componenteCabecera.selectedIdsEmployees
      this.selectedEmpleados = this.$refs.componenteCabecera.selectedEmpleados

        consultasFichajes.getAllFichajesByIdList(this.selectedIds.toString(),this.fechaInicio + '-01',this.fechaFin + '-31')
            .then((response) => {
              this.empleadosFichajesList=[]
              for (let d of response.data){
                this.empleadosFichajesList.push(d)
              }
              this.employeesSelected = true
              this.dialogLoadSpinner = false
            })
            .catch((error) => {
              this.dialogLoadSpinner = false
              this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
        .finally(()=>{
          this.searchWrongs()
          if (this.empleadosFichajesList[0].second.length > 0 || this.wrongSignings.length > 0)
            this.flagExport = true;
          else
            this.flagExport = false;
        })
    },
    searchWrongs(){
      consultasFichajes.getAllFichajesErroneos(this.fechaInicio + '-01',this.fechaFin + '-31')
          .then((response) => {
            this.dialogLoadSpinner = false
            this.wrongSignings = response.data
            this.dialogLoadSpinner = false

          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },

    confirmExport(){
      this.selectedIds = this.$refs.componenteCabecera.selectedIdsEmployees
      if(this.selectedIds.length===0){
        this.gestionAvisos('question',this.$t('tExportSigning'),this.$t('lExportSigning'),
            true, true)
            this.$refs.modalDialog.popUpPromise()
                .then((result) => {
                  if (result.isConfirmed) {
                    this.exportFichajes()
                  }
                })
      }else{
        this.exportFichajes()
      }

    },

    exportFichajes(){
      this.dialogLoadSpinner = true
      this.message = this.$t('lProcessingExcel')
      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
      consultasFichajes.exportFichajesEmpleados(this.selectedIds, this.fechaInicio+ '-01', this.fechaFin+ '-31')
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement('a');
            link.href = url;
            link.setAttribute('download', `FichajesEmpleados_${this.fechaInicio}-01_${this.fechaFin}-31.xlsx`);
            document.body.appendChild(link);
            link.click();
            this.dialogLoadSpinner = false

          }).catch((error) => {
            this.dialogLoadSpinner = false
        this.gestionAvisos( 'error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
      })

    },
    removeEmpleado(empleado){
      let indexEmpleadoRemove = this.empleadosFichajesList.indexOf(empleado)
      this.empleadosFichajesList.splice(indexEmpleadoRemove,1)
      if(this.empleadosFichajesList.length == 0){
        this.employeesSelected=false
      }
    },

  },

  computed: {
    pageTitle () {
      return this.$route.meta.title
    },
  }

}
</script>
