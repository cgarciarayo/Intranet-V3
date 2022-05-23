<template>
  <div>
      <v-card elevation="0" color="background3" class="rounded-xl  card-consultas pa-5 mb-10">
      <v-row class="mt-5 ml-5" v-if="this.pageTitle">
          <h2>{{ this.pageTitle }}</h2>
        </v-row>
        
          <v-row class="mt-7 ml-3 mr-3">
            <!-- Poner fecha de inicio -->
            <v-col cols="12" sm="6" lg="2">
              <v-menu class="px-4 ma-4" v-model="modalFechaIni" :close-on-content-click="false"
                      :nude-right="40" transition="scale-transition" offset-y min-width="auto">
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field class="text-field-class" outlined :value="setSeparatorToDatePickerMonths(fechaInicio)"
                                :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
                                append-icon="mdi-calendar-month" :label="$t('lInitialMonth')" readonly v-bind="attrs" v-on="on">
                  </v-text-field>
                </template>

                <v-date-picker @input="modalFechaIni = false" v-model="fechaInicio" :max="fechaFin" width="375" locale="es-ES" type="month">
                </v-date-picker>

              </v-menu>
            </v-col>
            <!-- Fecha final -->
            <v-col cols="12" sm="6" lg="2">
              <v-menu class="px-4 ma-4" v-model="modalFechaFin" :close-on-content-click="false"
                      :nude-right="40" transition="scale-transition" offset-y min-width="auto">
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field class="text-field-class" outlined :value="setSeparatorToDatePickerMonths(fechaFin)"
                                :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
                                append-icon="mdi-calendar-month" :label="$t('lFinalMonth')" readonly v-bind="attrs" v-on="on">
                  </v-text-field>
                </template>
                <v-date-picker @input="modalFechaFin = false" v-model="fechaFin" :min="fechaInicio" width="375" locale="es-ES" type="month">
                </v-date-picker>
              </v-menu>
            </v-col>
            <!-- Text-field para buscar Proyecto -->
            <v-col cols="12" sm="6" lg="2">
              <v-text-field
                  class="text-field-class" outlined
                  :value="selectedProyectoId.join(', ')" :label="$t('tGestionProyectosProyecto')"
                  type="text" clearable readonly append-icon="search"
                  @click="dialogProyectoSelector = true" @click:clear="selectedProyectoId=[], selectedProyecto=[]">
              </v-text-field>
              <proyecto-selector
                  :dialog-proyecto-selector.sync="dialogProyectoSelector" :proyecto-selected.sync="selectedProyecto"
                  @cancel="dialogProyectoSelector=false" @save="saveProyectoSelector"/>
            </v-col>
            <!-- Text-field para buscar RT -->
            <v-col  cols="12"  sm="6" lg="2">
              <v-text-field class="text-field-class" outlined :value="selectedRTId.join(', ')"
                            type="text" append-icon="mdi-magnify" :label="$t('lRoleFilter1')" @click="dialogRTSelector = true"
                            @click:clear="selectedRTId=[], selectedRT=[]">
              </v-text-field>
              <empleado-selector :dialogEmpleadoSelector.sync="dialogRTSelector" :empleadoSelected.sync="selectedRT"
                                 :empleadosList.sync="responsableTecnico" :page-title="this.$t('tSelectRT')" :singleSelection="false"
                                 @cancel="dialogRTSelector = false;" @save="saveRTSelector">
              </empleado-selector>
            </v-col>
          </v-row>
          <v-row class="ml-0">
            <v-col>
              <v-btn color="primary" class="ma-3" :disabled="!fechaInicio || !fechaFin" @click="getCalidadProyectos">{{ $t('bSearch') }}</v-btn>
              <v-btn :disabled="!fechaInicio || !fechaFin" color="primary" class="ma-3">{{ $t('bExport') }}</v-btn>
            </v-col>
          </v-row>
        </v-card>
        
        <v-card-text v-if="showDataTableProjects">
          <v-card elevation="0">
            <v-card-title>
              <v-text-field class="text-field-class"
                            outlined v-model="search" append-icon="mdi-magnify"
                            :label="$t('ttSearchByNameOrCode')" single-line hide-details>
              </v-text-field>
            </v-card-title>
            <v-card-text>
              <v-data-table :headers="headers" :items="itemsProjects"
                            item-key="code" :footer-props="footerProps" :search="search" class="elevation-1">
                <template v-slot:[`item.oferta`]="{ item }">
                  <v-icon v-if="item.oferta" color="green">{{item.oferta}} mdi-checkbox-marked-circle</v-icon>
                  <v-icon v-else color="orange">mdi-minus-circle</v-icon>
                </template>
                <template v-slot:[`item.pedido`]="{ item }">
                  <v-icon v-if="item.pedido" color="green">{{item.pedido}} mdi-checkbox-marked-circle</v-icon>
                  <v-icon v-else color="orange">mdi-minus-circle</v-icon>
                </template>
                <!-- footer de la tabla-->
                <template v-slot:[`footer.page-text`]="props">
                  {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
                </template>
              </v-data-table>
            </v-card-text>
          </v-card>
        </v-card-text>
     
    </div>
  
</template>

<script>
import validations from '@/mixins/validations'
import {gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos"
import proyectoSelector from "@/components/ProyectoSelector"
import empleadoSelector from "@/components/EmpleadoSelector"
import {consultasRentabilidadService} from "../../services/proyectos/consultasRentabilidad.service"
import {empleadosService} from "@/services/mantenimiento/empleados.service"
import dateFormatting from "../../mixins/dateFormatting";

export default {

  name: 'consultasProyectosCalidad',
  mixins: [dateFormatting],
  components: {
    empleadoSelector,
    proyectoSelector
  },
  data() {
    return {
      // Rules of validation
      rules: {val: validations},
      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',
      // Validation variable
      validFechas: false,
      // Modals of time
      modalFechaIni: false,
      modalFechaFin: false,
      //Dialogs
      dialogProyectoSelector: false,
      dialogRTSelector: false,
      //Selected Data in the dialogs
      selectedProyecto: null,
      selectedRT: null,
      //Selected data in form
      selectedRTId: [],
      selectedProyectoId: [],
      // Boolean para mostrar la tabla
      showDataTableProjects: false,
      // String for searching
      search: '',
      // Listas de proyectos
      itemsProjects: [],
      //lista de responsables técnicos
      responsableTecnico : [],

      //headers
      headers: [
        { text: this.$t('lCode'), value: 'codigo', align: 'left', sortable: true, filterable: true, width: '10%'},
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: true, filterable: true, width: '20%'},
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: true, filterable: true, width: '15%'},
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: true, filterable: true, width: '15%'},
        { text: this.$t('lWarrantyDate'), value: 'fechaGarantia', align: 'left', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lState'), value: 'estado', align: 'left', sortable: true, filterable: true, width: '11%' },
        { text: this.$t('lOffer'), value: 'oferta', align: 'left', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lOrder'), value: 'pedido', align: 'left', sortable: false, filterable: true, width: '7%' },
        

      ],

      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      
    }
  },
  methods: {

    getCalidadProyectos(){
        this.dialogLoadSpinner = true
        this.message = this.$t('lSearching')
      consultasRentabilidadService.getCalidadProyectos(this.fechaInicio + '-01', this.fechaFin + '-31', this.selectedProyectoId, this.selectedRTId)
        .then( response => {
          this.itemsProjects = []
          this.itemsProjects = response.data
          if(this.itemsProjects.length != 0){
            this.dialogLoadSpinner = false
            this.showDataTableProjects = true
          }else{
            gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoDataProfitability'))
            this.dialogLoadSpinner = false
            this.showDataTableProjects = false
          }

        })
        .catch(error => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },

    parseDate (date) {
      if (date==null || date ==='') return null
      return date.split('-').reverse().join('/')
    },

    clicked(value) {
      this.expanded.push(value)
    },

    saveProyectoSelector(proyectos){
      this.selectedProyectoId = []
      this.selectedProyecto = proyectos
      for (let pr of proyectos) {
        this.selectedProyectoId.push(pr.idProyecto)
      }
      this.dialogProyectoSelector = false
    },

    getResponsableTecnico() {
      let idRolRT = 5
      empleadosService.getEmployeesByIdRol(idRolRT)
          .then((response) => {
            this.responsableTecnico = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })

          },
    
    saveRTSelector(responsablesTecnicos){
      this.selectedRTId = []
      this.selectedRT = responsablesTecnicos
      for (let rt of responsablesTecnicos) {
        this.selectedRTId.push(rt.idCiaEmpleado)
      }
      this.dialogRTSelector = false
    },

    

  },
  computed: {

    pageTitle() {
      return this.$route.meta.title
    },
  },
  mounted() {
    this.getResponsableTecnico()
  },
}
</script>