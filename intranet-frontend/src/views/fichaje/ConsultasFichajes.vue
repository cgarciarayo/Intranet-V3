<template>
  <div>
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
                :searchFunction="searchFichajes"
                :exportFunction="confirmExport"
                />

    <v-card v-model="employeesSelected" v-if="employeesSelected" elevation="0" color="background3" class="rounded-xl mx-3 my-5">
      <v-tabs v-if="searched"
              v-model="tabDif"
              hide-slider
              background-color="background1"
              active-class="active-tab">
        <v-tab class="tab-all" @click="typeChangeRightSignings()">{{$t('menu.others.administrationRrhh.signing.correctsignig')}}</v-tab>
        <v-tab class="tab-all" @click="typeChangeWrongSignings()">{{$t('menu.others.administrationRrhh.signing.errorSigning')}}</v-tab>
      </v-tabs>
      <v-tabs-items v-model="tabDif">
        <v-tabs v-if="employeesSelected && isRight"
                v-model="tab"
                hide-slider
                background-color="background1"
                active-class="active-tab">
          <v-tab v-for="emp in empleadosFichajesMap" :key="emp.key.key">
            {{emp.key.key}} - {{emp.key.value}}
            <v-divider></v-divider>
            <!--botón para eliminar el empleado de la selección-->
            <v-btn icon small plain @click="removeEmpleado(emp)">
              <v-icon>mdi-close</v-icon>
            </v-btn>
          </v-tab>
        </v-tabs>
        <v-tabs-items v-model="tab">
          <v-tab-item v-for="item in empleadosFichajesMap" :key="item.key.key">
            <v-card v-if="isRight" tile elevation="0" color="background3" class="rounded-xl">
              <v-row class="px-5 pt-5">
                <v-text-field v-model="search" class="mx-3 text-field-class" append-icon="mdi-magnify"
                    :label="$t('lFilterSigning')" outlined>
                </v-text-field>
              </v-row>
              <componente-tabla :elements="item.value" :headers="headers" :search="search"></componente-tabla>
            </v-card>
          </v-tab-item>
        </v-tabs-items>
        <v-card v-if="!isRight" elevation="0" color="background3" class="rounded-xl">
          <v-row class="px-5 pt-5">
            <v-text-field v-model="search"
                class="mx-3 text-field-class" append-icon="mdi-magnify" outlined :label="$t('lFilterSigning')">
            </v-text-field>
          </v-row>
          <componente-tabla :elements="wrongSignings" :headers="headers" :search="search"></componente-tabla>
        </v-card>

      </v-tabs-items>

    </v-card>
  </div>
</template>

<script>
import validations from '@/mixins/validations'
import { consultasFichajes} from '@/services/fichaje/consultasFichajes.service'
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

      //Map of the relations between the clocks of an employee and its id
      empleadosFichajesMap: [],

      // Boolean to model the v-card
      employeesSelected: false,
      searched: true,

      // Object to model tabs
      tabDif: null,
      dataToShow: [],
      wrongSignings : [],
      isRight: true,
      tab: null,

      //Headers of the data table
      headers: [
        {text: this.$t('lType'), value: 'acTipoFichaje.nombre', align: 'left'},
        {text: this.$t('lSigningDate'), value: 'horaFichaje', sortable: true, align: 'left'},
        {text: this.$t('lProcedence'), value: 'acTipoProcedencia.nombre', align: 'left'},
        {text: this.$t('lCard'), value: 'tarjeta', cellClass: 'text-truncate truncate-config', width: 100, align: 'left'}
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
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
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
              this.empleadosFichajesMap = response.data
              // this.selectedEmpleadosTab= Object.keys(this.empleadosFichajesMap).sort()
              this.employeesSelected = true
              this.dialogLoadSpinner = false
            })
            .catch((error) => {
              this.dialogLoadSpinner = false
              this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            })
        .finally(()=>{
          this.searchWrongs()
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
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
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
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
      })

    },
    removeEmpleado(empleado){
      this.selectedEmpleadosTab.splice( this.selectedEmpleadosTab.indexOf( empleado ), 1 )
      delete this.empleadosFichajesMap[empleado.idCiaEmpleado]
    },

    typeChangeRightSignings(){
      this.dataToShow=this.empleadosFichajesMap;
      this.isRight=true;
    },

    typeChangeWrongSignings(){
      this.dataToShow=this.wrongSignings;
      this.isRight=false;
    },

  },

  computed: {
    pageTitle () {
      return this.$route.meta.title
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