<template>
  <div>
    <div class="mt-5 ml-5" v-if="this.pageTitle"><h2>{{ this.pageTitle }}</h2></div>
    <v-card class="ma-5" title elevation="1">
      <v-card-title class="py-0">
        <v-row class="mx-2">
          <v-col cols="12" md="10" sm="8">
            <v-row>
              <v-col cols="12" sm="2">
                <v-menu :close-on-content-click="false" :nudge-right="40" v-model="modalFechaIni"
                        transition="scale-transition" offset-y min-width="auto">
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field outlined class="text-field-class"
                                  :value="parseDate(dateSelected)" :rules="[rules.val.required]"
                                  :label="$t('lStartDate')" append-icon="mdi-calendar"
                                  v-bind="attrs" v-on="on" :placeholder="$t('lRequiredPlaceholder')"
                    ></v-text-field>
                  </template>
                  <v-date-picker v-model="dateSelected" @input="getPeriodoByDate(dateSelected)"
                                 first-day-of-week="1" locale="ES">
                  </v-date-picker>
                </v-menu>
              </v-col>
              <!-- Text-field para buscar Estado de las IAs-->
              <v-col cols="2">
                <v-autocomplete
                    outlined class="  text-field-class " v-model="selectedEstadoIAs"
                    :items="estadosNecesarios" :item-text="(item) => item.nombre" return-object label="Estados">
                </v-autocomplete>
              </v-col>
            </v-row>
            <v-row>
              <h5><span class="font-weight-bold">{{ $t("limputationWeek") }} : </span></h5>
              <p><span> {{ this.fechas[0].split("-")[2] + " " + this.monthNames[parseInt(this.fechas[0].split("-")[1], 10) - 1] +
              " - " + this.fechas[6].split("-")[2] + " " + this.monthNames[parseInt(this.fechas[6].split("-")[1], 10) - 1] }}
              </span></p>
            </v-row>
          </v-col>
          <v-col cols="12" sm="4" md="2">
            <v-btn color="primary" @click="searchIAs" :disabled="!dateSelected">{{ $t("bSearch") }}</v-btn>
          </v-col>
        </v-row>
      </v-card-title>
      <v-card-text v-if="buscar">
        <v-card  class="ma-5" title elevation="0">
          <v-row cols="12" md="3" sm="6">
            <!-- Barra de buscador-->
            <v-col cols="3">
              <v-text-field outlined class="text-field-class ml-3" v-model="search" append-icon="mdi-magnify" label="Buscar">
              </v-text-field>
            </v-col>
          </v-row>
          <!-- Template de la tabla -->
          <template>
            <v-data-table :headers="headers"
                :items="objectDataTable" :search="search" :loading-text="$t('lLoading')"
                :no-data-text="$t('tNoDataFound')" :footer-props="footerProps">
              <template v-slot:[`item.actions`]="{ item }">
              <v-icon :color="'primary'" @click="$router.push({ name: 'iasPasadasEditar', params: item })" class="mr-2">
                mdi-pencil
              </v-icon>
            </template>
              <template v-slot:[`item.nombreEstado`]="{ item }">
                <v-chip class="ma-2" :color="colorStates(item)">
                  {{item.nombreEstado}}
                </v-chip>
              </template>
              <template v-slot:[`footer.page-text`]="props">
                {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
              </template>
            </v-data-table>
          </template>
        </v-card>
      </v-card-text>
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
      modalFechaIni:false,
      estadoImputacion: "",
      selectedEstadoIAs: [],
      estadoSelected: "",
      estadosNecesarios: [],

      buscar: false,
      headers: [
        {text: this.$t("lCode"), value: "idCiaEmpleado", align: "center", sortable: true, filterable: true, width: "15%",},
        {text: this.$t("lEmployee"), value: "nombre", align: "center", sortable: true, filterable: true, width: "35%",},
        {text: this.$t("lHours"), value: "horas", align: "center", sortable: true, filterable: true, width: "10%",},
        {text: this.$t("lState"), value: "nombreEstado", align: "center", sortable: true, filterable: true, width: "20%",},
        {text: this.$t("lActions"), value: "actions", align: "center", sortable: false, filterable: false, width: "20%",},
      ],
      itemsIAs: [],
      objectDataTable: [],
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [5, 10, 20, { text: this.$t("lAll"), value: -1 },],
      },
    };
  },
  methods: {
    parseDate (date) {
      if (date==null || date ==='') return null

      return date.split('-').reverse().join('/')
    },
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

      for (let i in this.itemsIAs) {
        let data = {
          pageTitle: this.$t("tIAsAdmin"),
          idCiaEmpleado: this.itemsIAs[i].empleados.idCiaEmpleado,
          nombre: this.itemsIAs[i].empleados.nombre + " " +
            this.itemsIAs[i].empleados.primerApellido + " " + this.itemsIAs[i].empleados.segundoApellido,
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
      console.log("Esto vale name", name)
      switch (name) {
        case 1:
          this.estadoImputacion = "Pendiente"
          break
        case 2:
          this.estadoImputacion = "Completada"
          break
        case 3:
          this.estadoImputacion = "Validada"
          break
        case 4:
          this.estadoImputacion = "Rechazada"
          break
        case 5:
          this.estadoImputacion = "Modificada"
          break
        case 6:
          this.estadoImputacion = "Desconocido"
          break
      }

      return this.estadoImputacion
    },
    calculateHoras(horas) {
      let suma = 0;
      horas.forEach((item) => (suma += item.key))
      return suma;
    },
    getPeriodoByDate(date) {
      let fecha = new Date(date)
      let fechas = []
      fechas[0] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1)
        )
      )
        .toISOString()
        .substring(0, 10)
      fechas[1] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 1
        )
      )
        .toISOString()
        .substring(0, 10)
      fechas[2] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 2
        )
      )
        .toISOString()
        .substring(0, 10)
      fechas[3] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 3
        )
      )
        .toISOString()
        .substring(0, 10)
      fechas[4] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 4
        )
      )
        .toISOString()
        .substring(0, 10)
      fechas[5] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 5
        )
      )
        .toISOString()
        .substring(0, 10)
      fechas[6] = new Date(
        fecha.setDate(
          fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 6
        )
      )
        .toISOString()
        .substring(0, 10)
      this.fechas = fechas
      this.modalFechaIni=false
    },
    getEstadosIAs() {
      imputacionesActividadService
        .getEstadoIas()
        .then((response) => {
          this.estadosNecesarios = response.data;
          const todos = {
            idEstadoImputacion: "7",
            nombre: "Todos",
          }
          this.estadosNecesarios.push(todos);
        })
        .catch((error) => {
          console.log(error);
        });
    },
    colorStates(item){
      switch (item.estadoImputacion.idEstadoImputacion) {
        case 1:
          return "#F5B7B1"
        case 2:
          return  "#2874A6"
        case 3:
          return  "#7DCEA0"
        case 4:
          return "#F5B7B1"
        case 5:
          return "#AED6F1"
        case 6:
          return "#F5B7B1"
      }
    }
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
        fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1)
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[1] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 1
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[2] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 2
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[3] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 3
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[4] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 4
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[5] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 5
      )
    )
      .toISOString()
      .substring(0, 10);
    fechas[6] = new Date(
      fecha.setDate(
        fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 6
      )
    )
      .toISOString()
      .substring(0, 10);
    this.fechas = fechas;
    this.getEstadosIAs();
  },
};
</script>
