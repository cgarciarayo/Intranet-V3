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
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner" :message="message" />
    <componente-cabecera
      ref="componenteCabecera"
      :page-title="pageTitle"
      :search="search"
      :flag-search="true"
      :filter-search-function="filterSearchFunction"
      :flag-filter-active="true"
      :filter-active-function="getAllTipoCliente"
      :add-function="addItem"
    >
    </componente-cabecera>
    <componente-dialogo
      ref="componenteDialogo"
      :ancho="ancho"
      :cerrar="close"
      :dialogo="dialogSave"
      :itemPorDefecto="defaultTypeClient"
      @guardarDatos="saveItemConfirm"
      :titulo="itemDialogTitle"
      :flagNombre="nameValidation"
    >
    </componente-dialogo>
    <componente-tabla
      :elements="filteredElements"
      :headers="headers"
      :call-edit="editItem"
      :call-delete="deleteItem"
      :call-active-item="activateItem"
    ></componente-tabla>
  </div>
</template>

<script>
import { tipoclientesService } from "@/services/mantenimiento/tipoClientes.service";
import componenteTabla from "@/components/ComponenteTabla";
import ComponenteCabecera from "@/components/ComponenteCabecera";
import LoadSpinner from "../../components/LoadSpinner.vue";
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from "@/components/ComponenteDialogo.vue";

export default {
  components: {
    componenteTabla,
    ComponenteCabecera,
    ComponenteDialogo,
    LoadSpinner,
    dialogAvisos,
  },
  data() {
    return {
      //Validación
      nameValidation: false,
      //LoadSpinner
      dialogLoadSpinner: false,
      message: "",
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

      nombreValidation:false,
      filtroActivo: true,
      nuevo: false,
      elements: [],
      dialogSave: false,
      search: "",
      ancho: "500px",
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [
          5,
          10,
          20,
          { text: this.$t("lAll"), value: "-1" },
        ],
      },
      editedIndex: -1,
      editedItem: {
        idTipoCliente: -1,
        nombre: "",
        idCiaUsuarioAlta: "",
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCiaUsuarioModi: "",
      },
      headers: [
        {
          text: this.$t("lName"),
          value: "nombre",
          cellClass: "text-truncate truncate-config",
          align: "left",
          width: 100,
          filterable: true,
          class: "headerTableColor",
        },
        {
          value: "actions",
          align: "right",
          filterable: false,
          width: "5%",
          class: "headerTableColor",
        },
      ],
      defaultTypeClient: {
        idTipoCliente: -1,
        nombre: "",
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCiaUsuarioAlta: -1,
        idCiaUsuarioModi: -1,
      },
    };
  },
  methods: {
    activaSpinner() {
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
      !this.buttonYesOrNo ? this.$refs.modalDialog.popUp() : "";
    },
    filterSearchFunction(search) {
      this.search = search;
    },
    addItem() {
      this.nameValidation = true;
      this.nuevo = true;
      this.editItem(this.editedItem);
    },
    editItem(item) {
      this.nombreValidation=true
      this.nuevo = false
      if (!this.nuevo) {
        this.editedIndex = this.elements.indexOf(item);
        this.editedItem = Object.assign({}, item);
      }
      this.nuevo = this.editedIndex === -1;
      this.$refs.componenteDialogo.editedItem = this.editedItem;
      this.$refs.componenteDialogo.editedIndex = this.editedIndex;
      this.dialogSave = true;
    },
    deleteItem(item) {
      this.editedIndex = this.elements.indexOf(item);
      this.editedItem = Object.assign({}, item);
      this.gestionAvisos(
        "question",
        this.$t("tDeactivateItem"),
        this.$t("lDeactivateItem"),
        true,
        true
      );
      this.$refs.modalDialog.popUpPromise().then((result) => {
        if (result.isConfirmed) {
          this.deleteItemConfirm();
        } else if (result.isDismissed) {
          this.closeDelete();
        }
      });
    },
    activateItem(item) {
      this.gestionAvisos(
        "question",
        this.$t("tActivateItem"),
        this.$t("lActivateItem"),
        true,
        true
      );
      this.$refs.modalDialog.popUpPromise().then((result) => {
        if (result.isConfirmed) {
          this.activateTipoCliente(item);
        } else if (result.isDenied) {
          this.isPersistent = false;
        }
      });
    },
    close() {
      if (this.dialogSave) {
        this.dialogSave = false; // Cierra el diálogo de guardado sin restablecer los valores
      } else {
        if (!this.nuevo) {
          this.editedIndex = -1;
          this.editedItem = Object.assign({}, {});
        }
        this.nuevo = false;
        this.dialogSave = false;
      }
    },
    closeDelete() {
      this.resetearEditedItem();
    },
    deleteItemConfirm() {
      this.deleteTipocliente();
      this.closeDelete();
    },
    saveItemConfirm(editedItem) {
      this.addTipoCliente(editedItem);
      this.close();
    },
    getAllTipoCliente() {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true;
      this.message = this.$t("lPerformingSearch");
      this.filtroActivo = this.$refs.componenteCabecera.filterActive;
      tipoclientesService
        .getAllTipoCliente(this.filtroActivo)
        .then((response) => {
          this.elements = response.data;
          this.dialogLoadSpinner = false;
        })
        .catch((error) => {
          this.dialogLoadSpinner = false;
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        });
    },
    deleteTipocliente() {
      this.activaSpinner();
      this.message = this.$t("lDeleting");
      tipoclientesService
        .bajaTipoCliente(this.editedItem.idTipoCliente)
        .then(() => {
          this.getAllTipoCliente();
          this.gestionAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lDeactivateAlert")
          );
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
    activateTipoCliente(item) {
      this.message = this.$t("lActivatingItem");
      this.activaSpinner();
      tipoclientesService
        .activateTipoCliente(item)
        .then(() => {
          this.getAllTipoCliente();
          this.gestionAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lActivateAlert"),
            false,
            false
          );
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
    addTipoCliente(editedItem) {
      this.nameValidation = false;
      this.editedItem = editedItem;
      this.activaSpinner();
      this.message = this.$t("lOnlySaving");
      this.nombreValidation=false
      if (this.editedIndex === -1) {
        tipoclientesService
          .createTipoCliente(this.editedItem)
          .then(() => {
            this.getAllTipoCliente();
            this.resetearEditedItem();
            this.gestionAvisos(
              "success",
              this.$t("tOkAlert"),
              this.$t("lRegisterAlert"),
              false,
              false
            );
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
      } else {
        this.activaSpinner();
        this.message = this.$t("lOnlySaving");
        tipoclientesService
          .updateTipoCliente(this.editedItem)
          .then(() => {
            this.getAllTipoCliente();
            this.resetearEditedItem();
            this.gestionAvisos(
              "success",
              this.$t("tOkAlert"),
              this.$t("lEditAlert"),
              false,
              false
            );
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
      }
    },
    resetearEditedItem() {
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign(
        {},
        this.defaultPosition
      );
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1;
    },
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1
        ? this.$t("tNewTypeClient")
        : this.$t("tEditTypeClient");
    },
    pageTitle() {
      return this.$route.meta.title;
    },
    filteredElements() {
      return this.elements.filter((element) => {
        let toSearch = element.nombre;
        return this.search
          ? !this.search
              .toLowerCase()
              .split(" ")
              .some((p) => !toSearch.toLowerCase().includes(p))
          : " ";
      });
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  mounted() {
    this.getAllTipoCliente();
  },
};
</script>

<style>
tbody tr:nth-of-type(odd) {
  background-color: rgba(0, 0, 0, 0.03) !important;
}

.v-data-table > .v-data-table__wrapper > table > thead > tr > th {
  font-size: 18px !important;
}

:focus {
  outline: none;
}
</style>
