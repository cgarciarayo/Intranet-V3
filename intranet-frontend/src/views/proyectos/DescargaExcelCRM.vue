<template>
  <div data-test="descarga-excel-crm-page">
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
    />
    <componente-cabecera
      ref="componenteCabecera"
      :pageTitle="pageTitle"
      :flagExport="true"
      :exportFunction="generarInforme"
    />
  </div>
</template>


<script>

import ComponenteCabecera from "@/components/ComponenteCabecera";
import LoadSpinner from "@/components/LoadSpinner.vue";
import dialogAvisos from "@/components/Avisos/Dialog";
import { proyectoService } from "@/services/proyectos/proyecto.service";

export default {
  name: "DescargaExcelCRM",
  components: {
    ComponenteCabecera,
    LoadSpinner,
    dialogAvisos,
  },
  data() {
    return {
      // Avisos
      stringAviso: "",
      titleAviso: "",
      icon: "",
      buttonYesOrNo: false,
      labelTextArea: "",
      flagTextArea: false,
      textAreaValidation: "",
      isPersistent: false,
      buttonAccpetOrReject: false,
      // Spinner
      dialogLoadSpinner: false,
      message: "",
    };
  },
  computed: {
    pageTitle() {
      return this.$t("menu.others.administrationRrhh.consults.downloadExcelCRM");
    },
  },
  methods: {
    generarInforme() {
      this.dialogLoadSpinner = true;
      this.message = this.$t("lProcessingExcel");
      // const filtros = this.$refs.componenteCabecera.getFiltros();
      proyectoService.exportEconomicReport()
        .then((response) => {
          const url = window.URL.createObjectURL(new Blob([response.data]));
          const link = document.createElement('a');
          
          const fecha = new Date();
          const yyyy = fecha.getFullYear();
          const mm = String(fecha.getMonth() + 1).padStart(2, '0');
          const dd = String(fecha.getDate()).padStart(2, '0');
          const fechaStr = `${yyyy}-${mm}-${dd}`;
          
          link.href = url;
          link.setAttribute('download', `InformeEconomico_${fechaStr}.xlsx`);
          document.body.appendChild(link);
          link.click();
          document.body.removeChild(link);

          this.dialogLoadSpinner = false;
          this.gestionAvisos(
            "success",
            this.$t("tDownloadCRM"),
            this.$t("lExportSuccess"),
            false,
            false
          );
        })
        .catch((error) => {
          this.dialogLoadSpinner = false;
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + (error.response?.headers["errorkey"] || '500')),
            false,
            false
          );
        });
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;
      this.flagTextArea = false;
      if (!this.buttonYesOrNo) {
        this.$refs.modalDialog.popUp();
      }
    },
  },
};
</script>

