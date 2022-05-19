<template>

  <div>
    <div class="mt-5 ml-5"><h2>{{ this.pageTitle }}</h2></div>
    <div>
      <v-card class="ma-5" title elevation="1">
        <v-card-text class="py-0">
          <v-row class="mx-2">
            <v-col cols="12" sm="8" class="pb-0">
              <v-row class="mx-2">
                <!-- Poner fecha de inicio -->
                <v-col cols="12" sm="2">
                  <v-menu ref="menuMesInicio" v-model="modalFechaIni" :close-on-content-click="false"
                          min-width="auto" transition="scale-transition" offset-y>
                    <template v-slot:activator="{ on, attrs }">
                      <v-text-field outlined
                                    class="text-field-class" :value="setSeparatorToDatePickerMonths(fechaInicio)"
                                    :rules="[rules.val.required]" append-icon="mdi-calendar-month" :placeholder="$t('lRequiredPlaceholder')"
                                    :label="$t('lInitialMonth')" readonly v-bind="attrs" v-on="on">
                      </v-text-field>
                    </template>
                    <v-date-picker @input=" modalFechaIni = false" v-model="fechaInicio"
                                   :max="nowDate" type="month" width="375" locale="es-ES">
                    </v-date-picker>
                  </v-menu>
                </v-col>
                <!-- Fecha final -->
                <v-col cols="12" sm="2">
                  <v-menu ref="menuMesFin" v-model="modalFechaFin" :close-on-content-click="false"
                          transition="scale-transition" offset-y>
                    <template v-slot:activator="{ on, attrs }">
                      <v-text-field outlined class="text-field-class" :value="setSeparatorToDatePickerMonths(fechaFin)"
                                    :rules="[rules.val.required]" append-icon="mdi-calendar-month-outline" :placeholder="$t('lRequiredPlaceholder')"
                                    :label="$t('lFinalMonth')" readonly v-bind="attrs" v-on="on">
                      </v-text-field>
                    </template>
                    <v-date-picker @input="modalFechaFin=false" v-model="fechaFin" :min="fechaInicio" :max="nowDate"
                                   width="375" type="month" locale="es-ES">
                    </v-date-picker>
                  </v-menu>
                </v-col>
                <!-- Text-field para buscar Unidad de Ejecución -->
                <v-col cols="12" sm="3">
                  <v-text-field
                      class="text-field-class"
                      outlined :value="selectedUEId.join(', ')"  :label="$t('lEU')"
                      type="text" append-icon="mdi-magnify" @click="dialogUESelector = true">
                  </v-text-field>
                  <UnidadesEjecucionSelector :dialogUnidadesEjecucionSelector.sync="dialogUESelector"
                                             :unidadesSelected.sync="selectedUE" :unidadesEjecucionList.sync="unidadesEjecucion"
                                             :singleSelection="false" @cancel="dialogUESelector = false" @save="saveUESelector">
                  </UnidadesEjecucionSelector>
                </v-col>
                <v-col cols="12" sm="2">
                  <v-text-field class="text-field-class" outlined :value="selectedProyectoId.join(', ')"
                                :label="$t('tGestionProyectosProyecto')"  type="text" readonly
                                append-icon="search" @click="dialogProyectoSelector = true">
                  </v-text-field>
                  <proyecto-selector :dialog-proyecto-selector.sync="dialogProyectoSelector" :proyecto-selected.sync="selectedProyecto"
                                     @cancel="dialogProyectoSelector = false" @save="saveProyectoSelector"
                  />
                </v-col>
                <!-- Text-field para buscar Cliente -->
                <v-col cols="12" sm="2">
                  <v-text-field :value="selectedClienteId.join(', ')"
                                class="text-field-class" outlined :label="$t('lClient')"
                                type="text" readonly append-icon="mdi-magnify" @click="dialogClienteSelector = true">
                  </v-text-field>
                  <ClientesSelectorWithFrontPagination :dialogListaClientes.sync="dialogClienteSelector"
                                                       :clientSelected.sync="selectedCliente" :singleSelect="false" @cancel="dialogClienteSelector = false"
                                                       @save="saveClienteSelector"/>
                </v-col>
              </v-row>
            </v-col>
            <v-col class="pb-0" >
              <v-row class="d-flex flex-row justify-end mr-6 mt-4">
                <v-btn color="primary" @click="getRentabilidadProyectos" class="mr-4" :disabled="!fechaInicio || !fechaFin">{{ $t('bSearch') }}</v-btn>
                <v-btn color="primary" :disabled="!fechaInicio || !fechaFin">{{ $t('bExport') }}</v-btn>
              </v-row>
            </v-col>
          </v-row>
        </v-card-text>
        <v-card-text>
          <v-card fluid v-if="showDataTableProjects" elevation="0">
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
  </div>

</template>

<script>
import validations from '@/mixins/validations'
import {gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos"
import UnidadesEjecucionSelector from "@/components/UnidadesEjecucionSelector"
import proyectoSelector from "@/components/ProyectoSelector"
import {unidadesEjecucionService} from "@/services/mantenimiento/unidadEjecucion.service"
import {consultasRentabilidadService} from "../../services/proyectos/consultasRentabilidad.service"
import ClientesSelectorWithFrontPagination from "@/components/ClientesSelectorWithFrontPagination";
import dateFormatting from "../../mixins/dateFormatting";

export default {
  name: "consultaRentabilidadMensualIngresos",
  mixins:[dateFormatting],
  components: {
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

    getRentabilidadProyectos() {
      consultasRentabilidadService
        .getDistribucionMensualIngresos(
          this.fechaInicio + "-01",
          this.fechaFin + "-31",
          this.selectedProyectoId,
          this.selectedUEId,
          this.selectedClienteId
        )
        .then((response) => {
          this.itemsProjects = [];
          this.itemsProjects = response.data;
          if (this.itemsProjects.length !== 0) {
            this.showDataTableProjects = true;
          } else {
            gestionarAvisos(
              "warning",
              this.$t("tInfoAlert"),
              this.$t("lNoDataProfitability")
            );
          }
        })
        .catch((error) => {
          gestionarErrores(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
          );
        });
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
