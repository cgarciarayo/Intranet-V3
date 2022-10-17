<template>
  <div>
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
        :flag-button-cancel-or-reject="buttonAccpetOrReject"
        :flag-text-area="flagTextArea"
        :text-area-validation="textAreaValidation"
        :text-area-label="labelTextArea"
        :persistent="isPersistent"
    >
    </dialog-avisos>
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
                  :flag-expand-date-range="true"
                  :flagSelectorEmployee="true"
                  :flagManagers="true"
                  :flagRT="true"
                  :flagEstadosImputaciones="true"
                  :estadosImputaciones="estadosImputaciones"
                  :searchFunction="searchIAs"
                  :exportFunction="confirmExport"
                  />
    </v-form>

    <v-card v-if="empleadosImputaciones && empleadosImputaciones.length > 0" elevation="0" color="background3" class="rounded-xl pa-5 ma-2">
      <v-row>
        <v-col cols="12" class="text-body-2 justify-end">
          <v-row class="d-flex flex-row justify-start ml-3 mt-3">
            <div cols="12" sm="12" md="2" lg="1" class="Pendiente mr-1">
              {{ $t("lPending") }}:
            </div>
            <div cols="12" sm="12" md="10" lg="11" class="text-wrap">
               {{ $t("lPendingCeroDaysIAs") }}
            </div>
          </v-row>
          <v-row class="d-flex flex-row justify-start ml-3 mt-3">
            <div cols="12" sm="12" md="2" lg="1" class="Rechazada mr-1">
              {{ $t("lRejected") }}:
            </div>
            <div cols="12" sm="12" md="10" lg="11" class="text-wrap">
              {{ $t("lRejectedIAPL") }}
            </div>
          </v-row>
        </v-col>
        <v-col cols="12" class="text-body-2">
          <v-row class="d-flex flex-row justify-start ml-3 mt-3">
            <div cols="12" sm="12" md="2" lg="1" class="Completada mr-1">
              {{ $t('lCompletada')}}:
            </div>
            <div cols="12" sm="12" md="10" lg="11" class="text-left">
              {{ $t('lPendingValidated') }}
            </div>
          </v-row>
          <v-row class="d-flex flex-row justify-start ml-3 mt-3">
            <div cols="12" sm="12" md="2" lg="1"  class="Modificada mr-1">
              {{ $t('lModificada')}}:
            </div>
            <div cols="12" sm="12" md="10" lg="11" class="text-wrap">
              {{ $t('lModifiedIAPending') }}
            </div>
          </v-row>
        </v-col>
        <v-col cols="12" class="text-body-2">
          <v-row class="d-flex flex-row justify-start ml-3 mt-3 mb-3">
            <div cols="12" sm="12" md="2" lg="1" class="Validada mr-1">
              {{ $t('lValidated') }}:
            </div>
            <div cols="12" sm="12" md="10" lg="11" class="text-wrap">
              {{$t('lValidatedIAbyValidatorManagerPL')}}
            </div>
          </v-row>
        </v-col>
      </v-row>
    </v-card>
    
    <componente-tabla 
              v-if="empleadosImputaciones && empleadosImputaciones.length > 0"
              :headers="headersFinal"
              :elements="listaFinal"
              :flagValidacionIA="true"
              :class="{status_validation_table_dark: isDark, status_validation_table_light: !isDark,
                      status_validation_header_light: !isDark, status_validation_header_dark: isDark }"
              />

  </div>
</template>
<script>
import LoadSpinner from "@/components/LoadSpinner";
import validations from "@/mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import ComponenteTabla from '../../components/ComponenteTabla.vue';
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  mixins:[dateFormatting],
  components: {
    dialogAvisos,
    LoadSpinner,
    ComponenteCabecera,
    ComponenteTabla,
  },
  data() {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,

      // Fechas de inicio y fin
      fechaInicio: "",
      fechaFin: "",
      // Array de imputaciones
      empleadosImputaciones: [],
      // String para filtro de búsqueda
      search: "",
      // Reglas de validación
      rules: {
        val: validations,
      },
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

    };
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    confirmExport() {
      if (this.$refs.form.validate()) {
        this.gestionAvisos(
            "question",
            this.$t("tExportIAs"),
            this.$t("lExportIAs"),
        true,
        true)
        this.$refs.modalDialog.popUpPromise()
            .then((result) => {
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
        this.dialogLoadSpinner = true;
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
                "IAsConsultaEstado." +
                this.fechaInicio +
                "_" +
                this.fechaFin +
                ".xlsx"
            );
            document.body.appendChild(link);
            link.click();
          })
            .catch((error) => {
              this.gestionAvisos("error",
                  this.$t("tErrorAlert"),
                  this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
              this.dialogLoadSpinner = false;
            });
      }
    },
    searchIAs() {
      this.empleadosImputaciones = []
        this.fechaInicio=this.$refs.componenteCabecera.filterInitialDate
        this.fechaFin=this.$refs.componenteCabecera.filterFinalDate
        this.dialogLoadSpinner = true;
        this.message = this.$t("lPerformingSearch");
        let estados = this.$refs.componenteCabecera.estadoSelected
        if (estados === null || estados === '' || estados === -1) {
          estados = 0
        }
        console.log(estados)
        if (this.$refs.componenteCabecera.selectedEmpleados.length > 0) {
          imputacionesActividadService
            .getEstadosImputacionesEmpleados(
              this.$refs.componenteCabecera.selectedIdsEmployees,
              this.getPeriodoByDate(this.fechaInicio)[0],
              this.getPeriodoByDate(this.fechaFin)[6],
              this.estadosImputaciones.indexOf(estados)
            )
            .then((response) => {
              console.log(response.data);
              this.empleadosImputaciones = response.data;
              if (this.empleadosImputaciones.length === 0) {
                this.gestionAvisos("warning",
                    this.$t("tInfoAlert"),
                    this.$t("lNoIAs"),
                    false,
                    false)
              } 
              this.dialogLoadSpinner = false;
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
                this.gestionAvisos("warning",
                    this.$t("tInfoAlert"),
                    this.$t("lNoIAs"),
                false,
                false)
              } 
              this.dialogLoadSpinner = false;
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
                this.gestionAvisos("warning",
                    this.$t("tInfoAlert"),
                    this.$t("lNoIAs"), false, false)
              } 
              this.dialogLoadSpinner = false;

            }).catch((error) => {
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
                this.gestionAvisos("warning",
                    this.$t("tInfoAlert"),
                    this.$t("lNoIAs"),
                false,
                false)
              } 
              this.dialogLoadSpinner = false;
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
    isDark(){
      return this.$vuetify.theme.dark
    },
    pageTitle() {
      return this.$route.meta.title;
    },
    headersFinal() {
      let header = [];
      let p = {
        text: this.$t('lCode'),
        value: "idCiaEmpleado",
        width: "110",
        align: "left",
        class: "headerTableColor"
      }
      header.push(p)

      let q = {
        text: this.$t('lEmployee'),
        value: "nombre",
        width: "250",
        align: 'left',
        class: "headerTableColor"
      }
      header.push(q)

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
          sortable: false,
          class: "headerTableColor"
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
          sortable: false,
          class: "headerTableColor"
        };
        header.push(o);
      }
      //console.log(header)
      return header;
    },

    listaFinal() {
      let lista = []
      //construimos el objeto a mostrar
      this.empleadosImputaciones.forEach(function(emp) {

        let ob = {
          idCiaEmpleado: emp.idCiaEmpleado,
          nombre: emp.nombre+' '+emp.primerApellido+' '+emp.segundoApellido
        }
        // eliminamos los elementos vacios de los array
        let listFecha = emp.fechaInicio.filter(Boolean)
        let listEstados = emp.idEstadoImputacion.filter(Boolean)

        if(listFecha.length != 0 && listEstados.length != 0){
          let i = 0
          listFecha.forEach(function(fecha){

          let estadoFinal = ''

          switch(listEstados[i]){
            case 1:
              estadoFinal = 'Pendiente'
            break
            case 2: 
              estadoFinal = 'Completada'
              break
            case 3:
              estadoFinal = 'Validada'
            break
            case 4:
              estadoFinal = 'Rechazada'
            break
            case 5:
              estadoFinal = 'Modificada'
              break    
                }
            //console.log(estadoFinal)
            ob[fecha] = { value: estadoFinal, color: estadoFinal}
            i++
            })
        //console.log(ob)
        lista.push(ob)
          }

      })
      
      return lista;
    },
  },
};
</script>
<style scoped>
.Pendiente {
  background-color: #cfd8dc;
}

.Completada {
 background-color: #51B44E;
}

.Validada {
  background-color: rgba(2,111,193,0.5)
}

.Rechazada {
  background-color: #F5B7B1;
}

.Modificada {
  background-color: #fff176;
}
</style>