
<template>
  <div>
    <v-card elevation="0" color="background3" class="rounded-xl pa-5 mb-10">
      <v-row class=" px-5">
          <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
      </v-row>
      <v-row class="px-5">
          <v-text-field v-model="search" outlined
                        class="text-field-class" 
                        append-icon="mdi-magnify"
                        :label="$t('lFilter')"
                        single-line
                        hide-details>
          </v-text-field>
      </v-row>
      <v-row class="px-5">
          <v-checkbox 
          v-model="filterActive" 
          class="ml-3 mb-5" 
          hide-details
          :label="$t('lSeeActive')" 
          @change="toggleFilterCheckbox">
          </v-checkbox>
      </v-row>
      <v-row class="px-5">
          <v-btn right color="primary" @click="openCloseDialog()">{{ $t('bAdd') }}</v-btn>
      </v-row>
    </v-card>
    <formulario-alarmas @openCloseDialog="openCloseDialog" :dialog="dialog" :edited-index="editedIndex"
                        :plantilla-event="plantillaEvent" :plantilla-periodic="plantillaPeriodic" :edited-alarm="alarmSend"
                        :dialog-event-edit="dialogEventEdit" :dialog-periodic-edit="dialogPeriodicEdit"></formulario-alarmas>
    <componente-tabla :elements="elements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem" :search="search" v-if="elements.length != 0"></componente-tabla>
  </div>
</template>

<script>
import "quill/dist/quill.core.css";
import "quill/dist/quill.snow.css";
import "quill/dist/quill.bubble.css";
import { alarmaService } from "@/services/mantenimiento/alarma.service.js";
import formularioAlarmas from "@/components/Formularios/FormularioAlarmas";
import {
  gestionarAvisos,
  gestionarErrores,
  mostrarSolicitudConfirmarOperacion,
} from "@/mixins/gestionAvisos";
import componenteTabla from "@/components/ComponenteTabla";

export default {
  components:{
    formularioAlarmas,
    componenteTabla
  },
  data() {

    return {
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
        {text: this.$t("lName"), value: "nombre", align: "start"},
        {text: this.$t("lDescription"), value: "descripcion" , width: "15%"},
        {text: this.$t("lAlarmType"), value: "tipoAlarma"},
        {text: this.$t("lPeriodicity"), value: "periodicidad", width: "12%", align: "center"},
        {text: this.$t("lNotificationType"), value: "tipoNotificacion", width: "12%"},
        {text: this.$t("lState"), value: "estado", align: "center", width: "15%", sortable: false,},
        {text: this.$t("lActions"), value: "actions", align: "right", sortable: false, filterable: false},
      ],
      alarmSend:{}
    }
  },
  methods: {
    openCloseDialog(){
      if(this.dialog === true){
        this.alarmSend= {}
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
      let fechaAuxiliar = new Date(Date.parse(item.fechaInicio))
      this.editedAlarm.fechaInicio = fechaAuxiliar.getDate() + "-" + (fechaAuxiliar.getMonth() + 1) + "-" + fechaAuxiliar.getFullYear()
      this.editedAlarm.tiempoInicio = fechaAuxiliar.getHours() + ":" + fechaAuxiliar.getMinutes()
      if (this.editedAlarm.tipoAlarma) {
        this.plantillaPeriodicEdit = item.plantilla
        this.dialogPeriodicEdit = true}
      else {
        this.plantillaEventEdit = item.plantilla
        this.dialogEventEdit = true
      }
      this.alarmSend=this.editedAlarm
      this.openCloseDialog();
    },
    /**
     * Elimina un registro de la tabla y muestra un mensaje de error o de confirmacion de la eliminacion
     * @param item item que se pretende eliminar
     */
    deleteItem(item) {
      this.editedIndex = this.elements.indexOf(item);
      this.editedAlarm = Object.assign({}, item);
      mostrarSolicitudConfirmarOperacion(
        "question",
        this.$t("tDeactivateItem"),
        this.$t("lDeactivateItem"),
        this.$t("bCancel").toUpperCase(),
        this.$t("bDeactivate").toUpperCase()
      ).then((result) => {
        if (result.isConfirmed) {
          this.deleteItemConfirm();
        } else if (result.isDismissed) {
          this.closeDelete();
        }
      });
    },
    /**
     * Metodo que cambia el estado de la alarma en la BBDD
     */
    changeEstado(item) {
      //console.log('Estado alarma', item.estado)
      alarmaService
        .updateAlarma(item)
        .then(() => {
          this.getAlarms(this.filterActive);
          gestionarAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lEditAlert")
          );
        })
        .catch((error) => {
          gestionarErrores(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
          );
        });
    },
    /**
     * Cierra el dialogo de eliminar un registro, y resetea las validaciones
     */
    closeDelete() {
      this.editedAlarm = {};
      this.editedIndex = -1;
      this.clearValidations();
    },
    /**
     * LLama al metodo de eliminar un registro y cierra ese dialogo
     */
    deleteItemConfirm() {
      //console.log(this.editedAlarm)
      this.deleteAlarm();
      this.closeDelete();
    },
    /**
     * Metodo que cerrara todos
     */
    closeDialogs() {
      this.dialog = false;
      this.dialogPeriodicEdit = false;
      this.dialogEventEdit = false;
    },
    /**
     * Llama  al servicio de recoger todos los tipos de proyecto pasandole el filtro correspondiente
     * @param filterActive determina si entran todos los tipos de proyecto o no
     */
    getAlarms(filterActive) {
      alarmaService
        .retrieveAlarmas(filterActive)
        .then((response) => {
          this.elements = response.data;
        })
        .catch((error) => {
          gestionarErrores(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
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
          this.getAlarms(this.filterActive);
          gestionarAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lDeactivateAlert")
          );
        })
        .catch((error) => {
          gestionarErrores(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
          );
        });
    },
    /**
     * Metodo que si se actualiza el check del filtro se vuelve a llamar al metodo
     */
    toggleFilterCheckbox() {
      this.getAlarms(this.filterActive);
    },
  },
  computed: {
    itemDialogTitle() {
      return this.editedAlarm.tipoAlarma
        ? this.$t("tEditPeriodicAlarm")
        : this.$t("tEditEventAlarm");
    },
    pageTitle() {
      return this.$route.meta.title;
    },
  },
  mounted() {
    this.getAlarms(this.filterActive);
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
