<template>
  <div>
    <LoadSpinner
      :dialogLoadSpinner.sync="dialogLoadSpinner"
      :message.sync="message"
      :progressColor.sync="progressColor"
    />
    <div class="mt-5 ml-5" v-if="this.pageTitle">
      <h2>{{ this.pageTitle }}</h2>
    </div>
    <v-form ref="form" lazy-validation>
      <v-card class="ma-5 card-consultas" tile elevation="4">
        <v-card-title>
          <v-row>
            <!-- Fecha inicio -->
            <v-col cols="6" md="2">
              <v-menu
                v-model="modalInit"
                :close-on-content-click="false"
                :nudge-right="40"
                transition="scale-transition"
                offset-y
                min-width="auto"
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                      class="text-field-class"
                      outlined
                    v-model="fechaInicio"
                    :rules="[rules.val.required]"
                    append-icon="mdi-calendar-month"
                    :label="$t('lInitialDate')"
                    readonly
                    v-bind="attrs"
                    v-on="on"
                  ></v-text-field>
                </template>
                <v-date-picker
                  @input="modalInit = false"
                  v-model="fechaInicio"
                  :max="fechaFin"
                  width="300"
                  locale="es-ES"
                  :first-day-of-week="1"
                >
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Fecha fin -->
            <v-col cols="6" md="2">
              <v-menu
                v-model="modalFin"
                :close-on-content-click="false"
                :nudge-right="40"
                transition="scale-transition"
                offset-y
                min-width="auto"
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                      class="text-field-class"
                      outlined
                    v-model="fechaFin"
                    :rules="[rules.val.required]"
                    append-icon="mdi-calendar-month-outline"
                    :label="$t('lEndDate')"
                    :disabled="!fechaInicio"
                    readonly
                    v-bind="attrs"
                    v-on="on"
                  ></v-text-field>
                </template>
                <v-date-picker
                  @input="modalFin = false"
                  v-model="fechaFin"
                  :min="fechaInicio"
                  width="300"
                  locale="es-ES"
                  :first-day-of-week="1"
                >
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Campo de texto para buscar empleados -->
            <v-col cols="6" md="3">
              <v-text-field
                  class="text-field-class"
                  outlined
                :value="empleadosIdsYNombres.join(', ')"
                :label="$t('tSelectEmployee')"
                :disabled="empDisabled"
                type="text"
                clearable
                readonly
                append-icon="mdi-magnify"
                @click="dialogEmpleadoSelector = true"
                @click:clear="
                  selectedEmpleados = [];
                  selectedIds = [];
                  empleadosIdsYNombres = [];
                  empDisabled = false;
                "
              >
              </v-text-field>
              <!-- Dialog de seleccion de empleado -->
              <empleado-selector
                :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                :empleadoSelected.sync="selectedEmpleados"
                :singleSelection="false"
                @cancel="dialogEmpleadoSelector = false"
                @save="saveEmpleadoSelector"
                class="elevation-2"
              >
              </empleado-selector>
            </v-col>
            <!-- Campo de texto para buscar proyecto -->
            <v-col cols="6" md="3">
              <v-text-field
                  class="text-field-class"
                  outlined
                :value="selectedProjectsIds"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :label="$t('tSelectProject')"
                :disabled="projectDisabled"
                @click="dialogProyectoSelector = true"
                @click:clear="
                  selectedProjects = [];
                  selectedProjectsIds = [];
                  projectDisabled = false;
                "
              >
              </v-text-field>
              <proyecto-selector
                :dialog-proyecto-selector.sync="dialogProyectoSelector"
                :proyecto-selected.sync="selectedProjects"
                :page-title="this.$t('tSelectProject')"
                @cancel="dialogProyectoSelector = false"
                @save="saveProyectoSelector"
                class="elevation-2"
              >
              </proyecto-selector>
            </v-col>
            <!-- Campo de texto para buscar unidad de ejecución -->
            <v-col cols="6" md="2">
              <v-text-field
                  class="text-field-class"
                  outlined
                :value="executionUnitSelectedIds"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :label="$t('tSelectExecutionUnit')"
                :disabled="executionUnitDisabled"
                @click="dialogUnidadEjecucionSelector = true"
                @click:clear="
                  executionUnitSelected = [];
                  executionUnitSelectedIds = [];
                  executionUnitDisabled = false;
                "
              >
              </v-text-field>
              <unidades-ejecucion-selector
                :dialogUnidadesEjecucionSelector.sync="
                  dialogUnidadEjecucionSelector
                "
                :unidadesSelected.sync="executionUnitSelected"
                :unidadesEjecucionList.sync="executionUnitList"
                :page-title="this.$t('tSelectExecutionUnit')"
                :singleSelection="false"
                @cancel="dialogUnidadEjecucionSelector = false"
                @save="saveUnidadEjecucionSelector"
              >
              </unidades-ejecucion-selector>
            </v-col>
          </v-row>

        </v-card-title>

        <!-- Botones de buscar y exportar -->
        <div>
          <v-card-actions>
            <v-spacer></v-spacer>
            <v-btn
                class="ma-3"
                right
                @click="searchIAs"
                color="primary"
                :disabled="!fechaFin || !fechaInicio"
            >{{ $t("bSearch") }}</v-btn
            >

            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-btn
                    class=" ma-3"
                    right
                    :loading="dialogLoadSpinner"
                    @click="confirmExport"
                    v-bind="attrs"
                    v-on="on"
                    color="primary"
                    :disabled="!fechaFin || !fechaInicio"
                >{{ $t("bExport") }}</v-btn
                >
              </template>
              <span>{{ $t("ttExcelExport") }}</span>
            </v-tooltip></v-card-actions>

        </div>
      </v-card>
    </v-form>

    <v-card
      class="ma-5 card-consultas"
      tile
      elevation="4"
      v-for="(value, key, index) in this.empleadosImputaciones"
      :key="value.index"
    >
      <v-card-title>
        {{ key }} - {{ value[0].nombreProyecto }} - Cliente:
        {{ value[0].cliente }}
      </v-card-title>
      <v-card-subtitle>
        <!-- Leyendas de tipos de estado de imputaciones -->
        <v-row>
          <v-col align="end">
            {{ $t("lDifferentCalculatedHours") }}
            <span
              style="background-color:#C44437; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lModificada") }}
            <span
              style="background-color:#AED6F1; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lCompletada") }}
            <span
              style="background-color:#2874A6; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lRejected") }}
            <span
              style="background-color:#F5B7B1; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lValidated") }}
            <span
              style="background-color:#7DCEA0;  padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
        </v-row>
      </v-card-subtitle>

        <v-data-table
          v-if="dateSelected"
          :headers="headersFinal"
          :items="value"
          class="fluid-table"


        >
          <template v-slot:body="{ items }">
            <tr v-for="item in items" :key="item.index">
              <td
                v-for="header in headersFinal"
                class="text-center headcol"
                :key="header.index"
              >
                <div v-if="header.value === 'idProyecto'">
                  {{ item.idProyecto }}
                </div>
                <div v-else-if="header.value === 'empleados'">
                  {{ item.empleados.nombre }}
                  {{ item.empleados.primerApellido }}
                  {{ item.empleados.segundoApellido }}
                </div>
                <div v-else-if="header.value === 'unidadEjecucion'">
                  {{ item.unidadEjecucion }}
                </div>
                <div v-else-if="header.value === 'actividad'">
                  {{ item.empleados.actividad }}
                </div>
                <div v-else-if="header.value === 'total'">
                  {{ item.empleados.horasTotales }}
                </div>
                <div
                  v-else-if="
                    item.empleados.fechaImputacion.includes(header.value)
                  "
                  :class="
                    estadoImputaciones[
                      item.empleados.horasImputadas[
                        item.empleados.fechaImputacion.indexOf(header.value)
                      ].value
                    ]
                  "
                >
                  {{
                    item.empleados.horasImputadas[
                      item.empleados.fechaImputacion.indexOf(header.value)
                    ].key
                  }}
                </div>
                <div v-else>
                  0
                </div>
              </td>
            </tr>
            <tr class="text-center header totalcol">
              <td colspan="4">
               <b>{{ $t('lTotalHoursCalculated')}}</b>
              </td>
              <td
                v-for="(header, i) in headersFinal.slice(
                  4,
                  headersFinal.length
                )"
                :key="i"
                class="Diferencia"
              >
                <div v-if="header.value === 'total'">
                  {{ total[index]["total"] }}
                </div>
                <div
                  v-else-if="Object.keys(total[index]).includes(header.value)"
                >
                  {{ total[index][header.value] }}
                </div>
                <div v-else>
                  0
                </div>
              </td>
            </tr>
          </template>
        </v-data-table>

    </v-card>
    <v-container fluid>
      <v-data-table
          :headers="headers"
          :items="itemsTable"
          :expanded="expanded"
          item-key="empleados"
          show-expand
          class="elevation-1"
          @click:row="clicked"
          mobile-breakpoint="600"
      >

        <template v-slot:expanded-item="{headers,items}" >

          <td :colspan="headers.length" style="max-width: 25px" class="pl-n6 pr-n6">

              <v-data-table
                  :headers="headersFinal.slice(5)"
                  :items="items"
                  hide-default-footer
                  mobile-breakpoint="0"
                  class="mt-3 mb-3 pl-n6 pr-n6"
              >
                <template v-slot:body="{ items, headers }">
                    <td
                        v-for="header in headers"
                        :key="header.index"
                        class="text-center"
                    >


                   0



                    </td>


                </template>


              </v-data-table>

          </td>
        </template>

      </v-data-table>
    </v-container>

  </div>
</template>
<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import UnidadesEjecucionSelector from "@/components/UnidadesEjecucionSelector";
import proyectoSelector from "@/components/ProyectoSelector";
import LoadSpinner from "@/components/LoadSpinner";
import validations from "@/mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import { unidadesEjecucionService } from "../../services/mantenimiento/unidadEjecucion.service";
import {
  gestionarErrores,
  mostrarSolicitudConfirmarOperacion,
  gestionarAvisos,
} from "@/mixins/gestionAvisos";

export default {
  name: "ConsultaRT",

  components: {
    empleadoSelector,
    proyectoSelector,
    UnidadesEjecucionSelector,
    LoadSpinner,
  },
  data() {
    return {

      headers: [
        {
          text: 'Codigo proyecto',
          align: 'start',
          sortable: false,
          value: 'idProyecto',
        },
        { text: 'Empleado', value: 'empleados' },
        { text: 'Unidad de ejecución', value: 'unidadEjecucion' },
        { text: 'Actividad', value: 'actividad' },
        { text: 'Total', value: 'total' },
        { text: '', value: 'data-table-expand', align: 'center', sortable: false, filterable: false }
      ],

      itemsTable: [],
      expanded: [],
      dataImputaciones:[],














      //______________________XX____________________//
      // Fechas de inicio y fin
      fechaInicio: "",
      fechaFin: "",

      total: {},

      // Modales de tiempo
      modalInit: false,
      modalFin: false,

      // Variables para el selector de empleados
      dialogEmpleadoSelector: false,
      selectedEmpleados: [],
      selectedIds: [],
      empleadosIdsYNombres: [],
      empDisabled: false,

      // Variables para el selector de proyecto
      dialogProyectoSelector: false,
      selectedProjects: [],
      selectedProjectsIds: [],
      projectsList: [],
      projectDisabled: false,

      // Variables para el selector de Unidad de Ejecución
      dialogUnidadEjecucionSelector: false,
      executionUnitSelected: [],
      executionUnitSelectedIds: [],
      executionUnitList: [],
      executionUnitDisabled: false,

      estadoImputaciones: [
        "white",
        "blue-grey lighten-4",
        "blue darken-4",
        "green accent-2",
        "red lighten-4",
        "yellow lighten-1",
        "white",
      ],

      // Array que guarda la información con los empleados y sus imputaciones
      empleadosImputaciones: [],

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      dateSelected: false,

      // Reglas de validación
      rules: {
        val: validations,
      },

      // Modal para la carga de datos
      loading: false,

      // Modal de la carga del excel
      dialogLoadSpinner: false,
      message: null,
      progressColor: "blue",
    };
  },
  methods: {
    //Metodos de prueba


    //_________________________XX___________________
    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista.
     * Mete la lista en una variable y sus ids en otra
     * @param empleados los empleados seleccionados
     */
    saveEmpleadoSelector(empleados) {
      this.selectedIds = [];
      this.empleadosIdsYNombres = [];
      this.selectedEmpleados = empleados;
      for (let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado);
        this.empleadosIdsYNombres.push(emp.nombre + " " + emp.primerApellido);
      }
      this.dialogEmpleadoSelector = false;
    },

    /**
     * Mét0do que es llamado cuando el selector de proyectos devuelve una lista.
     * Mete la lista en una variable y sus ids en otra
     * @param proyectos los proyectos seleccionados
     */
    saveProyectoSelector(proyectos) {
      this.selectedProjectsIds = [];
      this.selectedProjects = proyectos;
      for (let pro of proyectos) {
        this.selectedProjectsIds.push(pro.idProyecto);
      }
      this.dialogProyectoSelector = false;
    },

    /**
     * Mét0do que devuelve todas las unidades de ejecución.
     */
    getUnidadesEjecucion() {
      unidadesEjecucionService
        .getAllUnits()
        .then((response) => {
          this.executionUnitList = response.data;
        })
        .catch((error) => {
          gestionarErrores(
            error,
            "error",
            this.$t("lErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
          );
        });
    },

    /**
     * Mét0do que es llamado cuando el selector de unidades de ejecución devuelve una lista.
     * Mete la lista en una variable y sus ids en otra
     * @param unidadesEjecucion las unidades de ejecución seleccionadas
     */
    saveUnidadEjecucionSelector(unidadesEjecucion) {
      this.executionUnitSelectedIds = [];
      this.executionUnitSelected = unidadesEjecucion;
      for (let ue of unidadesEjecucion) {
        this.executionUnitSelectedIds.push(ue.idUnidadEjecucion);
      }
      this.dialogUnidadEjecucionSelector = false;
    },

    searchIAs() {
      if (this.$refs.form.validate()) {
        this.loading = true;
        this.message = "Realizando busqueda";
        imputacionesActividadService
          .getActivityAllocationRequestQueryRC(
            this.selectedIds.toString(),
            this.fechaInicio,
            this.fechaFin,
            this.selectedProjectsIds.toString(),
            this.executionUnitSelectedIds.toString()
          )
          .then((response) => {
            this.empleadosImputaciones = [];
            this.createObject(response.data)
            this.empleadosImputaciones = response.data;
            if (Object.values(this.empleadosImputaciones).length === 0) {
              gestionarAvisos(
                "warning",
                this.$t("tInfoAlert"),
                this.$t("lNoIAs")
              );
            } else {
              this.dateSelected = true;
              this.horasTotales();
            }
            this.loading = false;
          });

        console.log(Object.values(this.empleadosImputaciones).length)

      }
    },

    horasTotales() {
      let pro = {};
      let header = this.headersFinal;
      header = header.slice(5, header.length);
      Object.values(this.empleadosImputaciones).forEach(function(emp, index) {
        if (emp.length !== 0) {
          let suma = [];
          emp.forEach(function(imp) {
            imp.empleados.fechaImputacion.forEach(function(fecha, indexFecha) {
              suma[fecha] = isNaN(suma[fecha])
                ? imp.empleados.horasImputadas[indexFecha].key
                : suma[fecha] + imp.empleados.horasImputadas[indexFecha].key;
            });
            suma["total"] = isNaN(suma["total"])
              ? imp.empleados.horasTotales
              : suma["total"] + imp.empleados.horasTotales;
          });
          pro[index] = suma;
        }
      });
      this.total = pro;
      console.log(pro);
      console.log(this.total);
    },

    confirmExport() {
      if (this.selectedIds.length === 0) {
        mostrarSolicitudConfirmarOperacion(
          "question",
          this.$t("tExportIAs"),
          this.$t("lExportIAs"),
          this.$t("bCancel").toUpperCase(),
          this.$t("bExport").toUpperCase()
        ).then((result) => {
          if (result.isConfirmed) {
            this.exportConsulta();
          }
        });
      } else {
        this.exportConsulta();
      }
    },

    exportConsulta() {
      if (this.$refs.form.validate()) {
        this.dialogLoadSpinner = true;
        this.message = this.$t("lProcessingExcel");
        imputacionesActividadService
          .exportIAsConsultaRC(
            this.selectedIds.toString(),
            this.fechaInicio,
            this.fechaFin,
            this.selectedProjectsIds.toString(),
            this.executionUnitSelectedIds.toString()
          )
          .then((response) => {
            this.dialogLoadSpinner = false;
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement("a");
            link.href = url;
            link.setAttribute(
              "download",
              "IAsConsultaRC" + this.fechaInicio + "-" + this.fechaFin + ".xlsx"
            );
            document.body.appendChild(link);
            link.click();
          })
          .catch((error) => {
            gestionarErrores(
              error,
              "error",
              this.$t("tErrorAlert"),
              this.$t(
                "e" + error.response.headers["x-intranetbaseapp-errorkey"]
              )
            );
            this.dialogLoadSpinner = false;
          });
      }
    },
    createObject(data){

      let lengthObject = Object.keys(data).length
      let array = Object.values(data)

      for(let i = 0; i < Object.keys(array).length; i++){
        for(let j =0; j< array[i].length; j++){

          let horas = []

        let object = {
          idProyecto: array[i][j].idProyecto,
          empleados: array[i][j].empleados.nombre + " " +
              array[i][j].empleados.primerApellido + " " +
              array[i][j].empleados.segundoApellido,
          unidadEjecucion: array[i][j].unidadEjecucion,
          actividad: array[i][j].empleados.actividad,
          total: array[i][j].empleados.horasTotales,
          fechaImputacion: array[i][j].empleados.fechaImputacion,
          horasImputadas: array[i][j].empleados.horasImputadas
        }



        console.log(object)
        this.itemsTable.push(object)

          let objectHoras = {
            fechaImputacion: array[i][j].empleados.fechaImputacion,
            horasImputadas: array[i][j].empleados.horasImputadas
          }
          this.dataImputaciones.push(objectHoras)
        }
      }
      console.log(this.itemsTable)

    },
    objectoDeplegable(array){

      let listDesplegable = []

      Object.values(array).forEach(function(imputacionProject){
        console.log(imputacionProject)
        imputacionProject.forEach(function(imputacion){

          let ob = {

            idProyecto: imputacion.idProyecto,
            nombrePro: imputacion.nombreProyecto,
            unidadEjecucion: imputacion.unidadEjecucion,
            actividad: imputacion.empleados.actividad,
            idCiaEmpleado: imputacion.empleados.idCiaEmpleado,
            nombreEmple : imputacion.empleados.nombre+" "+imputacion.empleados.primerApellido+" "+imputacion.empleados.segundoApellido,
            total: imputacion.empleados.horasTotales
          }

          let fechasAplanadas = imputacion.empleados.fechaImputacion.flat()
          let horasMapeadas = imputacion.empleados.horasImputadas.map(n => n.value)

          for(let i = 0; i < fechasAplanadas.length; i++){

            ob[fechasAplanadas[i]] = {
              text: fechasAplanadas[i],
              value: fechasAplanadas[i],
              horas: horasMapeadas[i]
            }
          }
          listDesplegable.push(ob)
        })


      })
      console.log(listDesplegable)
      return listDesplegable

    },
    createItems(){
      //Crear aquí el objeto items
    },
    clicked (value) {
      this.expanded.push(value)
    },
  },

  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },

    headersFinal() {

      let header = [];
      let p = {
        text: "Cód. Proy.",
        value: "idProyecto",
        width: "100",
        align: "left",
      };
      header.push(p);
      let q = {
        text: "Empleado",
        value: "empleados",
        width: "220",
        align: "left",
      };
      header.push(q);
      let r = {
        text: "Unidad de Ejecución",
        value: "unidadEjecucion",
        width: "220",
        align: "left",
      };
      header.push(r);
      let a = {
        text: "Actividad",
        value: "actividad",
        width: "220",
        align: "left",
      };
      header.push(a);
      let s = {
        text: "Total",
        value: "total",
        width: "80",
        align: "center",
      };
      header.push(s);
      // tengo que recorrer desde fecha inicio hasta fecha fin poniendo 1 y 0
      let inicio = new Date(this.fechaInicio);
      let fin = new Date(this.fechaFin);
      while (fin.getTime() >= inicio.getTime()) {
        let currentMonth = inicio.getMonth() + 1;
        if (currentMonth < 10) {
          currentMonth = "0" + currentMonth;
        }
        let currenDate = inicio.getDate();
        if (currenDate < 10) {
          currenDate = "0" + currenDate;
        }
        let o = {
          text: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          value: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          width: "100",
          align: "center",
          sortable: false
        };
        inicio.setDate(inicio.getDate() + 1);
        header.push(o);
      }

      return header;
    },
  },

  created() {
    this.getUnidadesEjecucion();
  },
};
</script>
<style scoped>

.set-scrollbar .v-data-table__wrapper{
  overflow-x: auto !important;
}

.fluid-table table thead tr th:nth-of-type(1) {
  background-color: white;
  position: sticky;
  left: 0;
}
.fluid-table table thead tr th:nth-of-type(2) {
  background-color: white;
  position: sticky;
  left: 100px;
}
.fluid-table table thead tr th:nth-of-type(3) {
  background-color: white;
  position: sticky;
  left: 320px;
}
.fluid-table table thead tr th:nth-of-type(4) {
  background-color: white;
  position: sticky;
  left: 540px;
}
.fluid-table table thead tr th:nth-of-type(5) {
  background-color: white;
  position: sticky;
  left: 760px;
}
td.headcol:nth-of-type(1) {
  background-color: white;
  position: sticky;
  left: 0;
}
td.headcol:nth-of-type(2) {
  background-color: white;
  position: sticky;
  left: 100px;
}
td.headcol:nth-of-type(3) {
  background-color: white;
  position: sticky;
  left: 320px;
}
td.headcol:nth-of-type(4) {
  background-color: white;
  position: sticky;
  left: 540px;
}
td.headcol:nth-of-type(5) {
  background-color: white;
  position: sticky;
  left: 760px;
}
tr.totalcol td:nth-of-type(1) {
  background-color: white;
  position: sticky;
  left: 0px;
}
tr.totalcol td:nth-of-type(2) {
  background-color: white;
  position: sticky;
  left: 760px;
}
</style>
