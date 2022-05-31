<template>
  <div>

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
import validations from '@/mixins/validations'
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos"
import {consultasRentabilidadService} from "../../services/proyectos/consultasRentabilidad.service"
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import componenteTabla from "@/components/ComponenteTabla";

export default {

  name: 'consultasProyectosCalidad',
  mixins: [dateFormatting],
  components: {
    ComponenteCabecera,
    componenteTabla,
    
  },
  data() {
    return {
      
      // fechas
      fechaInicio: '',
      fechaFin: '',
      //Selected data in form
      selectedRTId: [],
      selectedProyectoId: [],
      selectedRTname: [],
      selectedProName: [],
      // Boolean para mostrar la tabla
      showDataTableProjects: false,
      // String for searching
      search: '',
      // Listas de proyectos
      itemsProjects: [],
      //headers
      headers: [
        { text: this.$t('lCode'), value: 'codigo', align: 'left', sortable: false, filterable: true, width: '10%'},
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: false, filterable: true, width: '20%'},
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: false, filterable: true, width: '15%'},
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: false, filterable: true, width: '15%'},
        { text: this.$t('lWarrantyDate'), value: 'fechaGarantia', align: 'left', sortable: false, filterable: true, width: '15%' },
        { text: this.$t('lState'), value: 'estado', align: 'left', sortable: false, filterable: true, width: '11%' },
        { text: this.$t('lOffer'), value: 'oferta', align: 'left', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lOrder'), value: 'pedido', align: 'left', sortable: false, filterable: true, width: '7%' },
        
      ],

    }
  },
  methods: {

    getCalidadProyectos(){

      this.dialogLoadSpinner = true
      this.message = this.$t('lSearching')

      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
      this.selectedProyectoId = this.$refs.componenteCabecera.selectedProyectoId
      this.selectedRTId = this.$refs.componenteCabecera.rtsSelectedIds
      this.selectedProName = this.$refs.componenteCabecera.selectedProName
      this.selectedRTname = this.$refs.componenteCabecera.selectedRTname

      consultasRentabilidadService.getCalidadProyectos(this.fechaInicio +'-01', this.fechaFin +'-31', this.selectedProyectoId, this.selectedRTId)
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
     confirmExport() {

      if (this.fechaInicio && this.fechaFin) {

        mostrarSolicitudConfirmarOperacion("question",this.$t("tExport"),this.$t("lExportGeneral"),this.$t("bCancel").toUpperCase(),this.$t("bExport").toUpperCase()).
        then((result) => {

          if (result.isConfirmed) {
            this.exportConsulta()
          }
        })
      } else {
        this.exportConsulta()
      }
    },

    exportConsulta(){

      this.dialogLoadSpinner = true
      this.message = this.$t("lProcessingExcel");
        
        consultasRentabilidadService.exportCalidadExcel(this.fechaInicio +'-01', this.fechaFin +'-31', this.selectedProyectoId, this.selectedRTId, this.selectedRTname, this.selectedProName)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", `Calidad Proyecto ${this.fechaInicio}-01 ${this.fechaFin}-31.xlsx`)
            document.body.appendChild(link)
            link.click()
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            console.log(error)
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