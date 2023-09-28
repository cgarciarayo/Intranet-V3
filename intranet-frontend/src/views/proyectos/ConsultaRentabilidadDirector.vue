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
              :flagSelectorProject="true"
              :flagUE="true"
              :flagRT="true"
              :flagRC="true"
              :flagCliente="true"
              :searchFunction="getRentabilidadProyectos"
              :exportFunction="confirmExport"
              />

    <componente-leyenda-rentabilidad 
                    v-if="showProyectosRentabilidad" />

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
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import componenteTabla from "@/components/ComponenteTabla";
import ComponenteLeyendaRentabilidad from "../../components/Proyectos/ComponenteLeyendaRentabilidad"
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: 'consultaRentabilidadDirector',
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

      // Rules of validation
      rules: {
        val: validations
      },
      //fechas
      fechaInicio: '',
      fechaFin: '',
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
      //ids
      selectedProyectoId: [],
      selectedUEId: [],
      selectedRCId: [],
      selectedRTId: [],
      selectedClienteId: [],

      buscar: false,
      element: [],
      idRol: null,
      dialogInfoLeyendaEstado: false,
      roles: [
        { id: 1, nombre: this.$t('lRoleFilter5') },
        { id: 2, nombre: this.$t('lRoleFilter3') },
        { id: 3, nombre: this.$t('lRoleFilter4') },
      ],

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
        { text: this.$t('lCode'), value: 'codigo', align: 'left', sortable: true, filterable: true, width: '8%' ,class: "headerTableColor" },
        { text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: true, filterable: true ,class: "headerTableColor"},
        { text: this.$t('lEU'), value: 'unidadEjecucion', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: true, filterable: true,class: "headerTableColor"},
        { text: this.$t('lBL'), value: 'LineaNegocio', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: false, filterable: true, class: "headerTableColor" },
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: true, filterable: true, width: '7%',class: "headerTableColor" },
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: true, filterable: true, width: '7%',class: "headerTableColor" },
        { text: this.$t('lCodeFather'), value: 'codigoPadre', align: 'left', sortable: true, filterable: true, width: '7%',class: "headerTableColor" },
        { text: this.$t('lClient'), value: 'cliente', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: true, filterable: true ,class: "headerTableColor"},
        { text: this.$t('lOfferValue'), value: 'valorOferta', align: 'left', sortable: true, filterable: true, width: '9%' ,class: "headerTableColor"},
        { text: this.$t('lCostEffectivenessMinimumTarget'), value: 'rentabilidadMinimaObjetivo', align: 'left', sortable: true, filterable: true, width: '9%' ,class: "headerTableColor"},
        { text: this.$t('lCostEffectivenessActual'), value: 'rentabilidadActualFinal', align: 'left', sortable: true, filterable: true, width: '11%',class: "headerTableColor" },
        { text: this.$t('lCostEffectivenessInitial'), value: 'rentabilidadInicial', align: 'left', sortable: true, filterable: true, width: '7%' ,class: "headerTableColor"},
        { text: this.$t('lState'), value: 'estado', align: 'left', sortable: false, filterable: true, width: '3%',class: "headerTableColor" },
        {  value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%',class: "headerTableColor" }
      ],

      headersProyectoSinRentabilidad: [
        { text: this.$t('lCode'), value: 'codigo', align: 'left', sortable: true, filterable: true, width: '2%' ,class: "headerTableColor" },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: true, filterable: true, width: '8%' ,class: "headerTableColor"},
        { text: this.$t('lEU'), value: 'unidadEjecucion', align: 'left', sortable: true, filterable: true, width: '10%',class: "headerTableColor"},
        { text: this.$t('lBL'), value: 'LineaNegocio', align: 'left', width: '10%', sortable: false, filterable: true, class: "headerTableColor" },
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: true, filterable: true, width: '7%' ,class: "headerTableColor"},
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: true, filterable: true, width: '5%',class: "headerTableColor" },
        { text: this.$t('lCodeFather'), value: 'codigoPadre', align: 'left', sortable: true, filterable: true, width: '7%',class: "headerTableColor" },
        { text: this.$t('lClient'), value: 'cliente', align: 'left', sortable: true, filterable: true, width: '7%',class: "headerTableColor" },
        { text: this.$t('lState'), value: 'estado', align: 'left', sortable: false, filterable: true, width: '3%',class: "headerTableColor" },
        {  value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%',class: "headerTableColor" }
      ],

      // Listas de proyectos
      itemsProyectoRentabilidad: [],
      itemsProyectoSinRentabilidad: [],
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

    editItem(item) {
    let idProyectoEdit = item.codigo.toString()
     this.$router.push('/intranet/gestionProyectos/proyecto/' + this.$route.params.originView +'/'+ idProyectoEdit);
    },

    getRentabilidadProyectos() {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')
      //establecemos el valor de las variables accediendo al valor del componente hijo
      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
      this.selectedProyectoId = this.$refs.componenteCabecera.selectedProyectoId
      this.selectedUEId = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds
      this.selectedRCId = this.$refs.componenteCabecera.rcsSelected
      this.selectedRTId = this.$refs.componenteCabecera.rtsSelectedIds
      this.selectedClienteId = this.$refs.componenteCabecera.clientesSelectedFilter

        consultasRentabilidadService.getRentabilidadDirector( this.fechaInicio+'-01', this.fechaFin+'-31',  this.selectedProyectoId, this.selectedUEId, this.selectedRTId, this.selectedRCId, this.selectedClienteId)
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

        this.gestionAvisos("question",this.$t("tExport"),this.$t("lExportGeneral"),true, true)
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
        this.selectedUEId = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds
        this.selectedRCId = this.$refs.componenteCabecera.rcsSelected
        this.selectedRTId = this.$refs.componenteCabecera.rtsSelectedIds
        this.selectedClienteId = this.$refs.componenteCabecera.clientesSelectedFilter

        consultasRentabilidadService.exportRentabilidadAdminYDirectorExcel( this.fechaInicio+'-01', this.fechaFin+'-31',  this.selectedProyectoId, this.selectedUEId, this.selectedRTId, this.selectedRCId, this.selectedClienteId)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", `RentabilidadDirector.${this.fechaInicio}-01_${this.fechaFin}-31.xlsx`)
            document.body.appendChild(link)
            link.click()
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos("error",this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false)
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
 
}
</script>
