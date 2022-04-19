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
            <v-col cols="12" sm="6" md="2">
              <v-menu
                class="px-4 ma-4"
                ref="menuFechaInicio"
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
                    :label="$t('lStartDate')"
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
            <v-col cols="12" sm="6" md="2">
              <v-menu
                ref="menuFechaFin"
                v-model="modalFin"
                :close-on-content-click="false"
                :disabled="!fechaInicio"
                transition="scale-transition"
                offset-y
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
            <!-- Campo de texto para buscar manager -->
            <v-col cols="12" sm="6" md="3">
              <v-text-field
                class="text-field-class"
                outlined
                :value="managerSelectedIds"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :label="$t('lManagers')"
                :disabled="manDisabled"
                @click="openDialogManager()"
                @click:clear="
                  managerSelected = [];
                  managerSelectedIds = [];
                  empDisabled = false;
                "
              >
              </v-text-field>
              <empleado-selector
                :dialogEmpleadoSelector.sync="dialogManagerSelector"
                :empleadoSelected.sync="managerSelected"
                :empleadosList.sync="managerList"
                :page-title="this.$t('tSelectManagers')"
                :singleSelection="false"
                @cancel="dialogManagerSelector = false"
                @save="saveManagerSelector"
              >
              </empleado-selector>
            </v-col>
            <!-- Campo de texto para buscar responsable técnico -->
            <v-col cols="12" sm="6" md="4">
              <v-text-field
                class="text-field-class"
                outlined
                :value="rTSelectedIds"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :label="$t('lRoleFilter1')"
                :disabled="rTDisabled"
                @click="openDialogResponsablesTecnicos"
                @click:clear="
                  rTSelected = [];
                  rTSelectedIds = [];
                  (empDisabled = false), (manDisabled = false);
                "
              >
              </v-text-field>
              <empleado-selector
                :dialogEmpleadoSelector.sync="dialogRTSelector"
                :empleadoSelected.sync="rTSelected"
                :empleadosList.sync="rTList"
                :page-title="this.$t('tSelectRT')"
                :singleSelection="false"
                @cancel="dialogRTSelector = false"
                @save="saveResponsableTecnicosSelector"
              >
              </empleado-selector>
            </v-col>
            <v-col cols="12">
              <!-- Botones de buscar y exportar-->
              <v-btn
                class=""
                right
                @click="searchStatusValidations"
                color="primary"
                :disabled="!fechaFin || !fechaInicio"
                >{{ $t("bSearch") }}</v-btn
              >

              <v-tooltip top>
                <template v-slot:activator="{ on, attrs }">
                  <v-btn
                    class="ma-3"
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
              </v-tooltip>
            </v-col>
          </v-row>
        </v-card-title>

        <v-container fluid v-if="finalManagers">
          <!-- tabla con los datos de los estados de managers -->
          <v-card>
            <v-data-table
              :headers="headersManager"
              :items="listaFinalManagers"
              sort-by="key"
              :footer-props="footerProps"
              class="fluid-table"
            >
              <template v-slot:top>
                <v-toolbar flat>
                  <v-toolbar-title
                    ><b>{{ $t("lManager") }}</b></v-toolbar-title
                  >
                </v-toolbar>
              </template>
              <template v-slot:body="{ items }">
                <tr v-for="(item, i) in items" :key="i">
                  <td
                    v-for="header in headersManager"
                    :key="header.codEmp"
                    class="text-center"
                  >
                    <div v-if="header.value === 'codEmp'">
                      {{ item.codEmp }}
                    </div>
                    <div v-else-if="header.value === 'nombre'">
                      {{ item.nombre }}
                    </div>

                    <div
                      v-else
                      :class="
                        item[header.value] !== undefined
                          ? item[header.value].color
                          : 'Ninguno'
                      "
                    >
                      {{
                        item[header.value] !== undefined
                          ? item[header.value].value
                          : " "
                      }}
                    </div>
                  </td>
                </tr>
              </template>
            </v-data-table>
          </v-card>
        </v-container>

        <v-container fluid v-if="finalRTs">
          <!-- tabla con los datos de los estados de responsables tecnicos -->
          <h2>{{ $t("lRoleFilter1") }}</h2>
          <!-- hacemos un bucle con un data-table para cada RT -->
          <v-card v-for="(item, i) in listaFinalRTs" :key="i">
            <v-data-table
              :headers="headersRT"
              :items="item.projects"
              sort-by="key"
              :footer-props="footerProps"
              class="fluid-table"
            >
              <template v-slot:top>
                <v-toolbar flat>
                  <v-toolbar-title
                    ><b
                      >{{ item.codEmp + " - " }} {{ item.nombre }}</b
                    ></v-toolbar-title
                  >
                </v-toolbar>
              </template>

              <template v-slot:body="{ items }">
                <tr v-for="(item, x) in items" :key="x">
                  <td
                    v-for="header in headersRT"
                    :key="header.nombrePro"
                    class="text-center"
                  >
                    <div v-if="header.value === 'nombrePro'">
                      {{ item.nombrePro }}
                    </div>
                    <div
                      v-else
                      :class="
                        item[header.value] !== undefined
                          ? item[header.value].color
                          : 'Ninguno'
                      "
                    >
                      {{
                        item[header.value] !== undefined
                          ? item[header.value].value
                          : ""
                      }}
                    </div>
                  </td>
                </tr>
              </template>
            </v-data-table>
          </v-card>
        </v-container>
      </v-card>
    </v-form>
  </div>
</template>
<script>
import { empleadosService } from "@/services/mantenimiento/empleados.service";
import { imputacionesActividadService } from "../../services/ia/imputacionesActividad.service";
import LoadSpinner from "@/components/LoadSpinner";
import empleadoSelector from "@/components/EmpleadoSelector";
import validations from "@/mixins/validations";
import { gestionarAvisos, gestionarErrores } from "@/mixins/gestionAvisos";

export default {
  name: "consultaEstadoValidacion",

  components: {
    LoadSpinner,
    empleadoSelector,
  },
  data() {
    return {
      // Fechas de inicio y fin
      fechaInicio: "",
      fechaFin: "",

      // Modales de tiempo
      modalInit: false,
      modalFin: false,

      // Variables para el selector de Manager
      dialogManagerSelector: false,
      managerSelected: [],
      managerSelectedIds: [],
      managerList: [],
      manDisabled: false,

      // Variables para el selector de Responsable Técnico
      dialogRTSelector: false,
      rTSelected: [],
      rTSelectedIds: [],
      rTList: [],
      rTDisabled: false,

      //Donde se guardan los estados de las validaciones
      statusValidations: [],
      dateSelected: false,
      finalManagers: false,
      finalRTs: false,
      // String para filtro de búsqueda
      search: "",

      // Modal para la carga de datos
      loading: false,

      // Modal de la carga del excel
      dialogLoadSpinner: false,
      message: null,
      progressColor: "blue",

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
      },
    };
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    headersManager() {
      let header = [];
      let p = {
        text: this.$t("lCode"),
        value: "codEmp",
        width: "50",
        align: "center",
      };
      header.push(p);
      let q = {
        text: this.$t("lEmployee"),
        value: "nombre",
        width: "100",
        align: "center",
      };
      header.push(q);

      this.statusValidations.forEach(function(validation) {
        validation.periodo.forEach(function(fecha) {
          //creamos las fechas a mostrar y las formateamos
          let dateInicio = Date.parse(fecha.fechaInicio)
          let inicio = new Date(dateInicio)
          let periodoInicio = ((inicio.getDate() < 10) ? "0"+inicio.getDate() : inicio.getDate() ) + "/" + ((inicio.getMonth()+1) < 10 ? "0"+(inicio.getMonth() +1) : (inicio.getMonth() +1)) + "/" + inicio.getFullYear();
          let dateFin = Date.parse(fecha.fechaFin)
          let fin = new Date(dateFin)
          let periodoFin = ((fin.getDate() < 10) ? "0"+fin.getDate() : fin.getDate() )+ "/" + ("0" + (fin.getMonth()+1)).slice(-2) + "/" + fin.getFullYear();
          //creamos la cabecera
          let ob = {
            text: "Del " + periodoInicio + " al " + periodoFin,
            value: "Del " + fecha.fechaInicio + " al " + fecha.fechaFin,
            width: "90",
            align: "center",
            sortable: false
          }

          header.push(ob)
        });
        //console.log(header)
      });
      return header;
    },

    headersRT() {
      let header = [];

      let r = {
        text: this.$t("lProject"),
        value: "nombrePro",
        width: "100",
        align: "center",
      };
      header.push(r);

      this.statusValidations.forEach(function(validations) {
        validations.projectsStatus.forEach(function(projects) {
          projects.periodos.forEach(function(periodo) {
            //creamos las fechas a mostrar y las formateamos
            let dateInicio = Date.parse(periodo.fechaInicio)
          let inicio = new Date(dateInicio)
          let periodoInicio = ((inicio.getDate() < 10) ? "0"+inicio.getDate() : inicio.getDate() ) + "/" + ((inicio.getMonth()+1) < 10 ? "0"+(inicio.getMonth() +1) : (inicio.getMonth() +1)) + "/" + inicio.getFullYear();
          let dateFin = Date.parse(periodo.fechaFin)
          let fin = new Date(dateFin)
          let periodoFin = ((fin.getDate() < 10) ? "0"+fin.getDate() : fin.getDate() )+ "/" + ("0" + (fin.getMonth()+1)).slice(-2) + "/" + fin.getFullYear();
         
            //creamos la cabecera
            let ob = {
              text: "Del " + periodoInicio + " al " + periodoFin,
              value: "Del " + periodo.fechaInicio + " al " + periodo.fechaFin,
              width: "90",
              align: "center",
            };
            let value = ob["value"];
            if (header.findIndex((ob) => ob.value == value) == -1) {
              header.push(ob);
            }
          });
        });
        //console.log(header)
      });
      return header;
    },

    listaFinalManagers() {
      let lista = [];
      this.statusValidations.forEach(function(validation) {
        validation.rol.forEach(function(rol) {
          if (rol.nombre == "ROLE_MANAGER") {
            //si tiene rol de manager lo agrega a la vista

            let ob = {
              codEmp: validation.codEmp,
              nombre: validation.nombre,
            };

            validation.periodo.forEach(function(fecha) {
              ob["Del " + fecha.fechaInicio + " al " + fecha.fechaFin] = {
                value: fecha.estado !== "Validada" ? "Pendiente" : fecha.estado,
                color: fecha.estado !== "Validada" ? "Pendiente" : fecha.estado,
              };
            });

            lista.push(ob);
          }
        });
      });
      
      return lista;
    },
    listaFinalRTs() {
      let listaRT = [];
      this.statusValidations.forEach(function(validation) {
        console.log(validation)
        validation.rol.forEach(function(rol) {
          if (rol.nombre == "ROLE_JEFE_PROYECTO") {
            // si tiene rol de RT lo agrega a la lista
            let ob = {
              codEmp: validation.codEmp,
              nombre: validation.nombre,
              projects: [],
            };

            validation.projectsStatus.forEach(function(projects) {
              console.log(projects);
              let project = {
                nombrePro: projects.codigo + " - " + projects.nombre,
              };
              projects.periodos.forEach(function(periodo) {
                project["Del " + periodo.fechaInicio + " al " + periodo.fechaFin] = {
                  value: periodo.estado !== "Validada" ? "Pendiente": periodo.estado,
                  color: periodo.estado !== "Validada" ? "Pendiente" : periodo.estado,
                }
              })
              ob["projects"].push(project);
            })
            //si el empleado con rol de RT tiene proyectos asigandos se agrega a la lista
            if (ob.projects.length !== 0) {
              listaRT.push(ob);
            }
          }
        });
      });
      console.log(listaRT);
      return listaRT;
    },
  },

  methods: {
    formatterDate(value) {
      let date = new Date(value);
      let result =
        (date.getDate() < 10 ? "0" + date.getDate() : date.getDate()) +
        "/" +(date.getMonth() + 1 < 10 ? "0" + (date.getMonth() + 1) : date.getMonth() + 1) +
        "/" + date.getFullYear();
      return result;
    },
    confirmExport() {
      if (this.$refs.form.validate()) {
        this.loading = true
        this.message = this.$t("lSearching");

        imputacionesActividadService.exportIAsConsultaEstadoValidaciones(this.fechaInicio,this.fechaFin,this.managerSelectedIds,this.rTSelectedIds)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", "IAsConsultaEstadoValidaciones" + this.fechaInicio +"-" +this.fechaFin +".xlsx")
            document.body.appendChild(link)
            link.click()
          })
          .catch((error) => {
            console.log(error)
          })
      }
    },
    searchStatusValidations() {
      if (this.$refs.form.validate()) {
        this.loading = true;
        this.message = this.$t("lSearching");

        imputacionesActividadService.getStatusValidations(this.fechaInicio,this.fechaFin,this.managerSelectedIds,this.rTSelectedIds)
          .then((response) => {
            this.statusValidations = response.data;
            console.log(this.statusValidations);
            if (this.statusValidations.length === 0) {
              gestionarAvisos("warning", this.$t("tInfoAlert"),this.$t("lNoIAs"))
              this.finalManagers = false
              this.finalRTs = false

            } else {
              this.dateSelected = true;
              if (this.listaFinalManagers.length !== 0) {
                this.finalManagers = true
              }
              if (this.listaFinalRTs.length !== 0) {
                this.finalRTs = true;
              }
            }
            this.loading = false;
          })
          .catch((error) => {
            console.log(error);
          });
      }
    },
    //Métodos para Managers
    getManagers() {
      this.managerList = [];
      empleadosService
        .getAllManagers(true)
        .then((response) => {
          this.managerList = response.data;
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

    openDialogManager() {
      this.dialogManagerSelector = true;
    },

    saveManagerSelector(managers) {
      this.managerSelectedIds = [];
      this.managerSelected = managers;
      for (let mng of managers) {
        this.managerSelectedIds.push(mng.idCiaEmpleado);
      }
      this.dialogManagerSelector = false;
      this.empDisabled = managers.length !== 0;
    },
    //Métodos para Responsables Técnicos
    saveResponsableTecnicosSelector(responsablesTecnicos) {
      this.rTSelectedIds = [];
      this.rTSelected = responsablesTecnicos;
      for (let rt of responsablesTecnicos) {
        this.rTSelectedIds.push(rt.idCiaEmpleado);
      }
      this.dialogRTSelector = false;
      this.empDisabled = responsablesTecnicos.length !== 0;
      this.manDisabled = responsablesTecnicos.length !== 0;
      this.uEDisabled = responsablesTecnicos.length !== 0;
    },

    openDialogResponsablesTecnicos() {
      this.dialogRTSelector = true;
    },

    getResponsablesTecnicos() {
      let idRolResponsableTecnico = 5;
      empleadosService
        .getEmployeesByIdRol(idRolResponsableTecnico)
        .then((response) => {
          this.rTList = response.data;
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
  },
  created() {
    this.getManagers();
    this.getResponsablesTecnicos();
  },
};
</script>
<style scoped>
.Pendiente {
  background-color: #aed6f1;
}

.Validada {
  background-color: #7dcea0;
}

.Ninguno {
  background-color: #e0dbd7;
}
</style>
