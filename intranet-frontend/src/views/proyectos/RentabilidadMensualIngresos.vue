<template>
  <div>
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
                            :flagCliente="true"
                            :searchFunction="getRentabilidadProyectos"
                            :exportFunction="confirmExport"
                            />

        <componente-tabla-expandible
                          v-if="itemsProjects && itemsProjects.length > 0"
                          :headers="headers"
                          :elements="itemsProjects"
                          :search="search"
                          keyTable="code"
                          :flagDMI="true"
                          :headersDatails="headersDatails"
                            />

    </div>

</template>

<script>

import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos"
import {consultasRentabilidadService} from "../../services/proyectos/consultasRentabilidad.service"
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import componenteTablaExpandible from "@/components/componenteTablaExpandible";
import LoadSpinner from '../../components/LoadSpinner.vue'

export default {
  name: "consultaRentabilidadMensualIngresos",
  mixins:[dateFormatting],
  components: {
    ComponenteCabecera,
    LoadSpinner,
    componenteTablaExpandible,
  },
  data() {
    return {
      //fechas
      fechaInicio: '',
      fechaFin: '',
      //IDs seleccionados
      selectedProyectoId: [],
      selectedUEIds: [],
      selectedClientsIds: [],
      //Modals of expanded data
      expanded: [],
      //Spinner
      dialogLoadSpinner : false,
      message : '',
      // String for searching
      search: "",
      // Listas de proyectos
      itemsProjects: [],
      //headers
      headers: [
        {text: this.$t("lCode"), value: "code", align: "left", sortable: false, filterable: true, width: "10%",class: "headerTableColor"},
        {text: this.$t("lName"), value: "name", align: "left", sortable: false, filterable: true, width: "15%",class: "headerTableColor"},
        {text: this.$t("lEU"), value: "unitExecution", align: "left", filterable: true, width: "20%", sortable: false,class: "headerTableColor"},
        {text: this.$t("lDevelopmentType"), value: "developmentType", align: "left", filterable: true, width: "15%", sortable: false,class: "headerTableColor"},
        {text: this.$t("lClient"), value: "client", align: "left", filterable: true, width: "10%", sortable: false,class: "headerTableColor"},
        {text: this.$t("lStartDate"), value: "fechaInicio", align: "left", filterable: true, width: "10%", sortable: false,class: "headerTableColor"},
        {text: this.$t("lEndDate"), value: "fechaFin", align: "left", filterable: true, width: "10%", sortable: false,class: "headerTableColor"},
        {text: this.$t("lWarrantyDate"), value: "fechaGarantia", align: "left", filterable: true, width: "10%", sortable: false,class: "headerTableColor"},
        {text: "", value: "data-table-expand",align: "center", sortable: false, filterable: false,class: "headerTableColor"},
      ],
      headersDatails: [
        {text: this.$t("lMonth"), value: "month", align: "left", sortable: false, filterable: true, width: "8%",class: "headerTableColor"},
        {text: this.$t("lAdvenceLevel"), value: "progress", align: "left", sortable: false, filterable: true, width: "8%",class: "headerTableColor"},
        {text: this.$t("lEarnings"), value: "earnings", align: "left", sortable: false, filterable: true, width: "10%",class: "headerTableColor"},
      ],

    };
  },
  methods: {

    formatterEuro(value) {
     let result = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR'})
     return result.format(value)
    },

    getRentabilidadProyectos() {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')

      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
      this.selectedProyectoId = this.$refs.componenteCabecera.selectedProyectoId
      this.selectedUEIds = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds
      this.selectedClientsIds = this.$refs.componenteCabecera.clientesSelectedFilter

      consultasRentabilidadService.getDistribucionMensualIngresos(this.fechaInicio +"-01", this.fechaFin +"-31", this.selectedProyectoId, this.selectedUEIds, this.selectedClientsIds)
        .then((response) => {
          this.itemsProjects = [];
          this.itemsProjects = response.data;
          if (this.itemsProjects.length !== 0) {
            
          } else {
            gestionarAvisos("warning",this.$t("tInfoAlert"),this.$t("lNoDataProfitability"));
            this.dialogLoadSpinner = false
          }
          this.dialogLoadSpinner = false
        })
        .catch((error) => {
          gestionarErrores(error,"error",this.$t("tErrorAlert"),this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"]));
        });
    },

    confirmExport( ){
      //establecemos el valor de las variables accediendo al valor del componente hijo
      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth

      if ( this.fechaInicio && this.fechaFin) {

        mostrarSolicitudConfirmarOperacion("question",this.$t("tExport"),this.$t("lExportGeneral"),this.$t("bCancel"),this.$t("bExport")).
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
        //activamos el LoadSpinner
        this.dialogLoadSpinner = true
        this.message = this.$t('lProcessingExcel')
        //establecemos el valor de las variables accediendo al valor del componente hijo
        this.selectedProyectoId = this.$refs.componenteCabecera.selectedProyectoId
        this.selectedUEIds = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds
        this.selectedClientsIds = this.$refs.componenteCabecera.clientesSelectedFilter

        consultasRentabilidadService.exportDistribucionMensualIngresos(this.fechaInicio +"-01", this.fechaFin +"-31", this.selectedProyectoId, this.selectedUEIds, this.selectedClientsIds)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", `DistribucionMensual de Ingresos ${this.fechaInicio}-01 ${this.fechaFin}-31.xlsx`)
            document.body.appendChild(link)
            link.click()

            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            console.log(error)
            this.dialogLoadSpinner = false
          })

    },

  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
  },
  
};
</script>
