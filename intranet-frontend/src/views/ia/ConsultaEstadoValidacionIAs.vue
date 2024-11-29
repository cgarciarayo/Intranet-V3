<template>
  <div>
    <load-spinner
        :dialogLoadSpinner="dialogLoadSpinner"
        :message="message"
    />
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
    <componente-cabecera
        ref="componenteCabecera"
        :pageTitle="this.pageTitle"
        :flagInitialDate="true"
        :flagFinalDate="true"
        :flag-expand-date-range="true"
        :flagManagers="true"
        :flagRT="true"
        :searchFunction="searchStatusValidations"
        :flagExport="flagExport"
        :exportFunction="confirmExport"
    />

    <!-- tabla con los datos de los estados de managers -->
    <div elevation="0" class="rounded-xl mt-5" fluid v-if="finalManagers">
      <v-row class="pa-6" justify="center">
        <div><h2>{{ $t("lManagers") }}</h2></div>
      </v-row>
      <v-col v-for="(manager,i) in this.listaFinalManagers" :key="i">
        <componenteTabla
            class="mx-n3"
            :elements="manager.empleados"
            :headers="headersManager"
            :flagValidacionIA="true"
            :flag-title="true"
            :card-title="manager.idCiaEmpleado +' - '+ manager.nombre"
            :class="{
              status_validation_table_dark: isDark, 
              status_validation_table_light: !isDark,
              status_validation_header_light: !isDark, 
              status_validation_header_dark: isDark }"
        />
      </v-col>
    </div>

    <!-- tabla con los datos de los estados de responsables tecnicos -->
    <div elevation="0" class="rounded-xl mt-5" fluid v-if="finalRTs">
      <v-row class="pa-6" justify="center">
        <div><h2>{{ $t("lRoleFilter1s") }}</h2></div>
      </v-row>
      <v-container fluid v-for="(rt,e) in this.listaFinalRTs" :key="e">
        <componenteTabla
            class="mx-n3"
            :elements="rt.projects"
            :headers="headersRT"
            :flagValidacionIA="true"
            :flag-title="true"
            :card-title=" rt.idCiaEmpleado + ' - ' + rt.nombre"
            :class="{
              status_validation_table_dark: isDark,
              status_validation_table_light: !isDark,
              status_validation_header_light: !isDark,
              status_validation_header_dark: isDark }"
        />
      </v-container>
    </div>
  </div>
</template>
<script>

import {imputacionesActividadService} from "@/services/ia/imputacionesActividad.service";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import componenteTabla from "@/components/ComponenteTabla";
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: "consultaEstadoValidacion",
  mixins: [dateFormatting],
  components: {
    ComponenteCabecera,
    componenteTabla,
    LoadSpinner,
    dialogAvisos
  },
  data() {
    return {
      flagExport: false,
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,

      // Fechas de inicio y fin
      fechaInicio: "",
      fechaFin: "",
      // Variables para el selector de Manager
      managerSelectedIds: [],
      // Variables para el selector de Responsable Técnico
      rTSelectedIds: [],
      //Donde se guardan los estados de las validaciones de los managers
      statusValidationsManagers: [],
      listaFinalManagers: [],
      //Donde se guardan los estados de las validaciones de los RT
      statusValidationsRTs: [],
      listaFinalRTs: [],
      finalManagers: false,
      finalRTs: false,
      //donde se guardan los periodos de RT y managers
      periodosManagers: [],
      //Spinner
      dialogLoadSpinner: false,
      message: '',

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
        value: "idCiaEmpleado",
        width: "100",
        align: "left",
        sortable: false,
        class: "headerTableColor"
      }
      header.push(p);
      let q = {
        text: this.$t("lEmployee"),
        value: "nombre",
        width: "200",
        align: "left",
        sortable: false,
        class: "headerTableColor"
      }
      header.push(q)
      // creamos las cebeceras de fechas
      this.periodosManagers.forEach(function (periodo) {
        let width = Math.max(100, periodo.length * 10);

        let ob = {
          text: periodo.split('/').join('.'),
          value: periodo,
          width: width + "px",
          align: "center",
          sortable: false,
          class: "headerTableColor"
        }
        header.push(ob)
      })
      return header;
    },
    headersRT() {
      let header = [];
      let o = {
        text: this.$t("lCode"),
        value: "codigo",
        width: "100",
        align: "left",
        sortable: false,
        class: "headerTableColor"
      }
      header.push(o)
      let r = {
        text: this.$t("lProject"),
        value: "nombre",
        width: "100",
        align: "left",
        sortable: false,
        class: "headerTableColor"
      }
      header.push(r)
      // creamos las cebeceras de fechas
      this.periodosManagers.forEach(function (periodo) {
        let width = Math.max(100, periodo.length * 10);
        let ob = {
          text: periodo.split('/').join('.'),
          value: periodo,
          width: width + "px",
          align: "center",
          sortable: false,
          class: "headerTableColor"
        };
        
        header.push(ob);
      });
      return header;
    },
    isDark() {
      return this.$vuetify.theme.dark
    }
  },
  methods: {
    activarSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivaSpinner() {
      this.dialogLoadSpinner = false
    },

    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      if (!this.buttonYesOrNo) {
        this.$refs.modalDialog.popUp();
      }
    },
    getPeriodoByDate(date) {
      let fecha = date !== "" ? new Date(date) : new Date()
      let fechas = []
      fechas[0] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1))).toISOString().substring(0, 10);
      fechas[1] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 1)).toISOString().substring(0, 10);
      fechas[2] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 2)).toISOString().substring(0, 10);
      fechas[3] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 3)).toISOString().substring(0, 10);
      fechas[4] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 4)).toISOString().substring(0, 10);
      fechas[5] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 5)).toISOString().substring(0, 10);
      fechas[6] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 6)).toISOString().substring(0, 10);
      return fechas;
    },
    listaEmpleadosManager() {
      let lista = [];
      //creamos la lista a mostrar en la tabla de managers
      this.statusValidationsManagers.forEach(function (manager) {
        let ob = {
          idCiaEmpleado: manager.idCiaEmpleado,
          nombre: manager.nombre,
          empleados: []
        }
        manager.empleados.forEach(function (empleado) {
          let emp = {
            idCiaEmpleado: empleado.idCiaEmpleado,
            nombre: empleado.nombre
          }
          empleado.periodos.forEach(function (fecha) {
            emp[fecha.periodo] = {
              value: fecha.estado === 'Validada' ? fecha.estado : 'Pendiente',
              color: fecha.estado === 'Validada' ? fecha.estado : 'Pendiente'
            }
          })
          ob.empleados.push(emp)
        })
        lista.push(ob)
      })
      this.listaFinalManagers = lista
    },
    listaProyectosRTs() {
      let listaRT = [];
      //creamos la lista a mostrar en la tabla de RT
      this.statusValidationsRTs.forEach(function (validation) {
        let rt = {
          idCiaEmpleado: validation.idCiaEmpleado,
          nombre: validation.nombre,
          projects: []
        }
        validation.proyectos.forEach(function (proyecto) {
          let pro = {
            codigo: proyecto.codigo,
            nombre: proyecto.nombre
          }
          proyecto.periodos.forEach(function (fecha) {
            pro[fecha.periodo] = {
              value: fecha.estado === 'Validada' ? fecha.estado : 'Pendiente',
              color: fecha.estado === 'Validada' ? fecha.estado : 'Pendiente'
            }
          })
          rt.projects.push(pro)
        })
        listaRT.push(rt)
      })
      this.listaFinalRTs = listaRT
    },
    getPeriodos() {
      imputacionesActividadService.getPeriodosValidations((this.getPeriodoByDate(this.fechaInicio)[0]), (this.getPeriodoByDate(this.fechaFin)[6]))
        .then((response) => {
          this.periodosManagers = response.data
        })
        .catch((error) => {
          this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.data.errorKey), false, false);
        })
    },
    confirmExport() {
      this.managerSelectedIds = this.$refs.componenteCabecera.managerSelectedIds
      this.rTSelectedIds = this.$refs.componenteCabecera.rtsSelectedIds
      if (this.managerSelectedIds.length === 0 && this.rTSelectedIds.length === 0) {
        this.gestionAvisos('question', this.$t('tExportIAValidationStatus'), this.$t('lExportIAValidationStatus'), true, true)
        this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.exportFichajes()
            }
          })
      } else {
        this.exportFichajes()
      }
    },
    exportFichajes() {
      this.message = this.$t('lProcessingExcel')
      this.activarSpinner()
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      //establecemos el valor de las variables accediendo al valor del componente hijo
      this.fechaInicio = this.$refs.componenteCabecera.filterInitialDate
      this.fechaFin = this.$refs.componenteCabecera.filterFinalDate

      imputacionesActividadService.exportIAsConsultaEstadoValidaciones((this.getPeriodoByDate(this.fechaInicio)[0]), this.fechaFin, this.managerSelectedIds, this.rTSelectedIds,userLogged)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", "IAsEstadoValidaciones." + this.fechaInicio + "_" + this.fechaFin + ".xlsx")
            document.body.appendChild(link)
            link.click()
            this.desactivaSpinner()
          })
          .catch((error) => {
            this.desactivaSpinner()
            this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.data.errorKey), false, false);
          })
    },
    searchStatusValidations() {
      this.message = this.$t('lPerformingSearch')
      this.activarSpinner()
      this.finalManagers = false
      this.finalRTs = false
      //establecemos el valor de las variables accediendo al valor del componente hijo
      this.fechaInicio = this.$refs.componenteCabecera.filterInitialDate
      this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
      this.managerSelectedIds = this.$refs.componenteCabecera.managerSelectedIds
      this.rTSelectedIds = this.$refs.componenteCabecera.rtsSelectedIds

      if (this.rTSelectedIds.length !== 0 && this.managerSelectedIds.length === 0) {
        // consultamos RT
        this.getRTStatusValidations().then((response) => {
          if (response === 0) {
            this.desactivaSpinner()
            this.flagExport = false;
            this.gestionAvisos("warning", this.$t("tInfoAlert"), this.$t("tNoDataAvailable"), false, false)
          }
        })

      } else if (this.rTSelectedIds.length === 0 && this.managerSelectedIds.length !== 0) {
        //consultamos manager
        this.getManagerStatusValidations()
            .then((response) => {
              if (response === 0) {
                this.desactivaSpinner()
                this.flagExport = false;
                this.gestionAvisos("warning", this.$t("tInfoAlert"), this.$t("tNoDataAvailable"), false, false)
              }
            })
            .catch((error) => {
              this.desactivaSpinner()
              this.flagExport = false;
              this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.data.errorKey), false, false);
            })

      } else {
        // si no se han seleccionado ids de managers ni RT se realizan las dos consultas
        //consultamos manager y RT utilizando el encadenamiento de promesas
        let result1 = 0
        let result12 = 0
        this.getManagerStatusValidations().then((response) => {
          result1 = response
          this.getRTStatusValidations().then((res) => {
            result12 = res
          }).then(() => {
            if (result1 === 0 && result12 === 0) {
              this.flagExport = false;
              this.gestionAvisos("warning", this.$t("tInfoAlert"), this.$t("tNoDataAvailable"), false, false)
            }
            else{
              this.flagExport = true;
            }
            this.desactivaSpinner()
          })
        })
      }
    },
    //Método para obtener validaciones del Manager
    getManagerStatusValidations() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      return new Promise((resolve) => {
        imputacionesActividadService.getStatusValidationsManagers((this.getPeriodoByDate(this.fechaInicio)[0]), this.fechaFin, this.managerSelectedIds,userLogged)
          .then((response) => {
            this.desactivaSpinner()
            this.statusValidationsManagers = response.data
            if (this.statusValidationsManagers.length !== 0) {
              this.finalManagers = true
              this.getPeriodos()
              this.listaEmpleadosManager()
            }
            resolve(this.statusValidationsManagers.length)
          })
          .catch((error) => {
            this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.data.errorKey), false, false);
          })
      })
    },
    //Método para obtener validaciones del Responsable Técnico
    getRTStatusValidations() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      return new Promise((resolve) => {
        imputacionesActividadService.getStatusValidationsRT((this.getPeriodoByDate(this.fechaInicio)[0]), this.fechaFin, this.rTSelectedIds,userLogged)
          .then((response) => {
            this.desactivaSpinner()
            this.statusValidationsRTs = response.data
            if (this.statusValidationsRTs.length !== 0) {
              this.listaProyectosRTs()
              this.finalRTs = this.statusValidationsRTs.length !== 0
              this.getPeriodos()
            }
            resolve(this.statusValidationsRTs.length)
          })
          .catch((error) => {
            this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.data.errorKey), false, false);
          })
      })
    },
  },
};
</script>
