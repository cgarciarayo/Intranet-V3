<template>
  <div>
    <div class="mt-5 ml-5">
      <h2>{{ this.pageTitle }}</h2>
    </div>

    <div>
      <v-card class="ma-5" title elevation="4">
        <v-row class="mx-2">
          <!-- Poner fecha de inicio -->
          <v-col cols="12" sm="6" md="3" lg="2">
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
                    outlined
                    class="text-field-class"
                    :value="formatearFechaMes(fechaInicio)"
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
                  :max="nowDate"
                  type="month"
                  locale="es-ES"
              >
              </v-date-picker>
            </v-menu>
          </v-col>
          <!-- Fecha final -->
          <v-col cols="12" sm="6" md="3" lg="2">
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
                    outlined
                    class="text-field-class"
                    :value="formatearFechaMes(fechaFin)"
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
                  :max="nowDate"
                  type="month"
                  locale="es-ES"
              >
              </v-date-picker>
            </v-menu>
          </v-col>
          <!-- Text-field para buscar Unidad de Ejecución -->
          <v-col cols="12" sm="6" md="4" lg="2">
            <v-text-field
                outlined
                class="text-field-class"
                :value="selectedUEId"
                :label="$t('lEU')"
                type="text"
                clearable
                append-icon="mdi-magnify"
                @click="dialogUESelector = true"
                @click:clear="selectedUEId=[], selectedUE=[]"

            >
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
          </v-col >
          <!-- Text-field para buscar Proyecto -->
          <v-col cols="12" sm="6" md="2" lg="2">
            <v-text-field
                outlined
                class="text-field-class"
                :value="selectedProyectoId.join(', ')"
                :label="$t('tGestionProyectosProyecto')"
                type="text" clearable
                readonly
                append-icon="mdi-magnify"
                @click="dialogProyectoSelector = true"
                @click:clear="selectedProyectoId=[], selectedProyecto=[]"
            >
            </v-text-field>
            <proyecto-selector
                :dialog-proyecto-selector.sync="dialogProyectoSelector"
                :proyecto-selected.sync="selectedProyecto"
                :proyectos-list.sync="proyectos"
                @cancel="dialogProyectoSelector=false"
                @save="saveProyectoSelector"
            />
          </v-col>

          <!-- Text-field para buscar RT -->
          <v-col cols="12" sm="6" md="4" lg="2">
            <v-text-field
                outlined
                class="text-field-class"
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
          <v-col cols="12" sm="6" md="4" lg="2">
            <v-text-field
                outlined
                class="text-field-class"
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
          <v-col cols="12" sm="6" md="4" lg="3">
            <v-text-field
                outlined
                class="text-field-class"
                :value="selectedClienteId"
                :label="$t('lClient')"
                type="text"
                clearable
                readonly
                append-icon="mdi-magnify"
                @click="dialogClienteSelector = true"
                @click:clear="selectedCliente=[], selectedClienteId=[]"
            >
            </v-text-field>
            <ClientesSelectorWithFrontPagination
                :dialogListaClientes.sync="dialogClienteSelector"
                :clientSelected.sync="selectedCliente"
                :clientesList.sync="clientes"
                :singleSelect="false"
                @cancel="dialogClienteSelector = false"
                @save="saveClienteSelector"
            />
          </v-col>

        </v-row>

          <v-card-actions class="mr-3">

            <!-- Botones de buscar y exportar-->
            <v-spacer></v-spacer>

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
                  :disabled="!fechaInicio || !fechaFin"
                  @click="confirmExport"
              >
                {{ $t('bExport') }}
              </v-btn>

          </v-card-actions>



      </v-card>

      <!--TABLA PROYECTOS CON RENTABILIDAD-->
      <v-card class="mx-5 mt-10" tile elevation="4" v-if="showProyectosRentabilidad">
        <v-card-title style="font-size:3ex">
          <span> {{ $t('tProjectsWithProfitabilityData') }} </span>
          <v-spacer></v-spacer>
          <v-checkbox
              v-model="projectsFilterValueRentabilidad"
              :label="$t('lSeeActives2')"
          >
          </v-checkbox>
        </v-card-title>
        <v-card-subtitle>
          <v-row>
            <v-col class="text-center">
              {{  this.rent.baja }}
              <span style="background-color:#F44336; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col class="text-center">
              {{  this.rent.media }}
              <span style="background-color:#e8e40c; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col class="text-center">
              {{ this.rent.buena }}
              <span style="background-color:#4CAF50; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-icon @click="dialogInfoLeyendaEstado=true">
              mdi-help
            </v-icon>
          </v-row>
        </v-card-subtitle>

        <v-data-table
            class="tabla"
            :headers="headersProyectoRentabilidad"
            :items="filteredProjectsRentabilidad"
            sort-by="proyecto.idProyecto"
            :footer-props="footerProps"
        >
          <template v-slot:[`item.valorOferta`]="{ item}">
            {{ formatterEuro(item.valorOferta) }}
          </template>

          <template v-slot:[`item.rentabilidadMinimaObjetivo`]="{ item }">
              {{ item.rentabilidadMinimaObjetivo + '%'}}
          </template>

          <template v-slot:[`item.rentabilidadActualFinal`]="{ item }">
            <v-chip :color="getColor(item.rentabilidad)" dark>
              {{ item.rentabilidadActualFinal +'%'}}
            </v-chip>
          </template>

          <template v-slot:[`item.rentabilidadInicial`]="{ item }">
              {{ item.rentabilidadInicial + '%'}}
          </template>

          <template v-slot:[`item.actions`]="{item}">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    color="primary"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                    @click="editItem(item)"
                >
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t('tEditProyect') }}</span>
            </v-tooltip>
          </template>
        </v-data-table>
      </v-card>

      <!--TABLA PROYECTOS SIN RENTABILIDAD-->
      <v-card class="mx-5 mt-10" tile elevation="4" v-if="showProyectosSinRentabilidad">
        <v-card-title style="font-size:3ex">
          <span> {{ $t('tProjectsWithoutProfitabilityData') }} </span>
          <v-spacer></v-spacer>
          <v-checkbox
              v-model="projectsFilterValueSinRentabilidad"
              :label="$t('lSeeActives2')"
          >
          </v-checkbox>
        </v-card-title>

        <v-data-table
            class="tabla"
            :headers="headersProyectoSinRentabilidad"
            :items="filteredProjectsSinRentabilidad"
            sort-by="proyecto.idProyecto"
            :footer-props="footerProps"
        >

          <template v-slot:[`item.actions`]="{item}">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    color="primary"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                    @click="editItem(item)"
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

    <!-- DIALOGO INFORMACION LEYENDA ESTADO RENTABILIDAD-->
    <v-dialog
        v-model="dialogInfoLeyendaEstado"
        max-width="1000px"
        overlay-opacity="0"
        transition="dialog-bottom-transition">
      <div>
        <v-card>
          <v-card-title>
            <div class="mt-5 pl-5">
              <h2>{{ $t('tLegendProfitabilityProject') }}</h2>
            </div>
          </v-card-title>
          <v-card-text>
            <v-data-table
                :headers="headersLeyenda"
                :items="itemsLeyenda"
                disable-pagination
                disable-filtering
                disable-sort
                hide-default-footer
                class="elevation-1"
                style="margin: 5px"
            >
              <template v-slot:[`item.estado`]="{ item }">
                <v-chip :color="getColor(item.estado)" dark>
                  {{ item.estado }}
                </v-chip>
              </template>
            </v-data-table>
          </v-card-text>
        </v-card>
      </div>
    </v-dialog>
  </div>


</template>

<script>
import validations from '@/mixins/validations'
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos"
import UnidadesEjecucionSelector from "@/components/UnidadesEjecucionSelector"
import empleadoSelector from "@/components/EmpleadoSelector"
import proyectoSelector from "@/components/ProyectoSelector"
import ClientesSelectorWithFrontPagination from "@/components/ClientesSelectorWithFrontPagination";
import {unidadesEjecucionService} from "@/services/mantenimiento/unidadEjecucion.service"
import {consultasRentabilidadService} from "@/services/proyectos/consultasRentabilidad.service";
import {gestionProyectosService} from "@/services/proyectos/gestionProyectos.service";
import {proyectoService} from "@/services/proyectos/proyecto.service";
import {clientesService} from "@/services/mantenimiento/clientes.service";

export default {
  name: 'consultaRentabilidadDirector',
  components: {
    empleadoSelector,
    UnidadesEjecucionSelector,
    proyectoSelector,
    ClientesSelectorWithFrontPagination,
  },
  data() {
    return {
      //fecha de hoy para limitar date-pikcers
      nowDate: new Date().toISOString().slice(0, 10),
      // Rules of validation
      rules: {
        val: validations
      },

      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',

      // Validation variable
      validFechas: false,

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

      // Leyenda estado rentabilidad
      rent: {
        baja: "R.A.F <= %R.I - %R.I*20%",
        media: "R.A.F < %R.I - %R.I*10%",
        buena: "R.A.F >= %R.I - %R.I*10%"
      },

      // Info tabla leyenda estado
      headersLeyenda:[
        { text: this.$t('lColour'), value: 'estado', align: 'left', width: '10%'  },
        { text: this.$t('lMeaning'), value: 'significado', align: 'left', width: '40%' },
      ],
      itemsLeyenda:[
        {estado: this.$t('lGood'), significado: this.$t('lGoodRent')},
        {estado: this.$t('lMedium'), significado: this.$t('lMediumRent')},
        {estado: this.$t('lLow'), significado: this.$t('lLowRent')}
      ],

      //Dialogs
      dialogInfoLeyendaEstado: false,
      dialogUESelector: false,
      dialogRTSelector: false,
      dialogRCSelector: false,
      dialogProyectoSelector: false,
      dialogClienteSelector: false,

      //Selected Data in the dialogs
      selectedUE: [],
      selectedProyecto: [],
      selectedCliente: [],
      selectedRC: [],
      selectedRT: [],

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
      proyectos: [],
      clientes: [],

      //Filtros proyectos activos
      projectsFilterValueRentabilidad: true,
      projectsFilterValueSinRentabilidad: false,

      // Boolean para mostrar tablas
      showProyectosRentabilidad: false,
      showProyectosSinRentabilidad: false,

      // Boolean to model the v-card
      employeesSelected: false,

      // String for searching
      search: '',

      // Model of the excel loading
      loadingExcel: false,

      headersProyectoRentabilidad: [
        { text: this.$t('lCode'), value: 'codigo', align: 'left', sortable: false, filterable: true, width: '8%'  },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: false, filterable: true, width: '9%' },
        { text: this.$t('lEU'), value: 'unidadEjecucion', align: 'left', sortable: false, filterable: true, width: '10%'},
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'center', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'center', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lCodeFather'), value: 'codigoPadre', align: 'center', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lClient'), value: 'cliente', align: 'left', sortable: false, filterable: true, width: '8%' },
        { text: this.$t('lOfferValue'), value: 'valorOferta', align: 'center', sortable: false, filterable: true, width: '9%' },
        { text: this.$t('lCostEffectivenessMinimumTarget'), value: 'rentabilidadMinimaObjetivo', align: 'center', sortable: false, filterable: true, width: '9%' },
        { text: this.$t('lCostEffectivenessActual'), value: 'rentabilidadActualFinal', align: 'center', sortable: false, filterable: true, width: '11%' },
        { text: this.$t('lCostEffectivenessInitial'), value: 'rentabilidadInicial', align: 'center', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lState'), value: 'estado', align: 'left', sortable: false, filterable: true, width: '3%' },
        { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width: '5%' }
      ],

      headersProyectoSinRentabilidad: [
        { text: this.$t('lCode'), value: 'codigo', align: 'left', sortable: false, filterable: true, width: '2%'  },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: false, filterable: true, width: '8%' },
        { text: this.$t('lEU'), value: 'unidadEjecucion', align: 'left', sortable: false, filterable: true, width: '10%'},
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'center', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'center', sortable: false, filterable: true, width: '5%' },
        { text: this.$t('lCodeFather'), value: 'codigoPadre', align: 'center', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lClient'), value: 'cliente', align: 'left', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lState'), value: 'estado', align: 'left', sortable: false, filterable: true, width: '3%' },
        { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width: '5%' }
      ],

      // Listas de proyectos
      itemsProyectoRentabilidad: [],
      itemsProyectoSinRentabilidad: [],

      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
    }
  },
  methods: {

    formatearFechaMes(date) {
      if (date) {
        let fecha = date.toString().split("-")
        return fecha[1] + "/" + fecha[0]
      }
      else {
        return ""
      }
    },

    editItem(item) {
      let idProyectoEdit = item.codigo.toString();
      this.$router.push('/intranet/gestionProyectos/proyecto/' + idProyectoEdit + '/rentabilidad');
    },

    saveUESelector(unidadesEjecucion){
      this.selectedUE = unidadesEjecucion
      this.selectedUEId = unidadesEjecucion.map(x => x.idUnidadEjecucion)
      this.dialogUESelector = false
    },

    saveProyectoSelector(proyectos){
      this.selectedProyecto = proyectos
      this.selectedProyectoId = proyectos.map(x => x.idProyecto)
      this.dialogProyectoSelector = false
    },

    saveRTSelector(responsablesTecnicos){
      this.selectedRT = responsablesTecnicos
      this.selectedRTId = responsablesTecnicos.map(x => x.idCiaEmpleado)
      this.dialogRTSelector = false
    },

    saveRCSelector(responsablesComerciales){
      this.selectedRC = responsablesComerciales
      this.selectedRCId = responsablesComerciales.map(x => x.idCiaEmpleado)
      this.dialogRCSelector = false
    },

    saveClienteSelector(clientes){
      this.selectedCliente = clientes
      this.selectedClienteId = clientes.map(x => x.idCliente)
      this.dialogClienteSelector = false
    },

    getEU() {
      this.unidadesEjecucion = []
      unidadesEjecucionService.getListEUByEmployee()
          .then((response) => {
            this.unidadesEjecucion = response.data
            if(this.unidadesEjecucion.length != 0){
              let idsUE = this.unidadesEjecucion.map(element => element.idUnidadEjecucion)
              this.getProyectos(idsUE)
            }
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    getProyectos(idsUE){
      gestionProyectosService.getProjectsByIdsUE(idsUE)
        .then((response) => {
          this.proyectos = response.data
          if(this.proyectos.length != 0){
            let idProyectos = this.proyectos.map(element => element.idProyecto)
            this.getRTs(idProyectos)
            this.getRCs(idProyectos)
            this.getClientes(idProyectos)
          }
        })
    },

    getRTs(idProyectos){
      proyectoService.getRTsByIdProjects(idProyectos)
        .then(response => {
          this.responsableTecnico = response.data
        })
    },

    getRCs(idProyectos){
      proyectoService.getRCsByIdProjects(idProyectos)
        .then(response => {
          this.responsableComercial = response.data
        })
    },

    getClientes(idProyectos){
      clientesService.getClientesByIdProjects(idProyectos)
        .then(response => {
          this.clientes = response.data
        })
    },

    getRentabilidadProyectos() {
        consultasRentabilidadService.getRentabilidadDirector(this.fechaInicio + '-01', this.fechaFin + '-31', this.selectedProyectoId, this.selectedUEId, this.selectedRTId, this.selectedRCId, this.selectedClienteId)
        .then((response) => {
          this.itemsProyectoRentabilidad = response.data.key
          this.showProyectosRentabilidad = response.data.key.length != 0
          this.itemsProyectoSinRentabilidad = response.data.value
          this.showProyectosSinRentabilidad = response.data.value.length != 0
          if(!this.showProyectosRentabilidad && !this.showProyectosSinRentabilidad)
            gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoDataProfitability'))
        })
        .catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },

    confirmExport() {

      if (this.selectedIds.length === 0) {

        mostrarSolicitudConfirmarOperacion("question",this.$t("tExport"),this.$t("lExportGeneral"),this.$t("bCancel").toUpperCase(),this.$t("bExport").toUpperCase()).
        then((result) => {

          if (result.isConfirmed) {
            this.exportConsulta();
          }
        })
      } else {
        this.exportConsulta()
      }
    },

    exportConsulta(){
      this.loading = true
        this.message = this.$t("lSearching");
        
        consultasRentabilidadService.exportRentabilidadAdminYDirectorExcel(this.fechaInicio + '-01', this.fechaFin + '-31', this.selectedProyectoId, this.selectedUEId, this.selectedRTId, this.selectedRCId, this.selectedClienteId)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", `RentabilidadDirector ${this.fechaInicio}-01 ${this.fechaFin}-31.xlsx`)
            document.body.appendChild(link)
            link.click()
          })
          .catch((error) => {
            console.log(error)
          })
    },

    getColor (estado) {
      if (estado === 'Baja') return 'red'
      else if (estado === 'Media') return 'yellow'
      else return 'green'
    },
    
    formatterEuro(value) {
     let result = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR'})

     return result.format(value)
    },
  },
  computed: {

    filteredProjectsRentabilidad(){
      return this.itemsProyectoRentabilidad.filter((i) => {
        return !this.projectsFilterValueRentabilidad || (i.activo == this.projectsFilterValueRentabilidad);
      })
    },

    filteredProjectsSinRentabilidad(){
      return this.itemsProyectoSinRentabilidad.filter((i) => {
        return !this.projectsFilterValueSinRentabilidad || (i.activo == this.projectsFilterValueSinRentabilidad);
      })
    },

    pageTitle() {
      return this.$route.meta.title
    },
  },
  mounted() {
    this.getEU()
  },
}
</script>
