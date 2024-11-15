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
          :dialogLoadSpinner="loading"
          :message="message"
          />
          
    <componente-cabecera 
                    ref="componenteCabecera"
                    :page-title="pageTitle"
                    :flag-initial-month="true"
                    :flag-final-month="true"
                    :flag-selector-project="true"
                    :flag-r-t="true"
                    :searchFunction="getCalidadProyectos"
                    :exportFunction="confirmExport"
                />

        <componente-tabla 
                      v-if="showDataTableProjects"
                      :headers="headers"
                      :elements="itemsProjects"
                      :search="search"
                      :flagSearch="true"
                      />

  </div>
</template>

<script>

import { consultasRentabilidadService } from "../../services/proyectos/consultasRentabilidad.service"
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import componenteTabla from "@/components/ComponenteTabla";
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";

export default {

  name: 'consultasProyectosCalidad',
  mixins: [dateFormatting],
  components: {
    dialogAvisos,
    ComponenteCabecera,
    componenteTabla,
    LoadSpinner,
    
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

      // fechas
      fechaInicio: '',
      fechaFin: '',
      //Selected data in form
      selectedRTId: [],
      selectedProyectoId: [],
      selectedRTname: [],
      selectedProName: [],
      //LoadSpinner
      loading: false,
      message: '',
      // Boolean para mostrar la tabla
      showDataTableProjects: false,
      // String for searching
      search: '',
      // Listas de proyectos
      itemsProjects: [],
      //headers
      headers: [
        { text: this.$t('lCode'), value: 'codigo', align: 'left', sortable: false, filterable: true, width: '5%',class: "headerTableColor"},
        { text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: '20%', sortable: false, filterable: true,class: "headerTableColor"},
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: false, filterable: true, width: '10%',class: "headerTableColor"},
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: false, filterable: true, width: '10%',class: "headerTableColor"},
        { text: this.$t('lWarrantyDate'), value: 'fechaGarantia', align: 'left', sortable: false, filterable: true, width: '10%' ,class: "headerTableColor"},
        { text: this.$t('lState'), value: 'estado', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: false, filterable: true,class: "headerTableColor" },
        { text: this.$t('lOffer'), value: 'oferta', align: 'left', sortable: false, filterable: true, width: '10%' ,class: "headerTableColor"},
        { text: this.$t('lOrder'), value: 'pedido', align: 'left', sortable: false, filterable: true, width: '10%' ,class: "headerTableColor"},
        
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
    getCalidadProyectos(){
      //activamos el LoadSpinner
      this.loading = true
      this.message = this.$t('lPerformingSearch')
      //establecemos el valor de las variables accediendo al valor del componente hijo
      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
      this.selectedProyectoId = this.$refs.componenteCabecera.selectedProyectoId
      this.selectedRTId = this.$refs.componenteCabecera.rtsSelectedIds
      this.selectedProName = this.$refs.componenteCabecera.selectedProName
      this.selectedRTname = this.$refs.componenteCabecera.selectedRTname

      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      consultasRentabilidadService.getCalidadProyectos(this.fechaInicio +'-01', this.fechaFin +'-31', this.selectedProyectoId, this.selectedRTId,userLogged)
        .then( response => {
          this.itemsProjects = []
          this.itemsProjects = response.data

          if(this.itemsProjects.length != 0){
            this.showDataTableProjects = true
          }else{
            this.loading = false
            this.showDataTableProjects = false
            this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoDataProfitability'), false, false)
          }
          this.loading = false
        })
        .catch(error => {
          this.loading = false
          this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false)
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
            if (result.isConfirmed) this.exportConsulta()
          })
      } else {
        this.exportConsulta()
      }
    },

    exportConsulta(){
      //activamos el LoadSpinner
      this.loading = true
      this.message = this.$t("lProcessingExcel");
      //establecemos el valor de las variables accediendo al valor del componente hijo
      this.selectedProyectoId = this.$refs.componenteCabecera.selectedProyectoId
      this.selectedRTId = this.$refs.componenteCabecera.rtsSelectedIds
      this.selectedProName = this.$refs.componenteCabecera.selectedProName
      this.selectedRTname = this.$refs.componenteCabecera.selectedRTname
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado 
        consultasRentabilidadService.exportCalidadExcel(this.fechaInicio +'-01', this.fechaFin +'-31', this.selectedProyectoId, this.selectedRTId, this.selectedRTname, this.selectedProName,userLogged)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", `CalidadProyecto.${this.fechaInicio}-01_${this.fechaFin}-31.xlsx`)
            document.body.appendChild(link)
            link.click()
            this.loading = false
          })
          .catch((error) => {
            console.log(error)
            this.loading = false
          })
    },

    
  },
  computed: {

    pageTitle() {
      return this.$route.meta.title
    },
  },
  
}
</script>