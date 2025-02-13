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
    <load-spinner
        :message="message"
        :dialog-load-spinner="dialogLoadSpinner">
    </load-spinner>
    <componente-cabecera ref="componenteCabecera"
                         :pageTitle="pageTitle"
                         :flagInitialMonth="true"
                         :flagFinalMonth="true"
                         :flag-expand-date-range="true"
                         :flagSelectorProject="true"
                         :flagCliente="true"
                         :flagExport="getFlagExport"
                         :viewRentRTyRC="this.$route.params.originView === 'responsableTécnico' || this.$route.params.originView === 'responsableComercial'"
                         :searchFunction="getRentabilidadProyectos"
                         :exportFunction="confirmExport"/>
    <componente-leyenda-rentabilidad v-if="showProyectosRentabilidad"/>
    <!-- TABLA PROYECTOS CON RENTABILIDAD-->
    <componente-tabla
        v-if="showProyectosRentabilidad && (filteredProjectsRentabilidad ? filteredProjectsRentabilidad.length > 0 : false)"
        :elements="filteredProjectsRentabilidad"
        :headers="headersProyectoRentabilidad"
        :flagTitleWithRent="true"
        :flagClientRent="true"
        :cardTitle="$t('tProjectsWithProfitabilityData')"
        :call-edit="editItem"/>
    <!--TABLA PROYECTOS SIN RENTABILIDAD-->
    <componente-tabla
        v-if="showProyectosSinRentabilidad && (filteredProjectsSinRentabilidad ? filteredProjectsSinRentabilidad.length > 0 : false)"
        :elements="filteredProjectsSinRentabilidad"
        :headers="headersProyectoSinRentabilidad"
        :flagTitleWithoutRent="true"
        :flagClientRent="true"
        :cardTitle="$t('tProjectsWithoutProfitabilityData')"
        :call-edit="editItem"/>
  </div>
</template>

<script>
import {consultasRentabilidadService} from "@/services/proyectos/consultasRentabilidad.service";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '@/components/ComponenteCabecera.vue';
import componenteTabla from "@/components/ComponenteTabla";
import ComponenteLeyendaRentabilidad from "../../components/Proyectos/ComponenteLeyendaRentabilidad"
import dialogAvisos from "@/components/Avisos/Dialog";
import loadSpinner from "@/components/LoadSpinner";
import ConsultaEstadoValidacionIAsVue from '../ia/ConsultaEstadoValidacionIAs.vue';

export default {
  name: 'consultaRentabilidad',
  mixins: [dateFormatting],
  components: {
    loadSpinner,
    ComponenteCabecera,
    componenteTabla,
    ComponenteLeyendaRentabilidad,
    dialogAvisos
  },
  data() {
    return {
      // Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,
      showModal: false,

      //Tabla de roles
      rolesEmpleados: [
        {label: this.$t('lRoleAdmin'), idRol: 1},
        {label: this.$t('lRoleComunicacion'), idRol: 3},
        {label: this.$t('lRoleDirector'), idRol: 4},
        {label: this.$t('lRoleJefeProyecto'), idRol: 5},
        {label: this.$t('lRoleManager'), idRol: 6},
        {label: this.$t('lRoleRespComercial'), idRol: 7},
        {label: this.$t('lRoleValidador'), idRol: 9}
      ],

      // LoadSpinner
      dialogLoadSpinner: false,
      message: '',
      // Fechas
      fechaInicio: '',
      fechaFin: '',
      // Datos seleccionados
      selectedUEId: [],
      selectedRCId: [],
      selectedRTId: [],
      selectedProyectoId: [],
      selectedClienteId: [],
      // Id empleado 
      idCiaEmpleado: null,
      // proyecto con rentabilidad
      proyectoRenta: false,
      // Filtros proyectos activos
      projectsFilterValueRentabilidad: true,
      projectsFilterValueSinRentabilidad: false,
      // Boolean para mostrar tablas
      showProyectosRentabilidad: false,
      showProyectosSinRentabilidad: false,
      // Listas de proyectos
      itemsProyectoRentabilidad: [],
      itemsProyectoSinRentabilidad: [],

      headersProyectoRentabilidad: [
        {
          text: this.$t('lCode'),
          value: 'codigo',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '8%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lName'),
          value: 'nombre',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          sortable: false,
          filterable: true,
          class: "headerTableColor"
        },
        {
          text: this.$t('lEU'),
          value: 'unidadEjecucion',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          sortable: false,
          filterable: true,
          class: "headerTableColor"
        },
        {
          text: this.$t('lBL'),
          value: 'lineaNegocio',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          sortable: false,
          filterable: true,
          class: "headerTableColor"
        },
        {
          text: this.$t('lStartDate'),
          value: 'fechaInicio',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '7%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lEndDate'),
          value: 'fechaFin',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '7%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lCodeFather'),
          value: 'codigoPadre',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '7%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lClient'),
          value: 'cliente',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          sortable: false,
          filterable: true,
          class: "headerTableColor"
        },
        {
          text: this.$t('lOfferValue'),
          value: 'valorOferta',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '9%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lCostEffectivenessMinimumTarget'),
          value: 'rentabilidadMinimaObjetivo',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '9%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lCostEffectivenessActual'),
          value: 'rentabilidadActualFinal',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '11%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lCostEffectivenessInitial'),
          value: 'rentabilidadInicial',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '7%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lCostEffectivenessDateEnd'),
          value: 'rentabilidadFechaFin',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '7%',
          class: "headerTableColor"
        },
        //{ text: this.$t('lState'), value: 'estado', align: 'left', sortable: false, filterable: true, width: '3%',class: "headerTableColor" },
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%', class: "headerTableColor"}
      ],

      headersProyectoSinRentabilidad: [
        {
          text: this.$t('lCode'),
          value: 'codigo',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '2%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lName'),
          value: 'nombre',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '8%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lEU'),
          value: 'unidadEjecucion',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '10%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lBL'),
          value: 'lineaNegocio',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '10%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lStartDate'),
          value: 'fechaInicio',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '7%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lEndDate'),
          value: 'fechaFin',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '5%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lCodeFather'),
          value: 'codigoPadre',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '7%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lClient'),
          value: 'cliente',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '7%',
          class: "headerTableColor"
        },
        //{ text: this.$t('lState'), value: 'estado', align: 'left', sortable: false, filterable: true, width: '3%',class: "headerTableColor" },
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%', class: "headerTableColor"}
      ],
    }
  },
  methods: {
    activarSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivarSpinner() {
      this.dialogLoadSpinner = false
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp() : ''
    },
    editItem(item) {
    let idProyectoEdit = item.codigo.toString()
     this.$router.push('/intranet/gestionProyectos/proyecto/' + this.$route.params.originView +'/'+ idProyectoEdit);
    },
    getRentabilidadProyectos() {
      // Activamos el LoadSpinner
      this.activarSpinner()
      this.message = this.$t('lPerformingSearch')
      this.getDatosFromCabecera()
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      consultasRentabilidadService.getRentabilidad(this.$route.params.originView, this.fechaInicio + '-01', this.fechaFin + '-31', this.idCiaEmpleado, this.selectedProyectoId, this.selectedUEId, this.selectedRTId, this.selectedRCId, this.selectedClienteId,userLogged)
          .then((response) => {
            console.log("entrando")
            console.log(response.data)
            this.itemsProyectoRentabilidad = response.data.first
            this.showProyectosRentabilidad = response.data.first.length != 0
            this.itemsProyectoSinRentabilidad = response.data.second
            this.showProyectosSinRentabilidad = response.data.second.length != 0
            if (!this.showProyectosRentabilidad && !this.showProyectosSinRentabilidad) {
              this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoDataProfitability'), false, false)
            }
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivarSpinner()
          })
    },
    confirmExport() {
      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
      if (this.fechaInicio && this.fechaFin) {
        this.gestionAvisos("question", this.$t("tExport"), this.$t("lExportGeneral"), true, true)
        this.$refs.modalDialog.popUpPromise()
            .then((result) => {
              if (result.isConfirmed) {
                this.exportConsulta()
              }
            })
      } else {
        this.exportConsulta()
      }
    },
    exportConsulta() {
      //activamos el LoadSpinner
      this.activarSpinner()
      this.message = this.$t("lSearching")
      this.getDatosFromCabecera()
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      consultasRentabilidadService.exportRentabilidadExcel(this.$route.params.originView, this.fechaInicio + '-01', this.fechaFin + '-31', this.idCiaEmpleado, this.selectedProyectoId, this.selectedUEId, this.selectedRTId, this.selectedRCId, this.selectedClienteId,userLogged)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", `Rentabilidad${this.$route.params.originView}.${this.fechaInicio}-01_${this.fechaFin}-31.xlsx`)
            document.body.appendChild(link)
            link.click()
          })
          .catch((error) => {
            this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivarSpinner()
          })
    },
    getDatosFromCabecera() {
      // Establecemos el valor de las variables accediendo al valor del componente hijo
      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
      this.selectedProyectoId = this.$refs.componenteCabecera.selectedProyectoId
      this.selectedUEId = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds
      this.selectedRCId = this.$refs.componenteCabecera.rcsSelected
      this.selectedRTId = this.$refs.componenteCabecera.rtsSelectedIds
      this.selectedClienteId = this.$refs.componenteCabecera.clientesSelectedFilter
    },
    getId() {
      this.idCiaEmpleado = JSON.parse(this.$store.getters.user).idCiaEmpleado
    },
    getRentabilidadProyecto(){
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      consultasRentabilidadService.getRentabilidadProyecto(userLogged).then((response) => {
        console.log("entrando en getRentabilidadProyecto")
            this.proyectoRenta = response.data
            console.log(response.data)
            if ((this.proyectoRenta === false) && (this.$route.params.originView === 'responsableComercial') || (this.proyectoRenta === false) && (this.$route.params.originView === 'responsableTécnico')) {
            this.gestionAvisos('warning',  this.$t('tInfoAlert'), this.$t('lNoProjectRenta'))
            }

            else{
            this.showModal = false
            this.getId()
            this.$watch(
              () => this.$route.params.originView, (toParams, previousParam) => {
                this.selectedUEId = []
                this.selectedRCId = []
                this.selectedRTId = []
                this.selectedProyectoId = []
                this.selectedClienteId = []
                this.itemsProyectoRentabilidad = []
                this.itemsProyectoSinRentabilidad = []
                this.$refs.componenteCabecera.filterStartMonth = ''
                this.$refs.componenteCabecera.filterFinalMonth = ''
                this.$refs.componenteCabecera.selectedProyectoId = []
                this.$refs.componenteCabecera.unidadesEjecucionSelectedIds = []
                this.$refs.componenteCabecera.rcsSelected = []
                this.$refs.componenteCabecera.rtsSelectedIds = []
                this.$refs.componenteCabecera.clientesSelectedFilter = []
                this.projectsFilterValueRentabilidad = true
                this.projectsFilterValueSinRentabilidad = false
                this.showProyectosRentabilidad = false
                this.showProyectosSinRentabilidad = false
              }
            )
            }
          })

    },
  },
  computed: {
    filteredProjectsRentabilidad() {
      return this.itemsProyectoRentabilidad.filter((i) => {
        return !this.projectsFilterValueRentabilidad || (i.activo == this.projectsFilterValueRentabilidad);
      })
    },
    filteredProjectsSinRentabilidad() {
      return this.itemsProyectoSinRentabilidad.filter((i) => {
        return !this.projectsFilterValueSinRentabilidad || (i.activo == this.projectsFilterValueSinRentabilidad);
      })
    },
    pageTitle() {
      switch (this.$route.params.originView) {
        case "administraciónRRHH":
          return this.$t('tConsultAdminCostEffectiveness')
        case "director":
          return this.$t('tConsultDirectorCostEffectiveness')
        case "responsableTécnico":
          return this.$t('tConsultRtCostEffectiveness')
        case "responsableComercial":
          return this.$t('tConsultRcCostEffectiveness')
        default:
          return ''
      }
    },
    getFlagExport(){//evalua si hay datos en una u otra tabla, si los hay habilita el botón exportar
      return (this.filteredProjectsRentabilidad.length>0)||(this.filteredProjectsSinRentabilidad.length>0)
    }
  },
  created() {
    this.getId()
    this.getRentabilidadProyecto()
  }
}
</script>
