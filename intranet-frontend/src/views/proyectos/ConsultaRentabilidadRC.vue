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
                        :viewRentRTyRC="true"
                        :flagInitialMonth="true"
                        :flagFinalMonth="true"
                        :flagSelectorProject="true"
                        :flagCliente="true"
                        :searchFunction="getRentabilidadProyectos"
                        :exportFunction="confirmExport"
                        />

    <componente-leyenda-rentabilidad 
              v-if="showProyectosRentabilidad"
              />
  <!-- TABLA PROYECTOS CON RENTABILIDAD-->
      <componente-tabla
              v-if="showProyectosRentabilidad"
              :elements="filteredProjectsRentabilidad"
              :headers="headersProyectoRentabilidad"
              :flagTitleWithRent="true"
              :flagClientRent="true"
              :cardTitle="$t('tProjectsWithProfitabilityData')"
              :call-edit="editItem" 
            />

  <!--TABLA PROYECTOS SIN RENTABILIDAD-->
  <componente-tabla
              v-if="showProyectosSinRentabilidad"
              :elements="filteredProjectsSinRentabilidad"
              :headers="headersProyectoSinRentabilidad"
              :flagTitleWithoutRent="true"
              :flagClientRent="true"
              :cardTitle="$t('tProjectsWithoutProfitabilityData')"
              :call-edit="editItem"
            />

    </div>

</template>

<script>
import validations from '@/mixins/validations'
import {consultasRentabilidadService} from "@/services/proyectos/consultasRentabilidad.service";
import {clientesService} from "@/services/mantenimiento/clientes.service";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import componenteTabla from "@/components/ComponenteTabla";
import ComponenteLeyendaRentabilidad from "../../components/Proyectos/ComponenteLeyendaRentabilidad"
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";

export default {

  name: 'ConsultaRentabilidadRC',
  mixins:[dateFormatting],

  components: {
    ComponenteCabecera,
    componenteTabla,
    ComponenteLeyendaRentabilidad,
    LoadSpinner,
    dialogAvisos
  },
  data() {
    return {
      // Rules of validation
      rules: {
        val: validations
      },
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

      //fechas
      fechaInicio: '',
      fechaFin: '',
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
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
      //proyectos
      selectedProyectoId: [],
      //clientes
      selectedClientsId: [],
      
      // Model of the excel loading
      loadingExcel: false,

      headersProyectoRentabilidad: [
        { text: this.$t('lCode'), value: 'codigo', align: 'left', sortable: false, filterable: true, width: '8%' ,class: "headerTableColor" },
        { text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: false, filterable: true,class: "headerTableColor" },
        { text: this.$t('lEU'), value: 'unidadEjecucion', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: false, filterable: true,class: "headerTableColor"},
        { text: this.$t('lBL'), value: 'LineaNegocio', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: false, filterable: true, class: "headerTableColor" },
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: false, filterable: true, width: '7%',class: "headerTableColor" },
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: false, filterable: true, width: '7%',class: "headerTableColor" },
        { text: this.$t('lCodeFather'), value: 'codigoPadre', align: 'left', sortable: false, filterable: true, width: '7%',class: "headerTableColor" },
        { text: this.$t('lClient'), value: 'cliente', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: false, filterable: true,class: "headerTableColor" },
        { text: this.$t('lOfferValue'), value: 'valorOferta', align: 'left', sortable: false, filterable: true, width: '9%' ,class: "headerTableColor"},
        { text: this.$t('lCostEffectivenessMinimumTarget'), value: 'rentabilidadMinimaObjetivo', align: 'left', sortable: false, filterable: true, width: '9%',class: "headerTableColor" },
        { text: this.$t('lCostEffectivenessActual'), value: 'rentabilidadActualFinal', align: 'left', sortable: false, filterable: true, width: '11%',class: "headerTableColor" },
        { text: this.$t('lCostEffectivenessInitial'), value: 'rentabilidadInicial', align: 'left', sortable: false, filterable: true, width: '7%' ,class: "headerTableColor"},
        { text: this.$t('lState'), value: 'estado', align: 'left', sortable: false, filterable: true, width: '3%' ,class: "headerTableColor"},
        {  value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' ,class: "headerTableColor"}
      ],

      headersProyectoSinRentabilidad: [
        { text: this.$t('lCode'), value: 'codigo', align: 'left', sortable: false, filterable: true, width: '2%'  },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: false, filterable: true, width: '8%' },
        { text: this.$t('lEU'), value: 'unidadEjecucion', align: 'left', sortable: false, filterable: true, width: '10%'},
        { text: this.$t('lBL'), value: 'LineaNegocio', align: 'left', width: '10%', sortable: false, filterable: true},
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: false, filterable: true, width: '5%' },
        { text: this.$t('lCodeFather'), value: 'codigoPadre', align: 'left', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lClient'), value: 'cliente', align: 'left', sortable: false, filterable: true, width: '7%' },
        {  value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' }
      ],
    }
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    editItem(item) {
      let idProyectoEdit = item.codigo.toString();
      this.$router.push('/intranet/gestionProyectos/proyecto/' + idProyectoEdit + '/rentabilidad');
    },
    getRentabilidadProyectos() {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')
      //establecemos los valores accediendo a las variables del componente
      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
      this.selectedProyectoId = this.$refs.componenteCabecera.selectedProyectoId
      this.selectedClientsId = this.$refs.componenteCabecera.clientesSelectedFilter

      consultasRentabilidadService.getRentabilidadRC(this.fechaInicio + '-01', this.fechaFin+ '-31', this.idCiaEmpleado, this.selectedProyectoId, this.selectedClientsId)
          .then((response) => {
            this.itemsProyectoRentabilidad = response.data.first
            this.showProyectosRentabilidad = response.data.first.length != 0
            this.itemsProyectoSinRentabilidad = response.data.second
            this.showProyectosSinRentabilidad = response.data.second.length != 0

            if(!this.showProyectosRentabilidad && !this.showProyectosSinRentabilidad){
              this.dialogLoadSpinner = false
              this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoDataProfitability'), false, false)
            }
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },

    confirmExport() {
      //establecemos el valor de las variables accediendo al valor del componente hijo
      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth

      if (this.fechaInicio && this.fechaFin) {


        this.gestionAvisos("question",this.$t("tExport"),this.$t("lExportGeneral"), true, true)
        this.$refs.modalDialog.popUpPromise()
        .then((result) => {
          if (result.isConfirmed) {
            this.exportConsulta();
          }
        })
      } else {
        this.exportConsulta()
      }
    },

    exportConsulta(){
        //activamos el LoadSpinner
        this.dialogLoadSpinner = true
        this.message = this.$t("lProcessingExcel")
        //establecemos el valor de las variables accediendo al valor del componente hijo
        this.selectedProyectoId = this.$refs.componenteCabecera.selectedProyectoId
        this.selectedClientsId = this.$refs.componenteCabecera.clientesSelectedFilter

        consultasRentabilidadService.exportRentabilidadRCExcel(this.fechaInicio +'-01', this.fechaFin+'-31', this.idCiaEmpleado, this.selectedProyectoId, this.selectedClientsId)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", `RentabilidadResponsableComercial.${this.fechaInicio}-01_${this.fechaFin}-31.xlsx`)
            document.body.appendChild(link)
            link.click()
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos("error",this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false)
          })
    },

    getId(){
      this.idCiaEmpleado = JSON.parse(this.$store.getters.user).idCiaEmpleado
    },
    getClientes() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      clientesService.getClientesByRT(userLogged)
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
  },
}
</script>
<style>

</style>