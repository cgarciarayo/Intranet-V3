
<template>
  <div>
    <div class="mt-5 pl-5" v-if="this.pageTitle"><h2>{{ this.pageTitle }}</h2></div>
    <div class="ma-5">
      <v-card tile elevation="1" color="background2">
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field class="text-field-class mr-6" outlined v-model="search" append-icon="mdi-magnify"
            :label="$t('lAlarmFilter')" single-line hide-details></v-text-field>
          <v-checkbox class="mb-4" v-model="filterActive" hide-details :label="$t('lSeeActive')" @change="toggleFilterCheckbox">
          </v-checkbox>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
              <v-btn right hide-details color="primary" @click="openCloseDialog()">{{ $t("bAdd") }}</v-btn>
        </v-card-title>
        <!-- Data table con configuración de cabeceras, elementos, filtro de búsqueda, loading y texto de carga y de footer personalizados-->
        <v-data-table color="background2" :headers="headers" :items="elements" :search="search"
                      :loading="this.elements.length === 0" :loading-text="$t('lLoading')" sort-by="nombre" :footer-props="footerProps">
          <!-- Personalizacion columna tipo alarma-->
          <template v-slot:[`item.tipoAlarma`]="{ item }">
            <v-container>
              {{ item.tipoAlarma ? $t("lPeriodicAlarm") : $t("lEventAlarm") }}
            </v-container>
          </template>
          <!-- personalizacion de columna periodicidad-->
          <template v-slot:[`item.periodicidad`]="{ item }">
            <v-container>
              {{ item.tipoAlarma ? item.periodicidad : 0 }}
            </v-container>
          </template>
          <!-- personalizacion de columna tipo notificacion-->
          <template v-slot:[`item.tipoNotificacion`]="{ item }">
            <v-container>
              {{item.tipoAlarma ? item.tipoNotificacion : $t("lNotificationTypeEmailSent") }}
            </v-container>
          </template>
          <!--          &lt;!&ndash; Personalización de columna de boton de apagado y encendido &ndash;&gt;-->
          <template v-slot:[`item.estado`]="{ item }">
            <v-row>
              <v-col>
                <span class="switch-estado">OFF</span>
              </v-col>
              <v-switch
                :disabled="!!item.fechaBaja"
                v-model="item.estado"
                @change="changeEstado(item)"
              >
              </v-switch>
              <v-col>
                <span class="switch-estado">ON</span>
              </v-col>
            </v-row>
          </template>
          <!-- Personalización de columna de acciones con los botones de edición y baja -->
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon :color="item.fechaBaja ? 'secondary' : 'primary'" :disabled="!!item.fechaBaja"
                  class="mr-2" v-bind="attrs"
                  v-on="on" @click="editItem(item)">
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t("ttModify") }}</span>
            </v-tooltip>
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                  :color="item.fechaBaja ? 'secondary' : 'error'" :disabled="!!item.fechaBaja" class="mr-2" v-bind="attrs" v-on="on" @click="deleteItem(item)">
                  mdi-delete
                </v-icon>
              </template>
              <span>{{ $t("ttDeactivate") }}</span>
            </v-tooltip>
          </template>
          <!-- Personalización de footer de tabla para locale -->
          <template v-slot:[`footer.page-text`]="props">
            {{ props.pageStart }}-{{ props.pageStop }} {{ $t("lFooterOf") }} {{ props.itemsLength }}
          </template>
        </v-data-table>
        <formulario-alarmas @openCloseDialog="openCloseDialog" :dialog="dialog" :edited-index="editedIndex"
        :plantilla-event="plantillaEvent" :plantilla-periodic="plantillaPeriodic" :edited-alarm="alarmSend"
        :dialog-event-edit="dialogEventEdit" :dialog-periodic-edit="dialogPeriodicEdit"></formulario-alarmas>
      </v-card>
    </div>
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

export default {
  components:{
    formularioAlarmas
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
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [
          5,
          10,
          20,
          {text: this.$t("lAll"), value: -1},
        ],
      },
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
        {text: this.$t("lDescription"), value: "descripcion"},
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
