<template>
  <div>
    <div class="mt-5 ml-5">
      <h2>{{ this.pageTitle }}</h2>
    </div>
    <LoadSpinner
      :dialogLoadSpinner.sync="dialogLoadSpinner"
      :message.sync="message"
      :progressColor.sync="progressColor"
    />
    <div>
      <v-card class="ma-5" title elevation="4">
        <v-row class="mx-2">
          <!-- Poner fecha de inicio -->
          <v-col cols="6" sm="3">
            <v-menu
              ref="menuMesInicio"
              v-model="modalFechaIni"
              :close-on-content-click="false"
              :return-value.sync="fechaInicio"
              transition="scale-transition"
              offset-y
            >
              <template v-slot:activator="{ on, attrs }">
                <v-text-field
                  outlined
                  class="text-field-class mr-6"
                  :value="formatearFechaMes(fechaInicio)"
                  :rules="[rules.val.required]"
                  append-icon="mdi-calendar-month"
                  :label="$t('lInitialMonth')"
                  readonly
                  v-bind="attrs"
                  v-on="on"
                ></v-text-field>
              </template>
              <v-date-picker
                @input="
                  $refs.menuMesInicio.save(fechaInicio), (modalFechaIni = false)
                "
                v-model="fechaInicio"
                :max="nowDate"
                type="month"
                locale="es-ES"
              >
              </v-date-picker>
            </v-menu>
          </v-col>
          <!-- Fecha final -->
          <v-col cols="6" sm="3">
            <v-menu
              ref="menuMesFin"
              v-model="modalFechaFin"
              :close-on-content-click="false"
              :return-value.sync="fechaFin"
              transition="scale-transition"
              offset-y
            >
              <template v-slot:activator="{ on, attrs }">
                <v-text-field
                  outlined
                  class="text-field-class mr-6"
                  :value="formatearFechaMes(fechaFin)"
                  :rules="[rules.val.required]"
                  append-icon="mdi-calendar-month-outline"
                  :label="$t('lFinalMonth')"
                  :disabled="!fechaInicio"
                  readonly
                  v-bind="attrs"
                  v-on="on"
                ></v-text-field>
              </template>
              <v-date-picker
                @input="
                  $refs.menuMesFin.save(fechaFin), (modalFechaFin = false)
                "
                v-model="fechaFin"
                :min="fechaInicio"
                :max="nowDate"
                type="month"
                locale="es-ES"
              >
              </v-date-picker>
            </v-menu>
          </v-col>
        </v-row>
        <v-row class="mx-2">
          <!-- Text-field para buscar Unidad de Ejecución -->
          <v-col cols="12" sm="4">
            <v-text-field
              class="text-field-class"
              outlined
              :value="selectedUEId.join(', ')"
              :disabled="!fechaFin"
              :label="$t('lEU')"
              type="text"
              clearable
              append-icon="mdi-magnify"
              @click="dialogUESelector = true"
              @click:clear="(selectedUEId = []), (selectedUE = [])"
            >
            </v-text-field>
            <UnidadesEjecucionSelector
              :dialogUnidadesEjecucionSelector.sync="dialogUESelector"
              :unidadesSelected.sync="selectedUE"
              :unidadesEjecucionList.sync="unidadesEjecucion"
              :singleSelection="false"
              @cancel="dialogUESelector = false"
              @save="saveUESelector"
            >
            </UnidadesEjecucionSelector>
          </v-col>
          <!-- Text-field para buscar Proyecto -->
          <v-col cols="12" sm="4">
            <v-text-field
              class="text-field-class"
              outlined
              :value="selectedProyectoId.join(', ')"
              :label="$t('tGestionProyectosProyecto')"
              :disabled="!fechaFin"
              type="text"
              clearable
              readonly
              append-icon="search"
              @click="dialogProyectoSelector = true"
              @click:clear="(selectedProyectoId = []), (selectedProyecto = [])"
            >
            </v-text-field>
            <proyecto-selector
              :dialog-proyecto-selector.sync="dialogProyectoSelector"
              :proyecto-selected.sync="selectedProyecto"
              @cancel="dialogProyectoSelector = false"
              @save="saveProyectoSelector"
            />
          </v-col>
          <!-- Text-field para buscar Cliente -->
          <v-col cols="12" sm="4">
            <v-text-field
              :value="selectedClienteId.join(', ')"
              class="text-field-class"
              outlined
              :label="$t('lClient')"
              :disabled="!fechaFin"
              type="text"
              clearable
              readonly
              append-icon="mdi-magnify"
              @click="dialogClienteSelector = true"
              @click:clear="(selectedCliente = []), (selectedClienteId = [])"
            >
            </v-text-field>
            <ClientesSelectorWithFrontPagination
              :dialogListaClientes.sync="dialogClienteSelector"
              :clientSelected.sync="selectedCliente"
              :singleSelect="false"
              @cancel="dialogClienteSelector = false"
              @save="saveClienteSelector"
            />
          </v-col>
        </v-row>
        <v-card-actions>
          <!-- Botones de buscar y exportar-->
          <v-spacer></v-spacer>
          <v-btn
            color="primary"
            :loading="dialogLoadSpinner"
            class="ma-4 btns-fichajes"
            @click="getRentabilidadProyectos"
            :disabled="!fechaInicio || !fechaFin"
          >
            {{ $t("bSearch") }}
          </v-btn>
          <v-btn
            color="primary"
            class="btns-fichajes"
            :loading="loadingExcel"
            @click="confirmExport"
            :disabled="!fechaInicio || !fechaFin"
          >
            {{ $t("bExport") }}
          </v-btn>
        </v-card-actions>
      </v-card>
      <!--TABLA CON LA DISTRIBUCION MENSUAL DE INGRESOS-->
      <v-container fluid v-if="showDataTableProjects">
        <v-card>
          <v-card-title>
            <v-text-field
              v-model="search"
              append-icon="mdi-magnify"
              label="Buscar por nombre o código"
              single-line
              hide-details
            ></v-text-field>
            <v-spacer></v-spacer>
          </v-card-title>
          <v-data-table
            :headers="headers"
            :items="itemsProjects"
            item-key="code"
            :footer-props="footerProps"
            :expanded="expanded"
            show-expand
            :search="search"
            class="elevation-1"
            @click:row="clicked"
          >
            <template v-slot:expanded-item="{ headers, item }">
              <td :colspan="headers.length">
                <v-data-table
                  :items="listFinal(item.months)"
                  :headers="headersDatails"
                  :footer-props="footerPropsDatails"
                  :hide-default-footer="item.months.length < 10 ? true : false"
                  class="elevation-1 mb-5 mt-5"
                  :item-class="tableDatails"
                >
                  <template v-slot:[`item.progress`]="{ item }">
                    {{ item.progress + "%" }}
                  </template>
                  <template v-slot:[`item.earnings`]="{ item }">
                    {{ formatterEuro(item.earnings) }}
                  </template>
                </v-data-table>
              </td>
            </template>
          </v-data-table>
        </v-card>
      </v-container>
    </div>
  </div>
</template>

<script>
import validations from "@/mixins/validations";
import { gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion } from "@/mixins/gestionAvisos";
import UnidadesEjecucionSelector from "@/components/UnidadesEjecucionSelector";
import proyectoSelector from "@/components/ProyectoSelector";
import LoadSpinner from "@/components/LoadSpinner";
import { unidadesEjecucionService } from "@/services/mantenimiento/unidadEjecucion.service";
import { consultasRentabilidadService } from "../../services/proyectos/consultasRentabilidad.service";
import ClientesSelectorWithFrontPagination from "@/components/ClientesSelectorWithFrontPagination";

export default {
  name: "consultaRentabilidadMensualIngresos",
  components: {
    UnidadesEjecucionSelector,
    proyectoSelector,
    ClientesSelectorWithFrontPagination,
    LoadSpinner,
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
      // Model of the excel loading
      loadingExcel: false,
      // Modal loading
      dialogLoadSpinner: false,
      message: null,
      progressColor: "blue",

      // Listas de proyectos
      itemsProjects: [],

      //headers
      headers: [
        {
          text: this.$t("lCode"),
          value: "code",
          align: "left",
          sortable: true,
          filterable: true,
          width: "10%",
        },
        {
          text: this.$t("lName"),
          value: "name",
          align: "left",
          sortable: true,
          filterable: true,
          width: "15%",
        },
        {
          text: this.$t("lEU"),
          value: "unitExecution",
          align: "left",
          sortable: true,
          filterable: true,
          width: "20%",
          sortable: false,
        },
        {
          text: this.$t("lDevelopmentType"),
          value: "developmentType",
          align: "left",
          sortable: true,
          filterable: true,
          width: "15%",
          sortable: false,
        },
        {
          text: this.$t("lClient"),
          value: "client",
          align: "left",
          sortable: true,
          filterable: true,
          width: "10%",
          sortable: false,
        },
        {
          text: this.$t("lStartDate"),
          value: "fechaInicio",
          align: "left",
          sortable: true,
          filterable: true,
          width: "10%",
          sortable: false,
        },
        {
          text: this.$t("lEndDate"),
          value: "fechaFin",
          align: "left",
          sortable: true,
          filterable: true,
          width: "10%",
          sortable: false,
        },
        {
          text: this.$t("lWarrantyDate"),
          value: "fechaGarantia",
          align: "left",
          sortable: true,
          filterable: true,
          width: "10%",
          sortable: false,
        },
        {
          text: "",
          value: "data-table-expand",
          align: "center",
          sortable: false,
          filterable: false,
        },
      ],

      headersDatails: [
        {
          text: this.$t("lMonth"),
          value: "month",
          align: "left",
          sortable: false,
          filterable: true,
          width: "8%",
        },
        {
          text: this.$t("lAdvenceLevel"),
          value: "progress",
          align: "left",
          sortable: false,
          filterable: true,
          width: "8%",
        },
        {
          text: this.$t("lEarnings"),
          value: "earnings",
          align: "left",
          sortable: false,
          filterable: true,
          width: "10%",
        },
      ],

      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [
          5,
          10,
          20,
          { text: this.$t("lAll"), value: -1 },
        ],
      },
      footerPropsDatails: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [12, { text: this.$t("lAll"), value: -1 }],
      },
    };
  },
  methods: {
    formatearFechaMes(date) {
      if (date) {
        let fecha = date.toString().split("-");
        return fecha[1] + "/" + fecha[0];
      } else {
        return "";
      }
    },

    formatterEuro(value) {
      let result = new Intl.NumberFormat("es-ES", {
        style: "currency",
        currency: "EUR",
      });

      return result.format(value);
    },

    getRentabilidadProyectos() {
      this.dialogLoadSpinner = true;
      this.message = this.$t("lPerformingSearch");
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
            this.dialogLoadSpinner = false;
            this.showDataTableProjects = true;
          } else {
            gestionarAvisos(
              "warning",
              this.$t("tInfoAlert"),
              this.$t("lNoDataProfitability")
            );
            this.dialogLoadSpinner = false;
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
        if (list.findIndex((element) => element.month == nombreMes) != -1) {
          list.map(function(element) {
            if (element.month == nombreMes) {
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
          gestionarErrores(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
          );
        });
    },

    confirmExport() {

      if (this.selectedIds.length === 0) {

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

    exportConsulta() {
      this.dialogLoadSpinner = true;
      this.message = this.$t("lProcessingExcel");
      consultasRentabilidadService
        .exportDistribucionMensualIngresos(
          this.fechaInicio + "-01",
          this.fechaFin + "-31",
          this.selectedProyectoId,
          this.selectedUEId,
          this.selectedClienteId
        )
        .then((response) => {
          this.dialogLoadSpinner = false;
          const url = window.URL.createObjectURL(new Blob([response.data]));
          const link = document.createElement("a");
          link.href = url;
          link.setAttribute(
            "download",
            `DistribucionMensualIngresos${this.fechaInicio}-01-${this.fechaFin}-31.xlsx`
          );
          document.body.appendChild(link);
          link.click();
        })
        .catch((error) => {
          gestionarErrores(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
          );
          this.dialogLoadSpinner = false;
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
