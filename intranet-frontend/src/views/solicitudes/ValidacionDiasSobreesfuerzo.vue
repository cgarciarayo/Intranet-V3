<template>
  <div>
    <dialog-avisos
      ref="modalDialog"
      :string="stringAviso"
      :title="titleAviso"
      :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon"
      :flag-button-cancel-or-reject="buttonAccpetOrReject"
      :flag-text-area-with-length="flagTextAreaWithLength"
      :text-area-validation="textAreaValidation"
      :text-area-label="labelTextArea"
      :persistent="isPersistent"
    >
    </dialog-avisos>
    <load-spinner
      :dialogLoadSpinner="dialogLoadSpinner"
      :message="messageLoadSpinner"
    />
    <componente-cabecera
      ref="componenteCabecera"
      :pageTitle="pageTitle"
      :search="search"
      :filter-search-function="filterSearchFunction"
      :flag-validacion-dias-sobreesfuerzo="true"
    />

    <div style="margin-top: 30px !important;">
      <v-card
        elevation="0"
        color="background3"
        class=" pa-4 mx-3 mb-n12 rounded-xl"
        tile
      >
        <v-tabs
          v-model="tab"
          show-arrows
          hide-slider
          class="pb-5 mb-2 rounded-lg"
          background-color="background1"
          active-class="active-tab"
          centered
        >
          <v-tabs-slider></v-tabs-slider>
          <v-tab>{{ $t("lOverexertionPendingValidation") }}</v-tab>
          <v-tab>{{ $t("lOverexertionValidated") }}</v-tab>
        </v-tabs>
      </v-card>
      <v-tabs-items v-model="tab" class="transparent">
        
        <!-------  Tabla de pendientes de validar ------------>
        <v-tab-item class="mb-3">
          <componente-tabla
            ref="tablaPendientes"
            :elements="filteredElements"
            :headers="headers"
            :flag-validacion-vacaciones-manager="true"
            :flag-validacion-sobreesfuerzo="true"
            :call-accept="confirmarValidacion"
            :call-reject="confirmarRechazo">
          </componente-tabla>
        </v-tab-item>

        <!------ Tabla de vacaciones validadas --------->
        <v-tab-item class="mb-3">
          <componente-tabla
          ref="tablaValidadas"
            :elements="filteredElementsValidada"
            :headers="headersValidada"
            :flag-sobreesfuerzo-validadas="true"
            :call-accept="confirmarValidacion"
            :call-reject="confirmarRechazo">
          </componente-tabla>
        </v-tab-item>
      </v-tabs-items>
    </div>
  </div>
</template>

<script>
import { solicitudesService } from "@/services/solicitudes/solicitudes.service";
import componenteTabla from "@/components/ComponenteTabla";
import LoadSpinner from "../../components/LoadSpinner.vue";
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteCabecera from "@/components/ComponenteCabecera";

/* Constantes comunes */
const ESTADO_PENDIENTE = "Pendiente";
const ESTADO_RECHAZADA = "Rechazada";
const ESTADO_VALIDADA = "Validada";
const ESTADO_CANCELADA = "Cancelada";

export default {
  components: {
    componenteTabla,
    LoadSpinner,
    dialogAvisos,
    ComponenteCabecera,
  },
  data() {
    return {
      validacion: [],
      estadoValidadas: [],
      vistaSolicitudes: false,
      search: "",
      tab: null,
      //LoadSpinner
      dialogLoadSpinner: false,
      messageLoadSpinner: "",
      //Avisos
      stringAviso: "",
      titleAviso: "",
      icon: "",
      buttonYesOrNo: false,
      labelTextArea: "",
      flagTextArea: false,
      flagTextAreaWithLength: false,
      textAreaValidation: "",
      isPersistent: false,
      buttonAccpetOrReject: false,

      headers: [
        {
          text: this.$t("lCode"),
          value: "idCiaEmpleado",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("lEmployee"),
          value: "empleado",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("hApplicant"),
          value: "emSolicitor",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("lDaysNumber"),
          value: "numeroDias",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("lProject"),
          value: "idProyecto",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("hJustification"),
          value: "justificacion",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("lState"),
          value: "estadoSolicitud.estado",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("lDateRequest"),
          value: "fechaAlta",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("tValidate"),
          value: "validarSobreesfuerzo",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
      ],

      headersValidada: [
        {
          text: this.$t("lCode"),
          value: "idCiaEmpleado",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("lEmployee"),
          value: "empleado.nombreCompleto",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("hApplicant"),
          value: "emSolicitor",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("lDaysNumber"),
          value: "numeroDias",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("lProject"),
          value: "idProyecto",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("hJustification"),
          value: "justificacion",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("lDateRequest"),
          value: "fechaAlta",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("lState"),
          value: "estadoSolicitud.estado",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
        {
          text: this.$t("tReject"),
          value: "estadoValidada",
          align: "left",
          sortable: true,
          class: "headerTableColor",
        },
      ],

      estadosSolicitudes: {
        pendiente: {
          id: 1,
          estado: ESTADO_PENDIENTE,
          color: "#AED6F1",
        },
        validada: {
          id: 2,
          estado: ESTADO_VALIDADA,
          color: "#7DCEA0",
        },
        rechazada: {
          id: 3,
          estado: ESTADO_RECHAZADA,
          color: "#F5B7B1",
        },
        cancelada: {
          id: 4,
          estado: ESTADO_CANCELADA,
          color: "#C44437",
        },
      },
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
    activarSpinner() {
      this.dialogLoadSpinner = true;
    },
    desactivarSpinner() {
      this.dialogLoadSpinner = false;
    },

    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;
      this.flagTextArea = false;
      this.flagTextAreaWithLength = false;
      this.buttonAccpetOrReject = false;
      !this.buttonYesOrNo ? this.$refs.modalDialog.popUp() : "";
    },
    confirmaOperacionConTextArea(
      icon,
      title,
      message,
      label,
      textAreaValidation,
      textArea,
      persistent,
      buttonAcceptOrReject
    ) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.labelTextArea = label;
      this.flagTextAreaWithLength = textArea;
      this.flagValidationLength = true;
      this.textAreaValidation = textAreaValidation;
      this.isPersistent = persistent;
      this.buttonAccpetOrReject = buttonAcceptOrReject;
      this.buttonYesOrNo = false;
    },
    filterSearchFunction(search) {
      this.search = search;
    },
    //Obtener la lista de solicitudes sobreesfuerzo en estado validadas
    getSolicitudSobreesfuerzoEstadoValidacion() {
      this.activarSpinner();
      this.messageLoadSpinner = this.$t("lPerformingSearch");
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      solicitudesService
          .retrieveSolicitudSobreesfuerzoEstadoValidadas(userLogged)
          .then((response) => {
              this.estadoValidadas = response.data
                  .map((solicitud) => {
                      solicitud.empleado.nombreCompleto = `${solicitud.empleado.nombre} ${solicitud.empleado.primerApellido} ${solicitud.empleado.segundoApellido}`;
                      return solicitud;
                  })
                  // Ordenar la respuesta por fechaAlta de forma descendente
                  .sort((a, b) => new Date(b.fechaAlta) - new Date(a.fechaAlta));
          })
          .catch((error) => {
              this.gestionAvisos(
                  "error",
                  this.$t("tErrorAlert"),
                  this.$t("e" + error.response.headers["errorKey"]),
                  false,
                  false
              );
          })
          .finally(() => {
              this.desactivarSpinner();
          });
    },
    fetchSolicitudesSobreesfuerzoValidacion(montado = false) {
      // Activamos el LoadSpinner
      this.activarSpinner();
      this.messageLoadSpinner = this.$t("lPerformingSearch");
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      solicitudesService
          .retrieveSolicitudesSobreesfuerzoValidacion(userLogged)
          .then((response) => {
              // Ordenar la respuesta por fechaAlta de forma descendente
              this.validacion = response.data.sort((a, b) => new Date(b.fechaAlta) - new Date(a.fechaAlta));
              
              if (this.validacion.length === 0) {
                  this.desactivarSpinner();
                  if (montado) {
                      this.gestionAvisos(
                          "warning",
                          this.$t("tInfoAlert"),
                          this.$t("lNoSobreesfuerzoValidation"),
                          false,
                          false
                      );
                  }
                  this.vistaSolicitudes = false;
              } else {
                  this.vistaSolicitudes = true;
              }
          })
          .catch((error) => {
              this.gestionAvisos(
                  "error",
                  this.$t("tErrorAlert"),
                  this.$t("e" + error.response.headers["errorKey"]),
                  false,
                  false
              );
          })
          .finally(() => {
              this.desactivarSpinner();
          });
    },
    fetchValidarSolicitudSobreesfuerzo(solicitud, idEstado, motivoRechazo) {
      this.activarSpinner();
      this.buttonYesOrNo = false;
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      solicitudesService
        .validarSolicitudSobreesfuerzo(solicitud, idEstado, motivoRechazo, userLogged)
        .then(() => {
          this.desactivarSpinner();
          if (idEstado === 2) {
            this.gestionAvisos(
              "success",
              this.$t("tOkAlert"),
              this.$t("lValidationAlert"),
              false,
              false
            );
          } else {
            this.gestionAvisos(
              "success",
              this.$t("tOkAlert"),
              this.$t("lRejectAlert"),
              false,
              false
            );
          }
          //Actualiza la lista de solicitudes pendientes y validadas
          this.fetchSolicitudesSobreesfuerzoValidacion();
          this.getSolicitudSobreesfuerzoEstadoValidacion()
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
            );
          //Actualiza la lista de solicitudes pendientes y validadas
          this.fetchSolicitudesSobreesfuerzoValidacion();
          this.getSolicitudSobreesfuerzoEstadoValidacion()
        });
    },

    confirmarValidacion(solicitud) {
      this.gestionAvisos(
        "question",
        this.$t("tOverexertionDaysValidation"),
        this.$t("lOverexertionValidationAccept"),
        true,
        true
      );
      this.$refs.modalDialog.popUpPromise().then((result) => {
        if (result.isConfirmed) {
          this.messageLoadSpinner = this.$t("lPerformingOperation");
          this.activarSpinner();
          this.fetchValidarSolicitudSobreesfuerzo(solicitud, 2);
        }
      });
    },

    confirmarRechazo(solicitud) {
      this.confirmaOperacionConTextArea(
        "question",
        this.$t("tOverexertionReject"),
        this.$t("lOverexertionValidationReject"),
        this.$t("lVacationRefuseTextAreaMessage"),
        this.$t("lVacationRefuseTextAreaMessageCanNotBeEmptyOrMaxLength"),
        true,
        true,
        true
      );
      this.$refs.modalDialog.popUpPromise().then((result) => {
        if (result.isConfirmed) {
          this.fetchValidarSolicitudSobreesfuerzo(solicitud, 3, result.value);
        }
      });
    },
  },

  computed: {
    pageTitle: function() {
      return this.$route.meta.title;
    },
    message: function() {
      return this.$t("lFilter");
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },

    filteredElements() {
      return this.validacion.filter((element) => {
        let toSearch =
          element.empleado.nombre +
          element.empleado.primerApellido +
          element.empleado.segundoApellido;

        return this.search
          ? !this.search
              .toLowerCase()
              .split(" ")
              .some((p) => !toSearch.toLowerCase().includes(p))
          : " ";
      });
    },
    filteredElementsValidada() {
      return this.estadoValidadas.filter((element) => {
        let toSearch =
          element.empleado.nombre +
          element.empleado.primerApellido +
          element.empleado.segundoApellido;

        return this.search
          ? !this.search
              .toLowerCase()
              .split(" ")
              .some((p) => !toSearch.toLowerCase().includes(p))
          : " ";
      });
    },

  },

  watch:{
//utilizar $nextTick para asegurar que la vista se ha actualizado antes de intentar acceder a los refs
  tab() {
    this.search = ''
    this.$nextTick(() => {
      if (this.tab == 0 && this.$refs.tablaPendientes) {
        this.fetchSolicitudesSobreesfuerzoValidacion()
        this.$refs.tablaPendientes.page = 1
        this.$refs.tablaPendientes.itemsPerPage = 10
      }else if(this.tab == 1 && this.$refs.tablaValidadas){
        this.getSolicitudSobreesfuerzoEstadoValidacion()
        this.$refs.tablaValidadas.page = 1
        this.$refs.tablaValidadas.itemsPerPage = 10
      }
    }
  )},
},

mounted() {
    this.fetchSolicitudesSobreesfuerzoValidacion(true);
    this.getSolicitudSobreesfuerzoEstadoValidacion()
  },
};
</script>
