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
      <v-card class="ma-5 card-consultas" tile elevation="4" color="background2">
        <v-card-title>
          <v-row>
            <!-- Fecha inicio -->
            <v-col
              cols="12"
              sm="6"
              md="2">
              <v-menu
                class="px-4 ma-4"
                v-model="modalInit"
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
            <v-col
                cols="12"
                sm="6"
                md="2">
              <v-menu
                v-model="modalFin"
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
            <!-- Campo de texto para buscar proyecto -->
            <v-col

                cols="12"
                sm="6"
                md="3">
              <v-text-field
                  class="text-field-class"
                  outlined
                :value="projectSelectedIds"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :label="$t('tSelectProject')"
                :disabled="projectDisabled"
                @click="dialogProyectoSelector = true"
                @click:clear="
                  selectedProyecto = [];
                  projectSelectedIds = [];
                  projectDisabled = false;
                "
              >
              </v-text-field>
              <proyecto-selector
                :dialog-proyecto-selector.sync="dialogProyectoSelector"
                :proyecto-selected.sync="selectedProyecto"
                :page-title="this.$t('tSelectProject')"
                @cancel="dialogProyectoSelector = false"
                @save="saveProyectoSelector"
                class="elevation-2"
              >
              </proyecto-selector>
            </v-col>
            <!-- Campo de texto para buscar unidad de ejecución -->
            <v-col

                cols="12"
                sm="6"
                md="4">
              <v-text-field
                  class="text-field-class"
                  outlined
                :value="executionUnitSelectedIds"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :label="$t('tSelectExecutionUnit')"
                :disabled="executionUnitDisabled"
                @click="dialogExecutionUnitSelector = true"
                @click:clear="
                  executionUnitSelected = [];
                  executionUnitSelectedIds = [];
                  executionUnitDisabled = false;
                "
              >
              </v-text-field>
              <unidades-ejecucion-selector
                :dialogUnidadesEjecucionSelector.sync="
                  dialogExecutionUnitSelector
                "
                :unidadesSelected.sync="executionUnitSelected"
                :unidadesEjecucionList.sync="executionUnitList"
                :page-title="this.$t('tSelectExecutionUnit')"
                :singleSelection="false"
                @cancel="dialogExecutionUnitSelector = false"
                @save="saveEUSelector"
              >
              </unidades-ejecucion-selector>
            </v-col>
          </v-row>
          <v-spacer></v-spacer>
          <!-- Botones de buscar y exportar-->
          <v-btn
              class=" mb-5"
              right
              @click="searchIAs"
              color="primary"
              :disabled="!fechaFin || !fechaInicio"
          >{{$t('bSearch')}}</v-btn>

          <v-tooltip top>
            <template v-slot:activator="{ on, attrs }">
              <v-btn
                class="ml-3 mb-5"
                right
                :loading="dialogLoadSpinner"
                @click="exportConsulta"
                v-bind="attrs"
                v-on="on"
                color="primary"
                :disabled="!fechaFin || !fechaInicio"
                >{{ $t("bExport") }}</v-btn
              >
            </template>
            <span>{{ $t("ttExcelExport") }}</span>
          </v-tooltip>
        </v-card-title>
        <v-card-subtitle v-if="dateSelected">
          <!-- Leyendas de tipos de estado de imputaciones -->
          <v-row>
            <v-col class="text-center">
              {{ $t("lDifferentCalculatedHours") }}
              <span
                style="background-color:#C44437; padding-left:19px; margin-left:5px"
              ></span>
            </v-col>
            <v-col class="text-center">
              {{ $t("lModificada") }}
              <span
                style="background-color:#AED6F1; padding-left:19px; margin-left:5px"
              ></span>
            </v-col>
            <v-col class="text-center">
              {{ $t("lCompletada") }}
              <span
                style="background-color:#2874A6; padding-left:19px; margin-left:5px"
              ></span>
            </v-col>
            <v-col class="text-center">
              {{ $t("lRejected") }}
              <span
                style="background-color:#F5B7B1; padding-left:19px; margin-left:5px"
              ></span>
            </v-col>
            <v-col class="text-center">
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
          :items="listaFinal"
          sort-by="key"
          :footer-props="footerProps"
          class="fluid-table"
        >
          <template v-slot:body="{ items }">
            <tr v-for="(item, i) in items" :key="i">
              <td
                v-for="header in headersFinal"
                class="text-center headcol"
                :key="header.codigo"
              >
                <div v-if="header.value === 'codigoPro'">
                  {{ item.codigo }}
                </div>
                <div v-else-if="header.value === 'nombrePro'">
                  {{ item.nombre }}
                </div>
                <div v-else-if="header.value === 'unidad'">
                  {{ item.unidad }}
                </div>
                <div v-else-if="header.value === 'actividad'">
                  {{ item.actividad }}
                </div>
                <div v-else-if="header.value === 'total'">
                  {{ item.total }}
                </div>
                <div
                  v-else
                  :class="
                    item[header.value] !== undefined
                      ? item[header.value].color
                      : 'Ninguno'
                  "
                >
                  {{ item[header.value] ? item[header.value].value : 0 }}
                </div>
              </td>
            </tr>
            <tr class="text-center totalcol">
              <td colspan="4">
                <b>{{ $t("lTotalHoursCharged") }}</b>
              </td>
              <td
                v-for="(header, i) in headersFinal.slice(
                  4,
                  headersFinal.length
                )"
                :key="i"
                class="Diferencia "
              >
                {{
                  totalImputado[header.value] ? totalImputado[header.value] : 0
                }}
              </td>
            </tr>
            <!-- Para horas calculadas-->
            <tr class="text-center header totalcol">
              <td colspan="4">
                <b>{{ $t("lTotalexpectedHours") }}</b>
              </td>
              <td
                v-for="(header, i) in headersFinal.slice(
                  4,
                  headersFinal.length
                )"
                :key="i"
              >
                {{
                  horasJornada[header.value] ? horasJornada[header.value] : 0
                }}
              </td>
            </tr>
          </template>
        </v-data-table>
      </v-card>
    </v-form>
  </div>
</template>
<script>

import UnidadesEjecucionSelector from "@/components/UnidadesEjecucionSelector";
import proyectoSelector from "@/components/ProyectoSelector";
import LoadSpinner from "@/components/LoadSpinner";
import validations from "@/mixins/validations";
import { empleadosService } from "../../services/mantenimiento/empleados.service";
import { imputacionesActividadService } from "../../services/ia/imputacionesActividad.service";
import { unidadesEjecucionService } from "../../services/mantenimiento/unidadEjecucion.service";
import { calendarioService } from "../../services/mantenimiento/calendario.service";
import { gestionarAvisos } from "@/mixins/gestionAvisos";


export default {
  name: "ConsultaEmpleado",

  components: {
    proyectoSelector,
    UnidadesEjecucionSelector,
    LoadSpinner,
  },
  data() {
    return {
      // Fechas de inicio y fin
      fechaInicio: "",
      fechaFin: "",

      // Modales de tiempo
      modalInit: false,
      modalFin: false,

      //id del empleado
      idCiaEmpleado: null,


      // Variables para el selector de proyecto`
      dialogProyectoSelector: false,
      selectedProyecto: [],
      projectSelectedIds: [],
      projectList: [],
      projectDisabled: false,

      // Variables para el selector de Unidad de Ejecución
      dialogExecutionUnitSelector: false,
      executionUnitSelected: [],
      executionUnitSelectedIds: [],
      executionUnitList: [],
      executionUnitDisabled: false,

      //contador total de horas imputadas
      totalImputado: {
        total: 0,
        text: "Total Horas Calculadas",
      },
      //horas de cada jornada
      horasJornada: [],

      // String para filtro de búsqueda
      search: '',

      // imputaciones del empleado
      dateSelected: false,
      empleadoImputaciones: [],

      // Reglas de validación
      rules: {
        val: validations,
      },
    
      // Propiedades para el pie de tabla
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [
          5,
          10,
          20,
          { text: this.$t("lAll"), value: "-1" },
        ],
        "page-text": "{0}-{1} " + this.$t("lFooterOf") + " {2}",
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

    saveProyectoSelector(proyectos) {
      this.dialogProyectoSelector = false;
      this.proyectosPadreSelectedFilter = [];
      this.projectSelectedIds = [];
      for (let proyecto of proyectos) {
        this.projectSelectedIds.push(proyecto.idProyecto);
      }
    },

    saveEUSelector(unidades) {
      this.executionUnitSelectedIds = [];
      this.executionUnitSelected = unidades;
      for (let eu of unidades) {
        this.executionUnitSelectedIds.push(eu.idUnidadEjecucion);
      }
      this.dialogExecutionUnitSelector = false;
    },

    getIdEmpleado(idCiaEmpleado) {
      if (idCiaEmpleado === -1) {
        empleadosService
          .getUserLoggedIn()
          .then((response) => {
            //console.log(this.idCiaEmpleado)
            this.idCiaEmpleado = response.data.idCiaEmpleado;
          })
          .catch((error) => {
            console.log(error);
          });
      }
    },

    searchIAs() {
      if (this.$refs.form.validate()) {
        this.loading = true;
        this.message = "Realizando busqueda";

        imputacionesActividadService
          .getEmployeeIas(
            this.idCiaEmpleado,
            this.fechaInicio,
            this.fechaFin,
            this.projectSelectedIds,
            this.executionUnitSelectedIds
          )
          .then((response) => {
            console.log(response.data);
            this.empleadoImputaciones = [];
            this.empleadoImputaciones = response.data;
            this.contadorTotal();
            this.getHoursJorney();
            if (this.empleadoImputaciones.length === 0) {
              gestionarAvisos(
                "warning",
                this.$t("tInfoAlert"),
                this.$t("lNoIAs")
              );
            } else {
              this.dateSelected = true;
            }
            this.loading = false;
          })
          .catch((error) => {
            console.log(error);
          });
      }
      //método contador total
      this.totalImputado = 0;
    },
    //metodo para horas de la jornada
    getHoursJorney() {
      calendarioService
        .getHoursByJorney(this.fechaInicio, this.fechaFin)
        .then((response) => {
          //console.log(response.data)
          this.horasJornada = [];
          this.horasJornada = response.data;
          this.contadorHorasEsperadas();
        })
        .catch((error) => {
          console.log(error);
        });
    },
    //metodo para contador total
    contadorTotal() {
      let listas = this.listaFinal;
      let suma = {};
      let header = this.headersFinal;
      header = header.slice(5, header.length - 1);
      suma["total"] = 0;
      header.forEach(function(head) {
        suma[head.value] = 0;
      });
      listas.forEach(function(lista) {
        //console.log(lista)
        suma["total"] = suma["total"] + lista.total;

        header.forEach(function(head) {
          if (lista[head.value] !== undefined) {
            suma[head.value] = suma[head.value] + lista[head.value].value;
          }
        });
      });
      //console.log(suma)
      this.totalImputado = suma;
    },
    //contador para las horas totales esperadas
    contadorHorasEsperadas() {
      let jornadas = this.horasJornada;
      let suma = {};
      let header = this.headersFinal;
      suma["total"] = 0;
      header = header.slice(5, header.length);

      jornadas.forEach(function(jornada) {
        header.forEach(function(head) {
          if (head.value == jornada.fechaCalendario) {
            // console.log('las horas de la jornada '+head.text+' es '+jornada.tipoJornada.horas)
            suma[head.value] = jornada.tipoJornada.horas;
            suma["total"] = suma["total"] + jornada.tipoJornada.horas;
          }
        });
      });
      //console.log(suma)
      this.horasJornada = suma;
    },

    exportConsulta() {
      if (this.$refs.form.validate()) {
        this.dialogLoadSpinner = true;
        this.message = this.$t("lProcessingExcel");
        imputacionesActividadService
          .exportIAsConsultaEmpleado(
            this.idCiaEmpleado,
            this.fechaInicio,
            this.fechaFin,
            this.projectSelectedIds,
            this.executionUnitSelectedIds
          )
          .then((response) => {
            this.dialogLoadSpinner = false;
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement("a");
            link.href = url;
            link.setAttribute(
              "download",
              "IAsConsultaEmpleado" +
                this.fechaInicio +
                "-" +
                this.fechaFin +
                ".xlsx"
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
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    headersFinal() {
      let header = [];
      let a = {
        text: "Código",
        value: "codigoPro",
        width: "100",
        align: "center",
      };
      header.push(a);

      let b = {
        text: "Nombre Proyecto",
        value: "nombrePro",
        width: "220",
        align: "center",
      };
      header.push(b);

      let c = {
        text: "Unidad Ejecución",
        value: "unidad",
        width: "220",
        align: "center",
      };
      header.push(c);

      let d = {
        text: "Actividad",
        value: "actividad",
        width: "220",
        align: "center",
      };
      header.push(d);
      let e = {
        text: "Total",
        value: "total",
        width: "80",
        align: "center",
      };
      header.push(e);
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
          value: inicio.getFullYear() + "-" + currentMonth + "-" + currenDate,
          width: "90",
          align: "center",
        };
        header.push(o);
        inicio.setDate(inicio.getDate() + 1);
      }

      return header;
    },
    listaFinal() {
      let lista = [];

      this.empleadoImputaciones.forEach(function(impu) {
        if (impu.length !== 0) {
          let ob = {
            codigo: impu.codigo,
            nombre: impu.nombre,
            unidad: impu.unidad,
            actividad: impu.actividad,
          };

          ob[impu.fecha] = {
            value: impu.horasImputadas,
            color: impu.estado,
          };

          let contadorTotal = impu.horasImputadas;
          // lo agregamos al total
          ob["total"] = contadorTotal;
          // buscamos en la lista si la imputación tiene la misma actividad y codigo de proyecto
          if (
            lista.findIndex((proyecto) => proyecto.codigo == ob["codigo"]) !=
              -1 &&
            lista.findIndex(
              (proyecto) => proyecto.actividad === ob["actividad"]
            ) != -1
          ) {
            lista.map(function(proyecto) {
              //modificamos el array si coinciden ambos datos
              if (
                proyecto.codigo == ob["codigo"] &&
                proyecto.actividad == ob["actividad"]
              ) {
                let totalFinal = proyecto.total; //guardamos el total antes de fusionarlo para que no se pierda el valor
                Object.assign(proyecto, ob); // los fusionamos
                proyecto.total = totalFinal + contadorTotal; // sumamos el total de todos los periodos
              }
            });
          } else {
            // si no existe lo agregamos
            lista.push(ob);
          }
        }
      });

      //console.log(lista)
      return lista;
    },
  },
  created() {
    this.getIdEmpleado(-1);
    this.getUnidadesEjecucion();
  },
};
</script>
<style scoped>
.Pendiente {
  background-color: #aed6f1;
}

.Cancelada {
  background-color: #c44437;
}

.Validada {
  background-color: #7dcea0;
}

.Rechazada {
  background-color: #f5b7b1;
}

.Completada {
  background-color: #2874a6;
}

.header {
  background-color: #eceff1;
}

.Diferencia {
  background-color: #c44437;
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