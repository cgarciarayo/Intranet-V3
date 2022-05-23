<template>
  <div>
       <v-card elevation="0" color="background3" class="rounded-xl card-consultas pa-5 mb-10">
        <componente-cabecera
                            :pageTitle="this.pageTitle"
                            :flagInitialMonth="true"
                            :flagFinalMonth="true"
                            :flagSelectorProject="true"
                            :flagUE="true"
                            :flagCliente="true"
                            :searchFunction="getRentabilidadProyectos"
                            :exportFunction="confirmExport">

        </componente-cabecera>
       </v-card>

       <v-card v-if="showDataTableProjects" class="rounded-xl">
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
import validations from '@/mixins/validations'
import {gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos"
import {unidadesEjecucionService} from "@/services/mantenimiento/unidadEjecucion.service"
import {consultasRentabilidadService} from "../../services/proyectos/consultasRentabilidad.service"
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';

export default {
  name: "consultaRentabilidadMensualIngresos",
  mixins:[dateFormatting],
  components: {
    ComponenteCabecera
  },
  data() {
    return {

         //fecha de hoy para limitar date-pikcers
      nowDate: new Date().toISOString().slice(0, 10),
      // Rules of validation
      rules: {
        val: validations,
      },

      // Initial and final Month
      fechaInicio: "",
      fechaFin: "",

      // Validation variable
      validFechas: false,

      // Modals of time
      modalFechaIni: false,
      modalFechaFin: false,

      //Modals of expanded data
      expanded: [],

      //Dialogs
      dialogUESelector: false,
      dialogProyectoSelector: false,
      dialogClienteSelector: false,

      //Selected Data in the dialogs
      selectedUE: null,
      selectedProyecto: null,
      selectedCliente: null,

      //Selected data in form
      selectedIds: [],
      selectedUEId: [],
      selectedProyectoId: [],
      selectedClienteId: [],

      //Data from back-end
      unidadesEjecucion: [],

      // Boolean para mostrar la tabla
      showDataTableProjects: false,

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
    formatearFechaMes(date) {
      if (date==null || date ==='') return null
      return date.split('-').reverse().join('/')
    },

    formatterEuro(value) {
     let result = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR'})
     return result.format(value)
    },

    getRentabilidadProyectos(filterStartMonth, filterFinalMonth, selectedProyectoId,unidadesEjecucionSelectedIds,clientesSelectedFilter) {

      consultasRentabilidadService.getDistribucionMensualIngresos(filterStartMonth +"-01", filterFinalMonth +"-31", selectedProyectoId, unidadesEjecucionSelectedIds, clientesSelectedFilter)
        .then((response) => {
          this.itemsProjects = [];
          this.itemsProjects = response.data;
          if (this.itemsProjects.length !== 0) {
            this.showDataTableProjects = true;
          } else {
            gestionarAvisos("warning",this.$t("tInfoAlert"),this.$t("lNoDataProfitability"));
          }
        })
        .catch((error) => {
          gestionarErrores(error,"error",this.$t("tErrorAlert"),this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"]));
        });
    },

    confirmExport(){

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

    saveUESelector(unidadesEjecucion) {
      this.selectedUE = unidadesEjecucion;
      this.selectedUEId = unidadesEjecucion.map((x) => x.idUnidadEjecucion);
      this.dialogUESelector = false;
    },

    saveProyectoSelector(proyectos) {
      this.selectedProyectoId = [];
      this.selectedProyecto = proyectos;
      for (let pr of proyectos) {
        this.selectedProyectoId.push(pr.idProyecto);
      }
      this.dialogProyectoSelector = false;
    },

    saveClienteSelector(clientes) {
      this.selectedClienteId = [];
      this.selectedCliente = clientes;
      for (let cl of clientes) {
        if (cl.idCliente !== undefined)
          this.selectedClienteId.push(cl.idCliente);
      }
      this.dialogClienteSelector = false;
    },

    getEU() {
      this.unidadesEjecucion = [];
      let filteredActive = true;
      unidadesEjecucionService
        .getEU(filteredActive)
        .then((response) => {
          this.unidadesEjecucion = response.data;
        })
        .catch((error) => {
          gestionarErrores(error, "error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"]));
        });
    },
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
  },
  mounted() {
    this.getEU();
  },
};
</script>
