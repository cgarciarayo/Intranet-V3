<template>
  <div>
    <div class="mt-5 ml-5" v-if="this.pageTitle">
      <h2>{{ this.pageTitle }}</h2>
      <div>
        <v-card
          v-if="this.pageTitle === 'IAs Pasadas'"
          class="ma-5"
          title
          elevation="4"
        >
          <v-card-title class="pb-0">
            {{ this.user.idCiaEmpleado }} - {{ this.user.nombre }}
            {{ this.user.primerApellido }} {{ this.user.segundoApellido }}
          </v-card-title>
          <v-card-title>
            <v-row class="mx-2">
              <!-- Poner fecha de inicio -->
              <v-col xs="10" sm="6" md="2">
                <v-menu
                  v-model="modalFechaIni"
                  :close-on-content-click="false"
                  :nude-right="40"
                  transition="scale-transition"
                  offset-y
                  min-width="auto"
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field
                      class="text-field-class"
                      outlined
                      :value="fechaIniFormatedDate"
                      :rules="[
                        rules.val.required,
                        rules.val.notAfterCurrentDate,
                      ]"
                      append-icon="mdi-calendar-month-outline"
                      :label="$t('lInitialMonth')"
                      readonly
                      v-bind="attrs"
                      v-on="on"
                    ></v-text-field>
                  </template>
                  <v-date-picker
                    @input="modalFechaIni = false"
                    v-model="fechaInicio"
                    type="month"
                    locale="es-ES"
                    width="375px"
                    :max="nowDate"
                  >
                  </v-date-picker>
                </v-menu>
              </v-col>
              <!-- Fecha final -->
              <v-col cols="12" xs="10" sm="6" md="2">
                <v-menu
                  v-model="modalFechaFin"
                  :close-on-content-click="false"
                  :disabled="!fechaInicio"
                  transition="scale-transition"
                  offset-y
                  min-width="auto"
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field
                      class="text-field-class"
                      outlined
                      :value="fechaFinFormatedDate"
                      :rules="[
                        rules.val.required,
                        rules.val.notAfterCurrentDate,
                      ]"
                      append-icon="mdi-calendar-month-outline"
                      :label="$t('lFinalMonth')"
                      :disabled="!fechaInicio"
                      readonly
                      v-bind="attrs"
                      v-on="on"
                    ></v-text-field>
                  </template>
                  <v-date-picker
                    @input="modalFechaFin = false"
                    width="375px"
                    v-model="fechaFin"
                    :min="fechaInicio"
                    :max="nowDate"
                    type="month"
                    locale="es-ES"
                  >
                  </v-date-picker>
                </v-menu>
              </v-col>
              <!-- Text-field para buscar Estado de las IAs-->
              <v-col cols="12" xs="10" sm="6" md="2">
                <v-autocomplete
                  class="text-field-class selector-class"
                  height="32px"
                  outlined
                  v-model="selectedEstadoIAs"
                  :items="estadosNecesarios"
                  :item-text="
                    (item) => item.idEstadoImputacion + ' - ' + item.nombre
                  "
                  item-value="idProyecto"
                  :label="$t('lEstadoIAs')"
                  :rules="[rules.val.required]"
                  multiple
              >
              </v-autocomplete>
            </v-col>
            <v-spacer></v-spacer>
            <!-- Boton -->
            <div class="mt-3">
              <v-btn

                  hide-details
                  color="primary"
                  @click="searchIAs"
                  :disabled="!fechaFin"
              >{{ $t('bSearch') }}
              </v-btn>
            </div>

          </v-row>
          </v-card-title>
        </v-card>
        <!-- Template de la tabla -->
        <v-card v-if="buscar" class="ma-5" title elevation="4">
          <template>
            <v-data-table
              :headers="headers"
              :items="itemsIAs"
              :loading-text="$t('lLoading')"
              :no-data-text="$t('tNoDataFound')"
              :footer-props="footerProps"
            >
              <template v-slot:[`item.fechaInicio`]="{ item }">
                {{ formatterDate(item.fechaInicio) }}
              </template>

              <template v-slot:[`item.fechaFin`]="{ item }">
                {{ formatterDate(item.fechaFin) }}
              </template>

              <template v-slot:[`item.actions`]="{ item }">
                <v-icon
                  :color="'primary'"
                  :disabled="
                    item.idEstadoImputacion != 1 && item.idEstadoImputacion != 4
                  "
                  @click="
                    $router.push({ name: 'iasPasadasEditar', params: item })
                  "
                  class="mr-2"
                >
                  mdi-pencil
                </v-icon>
              </template>
            </v-data-table>
          </template>
        </v-card>
      </div>
    </div>
  </div>
</template>
<script>
import validations from "../../mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";


export default {
  data() {
    return {
      name: "IAsPasadas",
      //Rules of validation
      nowDate: new Date().toISOString().slice(0, 10),

      rules: {
        val: validations,
      },
      headers: [
        {
          text: this.$t("lStartDate"),
          value: "fechaInicio",
          align: "center",
          sortable: true,
          filterable: true,
          width: "25%",
        },
        {
          text: this.$t("lEndDate"),
          value: "fechaFin",
          align: "center",
          sortable: true,
          filterable: true,
          width: "25%",
        },
        {
          text: this.$t("lState"),
          value: "estadoImputacion",
          align: "center",
          sortable: true,
          filterable: true,
          width: "25%",
        },
        {
          text: this.$t("lActions"),
          value: "actions",
          align: "center",
          sortable: false,
          filterable: false,
          width: "25%",
        },
      ],
      itemsIAs: [],
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [
          5,
          10,
          20,
          { text: this.$t("lAll"), value: -1 },
        ],
      },

      //Initial and final Month
      fechaInicio: "",
      fechaFin: "",

      //Validation of variable
      validFechas: false,
      filterActive: false,

      buscar: false,

      //Modals of time
      modalFechaIni: false,
      modalFechaFin: false,

      selectedEstadoIAs: [],
      selectedEstadoIAsId: [],
      estadoIAs: [],
      estadosNecesarios: [],
      user: {},
    };
  },
  methods: {
    searchIAs() {
      /*Aquí llamo al servicio de las IAs y mando como parametros
      El periodo del tiempo y el estado de las IAS
      */
      this.itemsIAs = [];
      this.buscar = true;
      let selectedEstadoIAsId = [];
      this.selectedEstadoIAs.forEach(function(e) {
        selectedEstadoIAsId.push(e.charAt(0));
      });
      this.selectedEstadoIAsId = selectedEstadoIAsId.map(function(item) {
        return parseInt(item, 10);
      });

      let fechaInicio = this.fechaInicio + "-01";
      let fechaFin = this.fechaFin + "-31";

      let params = {
        fechaInicio: fechaInicio,
        fechaFin: fechaFin,
        estadosIAs: this.selectedEstadoIAsId,
      };

      if (params.fechaInicio != "" && params.fechaFin != "") {
        imputacionesActividadService
          .getIAsEmpleadosEstados(params)
          .then((response) => {
            this.itemsIAs = response.data;
            this.itemsIAs.forEach((item) => {
              item.controlVista = 1;
              item.nombre =
                this.user.nombre +
                " " +
                this.user.primerApellido +
                " " +
                this.user.segundoApellido;
            });
          })
          .catch((error) => {
            console.log(error);
          });
      } else {
        imputacionesActividadService
          .getAllIAsEmpleadosEstados(params)
          .then((response) => {
            this.itemsIAs = response.data;
            this.itemsIAs.forEach((item) => {
              item.pageTitle = i18n.t('tIAsPasadas')
              item.controlVista = 1;
              item.nombre =
                this.user.nombre +
                " " +
                this.user.primerApellido +
                " " +
                this.user.segundoApellido;
            });
          })
          .catch((error) => {
            console.log(error);
          });
      }
    },
    getEstadosIAs() {
      imputacionesActividadService
        .getEstadoIas()
        .then((response) => {
          this.estadoIAs = response.data;
          this.estadosNecesarios.push(this.estadoIAs[0]);
          this.estadosNecesarios.push(this.estadoIAs[1]);
          this.estadosNecesarios.push(this.estadoIAs[3]);
        })
        .catch((error) => {
          console.log(error);
        });
    },

    formatterDate(value) {
      if (value==null || value ==='') return null
      let date = new Date(value);
      return (date.getDate() < 10 ? "0" + date.getDate() : date.getDate()) +
        "/" +
        (date.getMonth() + 1 < 10
          ? "0" + (date.getMonth() + 1)
          : date.getMonth() + 1) +
        "/" +
        date.getFullYear();

    },
    getUserLoggedIn() {
      this.user = JSON.parse(this.$store.getters.user)
    },
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    fechaIniFormatedDate(){
      return this.formatterDate(this.fechaInicio)
    },
    fechaFinFormatedDate(){
      return this.formatterDate(this.fechaFin)
    }
  },
  mounted() {
    this.getEstadosIAs();
    this.getUserLoggedIn();
  },
};
</script>
