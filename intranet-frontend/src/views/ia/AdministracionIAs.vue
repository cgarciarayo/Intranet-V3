<template>
  <div>
    <div class="mt-5 ml-5" v-if="this.pageTitle">
      <h2>{{ this.pageTitle }}</h2>
    </div>
    <v-card class="ma-5" title elevation="4">
      <v-row class="mx-2" justify-center align-center>
        <v-col cols="12" md="3" sm="6">
          <v-menu
            :close-on-content-click="false"
            :nudge-right="40"
            transition="scale-transition"
            offset-y
            min-width="auto"
          >
            <template v-slot:activator="{ on, attrs }">
              <v-text-field
                outlined
                class="text-field-class"
                v-model="dateSelected"
                :rules="[rules.val.required]"
                :label="$t('lStartDate')"
                append-icon="mdi-calendar"
                v-bind="attrs"
                v-on="on"
              ></v-text-field>
            </template>
            <v-date-picker
              v-model="dateSelected"
              @input="getPeriodoByDate(dateSelected)"
              first-day-of-week="1"
              locale="ES"
            ></v-date-picker>
          </v-menu>
          <span class="font-weight-bold">{{ $t("limputationWeek") }}:</span>
          <label>
            {{
              this.fechas[0].split("-")[2] +
                " " +
                this.monthNames[
                  parseInt(this.fechas[0].split("-")[1], 10) - 1
                ] +
                " - " +
                this.fechas[6].split("-")[2] +
                " " +
                this.monthNames[parseInt(this.fechas[6].split("-")[1], 10) - 1]
            }}
          </label>
        </v-col>

        <v-col cols="2">
          <v-btn right hide-details color="primary" @click="searchIAs"
            >{{ $t("bSearch") }}
          </v-btn>
        </v-col>
      </v-row>
    </v-card>
    <v-card v-if="buscar" class="ma-5" title elevation="4">
      <v-row cols="12" md="3" sm="6">
        <!-- Barra de buscador-->
        <v-col cols="3">
          <v-text-field
            outlined
            class="text-field-class ml-3"
            v-model="search"
            append-icon="mdi-magnify"
            label="Buscar"
            single-line
            hide-details
          ></v-text-field>
        </v-col>
        <!-- Text-field para buscar Estado de las IAs-->
        <v-col cols="2">
          <v-select
            outlined
            class="  v-selector-class "
            dense
            hide-details
            v-model="selectedEstadoIAs"
            :items="estadosNecesarios"
            :item-text="(item) => item.nombre"
            return-object
            label="Estados"
            autowidth
          ></v-select>
        </v-col>
      </v-row>
      <!-- Template de la tabla -->
      <template>
        <v-data-table
          :headers="headers"
          :items="objectDataTable"
          :search="search"
          :loading-text="$t('lLoading')"
          :no-data-text="$t('tNoDataFound')"
          :footer-props="footerProps"
        >
          <template v-slot:[`item.actions`]="{ item }">
            <v-icon
              :color="'primary'"
              @click="$router.push({ name: 'iasPasadasEditar', params: item })"
              class="mr-2"
            >
              mdi-pencil
            </v-icon>
          </template>
        </v-data-table>
      </template>
    </v-card>
  </div>
</template>
<script>
import validations from "../../mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";

export default {
  data() {
    return {
      rules: {
        val: validations,
      },
      monthNames: [
        "enero",
        "febrero",
        "marzo",
        "abril",
        "mayo",
        "junio",
        "julio",
        "agosto",
        "septiembre",
        "octubre",
        "noviembre",
        "diciembre",
      ],

      fechas: [],
      dateSelected: "",
      search: "",

      estadoImputacion: "",
      selectedEstadoIAs: [],
      estadoSelected: "",
      estadosNecesarios: [],

      buscar: false,
      headers: [
        {
          text: this.$t("lCode"),
          value: "idCiaEmpleado",
          align: "center",
          sortable: true,
          filterable: true,
          width: "15%",
        },
        {
          text: this.$t("lEmployee"),
          value: "nombre",
          align: "left",
          sortable: true,
          filterable: true,
          width: "35%",
        },
        {
          text: this.$t("lHours"),
          value: "horas",
          align: "center",
          sortable: true,
          filterable: true,
          width: "10%",
        },
        {
          text: this.$t("lState"),
          value: "nombreEstado",
          align: "center",
          sortable: true,
          filterable: true,
          width: "20%",
        },
        {
          text: this.$t("lActions"),
          value: "actions",
          align: "center",
          sortable: false,
          filterable: false,
          width: "20%",
        },
      ],
      itemsIAs: [],
      objectDataTable: [],
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [
          5,
          10,
          20,
          { text: this.$t("lAll"), value: -1 },
        ],
      },
    };
  },
  methods: {
    metodo() {
      $router.push({ name: "iasPasadasEditar", params: item });
    },

    searchIAs() {
      this.buscar = true;
      this.itemsIAs = [];

      let params = {
        fechaInicio: this.fechas[0],
        fechaFin: this.fechas[6],
        estadosIAs: this.selectedEstadoIAs.idEstadoImputacion,
      };

      imputacionesActividadService
        .allIAsEmployeesStateAdmin(params)
        .then((response) => {
          this.itemsIAs = response.data;
          this.setObjetoDataTable(this.itemsIAs);
        })
        .catch((error) => {
          console.log(error);
        });
    },
    setObjetoDataTable() {
      this.objectDataTable = [];

      for (let i = 0; i < this.itemsIAs.length; i++) {
        let data = {
          pageTitle: this.$t("tIAsAdmin"),
          idCiaEmpleado: this.itemsIAs[i].empleados.idCiaEmpleado,
          nombre:
            this.itemsIAs[i].empleados.nombre +
            " " +
            this.itemsIAs[i].empleados.primerApellido +
            " " +
            this.itemsIAs[i].empleados.segundoApellido,
          estadoImputacion: {
            idEstadoImputacion: this.itemsIAs[i].idEstadoImputacion,
            nombre: this.calculateName(this.itemsIAs[i].idEstadoImputacion),
          },
          nombreEstado: this.calculateName(this.itemsIAs[i].idEstadoImputacion),
          horas: this.calculateHoras(this.itemsIAs[i].empleados.horasImputadas),
          fechaInicio: this.fechas[0],
          fechaFin: this.fechas[6],
          controlVista: 2,
        };
        this.objectDataTable.push(data);
      }
    },
    calculateName(name) {
      console.log("Esto vale name", name);
      switch (name) {
        case 1:
          this.estadoImputacion = "Pendiente";
          break;
        case 2:
          this.estadoImputacion = "Completada";
          break;
        case 3:
          this.estadoImputacion = "Validada";
          break;
        case 4:
          this.estadoImputacion = "Rechazada";
          break;
        case 5:
          this.estadoImputacion = "Modificada";
          break;
        case 6:
          this.estadoImputacion = "Desconocido";
          break;
      }

      return this.estadoImputacion;
    },
    calculateHoras(horas) {
      let suma = 0;
      horas.forEach((item) => (suma += item.key));
      return suma;
    },
    getPeriodoByDate(date) {
      let fecha = new Date(date);
      let fechas = [];
      fechas[0] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1)
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[1] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 1
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[2] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 2
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[3] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 3
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[4] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 4
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[5] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 5
        )
      )
        .toISOString()
        .substring(0, 10);
      fechas[6] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 6
        )
      )
        .toISOString()
        .substring(0, 10);
      this.fechas = fechas;
    },
    getEstadosIAs() {
      imputacionesActividadService
        .getEstadoIas()
        .then((response) => {
          this.estadosNecesarios = response.data;
          const todos = {
            idEstadoImputacion: "7",
            nombre: "Todos",
          };
          this.estadosNecesarios.push(todos);
        })
        .catch((error) => {
          console.log(error);
        });
    },
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
  },
  mounted() {
    let fecha = new Date();
    let fechas = [];
    fechas[0] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1)
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[1] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 1
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[2] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 2
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[3] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 3
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[4] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 4
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[5] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 5
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[6] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() == 0 ? -6 : 1) + 6
      )
    )
      .toISOString()
      .substring(0, 10);
    this.fechas = fechas;
    this.getEstadosIAs();
  },
};
</script>
