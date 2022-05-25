<template>
  <div>
    <div>

        <componente-cabecera
                            :pageTitle="this.pageTitle"
                            :viewRentRTyRC="true"
                            :flagInitialMonth="true"
                            :flagFinalMonth="true"
                            :flagSelectorProject="true"
                            :flagCliente="true"
                            :searchFunction="getRentabilidadProyectos"
                            :exportFunction="confirmExport"
                >

        </componente-cabecera>

      <!--TABLA PROYECTOS CON RENTABILIDAD-->
      <v-card class=" rounded-xl ma-3" tile elevation="4" v-if="showProyectosRentabilidad">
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
      <v-card class="rounded-xl ma-3" tile elevation="4" v-if="showProyectosSinRentabilidad">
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
import {consultasRentabilidadService} from "@/services/proyectos/consultasRentabilidad.service";
import {clientesService} from "@/services/mantenimiento/clientes.service";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';

export default {

  name: 'ConsultaRentabilidadRC',
  mixins:[dateFormatting],

  components: {
    ComponenteCabecera,
  },
  data() {
    return {
      // Rules of validation
      rules: {
        val: validations
      },

      dialogInfoLeyendaEstado: false,

      //id employee RC
      idCiaEmpleado: null,
      // Listas de proyectos
      itemsProyectoRentabilidad: [],
      itemsProyectoSinRentabilidad: [],
      // Boolean para mostrar tablas
      showProyectosRentabilidad: false,
      showProyectosSinRentabilidad: false,
      //Filtros proyectos activos
      projectsFilterValueRentabilidad: true,
      projectsFilterValueSinRentabilidad: false,
      // Leyenda estado rentabilidad
      rent: {
        baja: "R.A.F <= %R.I - %R.I*20%",
        media: "R.A.F < %R.I - %R.I*10%",
        buena: "R.A.F >= %R.I - %R.I*10%"
      },
      // Info tabla leyenda estado
      headersLeyenda:[
        { text: this.$t('lColour'), value: 'estado', align: 'left', width: '10%'  },
        { text: this.$t('lName'), value: 'significado', align: 'left', width: '40%' },
      ],
      itemsLeyenda:[
        {estado: this.$t('lGood'), significado: this.$t('lGoodRent')},
        {estado: this.$t('lMedium'), significado: this.$t('lMediumRent')},
        {estado: this.$t('lLow'), significado: this.$t('lLowRent')}
      ],


      // Model of the excel loading
      loadingExcel: false,



      headersProyectoRentabilidad: [
        { text: this.$t('lCode'), value: 'codigo', align: 'left', sortable: false, filterable: true, width: '8%'  },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: false, filterable: true, width: '9%' },
        { text: this.$t('lEU'), value: 'unidadEjecucion', align: 'left', sortable: false, filterable: true, width: '10%'},
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lCodeFather'), value: 'codigoPadre', align: 'left', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lClient'), value: 'cliente', align: 'left', sortable: false, filterable: true, width: '8%' },
        { text: this.$t('lOfferValue'), value: 'valorOferta', align: 'left', sortable: false, filterable: true, width: '9%' },
        { text: this.$t('lCostEffectivenessMinimumTarget'), value: 'rentabilidadMinimaObjetivo', align: 'left', sortable: false, filterable: true, width: '9%' },
        { text: this.$t('lCostEffectivenessActual'), value: 'rentabilidadActualFinal', align: 'left', sortable: false, filterable: true, width: '11%' },
        { text: this.$t('lCostEffectivenessInitial'), value: 'rentabilidadInicial', align: 'left', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lState'), value: 'estado', align: 'left', sortable: false, filterable: true, width: '3%' },
        {  value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' }
      ],

      headersProyectoSinRentabilidad: [
        { text: this.$t('lCode'), value: 'codigo', align: 'left', sortable: false, filterable: true, width: '2%'  },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: false, filterable: true, width: '8%' },
        { text: this.$t('lEU'), value: 'unidadEjecucion', align: 'left', sortable: false, filterable: true, width: '10%'},
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: false, filterable: true, width: '5%' },
        { text: this.$t('lCodeFather'), value: 'codigoPadre', align: 'left', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lClient'), value: 'cliente', align: 'left', sortable: false, filterable: true, width: '7%' },
        {  value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' }
      ],
      
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
    }
  },
  methods: {

    saveProyectoSelector(proyectos){
      this.selectedProyectoId = []
      this.selectedProyecto = proyectos
      for (let pr of proyectos) {
        this.selectedProyectoId.push(pr.idProyecto)
      }
      console.log(this.selectedProyecto)
      this.dialogProyectoSelector = false
    },

    getRentabilidadProyectos(filterStartMonth, filterFinalMonth, selectedProyectoId, clientesSelectedFilter) {

      consultasRentabilidadService.getRentabilidadRC(filterStartMonth + '-01', filterFinalMonth+ '-31', this.idCiaEmpleado, selectedProyectoId, clientesSelectedFilter)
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

    confirmExport(filterStartMonth, filterFinalMonth, selectedProyectoId, clientesSelectedFilter) {

      if (filterStartMonth && filterFinalMonth) {

        mostrarSolicitudConfirmarOperacion("question",this.$t("tExport"),this.$t("lExportGeneral"),this.$t("bCancel").toUpperCase(),this.$t("bExport").toUpperCase()).
        then((result) => {

          if (result.isConfirmed) {
            this.exportConsulta(filterStartMonth, filterFinalMonth, selectedProyectoId, clientesSelectedFilter);
          }
        })
      } else {
        this.exportConsulta(filterStartMonth, filterFinalMonth, selectedProyectoId, clientesSelectedFilter)
      }
    },

    exportConsulta(filterStartMonth, filterFinalMonth, selectedProyectoId, clientesSelectedFilter){
      this.loading = true
        this.message = this.$t("lSearching");

        consultasRentabilidadService.exportRentabilidadRCExcel(filterStartMonth+ '-01', filterFinalMonth + '-31', this.idCiaEmpleado, selectedProyectoId, clientesSelectedFilter)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", `RentabilidadResponsableComercial ${filterStartMonth}-01 ${filterFinalMonth}-31.xlsx`)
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

    getId(){
      this.idCiaEmpleado = JSON.parse(this.$store.getters.user).idCiaEmpleado
    },
    getClientes() {
      clientesService.getClientesByRT()
          .then(response => {
            this.clientes = response.data
          })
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
    this.getId()
    this.getClientes()
  },
}
</script>
<style>

</style>