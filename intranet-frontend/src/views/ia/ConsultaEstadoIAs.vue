<template>
  <div>
    <LoadSpinner
      :dialogLoadSpinner.sync="dialogLoadSpinner"
      :message.sync="message"
      :progressColor.sync="progressColor"
    />
            <v-form ref="form" lazy-validation>
    <componente-cabecera
                  ref="componenteCabecera"
                  :pageTitle="this.pageTitle"
                  :flagInitialDate="true"
                  :flagFinalDate="true"
                  :flagSelectorEmployee="true"
                  :flagManagers="true"
                  :flagRT="true"
                  :flagEstadosImputaciones="true"
                  :estadosImputaciones="estadosImputaciones"
                  :searchFunction="searchIAs"
                  :exportFunction="confirmExport">

    </componente-cabecera>
    </v-form>

    <v-card v-if="employeesSelected" elevation="0" color="background3" class="rounded-xl pa-5 ma-2">
      <v-row>
        <v-col cols="12" class="text-body-2 justify-end">
          <v-row class="d-flex flex-row justify-start ml-3 mt-3">
            <div cols="12" sm="12" md="2" lg="1" class="red--text mr-2">
              {{ $t("lPending") }}:
            </div>
            <div cols="12" sm="12" md="10" lg="11" class="text-wrap">
               {{ $t("lPendingCeroDaysIAs") }}
            </div>
          </v-row>
          <v-row class="d-flex flex-row justify-start ml-3 mt-3">
            <div cols="12" sm="12" md="2" lg="1" class="red--text mr-2">
              {{ $t("lRejected") }}:
            </div>
            <div cols="12" sm="12" md="10" lg="11" class="text-wrap">
              {{ $t("lRejectedIAPL") }}
            </div>
          </v-row>
        </v-col>
        <v-col cols="12" class="text-body-2">
          <v-row class="d-flex flex-row justify-start ml-3 mt-3">
            <div cols="12" sm="12" md="2" lg="1" class="blue--text mr-2">
              {{ $t('lCompletada')}}:
            </div>
            <div cols="12" sm="12" md="10" lg="11" class="text-left">
              {{ $t('lPendingValidated') }}
            </div>
          </v-row>
          <v-row class="d-flex flex-row justify-start ml-3 mt-3">
            <div cols="12" sm="12" md="2" lg="1"  class="blue--text mr-2">
              {{ $t('lModificada')}}:
            </div>
            <div cols="12" sm="12" md="10" lg="11" class="text-wrap">
              {{ $t('lModifiedIAPending') }}
            </div>
          </v-row>
        </v-col>
        <v-col cols="12" class="text-body-2">
          <v-row class="d-flex flex-row justify-start ml-3 mt-3 mb-3">
            <div cols="12" sm="12" md="2" lg="1" class="green--text mr-2">
              {{ $t('lValidated') }}:
            </div>
            <div cols="12" sm="12" md="10" lg="11" class="text-wrap">
              {{$t('lValidatedIAbyValidatorManagerPL')}}
            </div>
          </v-row>
        </v-col>
      </v-row>
      <v-data-table :headers="headersFinal" :items="this.empleadosImputaciones">
        <template
          v-slot:body="{ items }"
          :estadosColor="this.estadosColor"
          :estadosImputaciones="this.estadosImputaciones"
        >
          <tr v-for="item in items" :key="items.indexOf(item)">
            <td
              v-for="header in headersFinal"
              class="text-center"
              :key="headersFinal.indexOf(header)"
            >
              <div v-if="header.value === 'idCiaEmpleado'">
                {{ item.idCiaEmpleado }}
              </div>
              <div v-else-if="header.value === 'empleados'">
                {{ item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido }}
              </div>
              <div
                v-else-if="
                  item.idEstadoImputacion[headersFinal.indexOf(header) - 2] !=
                    null &&
                    item.fechaInicio[headersFinal.indexOf(header) - 2] ===
                      header.value
                "
                :class="
                  estadosColor[
                    item.idEstadoImputacion[headersFinal.indexOf(header) - 2] -
                      1
                  ]
                "
              >
                {{
                  estadosImputaciones[
                    item.idEstadoImputacion[headersFinal.indexOf(header) - 2]
                  ]
                }}
              </div>
              <div v-else>
                -
              </div>
            </td>
          </tr>
        </template>
      </v-data-table>
    </v-card>
  </div>
</template>
<script>
import LoadSpinner from "@/components/LoadSpinner";
import validations from "@/mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"

export default {
  mixins:[dateFormatting],
  components: {
    LoadSpinner,
    ComponenteCabecera,
  },
  data() {
    return {
      // Fechas de inicio y fin
      fechaInicio: "",
      fechaFin: "",

      estadoImputaciones: [
        "white",
        "blue-grey lighten-4",
        "blue darken-4",
        "green accent-2",
        "red lighten-4",
        "yellow lighten-1",
        "white",
      ],

      // Array de imputaciones
      empleadosImputaciones: [
        [
          {
            idCiaEmpleado: 1,
            empleados: {
              nombre: "Mario",
              primerApellido: "González",
              segundoApellido: "Pérez",
            },
          },
        ],
      ],

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      employeesSelected: false,

      // String para filtro de búsqueda
      search: "",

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

      // Modal para la carga de datos
      loading: false,

      // Modal de la carga del excel
      dialogLoadSpinner: false,
      message: null,
      progressColor: "blue",

      // Lista de estados de imputaciones
      estadosImputaciones: [
        "Todos",
        "Pendiente",
        "Completada",
        "Validada",
        "Rechazada",
        "Modificada",
      ],

      // Array de colores para los estados
      estadosColor: [
        "red--text",
        "blue--text",
        "green--text",
        "red--text",
        "blue--text",
      ],

    };
  },
  methods: {
    confirmExport() {
      if (this.$refs.form.validate()) {
        mostrarSolicitudConfirmarOperacion(
            "question",
            this.$t("tExportIAs"),
            this.$t("lExportIAs"),
            this.$t("bCancel"),
            this.$t("bExport")
        ).then((result) => {
          if (result.isConfirmed) {
            this.exportIAs();
          }
        });
      }
    },
    exportIAs () {
      if (this.$refs.form.validate()) {
        this.fechaInicio=this.$refs.componenteCabecera.filterInitialDate
        this.fechaFin=this.$refs.componenteCabecera.filterFinalDate
        this.loading = true;
        this.message = this.$t("lProcessingExcel");
        let idEmpleados = [];
        let source = 0;
        let nombreEmpleados = [];
        if (this.$refs.componenteCabecera.selectedEmpleados.length > 0) {
          this.$refs.componenteCabecera.selectedEmpleados.forEach((empleado) => {
            idEmpleados.push(empleado.idCiaEmpleado);
            nombreEmpleados.push(empleado.nombre + " " + empleado.primerApellido + " " + empleado.segundoApellido)
            source = 0;
          });
        } else if (this.$refs.componenteCabecera.managerSelected.length > 0) {
          this.$refs.componenteCabecera.managerSelected.forEach((empleado) => {
            idEmpleados.push(empleado.idCiaEmpleado);
            nombreEmpleados.push(empleado.nombre + " " + empleado.primerApellido + " " + empleado.segundoApellido)
            source = 1;
          });
        }
        else if (this.$refs.componenteCabecera.rtsSelected.length > 0) {
          this.$refs.componenteCabecera.rtsSelected.forEach((empleado) => {
            idEmpleados.push(empleado.idCiaEmpleado);
            nombreEmpleados.push(empleado.nombre + " " + empleado.primerApellido + " " + empleado.segundoApellido)
            source = 2;
          });
        }
        else {
          idEmpleados = []
        }
        imputacionesActividadService
          .exportIAsConsultaEstado(
            idEmpleados.toString(),
            nombreEmpleados.toString(),
            this.getPeriodoByDate(this.fechaInicio)[0],
            this.getPeriodoByDate(this.fechaFin)[6],
            this.estadosImputaciones.indexOf(this.$refs.componenteCabecera.estadoSelected),
            this.$refs.componenteCabecera.estadoSelected,
            source
          )
          .then((response) => {
            this.dialogLoadSpinner = false;
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement("a");
            link.href = url;
            link.setAttribute(
                "download",
                "IAsConsultaEstado" +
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
                  this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
              );
              this.dialogLoadSpinner = false;
            });
      }
    },
    searchIAs() {
        this.fechaInicio=this.$refs.componenteCabecera.filterInitialDate
        this.fechaFin=this.$refs.componenteCabecera.filterFinalDate
        this.loading = true;
        this.message = this.$t("lPerformingSearch");
        if (this.$refs.componenteCabecera.selectedEmpleados.length > 0) {
          imputacionesActividadService
            .getEstadosImputacionesEmpleados(
              this.$refs.componenteCabecera.selectedIdsEmployees,
              this.getPeriodoByDate(this.fechaInicio)[0],
              this.getPeriodoByDate(this.fechaFin)[6],
              this.estadosImputaciones.indexOf(this.$refs.componenteCabecera.estadoSelected)
            )
            .then((response) => {
              console.log(response.data);
              this.empleadosImputaciones = response.data;
              if (this.empleadosImputaciones.length === 0) {
                gestionarAvisos(
                  "warning",
                  this.$t("tInfoAlert"),
                  this.$t("lNoIAs")
                );
                this.employeesSelected = false;
              } else {
                this.employeesSelected = true;
              }
              this.loading = false;
            })
            .catch((error) => {
              console.log(error);
            });
        } else if (this.$refs.componenteCabecera.managerSelected.length > 0) {
          imputacionesActividadService
            .getEstadosImputacionesEmpleadosManager(
              this.$refs.componenteCabecera.managerSelectedIds,
              this.getPeriodoByDate(this.fechaInicio)[0],
              this.getPeriodoByDate(this.fechaFin)[6],
              this.estadosImputaciones.indexOf(this.$refs.componenteCabecera.estadoSelected)
            )
            .then((response) => {
              this.empleadosImputaciones = response.data;
              if (this.empleadosImputaciones.length === 0) {
                gestionarAvisos(
                  "warning",
                  this.$t("tInfoAlert"),
                  this.$t("lNoIAs")
                );
                this.employeesSelected = false;
              } else {
                this.employeesSelected = true;
              }
              this.loading = false;
            })
            .catch((error) => {
              console.log(error);
            });
        } else if (this.$refs.componenteCabecera.rtsSelected.length > 0) {
          imputacionesActividadService
            .getEstadosImputacionesEmpleadosRT(
              this.$refs.componenteCabecera.rtsSelectedIds,
              this.getPeriodoByDate(this.fechaInicio)[0],
              this.getPeriodoByDate(this.fechaFin)[6],
              this.estadosImputaciones.indexOf(this.$refs.componenteCabecera.estadoSelected)
            )
            .then((response) => {
              this.empleadosImputaciones = response.data;
              if (this.empleadosImputaciones.length === 0) {
                gestionarAvisos(
                  "warning",
                  this.$t("tInfoAlert"),
                  this.$t("lNoIAs")
                );
                this.employeesSelected = false;
              } else {
                this.employeesSelected = true;
              }
              this.loading = false;
            })
            .catch((error) => {
              console.log(error);
            });
        } else {
          imputacionesActividadService
            .getEstadosImputacionesEmpleados(
              [],
              this.getPeriodoByDate(this.fechaInicio)[0],
              this.getPeriodoByDate(this.fechaFin)[6],
              this.estadosImputaciones.indexOf(this.$refs.componenteCabecera.estadoSelected)
            )
            .then((response) => {
              this.empleadosImputaciones = response.data;
              if (this.empleadosImputaciones.length === 0) {
                gestionarAvisos(
                  "warning",
                  this.$t("tInfoAlert"),
                  this.$t("lNoIAs")
                );
                this.employeesSelected = false;
              } else {
                this.employeesSelected = true;
              }
              this.loading = false;
            })
            .catch((error) => {
              console.log(error);
            });
        }
    },
    getPeriodoByDate(date) {
      let fecha;
      if (date !== "") {
        fecha = new Date(date);
      } else {
        fecha = new Date();
      }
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
      return fechas;
    },

  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    headersFinal() {
      let header = [];
      let p = {
        text: this.$t('lCode'),
        value: "idCiaEmpleado",
        width: "100",
        align: "center",
      };
      header.push(p);
      let q = {
        text: this.$t('lEmployee'),
        value: "empleados",
        width: "220",
        align: "center"
      };
      header.push(q);
      let inicio = new Date(this.fechaInicio);
      inicio.setHours(8)
      let fin = new Date(this.fechaFin);
      while ((fin.getTime() >= inicio.getTime())) {
        let dates = this.getPeriodoByDate(inicio);
        let lunes = new Date(dates[0]);
        let domingo = new Date(dates[6]);
        let o = {
          text:
            ("0" + lunes.getDate()).slice(-2) + "." +
            ("0" + (lunes.getMonth() + 1)).slice(-2) + "." +
            lunes.getFullYear() +" - " +
            ("0" + domingo.getDate()).slice(-2) + "." +
            ("0" + (domingo.getMonth() + 1)).slice(-2) + "." +
            domingo.getFullYear(),

          value: dates[0],
          width: "100",
          align: "center",
          fixed: false,
          sortable: false
        };
        inicio.setDate(inicio.getDate() + 7);
        header.push(o);
      }
      let dayFin = fin.getDay()
      if (dayFin === 0) {
        dayFin = 7
      }
      if (inicio.getDay() >= dayFin || inicio.getDay() === 0) {
        let dates = this.getPeriodoByDate(inicio);
        let lunes = new Date(dates[0]);
        let domingo = new Date(dates[6]);
        let o = {
          text:
            ("0" + lunes.getDate()).slice(-2) + "." +
            ("0" + (lunes.getMonth() + 1)).slice(-2) + "." +
            lunes.getFullYear() + " - " +
            ("0" + domingo.getDate()).slice(-2) + "." +
            ("0" + (domingo.getMonth() + 1)).slice(-2) + "." +
            domingo.getFullYear(),
          value: dates[0],
          width: "100",
          align: "center",
          fixed: false,
          sortable: false
        };
        header.push(o);
      }
      return header;
    },

    listaFinal() {
      let lista = [];
      let fInicio = new Date(this.fechaInicio);
      let fFin = new Date(this.fechaFin);
      this.empleadosImputaciones.length;

      Object.values(this.empleadosImputaciones).forEach(function(emp) {
        if (emp.length !== 0) {
          emp.forEach(function(imp) {
            let ob = {
              idProyecto: imp.idProyecto,
              empleado:
                imp.empleados.idCiaEmpleado +
                "-" +
                imp.empleados.nombre +
                " " +
                imp.empleados.primerApellido +
                " " +
                imp.empleados.segundoApellido,
              unidadEjecucion: imp.unidadEjecucion,
              actividad: imp.empleados.actividad,
            };

            let fechaPuntero = new Date(fInicio);
            while (fFin.getTime() > fechaPuntero.getTime()) {
              ob[
                fechaPuntero.getFullYear() +
                  "-" +
                  (fechaPuntero.getMonth() + 1) +
                  "-" +
                  fechaPuntero.getDate()
              ] = {
                value: 0,
                color: "Ninguno",
              };
              fechaPuntero.setDate(fechaPuntero.getDate() + 1);
            }

            imp.empleados.fechaImputacion.forEach(function(fecha) {
              let fechaPuntero2 = new Date(fecha.substring(0, 10));
              if (fechaPuntero2 >= fInicio && fechaPuntero2 <= fFin)
                ob[
                  fechaPuntero2.getFullYear() +
                    "-" +
                    (fechaPuntero2.getMonth() + 1) +
                    "-" +
                    fechaPuntero2.getDate()
                ] = {
                  value:
                    imp.empleados.horasImputadas[
                      imp.empleados.fechaImputacion.indexOf(fecha)
                    ],
                  color: "Ninguno",
                };
            });
            lista.push(ob);
          });
        }
      });
      return lista;
    },
  },
};
</script>
<style scoped>
.Pendiente {
  background-color: #cfd8dc;
}

.Cancelada {
  background-color: #C44437;
}

.Validada {
  background-color: #7DCEA0;
}

.Rechazada {
  background-color: #F5B7B1;
}

.Completada {
  background-color: #2874A6;
}
.Desconocido {
  background-color: #fff176;
}
</style>