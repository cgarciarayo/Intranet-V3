<template>
  <div>
    <div class="mt-5 ml-5">
      <h1>{{ this.pageTitle }}</h1>
    </div>

    <div>
      <v-card v-if="this.pageTitle === 'Consulta Rentabilidad Administración'" class="ma-5" title elevation="4">
        <v-row class="mx-2">
          <!-- Poner fecha de inicio -->
          <v-col cols="2">
            <v-menu
                ref="menuMesInicio"
                v-model="modalFechaIni"
                :close-on-content-click="false"
                :return-value.sync="fechaInicio"
                transition="scale-transition"
                offset-y
            >
              <template v-slot:activator="{ on, attrs }">
                <v-text-field
                    v-model="fechaInicio"
                    :rules="[rules.val.required]"
                    append-icon="mdi-calendar-month"
                    :label="$t('lInitialMonth')"
                    readonly
                    v-bind="attrs"
                    v-on="on"
                ></v-text-field>
              </template>
              <v-date-picker
                  @input="$refs.menuMesInicio.save(fechaInicio), modalFechaIni = false"
                  v-model="fechaInicio"
                  :max="fechaFin"
                  type="month"
                  locale="es-ES"
              >
              </v-date-picker>
            </v-menu>
          </v-col>
          <!-- Fecha final -->
          <v-col cols="2">
            <v-menu
                ref="menuMesFin"
                v-model="modalFechaFin"
                :close-on-content-click="false"
                :return-value.sync="fechaFin"
                transition="scale-transition"
                offset-y
            >
              <template v-slot:activator="{ on, attrs }">
                <v-text-field
                    v-model="fechaFin"
                    :rules="[rules.val.required]"
                    append-icon="mdi-calendar-month-outline"
                    :label="$t('lFinalMonth')"
                    :disabled="!fechaInicio"
                    readonly
                    v-bind="attrs"
                    v-on="on"
                ></v-text-field>
              </template>
              <v-date-picker
                  @input="$refs.menuMesFin.save(fechaFin), modalFechaFin=false"
                  v-model="fechaFin"
                  :min="fechaInicio"
                  type="month"
                  locale="es-ES"
              >
              </v-date-picker>
            </v-menu>
          </v-col>
          <!-- Checkbox Activos -->
          <v-col>
            <v-checkbox
                v-model="filterActive"
                :label="$t('lSeeActives2')"
                @change="toggleFilterCheckbox">
            </v-checkbox>
          </v-col>
        </v-row>
        <v-row class="mx-2">
          <!-- Text-field para buscar Unidad de Ejecución -->
          <v-col>
            <v-text-field
                :value="selectedUEId"
                :label="$t('lEU')"
                type="text"
                clearable
                append-icon="mdi-magnify"
                @click="dialogUESelector = true"
                @click:clear="selectedUEId=[], selectedUE=[]"

            >
              FALLO ABRIR SELECTOR SE PUEDE ABRIR OTRO
            </v-text-field>
            <UnidadesEjecucionSelector
                :dialogUnidadesEjecucionSelector.sync="dialogUESelector"
                :unidadesSelected.sync="selectedUE"
                :unidadesEjecucionList.sync="unidadesEjecucion"
                :singleSelection="false"
                @cancel="dialogUESelector=false"
                @save="saveUESelector"
            >
            </UnidadesEjecucionSelector>
          </v-col>
          <!-- Text-field para buscar Proyecto -->
          <v-col>
            <v-text-field
                :value="selectedProyectoId.join(', ')"
                :label="$t('tGestionProyectosProyecto')"
                type="text" clearable
                readonly
                append-icon="search"
                @click="dialogProyectoSelector = true"
                @click:clear="selectedProyectoId=[], selectedProyecto=[]"
            >
            </v-text-field>
            <proyecto-selector
                :dialog-proyecto-selector.sync="dialogProyectoSelector"
                :proyecto-selected.sync="selectedProyecto"
                @cancel="dialogProyectoSelector=false"
                @save="saveProyectoSelector"
            />
          </v-col>
          <!-- Text-field para buscar RT -->
          <v-col>
            <v-text-field
                :value="selectedRTId"
                type="text" clearable
                append-icon="mdi-magnify"
                :label="$t('lRoleFilter1')"
                @click="dialogRTSelector = true"
                @click:clear="selectedRTId=[], selectedRT=[]"
            >
            </v-text-field>
            <empleado-selector
                :dialogEmpleadoSelector.sync="dialogRTSelector"
                :empleadoSelected.sync="selectedRT"
                :empleadosList.sync="responsableTecnico"
                :page-title="this.$t('tSelectRT')"
                :singleSelection="false"
                @cancel="dialogRTSelector = false;"
                @save="saveRTSelector"
            >
            </empleado-selector>
          </v-col>
          <!-- Text-field para buscar RC -->
          <v-col>
            <v-text-field
                :value="selectedRCId"
                type="text" clearable
                append-icon="mdi-magnify"
                :label="$t('lRoleFilter2')"
                @click="dialogRCSelector = true"
                @click:clear="selectedRCId=[], selectedRC=[]"
            >
            </v-text-field>
            <empleado-selector
                :dialogEmpleadoSelector.sync="dialogRCSelector"
                :empleadoSelected.sync="selectedRC"
                :empleadosList.sync="responsableComercial"
                :page-title="this.$t('tSelectRC')"
                :singleSelection="false"
                @cancel="dialogRCSelector = false;"
                @save="saveRCSelector"
            >
            </empleado-selector>
          </v-col>
          <!-- Text-field para buscar Cliente -->
          <v-col>
            <v-text-field
                :value="selectedClienteId"
                :label="$t('lClient')"
                type="text"
                readonly
                append-icon="search"
                @click="dialogListaClientes = true"
                @click:clear="selectedCliente=[], selectedClienteId=[]"
            >
            </v-text-field>
            <cliente-selector
                :dialog-lista-clientes.sync="dialogListaClientes"
                :client-selected.sync="selectedCliente"
                @cancel="dialogListaClientes = false;"
                @save="saveClienteSelector"
            />
          </v-col>
        </v-row>
        <v-card-actions>
          <!-- Botones de buscar y exportar-->
          <v-col class="text-right">
            <v-btn
                color="primary"
                class="ma-4 btns-fichajes"
                @click="getRentabilidadProyectos"
                :disabled="!fechaInicio || !fechaFin"
            >
              {{ $t('bSearch') }}
            </v-btn>
            <v-btn
                color="primary"
                class="btns-fichajes"
                :loading="loadingExcel"
                @click="exportFichajes"
                :disabled="!fechaInicio || !fechaFin"
            >
              {{ $t('bExport') }}
            </v-btn>
          </v-col>
        </v-card-actions>
      </v-card>

      <v-card class="mx-5 mt-10" tile elevation="4" >
        <v-card-title style="font-size:3ex">
          <span> {{ $t('tProjectsWithProfitabilityData') }} </span>
          <v-select :items="['TME','CASER']"
                    v-model="projectsFilterValue"
                    label="Cliente"
                                ></v-select>
        </v-card-title>
        
        <v-data-table
            class="tabla"
            :headers="headersProyectoRentabilidad"
            :items="filteredProjects"
            sort-by="proyecto.idProyecto"
            :footer-props="footerProps"
        >
        
          <template v-slot:[`item.actions`]>
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    color="primary"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                >
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t('tEditProyect') }}</span>
            </v-tooltip>
          </template>
        </v-data-table>
      </v-card>

      <v-card class="mx-5 mt-10" tile elevation="4" >
        <v-card-title style="font-size:3ex">
          <span> {{ $t('tProjectsWithoutProfitabilityData') }} </span>
        </v-card-title>
        <v-data-table
            class="tabla"
            :headers="headersProyectoSinRentabilidad"
            :items="itemsProyectoSinRentabilidad"
            sort-by="proyecto.idProyecto"
            :footer-props="footerProps"
        >
          <template v-slot:[`item.actions`]>
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    color="primary"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                >
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t('tEditProyect') }}</span>
            </v-tooltip>
          </template>
        </v-data-table>
      </v-card>
    </div>
  </div>
</template>

<script>
import validations from '@/mixins/validations'
import {gestionarErrores} from "@/mixins/gestionAvisos"
import {empleadosService} from "@/services/mantenimiento/empleados.service"
import UnidadesEjecucionSelector from "@/components/UnidadesEjecucionSelector"
import empleadoSelector from "@/components/EmpleadoSelector"
import proyectoSelector from "@/components/ProyectoSelector"
import clienteSelector from "@/components/ClientsSelector"
import {unidadesEjecucionService} from "@/services/mantenimiento/unidadEjecucion.service"
import {consultasRentabilidadService} from "@/services/proyectos/consultasRentabilidad.service";

export default {
  name: 'consultaRentabilidad',
  components: {
    empleadoSelector,
    UnidadesEjecucionSelector,
    proyectoSelector,
    clienteSelector,
  },
  data() {
    return {
      // Rules of validation
      rules: {
        val: validations
      },

      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',

      // Validation variable
      validFechas: false,

      filterActive: false,

      // Modals of time
      modalFechaIni: false,
      modalFechaFin: false,

      buscar: false,
      element: [],
      idRol: null,
      roles: [
        { id: 1, nombre: this.$t('lRoleFilter5') },
        { id: 2, nombre: this.$t('lRoleFilter3') },
        { id: 3, nombre: this.$t('lRoleFilter4') },
      ],

      //Dialogs
      dialogUESelector: false,
      dialogRTSelector: false,
      dialogRCSelector: false,
      dialogProyectoSelector: false,
      dialogListaClientes: false,

      //Selected Data in the dialogs
      selectedUE: null,
      selectedProyecto: null,
      selectedCliente: null,
      selectedRC: null,
      selectedRT: null,

      //Selected data in form
      selectedIds: [],
      selectedUEId: [],
      selectedRCId: [],
      selectedRTId: [],
      selectedProyectoId: [],
      selectedClienteId: [],

      //Data from back-end
      unidadesEjecucion: [],
      responsableComercial: [],
      responsableTecnico: [],
      //PRUEBAS
      projectsFilterValue: null,

      // Boolean to model the v-card
      employeesSelected: false,

      // String for searching
      search: '',

      // Model of the excel loading
      loadingExcel: false,

      headersProyectoRentabilidad: [
        { text: this.$t('lCode'), value: 'codigo', align: 'left', sortable: true, filterable: true, width: '8%'  },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: true, filterable: true, width: '9%' },
        { text: this.$t('lEU'), value: 'unidadEjecucion', align: 'left', sortable: true, filterable: true, width: '10%'},
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: true, filterable: true, width: '7%' },
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: true, filterable: true, width: '7%' },
        { text: this.$t('lCodeFather'), value: 'codigoPadre', align: 'left', sortable: true, filterable: true, width: '7%' },
        { text: this.$t('lClient'), value: 'cliente', align: 'left', sortable: true, filterable: true, width: '8%' },
        { text: this.$t('lOfferValue'), value: 'valorOferta', align: 'left', sortable: true, filterable: true, width: '9%' },
        { text: this.$t('lCostEffectivenessMinimumTarget'), value: 'rentabilidadInicial', align: 'left', sortable: true, filterable: true, width: '9%' },
        { text: this.$t('lCostEffectivenessActual'), value: 'rentabilidadActualFinal', align: 'left', sortable: true, filterable: true, width: '11%' },
        { text: this.$t('lCostEffectivenessInitial'), value: 'rentabilidadInicial', align: 'left', sortable: true, filterable: true, width: '7%' },
        { text: this.$t('lState'), value: 'estado', align: 'left', sortable: false, filterable: true, width: '3%' },
        { text: this.$t('lActions'), value: 'actions', align: 'left', sortable: false, filterable: false, width: '5%' }
      ],

      headersProyectoSinRentabilidad: [
        { text: this.$t('lCode'), value: 'codigo', align: 'left', sortable: true, filterable: true, width: '8%'  },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: true, filterable: true, width: '9%' },
        { text: this.$t('lEU'), value: 'unidadEjecucion', align: 'left', sortable: true, filterable: true, width: '10%'},
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: true, filterable: true, width: '7%' },
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: true, filterable: true, width: '7%' },
        { text: this.$t('lCodeFather'), value: 'codigoPadre', align: 'left', sortable: true, filterable: true, width: '7%' },
        { text: this.$t('lClient'), value: 'cliente', align: 'left', sortable: true, filterable: true, width: '8%' },
        { text: this.$t('lActions'), value: 'actions', align: 'left', sortable: false, filterable: false, width: '5%' }
      ],

      itemsProyectoRentabilidad: [],
      itemsProyectoSinRentabilidad: [],

      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
    }
  },
  methods: {

    searchConsultaAdmin() {
      this.buscar = true
    },

    saveUESelector(unidadesEjecucion){
      this.selectedUEId = []
      this.selectedUE = unidadesEjecucion
      for (let ue of unidadesEjecucion) {
        this.selectedUEId.push(ue.idUnidadEjecucion)
      }
      this.dialogUESelector = false
    },

    saveProyectoSelector(proyectos){
      this.selectedProyectoId = []
      this.selectedProyecto = proyectos
      for (let pr of proyectos) {
        this.selectedProyectoId.push(pr.idProyecto)
      }
      this.dialogProyectoSelector = false
    },

    saveRTSelector(responsablesTecnicos){
      this.selectedRTId = []
      this.selectedRT = responsablesTecnicos
      for (let rt of responsablesTecnicos) {
        this.selectedRTId.push(rt.idCiaEmpleado)
      }
      this.dialogRTSelector = false
    },

    saveRCSelector(responsablesComerciales){
      this.selectedRCId = []
      this.selectedRC = responsablesComerciales
      for (let rc of responsablesComerciales) {
        this.selectedRCId.push(rc.idCiaEmpleado)
      }
      this.dialogRCSelector = false
    },

    saveClienteSelector(clientes){
      this.selectedClienteId = []
      this.selectedCliente = clientes
      this.selectedClienteId = clientes.idCliente
      this.dialogListaClientes = false
    },

    getEU() {
      this.unidadesEjecucion = []
      let filteredActive = true;
      unidadesEjecucionService.getEU(filteredActive)
          .then((response) => {
            console.log('Respuesta de getEU')
            console.log(response)
            this.unidadesEjecucion = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    getResponsableComercial() {
      let idRolRC = 7
      empleadosService.getEmployeesByIdRol(idRolRC)
          .then((response) => {
            this.responsableComercial = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    getResponsableTecnico() {
      let idRolRT = 5
      empleadosService.getEmployeesByIdRol(idRolRT)
          .then((response) => {
            this.responsableTecnico = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },

    getRentabilidadProyectos() {
      consultasRentabilidadService.getRentabilidadProyectos(this.fechaInicio + '-01', this.fechaFin + '-31', this.selectedProyectoId, this.selectedUEId, this.selectedRTId, this.selectedRCId, this.selectedClienteId)
          .then((response) => {
            this.itemsProyectoRentabilidad = response.data.key
            this.itemsProyectoSinRentabilidad = response.data.value
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    toggleFilterCheckbox() {

    },
//PRUEBAS
    setListActives(){
      let listaConRentbalidad = []
      let listaSinRentabilidad = []
      let hoy = new Date()

      this.itemsProyectoRentabilidad.forEach(function(listCR){
        
        if(listCR.fechaGarantia != null && listCR.fechaGarantia <= hoy){
            listaConRentbalidad.push(listCR)
        }
      })

      this.rentabilidadActivo =  listaConRentbalidad

      this.itemsProyectoSinRentabilidad.forEach(function(listSR){
        if(listSR.fechaGarantia != null && listSR.fechaGarantia <= hoy){
            listaSinRentabilidad.push(listSR)
        }
      })
      
      this.sinRentabilidadActivo = listaSinRentabilidad
    }
  },
  computed: {

    filteredProjects(){
      return this.itemsProyectoRentabilidad.filter((i) => {
        return !this.projectsFilterValue || (i.cliente === this.projectsFilterValue);
      })
    },
    pageTitle() {
      return this.$route.meta.title
    },
  },
  mounted() {
    this.getEU()
    this.getResponsableComercial()
    this.getResponsableTecnico()
  },
}
</script>
<style>

</style>