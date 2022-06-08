<template>
  <div>
    <componente-cabecera
                ref="componenteCabecera"
                :pageTitle="this.pageTitle"
                :flagInitialMonth="true"
                :flagFinalMonth="true"
                :flagSelectorEmployee="true"
                :searchFunction="searchFichajes"
                :exportFunction="confirmExport"
                />

    <v-card v-model="employeesSelected" style="margin: 20px;" v-if="employeesSelected" elevation="0" color="background3" class="rounded-xl">
      <v-tabs v-if="searched" v-model="tabDif">
        <v-tab @click="typeChangeRightSignings()">{{$t('menu.others.administrationRrhh.signing.correctsignig')}}</v-tab>
        <v-tab @click="typeChangeWrongSignings()">{{$t('menu.others.administrationRrhh.signing.errorSigning')}}</v-tab>
      </v-tabs>
      <v-tabs-items v-model="tabDif">
        <v-tabs v-if="employeesSelected && isRight" v-model="tab">
          <v-tab v-for="emp in selectedEmpleadosTab" :key="emp.idCiaEmpleado">
            {{emp.idCiaEmpleado}} - {{emp.nombre + ' ' + emp.primerApellido + ' ' + emp.segundoApellido}}
            <v-divider></v-divider>
            <!--botón para eliminar el empleado de la selección-->
            <v-btn icon small plain @click="removeEmpleado(emp)">
              <v-icon>mdi-close</v-icon>
            </v-btn>
          </v-tab>
        </v-tabs>
        <v-tabs-items v-model="tab">
          <v-tab-item v-for="item in empleadosFichajesMap" :key="item.tab">
            <v-card v-if="isRight" tile elevation="0" color="background3" class="rounded-xl">
              <v-row class="px-5 pt-5">
                <v-text-field v-model="search" class="mr-6 text-field-class" append-icon="mdi-magnify"
                    :label="$t('lFilterSigning')" outlined>
                </v-text-field>
              </v-row>
              <componente-tabla :elements="item" :headers="headers" :search="search"></componente-tabla>
            </v-card>
          </v-tab-item>
        </v-tabs-items>
        <v-card v-if="!isRight && wrongSignings.length!==0" elevation="0" color="background3" class="rounded-xl">
          <v-row class="px-5 pt-5">
            <v-text-field v-model="search"
                class="mr-6 text-field-class" append-icon="mdi-magnify" outlined :label="$t('lFilterSigning')">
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
import { gestionarErrores, mostrarSolicitudConfirmarOperacion } from "@/mixins/gestionAvisos";
import componenteTabla from "@/components/ComponenteTabla";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';

export default {
  name: "ConsultasFichajes",
  mixins:[dateFormatting],
  components: {
    ComponenteCabecera,
    componenteTabla
  },
  data(){
    return {
      empleados : [],
      list: [],
      // Validation variable
      validFechas: false,
      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',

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
        {text: this.$t('lSigningDate'), value: 'horaFichaje', sortable: true, filterable:false, align: 'left'},
        {text: this.$t('lProcedence'), value: 'acTipoProcedencia.nombre', align: 'left'},
        {text: this.$t('lCard'), value: 'tarjeta', cellClass: 'text-truncate truncate-config', width: 100, align: 'left'}
      ],

      // String for searching
      search: '',
    }
  },
  methods: {
    searchFichajes(){
      //establecemos las variables accediendo a los valores del componente hijo
      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
      this.selectedIds = this.$refs.componenteCabecera.selectedIdsEmployees
      this.selectedEmpleados = this.$refs.componenteCabecera.selectedEmpleados

        consultasFichajes.getAllFichajesByIdList(this.selectedIds.toString(),this.fechaInicio + '-01',this.fechaFin + '-01')
            .then((response) => {
              this.empleadosFichajesMap = response.data
              this.selectedEmpleadosTab=[].concat(this.selectedEmpleados)
              this.employeesSelected = true
            })
            .catch((error) => {
              gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
        .finally(()=>{
          this.searchWrongs()
        })

    },
    searchWrongs(){
      consultasFichajes.getAllFichajesErroneos(this.fechaInicio + '-01',this.fechaFin + '-01')
          .then((response) => {
            this.wrongSignings = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    confirmExport(){
      if(this.selectedIds.length===0){
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportSigning'),this.$t('lExportSigning'),
            this.$t('bCancel'),this.$t('bExport')).then((result) => {
          if (result.isConfirmed) {
            this.exportFichajes()
          }
        })
      }else{
        this.exportFichajes()
      }

    },

    exportFichajes(){

        consultasFichajes.exportFichajesEmpleados(this.selectedIds, this.fechaInicio+ '-01', this.fechaFin+ '-01')
            .then((response) => {
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', `FichajesEmpleados_${this.fechaInicio}-01_${this.fechaFin}-01.xlsx`);
              document.body.appendChild(link);
              link.click();
            }).catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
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