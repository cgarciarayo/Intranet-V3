<template>
  <div>
    <!--Spinner-->
    <load-spinner
      :dialogLoadSpinner="dialogLoadSpinner"
      :message="message"
    ></load-spinner>
    <!--Dialogo de avisos-->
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
    <div style="margin-top: 30px !important;">
      <v-card
        elevation="0"
        color="background3"
        class=" pa-4 mx-3 mb-n12 rounded-xl"
        tile
      >
        <v-tabs
          show-arrows
          hide-slider
          class="pb-5 mb-2 rounded-lg"
          background-color="background1"
          active-class="active-tab"
          centered
        >
          <v-tabs-slider></v-tabs-slider>
          <v-tab>{{ $t("tHolidaysValidationPendingRRHH") }}</v-tab>
          <v-tab>{{ $t("tHolidaysPendingValidation") }}</v-tab>
          <v-tab>{{ $t("lValidated") }}</v-tab>
          <v-tab>{{ $t("lEnjoyed") }}</v-tab>
        </v-tabs>
      </v-card>
    </div>
  </div>
</template>
<script>
import LoadSpinner from "../../components/LoadSpinner.vue";
import DialogAvisos from "@/components/Avisos/Dialog";
import { permisosService } from "@/services/permisos/permisos.service";
export default {
  name: "validacionPermisosRRHH",
  components: { LoadSpinner, DialogAvisos },
  data() {
    return {
      //Dialogos
      dialogLoadSpinner: false,
      message: null,
      //Avisos
      stringAviso: "",
      titleAviso: "",
      icon: "",
      buttonYesOrNo: false,
      labelTextArea: "",
      flagTextArea: false,
      textAreaValidation: "",
      isPersistent: false,
      buttonAccpetOrReject: false,
      requestRRHH: [],
      requestGeneral: [],
      requestPendienteJust: [],
      requestDisfrutadas: [],
    };
  },
  methods: {
    activeSpinner() {
      this.dialogLoadSpinner = true;
    },
    desactiveSpinner() {
      this.dialogLoadSpinner = false;
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;
      !this.buttonYesOrNo ? this.$refs.modalDialog.popUp() : "";
    },
    getRequestValidationRRHH() {
      this.message = this.$t("lPerformingSearch");
      this.requestRRHH = [];
      this.activeSpinner();
      permisosService
        .getRequestsValidaciones(3)
        .then((response) => {
          this.requestRRHH = response.data;
          console.log(this.requestRRHH);
        })
        .catch((error) => {
          this.gestionAvisos(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        })
        .finally(() => {
          this.desactiveSpinner();
        });
    },
    getRequestValidationGeneral() {
      this.message = this.$t("lPerformingSearch");
      this.activeSpinner();
    },
    getRequestPendienteJustificante() {
      this.message = this.$t("lPerformingSearch");
      this.activeSpinner();
      this.requestPendienteJust = [];
      permisosService
        .getRequestsValidaciones(5)
        .then((response) => {
          this.requestPendienteJust = response.data;
          console.log(this.requestPendienteJust);
        })
        .catch((error) => {
          this.gestionAvisos(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        })
        .finally(() => {
          this.desactiveSpinner();
        });
    },
    getRequestDisfrutadas() {
      this.message = this.$t("lPerformingSearch");
      this.activeSpinner();
      this.requestDisfrutadas = [];
      permisosService
        .getRequestsValidaciones(6)
        .then((response) => {
          this.requestDisfrutadas = response.data;
          console.log(this.requestDisfrutadas);
        })
        .catch((error) => {
          this.gestionAvisos(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        })
        .finally(() => {
          this.desactiveSpinner();
        });
    },
  },
  created() {
    this.getRequestValidationRRHH();
    this.getRequestPendienteJustificante();
    this.getRequestDisfrutadas();
  },
};
</script>
