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
                  :flagInitialMonth="true"
                  :flagFinalMonth="true"
                  :flagSelectorEmployee="true"
                  :flagSingleSelection="false"
                  :flagUE="true"
                  :flagUE_IP="true"
                  :flagLN_IP="true"
                  :flagSelectorProject="true"
                  :flagSelectorActividad="false"
                  :flagConActividad="true"
                  :flagReset="false"
                  :flagExport="getFlagExport"
                  :filterActiveFunction="toggleCheckbox"
                  :consultFunction="getProductivityReport"
                  :exportFunction="confirmExport"
                  />
    <componente-tabla-informe-productividad
      v-if="productivityReports && productivityReports.length > 0"
      class="mt-10"
      :elements="productivityReports"
      :with-activity="withActivity"
    />
  </div>
</template>

<script>
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import { lineasNegocioService } from '@/services/mantenimiento/lineasNegocio.service';
import validations from "@/mixins/validations";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import ComponenteTablaInformeProductividad from "@/components/ComponenteTablaInformeProductividad";
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  mixins:[dateFormatting],
  components: {
    ComponenteTablaInformeProductividad,
    ComponenteCabecera,
    LoadSpinner,
    dialogAvisos
  },
  name: "informeProductividad",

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

      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
      activitiesIdsSelected: [],
      employeesIdsCiaSelected: [],
      executionUnitsIdsSelected: [],
      lineasNegocio: [],
      projectsIdsSelected: [],
      productivityReports: [],
      fechaInicioAux: "",
      fechaFinAux: "",
      rules: validations,
      withActivity: false,
      colspanTotal: 6,
      lista30: ["-04", "-06", "-09", "-11"],
      totalColumna: Array.from(Array(99), _ => Array(99).fill(0)),
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [
          5,
          10,
          20,
          { text: this.$t("lAll"), value: -1 },
        ],
      },
      productivityReportsHeaders: [
        { text: this.$t("lCode"), value: "idProyecto", align: "start", width:'10%',class: "headerTableColor"},
        { text: this.$t("lProject"), value: "proyecto.nombre", align: "start", width:'25%',class: "headerTableColor" },
        { text: this.$t("lCode"), value: "idProyecto", align: "start", width:'35%' ,class: "headerTableColor"},
        { text: this.$t("lCode"), value: "idProyecto", align: "start" , width:'20%',class: "headerTableColor"},
      ],
    }
  },
  computed: {
    getFlagExport(){
      return this.productivityReports.length > 0;
    },
    itemDialogTitle() {
      return this.editedIndex === -1
        ? this.$t("tNewDocument")
        : this.$t("tEditDocument");
    },
    pageTitle() {
      return this.$route.meta.title;
    },
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    confirmExport() {
        this.gestionAvisos(
          "question",
          this.$t("tExportIAs"),
          this.$t("lExportIAs"),
          true, true
        )
        this.$refs.modalDialog.popUpPromise()
            .then((result) => {
              if (result.isConfirmed) {
                this.exportConsulta();
              }
            });
    },
    
    esBisiesto(year){
      return (year % 4 === 0 && year % 100 !== 0) || (year % 400 === 0);
    },

    yearSplit(fecha){
      return fecha.split("-")[0];
    },

    /**********************************************************************************
     * Modificación: se añade a la exportación del Excel el campo de Línea de Negocio *
     **********************************************************************************/
    exportConsulta() {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t("lProcessingExcel");
      //establecemos el valor de las variables accediendo al valor del componente hijo
      this.fechaInicioAux = this.$refs.componenteCabecera.filterStartMonth + '-01'
      this.fechaFinAux = this.$refs.componenteCabecera.filterFinalMonth;

      let fechaFinPrevioConsulta = this.$refs.componenteCabecera.filterFinalMonth;

      let year = this.yearSplit(fechaFinPrevioConsulta);

      if (fechaFinPrevioConsulta.endsWith("-02")) {
        if(this.esBisiesto(year)){
          fechaFinPrevioConsulta += "-29";
        }else{
          fechaFinPrevioConsulta += "-28"
        }
      } else if (this.lista30.some(mes => fechaFinPrevioConsulta.endsWith(mes))) {
          fechaFinPrevioConsulta += "-30";
      } else {
           fechaFinPrevioConsulta += "-31";
      }

      console.log(fechaFinPrevioConsulta);
        
      this.employeesIdsCiaSelected = this.$refs.componenteCabecera.selectedIdsEmployees || [];
      this.projectsIdsSelected = this.$refs.componenteCabecera.selectedProyectoId || [];
      this.executionUnitsIdsSelected = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds || [];
      this.lineasNegocio = this.$refs.componenteCabecera.idLineaNegocio || [];
      this.activitiesIdsSelected = this.$refs.componenteCabecera.activitiesIdsSelected || [];

      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado;

      let consulta = {
        fechaInicio: this.fechaInicioAux,
        fechaFin: fechaFinPrevioConsulta,
        idsCiaEmpleados: this.employeesIdsCiaSelected.toString(),
        idsProyectos: this.projectsIdsSelected.toString(),
        idsUnidadesEjecucion: this.executionUnitsIdsSelected.toString(),
        lineasNegocio: this.lineasNegocio.toString(),
        conActividad: this.withActivity,
        idsTiposActividad: this.activitiesIdsSelected.toString(),
      };
      if (typeof this.selectEstado === "undefined") this.selectEstado = "";

      imputacionesActividadService.exportIAsInformeProductividad(consulta,userLogged)
        .then((response) => {
          this.dialogLoadSpinner = false;
          const url = window.URL.createObjectURL(new Blob([response.data]))
          const link = document.createElement("a")
          link.href = url;
          link.setAttribute("download","IAsInformeProductividad." + this.fechaInicioAux +"-"+ fechaFinPrevioConsulta +".xlsx")
          document.body.appendChild(link)
          link.click()
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
              false,
              false
          );
          this.dialogLoadSpinner = false;
        });
    },

    /**********************************************************************
     * Modificación: se añade el campo Línea de Negocio para mostrarlo en *
     * la tabla de la web.                                                *
     **********************************************************************/
    getProductivityReport() {
        //activamos el LoadSpinner
        this.dialogLoadSpinner = true
        this.message = this.$t('lPerformingSearch')
        //establecemos el valor de las variables accediendo al valor del componente hijo
        this.employeesIdsCiaSelected = this.$refs.componenteCabecera.selectedIdsEmployees || [];
        this.projectsIdsSelected = this.$refs.componenteCabecera.selectedProyectoId || [];
        this.executionUnitsIdsSelected = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds || [];
        this.lineasNegocio = this.$refs.componenteCabecera.idLineaNegocio || [];
        this.activitiesIdsSelected = this.$refs.componenteCabecera.activitiesIdsSelected || [];

        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado;

        let fechaFinPrevioConsulta = this.$refs.componenteCabecera.filterFinalMonth;
        let year = this.yearSplit(fechaFinPrevioConsulta);
        console.log(this.lista30)

        if (fechaFinPrevioConsulta.endsWith("-02")) {
          if(this.esBisiesto(year)){
            fechaFinPrevioConsulta += "-29";
          }else{
            fechaFinPrevioConsulta += "-28"
          }
      } else if (this.lista30.some(mes => fechaFinPrevioConsulta.endsWith(mes))) {
            fechaFinPrevioConsulta += "-30";
        } else{
            fechaFinPrevioConsulta += "-31";
        }
        console.log(fechaFinPrevioConsulta)
        

        let consulta = {
          fechaInicio: this.$refs.componenteCabecera.filterStartMonth + '-01',
          fechaFin: fechaFinPrevioConsulta,
          idsCiaEmpleados: this.employeesIdsCiaSelected.toString(),
          idsProyectos: this.projectsIdsSelected.toString(),
          idsUnidadesEjecucion: this.executionUnitsIdsSelected.toString(),
          lineasNegocio: this.lineasNegocio.toString(),
          conActividad: this.withActivity,
          idsTiposActividad: this.activitiesIdsSelected.toString(),
        };

        imputacionesActividadService.getProductivityReports(consulta,userLogged)
          .then((response) => {
            this.productivityReports = response.data
            if (response.data.length === 0) {
              this.dialogLoadSpinner = false
              this.gestionAvisos("warning", this.$t("tWarning"), this.$t("tNoDataFound"), false, false)
            }else{
              this.dialogLoadSpinner = false
            }
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            if (error.code == 'ECONNABORTED') {
              this.gestionAvisos("warning", this.$t("tWarning"), this.$t("lTimeExceeded"), false, false)          
            } else if(error.response != "undefined" && error.response.status != "undefined" && error.response.status == 504) {
              this.gestionAvisos("error", this.$t("tError504"), this.$t("lError504Gateway"), false, false)            
            } else {
              this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("lErrorAlert"), false, false)            
            }
        });
    },
    
    toggleCheckbox () {      
      this.withActivity=this.$refs.componenteCabecera.withActivity
    },
  
  },
  watch: {
    withActivity: function() {
      if (this.withActivity === false) {
        this.activitiesIdsSelected = [];
        this.colspanTotal = 6;
      } else {
        this.colspanTotal = 7;
      }
    },
  },
};
</script>

<style scoped>
.columnaTotal {
  text-align: center;
}
.noMargin {
  max-width: 100%;
}
</style>
