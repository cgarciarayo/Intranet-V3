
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
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner"
                  :message="message"
    />
    <componente-cabecera  :page-title="pageTitle" 
                          :search="search" 
                          :filter-search-function="filterSearchFunction"
                          :add-function="addItem"
                          :flag-search="true">
    </componente-cabecera>
    <formulario-alarmas ref="formularioAlarmas"
                        @openCloseDialog="openCloseDialog"
                        :dialog="dialog" 
                        :plantilla-event="plantillaEvent" 
                        :plantilla-periodic="plantillaPeriodic"
                        :edit-alarm="editAlarm">
    </formulario-alarmas>

    <componente-tabla :elements="filteredElements"
                      :headers="headers" 
                      :call-edit="editItem"
                      :viewAlarm="true"
                      :call-delete="deleteItem"></componente-tabla>
  </div>
</template>

<script>
import "quill/dist/quill.core.css";
import "quill/dist/quill.snow.css";
import "quill/dist/quill.bubble.css";
import { alarmaService } from "@/services/mantenimiento/alarma.service.js";
import formularioAlarmas from "@/components/Formularios/FormularioAlarmas";
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
import componenteTabla from "@/components/ComponenteTabla";
import ComponenteCabecera from "@/components/ComponenteCabecera"

export default {
  components:{
    formularioAlarmas,
    componenteTabla,
    ComponenteCabecera,
    LoadSpinner,
    dialogAvisos
  },
  data() {

    return {
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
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

      filterActive: true,
      dialog: false,
      dialogEventEdit: false,
      dialogPeriodicEdit: false,
      // Templates of the 4 forms
      plantillaPeriodic: "",
      plantillaPeriodicEdit: "",
      plantillaEvent: "",
      plantillaEventEdit: "",
      elements: [],
      search: "",
      editedIndex: -1,
      editedAlarm: {
        idAlarma: -1,
        nombre: "",
        consulta: "",
        descripcion: "",
        tipoNotificacion: "",
        periodicidad: null,
        idCiaUsuarioAlta: 0,
        fechaAlta: "",
        idCiaUsuarioModi: 0,
        fechaModi: "",
        idCiaUsuarioBaja: 0,
        fechaBaja: null,
        fechaInicio: "",
        tiempoInicio: "",
        columnasEmail: null,
        asunto: "",
        plantilla: "",
        estado: false,
        tipoAlarma: true, //True es periodica, false es evento
      },
      headers: [
        {text: this.$t("lName"), value: "nombre",cellClass: 'text-truncate truncate-config', align: 'left',class: "headerTableColor"},
        {text: this.$t("lAlarmType"), value: "tipoAlarma",  align: 'left',class: "headerTableColor"},
        {text: this.$t("lPeriodicity"), value: "periodicidad",  align: "left",class: "headerTableColor"},
        {text: this.$t("lNotificationType"), value: "tipoNotificacion", align: 'left',class: "headerTableColor"},
        {text: this.$t("lState"), value: "estado", align: 'left', sortable: false,class: "headerTableColor"},
        { value: "actions", align: 'right', sortable: false, filterable: false,class: "headerTableColor"},
      ],
      // alarmSend:{}
      editAlarm: false,
    }
  },
  methods: {
    activarSpinner(){
      this.dialogLoadSpinner = true
    },
    desactivarSpinner(){
      this.dialogLoadSpinner = false
    },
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
    filterSearchFunction(search) {
      this.search = search
    },
    addItem () {
      this.openCloseDialog()
    },
    openCloseDialog(){
      if(this.dialog === true){
        // this.alarmSend = {}
        this.$refs.formularioAlarmas.editedAlarm = {}
        this.$refs.formularioAlarmas.editedIndex = -1
        this.editAlarm = false
        }
      this.dialog =!this.dialog
      this.getAlarms(this.filterActive)
    },
    /**
     * Edita un registro de la tabla
     * @param item item de la tabla
     */
    editItem(item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedAlarm = Object.assign({}, item)

      if (this.editedAlarm.tipoAlarma) {
        this.plantillaPeriodicEdit = item.plantilla
        this.dialogPeriodicEdit = true
        }
      else {
        this.plantillaEventEdit = item.plantilla
        this.dialogEventEdit = true
      }
      this.editAlarm = true
      this.$refs.formularioAlarmas.editedAlarm = this.editedAlarm
      this.$refs.formularioAlarmas.editedIndex = this.editedIndex
      this.$refs.formularioAlarmas.fechaInicio = this.editedAlarm.fechaInicio
      this.$refs.formularioAlarmas.tiempoInicio = this.editedAlarm.tiempoInicio
      this.openCloseDialog()
    },
    /**
     * Elimina un registro de la tabla y muestra un mensaje de error o de confirmacion de la eliminacion
     * @param item item que se pretende eliminar
     */
    deleteItem(item) {

      this.editedIndex = this.elements.indexOf(item)
      this.editedAlarm = Object.assign({}, item)

      this.gestionAvisos(
        "question",
        this.$t("tDeactivateItem"),
        this.$t("lDeactivateItem"),
        true,
          true
      )
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.deleteItemConfirm()
            } else if (result.isDismissed) {
              this.closeDelete()
            }
          });
    },

    /**
     * Cierra el dialogo de eliminar un registro, y resetea las validaciones
     */
    closeDelete() {
      this.editedAlarm = {}
      this.editedIndex = -1
      this.desactivarSpinner()
      //this.clearValidations()
    },
    /**
     * LLama al metodo de eliminar un registro y cierra ese dialogo
     */
    deleteItemConfirm() {
      this.message = this.$t('lDeleting')
      this.activarSpinner()
      this.deleteAlarm()
      this.closeDelete()
    },
    /**
     * Metodo que cerrara todos
     */
    closeDialogs() {
      this.dialog = false
      this.dialogPeriodicEdit = false;
      this.dialogEventEdit = false;
    },
    /**
     * Llama  al servicio de recoger todos los tipos de proyecto pasandole el filtro correspondiente
     * @param filterActive determina si entran todos los tipos de proyecto o no
     */
    getAlarms(filterActive) {
      //activamos el LoadSpinner
      this.activarSpinner()
      this.message = this.$t('lPerformingSearch')

      alarmaService
        .retrieveAlarmas(filterActive)
        .then((response) => {
          this.elements = response.data
          this.elements.forEach(el => {
            el.tooltip=el.descripcion
          });
          this.shortenDateStringAndHours()
          this.desactivarSpinner()
        })
        .catch((error) => {
          this.desactivarSpinner()
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"], false, false)
          );
        });
    },

    /**
     * Metodo que llama al servicio de eliminar los tipos de proyecto, mostrando un mensaje si ha ido bien o mal
     */
    deleteAlarm() {

      alarmaService
        .deleteAlarma(this.editedAlarm.idAlarma)
        .then(() => {
          this.getAlarms(this.filterActive)
          this.desactivarSpinner()
          this.gestionAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lDeactivateAlert"),
              false,
              false
          );
        })
        .catch((error) => {
          this.desactivarSpinner()
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"],
            false,
            false)
          );
        });
    },
    /**
     * Metodo que si se actualiza el check del filtro se vuelve a llamar al metodo
     */
    toggleFilterCheckbox() {
      this.getAlarms(this.filterActive)
    },
    shortenDateStringAndHours(){
      for(let element of this.elements){
        let horasAux = ''
        let minutosAux = ''

        horasAux = Number.parseInt(element.fechaInicio.slice(11,13))
        minutosAux = Number.parseInt(element.fechaInicio.slice(14,16))
        element.tiempoInicio = (horasAux < 10 ? "0" + (horasAux+1) : (horasAux+1)) + ":" + (minutosAux < 10 ? "0" + minutosAux : minutosAux)
        element.fechaInicio = element.fechaInicio ? element.fechaInicio.split('T')[0] : null
      }
    },
    saveAlarmEmit(){
      this.getAlarms(this.filterActive)
    }
  },
  computed: {
    itemDialogTitle() {
      return this.editedAlarm.tipoAlarma
        ? this.$t("tEditPeriodicAlarm")
        : this.$t("tEditEventAlarm")
    },
    pageTitle() {
      return this.$route.meta.title;
    },
    filteredElements(){
      return this.elements.filter((element) => {
          let toSearch = element.nombre

          return (this.search ? !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : ' ')

        })
    }
  },
  mounted() {
    this.getAlarms(this.filterActive)
  },
};
</script>
<style>
.switch-estado {
  position: relative;
  top: 10px;
}
@media only screen and (min-width: 580px) and (max-width: 1527px) {
  .switch-estado {
    display: none;
  }
}
</style>
