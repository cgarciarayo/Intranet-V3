<template>
  <div>
    <v-form ref="form" lazy-validation v-model="validFechas">
        <v-card elevation="0" color="background3" style="margin: 20px;" class="rounded-xl mb-10  card-consultas">
          <v-row class="mx-2 mb-2">
            <div class="mt-5 ml-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
          </v-row>
          <v-row class="mx-4">
            <!-- Poner fecha de inicio -->
            <v-col cols="6" md="3">
              <v-menu class="px-4 ma-4" v-model="modalInit" :close-on-content-click="false"
                      :nude-right="40" transition="scale-transition" offset-y min-width="auto">
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field class="text-field-class" outlined :value="setSeparatorToDatePickerMonths(fechaInicio)"
                                :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
                                append-icon="mdi-event" :label="$t('lInitialMonth')" readonly v-bind="attrs" v-on="on">
                  </v-text-field>
                </template>
                <v-date-picker @input="modalInit = false" v-model="fechaInicio"
                               :max="fechaFin" locale="es-ES" :first-day-of-week="1" type="month" width="375px"
                               show-current>
                </v-date-picker>
              </v-menu>
            </v-col>
            <!-- Fecha final -->
            <v-col cols="6" md="3">
              <v-menu class="px-4 ma-4" v-model="modalFin" :close-on-content-click="false"
                      :nude-right="40" transition="scale-transition" offset-y min-width="auto">
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field class="text-field-class" outlined :value="setSeparatorToDatePickerMonths(fechaFin)"
                                :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
                                append-icon="mdi-event" :label="$t('lFinalMonth')" readonly v-bind="attrs" v-on="on">
                  </v-text-field>
                </template>
                <v-date-picker @input="modalFin = false" v-model="fechaFin"
                               :min="fechaInicio" locale="es-ES" :first-day-of-week="1" type="month" width="375px"
                               show-current>
                </v-date-picker>
              </v-menu>
            </v-col>

            <v-col cols="12" md="4">
              <v-text-field :value="selectedIds.join(', ')" :label="$t('lEmployees')" :placeholder="$t('lRequiredPlaceholder')"
                            :rules="rules.maxlength10Inclusive" readonly
                            append-icon="mdi-magnify" @click="dialogEmpleadoSelector = true"
                            class="text-field-class" outlined>
              </v-text-field>
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                  :empleadoSelected.sync="selectedEmpleados"
                  :singleSelection="false"
                  @cancel="dialogEmpleadoSelector = false;"
                  @save="saveEmpleadoSelector"
                  class="elevation-2"/>
            </v-col>
          </v-row>
          <v-row class="mx-3"> <!-- Botones de buscar y exportar-->
            <v-col>
              <!-- Botones de buscar y exportar-->
              <v-btn class=" mb-4 mr-4" right @click="searchFichajes" color="primary" :disabled="!fechaInicio || !fechaFin">
                {{$t('bSearch')}}
              </v-btn>
              <v-tooltip top>
                <template v-slot:activator="{ on, attrs }">
                  <v-btn class="mb-4" right @click="confirmExport" v-bind="attrs" v-on="on" color="primary"
                        :disabled="!fechaInicio || !fechaFin">
                    {{$t('bExport')}}
                  </v-btn>
                </template>
                <span>{{$t('ttExcelExport')}}</span>
              </v-tooltip>
            </v-col>
          </v-row>
        </v-card>
      </v-form>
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
import empleadoSelector from "@/components/EmpleadoSelector";
import {consultasFichajes} from '@/services/fichaje/consultasFichajes.service'
import {gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import componenteTabla from "@/components/ComponenteTabla";
import dateFormatting from "../../mixins/dateFormatting";

export default {
  name: "ConsultasFichajes",
  mixins:[dateFormatting],
  components: {
    empleadoSelector,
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
        {text: this.$t('lSigningDate'), value: 'horaFichaje', sortable: true, filterable:false},
        {text: this.$t('lProcedence'), value: 'acTipoProcedencia.nombre'},
        {text: this.$t('lCard'), value: 'tarjeta'}
      ],

      // String for searching
      search: '',
    }
  },
  methods: {
    searchFichajes(){
      if(this.$refs.form.validate()) {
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
      }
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

    saveEmpleadoSelector(empleados){
      this.selectedIds = []
      this.selectedEmpleadosTab = null
      this.empleadosFichajesMap = null
      this.selectedEmpleados = empleados
      for(let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado)
        console.log(this.selectedIds)
      }
      this.dialogEmpleadoSelector = false
    },

    confirmExport(){
      if(this.selectedIds.length===0){
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportSigning'),this.$t('lExportSigning'),
            this.$t('bCancel').toUpperCase(),this.$t('bExport').toUpperCase()).then((result) => {
          if (result.isConfirmed) {
            this.exportFichajes()
          }
        })
      }else{
        this.exportFichajes()
      }

    },

    exportFichajes(){
      if(this.$refs.form.validate()) {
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
      }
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