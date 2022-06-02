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

       <v-card v-if="showDataTableProjects" class="rounded-xl ma-3">
        <v-card-text >
          <v-card fluid  elevation="0">
            <v-card-title>
              <v-text-field class="text-field-class" v-model="search" append-icon="mdi-magnify" outlined
                            :label="$t('lConsultsFilter')"
              ></v-text-field>
              <v-spacer></v-spacer>
            </v-card-title>
            <v-data-table :headers="headers"
                :items="itemsProjects" item-key="code" :footer-props="footerProps"
                :expanded="expanded" show-expand :search="search" class="elevation-1" @click:row="clicked">
              <template v-slot:expanded-item="{ headers, item }" >
                <td :colspan="headers.length">
                  <v-data-table :items="listFinal(item.months)" :headers="headersDatails" :footer-props="footerPropsDatails"
                                :hide-default-footer="(item.months.length < 10)" class="elevation-1 mb-5 mt-5"
                                :item-class="tableDatails">
                    <template v-slot:[`item.progress`]="{ item }">{{ item.progress +'%' }}</template>
                    <template v-slot:[`item.earnings`]="{ item }">{{ formatterEuro(item.earnings) }}</template>
                    <template v-slot:[`footer.page-text`]="props">
                      {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
                    </template>
                  </v-data-table>
                </td>
              </template>
              <template v-slot:[`footer.page-text`]="props">
                {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
              </template>
            </v-data-table>
          </v-card>
        </v-card-text>
      </v-card>
    </div>

</template>

<script>

import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos"
import {consultasRentabilidadService} from "../../services/proyectos/consultasRentabilidad.service"
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import LoadSpinner from '../../components/LoadSpinner.vue'

export default {
  name: "consultaRentabilidadMensualIngresos",
  mixins:[dateFormatting],
  components: {
    ComponenteCabecera,
    LoadSpinner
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
      // Boolean para mostrar la tabla
      showDataTableProjects: false,
      //Spinner
      dialogLoadSpinner : false,
      message : '',
      // String for searching
      search: "",
      // Listas de proyectos
      itemsProjects: [],
      //headers
      headers: [
        {text: this.$t("lCode"), value: "code", align: "left", sortable: true, filterable: true, width: "10%",},
        {text: this.$t("lName"), value: "name", align: "left", sortable: true, filterable: true, width: "15%",},
        {text: this.$t("lEU"), value: "unitExecution", align: "left", filterable: true, width: "20%", sortable: false},
        {text: this.$t("lDevelopmentType"), value: "developmentType", align: "left", filterable: true, width: "15%", sortable: false},
        {text: this.$t("lClient"), value: "client", align: "left", filterable: true, width: "10%", sortable: false},
        {text: this.$t("lStartDate"), value: "fechaInicio", align: "left", filterable: true, width: "10%", sortable: false},
        {text: this.$t("lEndDate"), value: "fechaFin", align: "left", filterable: true, width: "10%", sortable: false},
        {text: this.$t("lWarrantyDate"), value: "fechaGarantia", align: "left", filterable: true, width: "10%", sortable: false},
        {text: "", value: "data-table-expand",align: "center", sortable: false, filterable: false,},
      ],
      headersDatails: [
        {text: this.$t("lMonth"), value: "month", align: "center", sortable: false, filterable: true, width: "8%",},
        {text: this.$t("lAdvenceLevel"), value: "progress", align: "center", sortable: false, filterable: true, width: "8%",},
        {text: this.$t("lEarnings"), value: "earnings", align: "left", sortable: false, filterable: true, width: "10%",},
      ],

      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [5, 10, 20, { text: this.$t("lAll"), value: -1 },],
      },
      footerPropsDatails: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [12, { text: this.$t("lAll"), value: -1 }],
      },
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
            this.showDataTableProjects = true;
            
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
        
      if ( this.fechaInicio && this.fechaFin) {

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
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lProcessingExcel')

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

    clicked(value) {
      this.expanded.push(value);
    },

    listFinal(listMoths) {
      let list = [];

      listMoths.forEach(function(mes) {
        let ob = {};
        if (mes.progress != null) {
          ob = {
            month: mes.month,
            progress: mes.progress,
          };
        } else if (mes.earnings != null) {
          ob = {
            month: mes.month,
            earnings: mes.earnings,
          };
        }

        let nombreMes = ob["month"];
        // buscamos el objeto mes en la lista, si esta lo fusinamos
        if (list.findIndex((element) => element.month === nombreMes) != -1) {
          list.map(function(element) {
            if (element.month === nombreMes) {
              Object.assign(element, ob); // los fusinamos
              console.log(ob);
            }
          });
        } else {
          // si no existe lo agregamos
          list.push(ob);
        }
      });

      return list;
    },

  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
  },
  
};
</script>
