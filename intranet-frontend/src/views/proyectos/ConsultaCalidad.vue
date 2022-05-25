<template>
  <div>
    <componente-cabecera :page-title="pageTitle"
                         :viewCalidad="true"
                         :flag-initial-month="true"
                         :flag-final-month="true"
                         :flag-selector-project="true"
                         :flag-r-t="true"
                         :searchFunction="getCalidadProyectos"
                         :exportFunction="confirmExport">
    </componente-cabecera>

        <v-card-text v-if="showDataTableProjects">
          <v-card elevation="0" class="rounded-xl">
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
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos"
import {consultasRentabilidadService} from "../../services/proyectos/consultasRentabilidad.service"
import {empleadosService} from "@/services/mantenimiento/empleados.service"
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"

export default {

  name: 'consultasProyectosCalidad',
  mixins: [dateFormatting],
  components: {
    ComponenteCabecera
  },
  data() {
    return {
      // Rules of validation
      rules: {val: validations},
      
      // Validation variable
      validFechas: false,
      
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
        { text: this.$t('lCode'), value: 'codigo', align: 'left', sortable: false, filterable: true, width: '10%'},
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: false, filterable: true, width: '20%'},
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: false, filterable: true, width: '15%'},
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: false, filterable: true, width: '15%'},
        { text: this.$t('lWarrantyDate'), value: 'fechaGarantia', align: 'left', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lState'), value: 'estado', align: 'left', sortable: false, filterable: true, width: '11%' },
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

    getCalidadProyectos(filterStartMonth, filterFinalMonth, rtsSelectedIds, selectedProyectoId ){

        this.dialogLoadSpinner = true
        this.message = this.$t('lSearching')
      consultasRentabilidadService.getCalidadProyectos(filterStartMonth+ '-01', filterFinalMonth + '-31', selectedProyectoId, rtsSelectedIds)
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
     confirmExport(filterStartMonth,filterFinalMonth ,rtsSelectedIds, selectedProyectoId, selectedRTname, selectedProName) {

      if (filterStartMonth && filterFinalMonth) {

        mostrarSolicitudConfirmarOperacion("question",this.$t("tExport"),this.$t("lExportGeneral"),this.$t("bCancel").toUpperCase(),this.$t("bExport").toUpperCase()).
        then((result) => {

          if (result.isConfirmed) {
            this.exportConsulta(filterStartMonth, filterFinalMonth, rtsSelectedIds, selectedProyectoId, selectedRTname, selectedProName)
          }
        })
      } else {
        this.exportConsulta(filterStartMonth, filterFinalMonth, rtsSelectedIds, selectedProyectoId, selectedRTname, selectedProName)
      }
    },

    exportConsulta(filterStartMonth, filterFinalMonth, rtsSelectedIds, selectedProyectoId, selectedRTname, selectedProName){
      this.dialogLoadSpinner = true
        this.message = this.$t("lProcessingExcel");
        
        consultasRentabilidadService.exportCalidadExcel(filterStartMonth + '-01', filterFinalMonth + '-31', selectedProyectoId, rtsSelectedIds , selectedRTname, selectedProName)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", `Calidad Proyecto ${filterStartMonth}-01 ${filterFinalMonth}-31.xlsx`)
            document.body.appendChild(link)
            link.click()
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            console.log(error)
          })
    },

    clicked(value) {
      this.expanded.push(value)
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