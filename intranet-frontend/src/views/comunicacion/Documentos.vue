<template>
  <div>
    <dialog-avisos ref="modalDialog" :string="stringAviso" :title="titleAviso" :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon" :flag-button-cancel-or-reject="buttonAccpetOrReject" :flag-text-area="flagTextArea"
      :text-area-validation="textAreaValidation" :text-area-label="labelTextArea" :persistent="isPersistent">
    </dialog-avisos>
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner" :message="message" />
    <componente-cabecera :page-title="pageTitle" :search="search" :filter-search-function="filterSearchFunction"
      :flag-search="true" :add-function="addItem">
    </componente-cabecera>
    <componente-dialogo ref="componenteDialogo" :ancho="ancho" :cerrar="close" :dialogo="dialogEdit" :flagDocumento="true"
      :flagNombre="true" @guardarDatos="saveItemConfirm" :titulo="itemDialogTitle" :key="componentKey">
    </componente-dialogo>
    <componente-tabla v-if="documents && documents.length > 0" :elements="filteredElements" :headers="headers"
      :call-edit="editItem" :call-delete="deleteItem">
    </componente-tabla>
  </div>
</template>

<script>
import { comunicacionService } from "@/services/comunicacion/comunicacion.service.js";
import componenteTabla from "@/components/ComponenteTabla";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera";
import LoadSpinner from "../../components/LoadSpinner.vue";
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from "../../components/ComponenteDialogo.vue";

const originView = "cmDocumentos";

export default {
  name: "documents",
  mixins: [dateFormatting],
  components: {
    componenteTabla,
    ComponenteCabecera,
    ComponenteDialogo,
    LoadSpinner,
    dialogAvisos,
  },
  data() {
    return {
      componentKey: 0,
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

      nuevo: false,
      ancho: "500px",
      dialogEdit: false,
      fechaPublicacion: null,
      documents: [],
      editedIndex: -1,
      editedItem: {
        idDocumento: -1,
        nombre: "",
        idCiaUsuarioAlta: "",
      },
      defaultItem: {
        idDocumento: -1,
        nombre: "",
        idCiaUsuarioAlta: "",
        idCiaUsuarioModi: "",
      },
      headers: [
        {
          text: this.$t("lName"),
          value: "nombre",
          sortable: true,
          cellClass: "text-truncate truncate-config",
          width: 100,
          align: "left",
          class: "headerTableColor",
        },
        {
          text: this.$t("lOffice"),
          value: "oficinas.nombre",
          align: "left",
          sortable: true,
          width: 100,
          class: "headerTableColor",
        },
        {
          text: this.$t("lPublicationDate"),
          value: "fechaPublicacion",
          align: "left",
          sortable: true,
          width: 100,
          class: "headerTableColor",
        },
        {
          text: this.$t("lModificationDate"),
          value: "fechaModi",
          align: "left",
          sortable: false,
          width: 100,
          class: "headerTableColor",
        },
        {
          text: this.$t("lUrl"),
          value: "url",
          sortable: false,
          cellClass: "text-truncate truncate-config",
          width: 100,
          align: "left",
          class:
            "headerTableColor",
        },
        {
          value: "actions",
          align: "right",
          sortable: false,
          filterable: false,
          width: "5%",
          class: "headerTableColor",
        },
      ],
      search: "",
      user: "",
    };
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1
        ? this.$t("tNewDocument")
        : this.$t("tEditDocument");
    },
    pageTitle() {
      return this.$route.meta.title;
    },
    filteredElements() {
      return this.documents.filter((element) => {
        let toSearch = element.nombre ? element.nombre.normalize('NFD').replace(/[\u0300-\u036f]/g, "") : '';
        let searchTerm = this.search ? this.search.normalize('NFD').replace(/[\u0300-\u036f]/g, "") : '';
        return (this.search ? !searchTerm.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : true);
      });
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  methods: {
    forceRerender() {
      this.componentKey += 1
    },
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
      !this.buttonYesOrNo ? this.$refs.modalDialog.popUp() : "";
    },
    filterSearchFunction(search) {
      this.search = search;
    },
    getDocuments() {
      this.activarSpinner();
      this.message = this.$t("lPerformingSearch");
      let idCiaEmpleadoLogged=JSON.parse(this.$store.getters.user).idCiaEmpleado;
      comunicacionService
        .getDocuments(originView,idCiaEmpleadoLogged)
        .then((response) => {
          this.desactivarSpinner();
          this.documents = response.data;
        })
        .catch((error) => {
          this.desactivarSpinner();
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"], false, false)
          );
        });
    },
    actionSelection(editedItem) {
      this.editedItem = editedItem;
      if (this.editedItem.idDocumento === undefined) {
        this.newDocument(this.editedItem);
      } else {
        this.updateDocument(this.editedItem);
      }
    },
    addItem() {
      this.nuevo = true;
      this.editItem(this.editedItem);
      this.forceRerender();
    },
    editItem(item) {
      this.nuevo = false

      if (!this.nuevo) {
        this.editedIndex = this.documents.indexOf(item);
        this.editedItem = Object.assign({}, item);
      }
      this.nuevo = this.editedIndex === -1;
      this.$refs.componenteDialogo.editedItem = this.editedItem;
      this.$refs.componenteDialogo.editedIndex = this.editedIndex;
      this.dialogEdit = true;
    },
    deleteItem(item) {
      this.editedIndex = this.documents.indexOf(item);
      this.editedItem = Object.assign({}, item);
      this.gestionAvisos(
        "question",
        this.$t("tDeleteItem"),
        this.$t("lDeleteDocument"),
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
    newDocument() {
      for (let document of this.documents){
        if (document.nombre.trim().toUpperCase() == this.editedItem.nombre.trim().toUpperCase()){
          this.gestionAvisos("error", this.$t("tErrorAlert"), "Ya existe un documento con ese nombre");
          return;
        }
      }
      this.activarSpinner();
      this.message = this.$t("lSaving");
      this.editedItem.fechaPublicacion = new Date();
      this.editedItem.idOficina = this.user.oficina.idOficina;
      comunicacionService.newDocument(this.editedItem)
        .then(() => {
          this.getDocuments();
          this.desactivarSpinner();
          this.resetearEditedItem();
          this.gestionAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lRegisterAlert"),
            false,
            false
          );
        })
        .catch(() => {
          this.desactivarSpinner();
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        });
    },
    updateDocument() {
      for (let document of this.documents){
        if (document.idDocumento != this.editedItem.idDocumento && document.nombre.trim().toUpperCase() == this.editedItem.nombre.trim().toUpperCase()){
          this.gestionAvisos("error", this.$t("tErrorAlert"), "Ya existe un documento con ese nombre");
          delete this.editedItem.editing;
          return;
        }
      }
      delete this.editedItem.editing;
      this.message = this.$t("lSaving");
      this.activarSpinner();
      comunicacionService.updateDocument(this.editedItem)
        .then(() => {
          this.desactivarSpinner();
          this.getDocuments();
          this.resetearEditedItem();
          this.gestionAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lEditAlert"),
            false,
            false
          );
        })
        .catch(() => {
          this.desactivarSpinner();
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        });
    },
    deleteDocument() {
      this.activarSpinner();
      this.message = this.$t("lPerformingOperation");
      comunicacionService
        .deleteDocument(this.editedItem.idDocumento)
        .then(() => {
          this.desactivarSpinner();
          this.getDocuments();
          this.gestionAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lDeleteAlert"),
            false,
            false
          );
        })
        .catch(() => {
          this.desactivarSpinner();
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        });
    },
    close() {
      if (this.dialogEdit) {
        this.dialogEdit = false;
      } else {
        if (!this.nuevo) {
          this.editedIndex = -1;
          this.editedItem = Object.assign({}, {});
        }
        this.nuevo = false;
        this.dialogEdit = false;
      }
    },
    closeDelete() {
      this.resetearEditedItem();
    },
    deleteItemConfirm() {
      this.deleteDocument();
      this.closeDelete();
    },
    saveItemConfirm(editedItem) {
      this.actionSelection(editedItem);
      this.close();
    },
    resetearEditedItem() {
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign(
        {},
        this.defaultItem
      );
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1;
    },
  },
  mounted() {
    this.getDocuments();
    this.user = JSON.parse(this.$store.getters.user);
  },
};
</script>
