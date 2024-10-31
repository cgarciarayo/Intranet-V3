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
    <componente-cabecera ref="componenteCabecera"
                         :page-title="pageTitle"
                         :search="search"
                         :filter-search-function="filterSearchFunction"
                         :add-function="addItem"
                         :flagFilterActive="true"
                         :filter-active-function="getAlarms"
                         :flag-search="true">
    </componente-cabecera>

    <v-dialog v-model="this.dialog" @click:outside="cancelSave" persistent max-width="900px" :key="dialogKey">
      <v-card class="pa-10" color="background3">
        <v-tabs v-model="tab"
                class="rounded-lg"
                grow
                hide-slider
                centered
                background-color="background1"
                active-class="active-tab-alarm">
          <v-tab class="mx-3" :disabled="disablePeriodic">{{ $t("lPeriodicAlarm") }}</v-tab>
          <v-tab class="mx-3" :disabled="disableEvent">{{ $t("lEventAlarm") }}</v-tab>
        </v-tabs>
        <v-tabs-items v-model="tab">
          <!-- Tabulacion de alarma Periodica -->
          <v-tab-item>
            <v-card color="background3">
              <v-row class="pb-4 pt-6">
                <h3 class="ml-3" v-if="!editAlarm">{{ $t("tNewPeriodicAlarm") }}</h3>
                <h3 class="ml-3" v-else>{{ $t("tEditPeriodicAlarm") }}</h3>
              </v-row>
              <v-form ref="periodicForm" @submit="savePeriodicAlarm">
                <v-row>
                  <v-col cols="12" md="4">
                    <v-text-field class="text-field-class" outlined
                                  append-icon="mdi-alarm"
                                  v-model.trim="editedAlarmPeriodica.nombre"
                                  :rules="[rules.val.required,rules.val.notEmptyText,rules.maxLengthNombre]"
                                  >

                      <template v-slot:label>
                                <div>
                                  {{ $t('lName') }} 
                                  <span class="red-text">*</span>
                                </div>
                      </template>
                    </v-text-field>
                  </v-col>
                  <!-- Cuadro de texto de tipo de notificacion-->
                  <v-col cols="12" md="4">
                    <v-autocomplete class="text-field-class" append-icon="mdi-notification-clear-all" outlined
                                    v-model="editedAlarm.tipoNotificacion"
                                    :rules="[rules.val.required]" :items="tiposNotificacion" item-text="tipo"
                                    item-value="valor"
                                    :disabled="tiposNotificacion.length === 0">

                      <template v-slot:label>
                                <div>
                                  {{ $t('lNotificationType') }} 
                                  <span class="red-text">*</span>
                                </div>
                      </template>
                    </v-autocomplete>
                  </v-col>
                  <!-- Campo de periodicidad-->
                  <v-col cols="12" md="4">
                    <v-text-field class="text-field-class" append-icon="mdi-table-clock" outlined
                                  v-model.trim="editedAlarm.periodicidad"
                                  :rules="[rules.val.required,rules.val.numeric,rules.maxLengthNumero,rules.minNumeroPeriodicidad]"
                                  type="number"
                    >
                     <template v-slot:label>
                                <div>
                                  {{ $t('lPeriodicity') }} 
                                  <span class="red-text">*</span>
                                </div>
                      </template>
                    </v-text-field>
                  </v-col>
                  <!-- Cuadro de texto de columna email-->


                  <!-- EN LA LINEA 109-110 se ha realizado el cambio para campo obligatorio si el valor es menor que cero.
                  :rules="[rules.val.required,rules.val.numeric,rules.maxLengthNumero]"-->


                </v-row>
                <v-row>
                  <v-col cols="12" md="4">
                    <v-tooltip content-class="custom-tooltip" max-width="600px" bottom>
                      <template v-slot:activator="{ on, attrs }">
                        <v-text-field class="text-field-class" outlined append-icon="mdi-email-outline"
                                      v-on="on" v-bind="attrs"
                                      v-model="editedAlarm.columnasEmail" type="number"
                                      
                                      :rules="[(v) => (Number(v) >= 1 ) || 'Campo obligatorio']"
                                      
                        >
                          <template v-slot:label>
                                <div>
                                  {{ $t('lEmailColumn') }} 
                                  <span class="red-text">*</span>
                                </div>
                          </template>
                        </v-text-field>
                      </template>
                      <span>{{ $t("ttEmailColumn") }}</span>
                    </v-tooltip>
                  </v-col>
                  <!-- Campo de fecha de inicio-->

                  <!-- Modificación: -->
                  <!-- En la línea 137, se ha cambiado el valor de ":value" por el que realmente se modifica para guardarlo en la BBDD
                  (editedAlarm.fechaInicio)) y en la línea 139 se ha vuelto a añadir el el v-model para evitar el campo en rojo al guardar.-->

                  <v-col cols="12" md="4">
                    <v-menu class="px-4 ma-4" v-model="modalDate"
                            ref="fechaInicio" :close-on-content-click="false"
                            transition="scale-transition" 
                            offset-y 
                            min-width="350px">
                      <template v-slot:activator="{ on, attrs }">
                        <v-text-field outlined
                                      class="text-field-class" append-icon="mdi-calendar" 
                                      @click:append="on.click" readonly clearable
                                      :value="setSeparatorToDatePickerDays(editedAlarm.fechaInicio)"
                                      :rules="[rules.val.required]"
                                      v-model="editedAlarm.fechaInicio"
                                      v-bind="attrs" v-on="on">
                              <template v-slot:label>
                                <div>
                                  {{ $t('lStartDateShort') }} 
                                  <span class="red-text">*</span>
                                </div>
                              </template>
                        </v-text-field>
                      </template>
                      <v-date-picker v-model="editedAlarm.fechaInicio"
                                     width="350px" locale="es-ES" :first-day-of-week="1"
                                     show-current @input="modalDate = false">
                      </v-date-picker>
                    </v-menu>
                  </v-col>
                  <!-- Campo de tiempo de inicio-->
                  <v-col cols="12" md="4">
                    <v-menu ref="dialogTiempo" v-model="modalTime" class="px-4 ma-4"
                            :close-on-content-click="false" :nudge-right="40" transition="scale-transition"
                            offset-y min-width="auto">
                      <template v-slot:activator="{ on, attrs }">
                        <v-text-field
                            class="text-field-class" outlined
                            :value="tiempoInicio"
                            :rules="[rules.val.required]"
                            v-model="editedAlarm.tiempoInicio"
                            append-icon="access_time"
                            v-bind="attrs" v-on="on">

                          <template v-slot:label>
                                <div>
                                  {{ $t('lInitialHour') }} 
                                  <span class="red-text">*</span>
                                </div>
                          </template>
                        </v-text-field>
                      </template>
                      <v-time-picker width="300" locale="es-ES" v-model="editedAlarm.tiempoInicio"
                                     @input="modalTime = false" format="ampm">
                      </v-time-picker>
                    </v-menu>
                  </v-col>
                </v-row>
                <v-row>
                  <!-- Cuadro de texto de descripcion-->
                  <v-col class="pb-2">
                    <v-textarea class="text-field-class" outlined rows="1" :counter="150"
                                v-model.trim="editedAlarmPeriodica.descripcion"
                                :rules="[rules.val.required,rules.val.notEmptyText,rules.maxLengthDescripcion]"
                    >
                      <template v-slot:label>
                                <div>
                                  {{ $t('lDescription') }} 
                                  <span class="red-text">*</span>
                                </div>
                      </template>
                    </v-textarea>
                  </v-col>
                </v-row>
                <v-row>
                  <!-- Campo de consulta SQL (Posiblemente se acabe cambiando)-->
                  <v-col class="pb-2">
                    <v-textarea class="text-field-class" outlined
                                :counter="3000"
                                rows="1" v-model="editedAlarm.consulta"
                                :rules="[rules.val.required,rules.val.notEmptyText,rules.maxLengthConsulta]">

                      <template v-slot:label>
                                <div>
                                  {{ $t('lQuery') }} 
                                  <span class="red-text">*</span>
                                </div>
                      </template>
                    </v-textarea>
                  </v-col>
                </v-row>
                <v-row class="pb-2">
                  <h3 class="ml-3">{{ $t("tNotificationEmail") }}</h3>
                </v-row>
                <v-row>
                  <v-col>
                    <v-text-field class="text-field-class" outlined
                                  append-icon="mdi-mail"
                                  v-model="editedAlarm.asunto" :rules="[rules.val.required,rules.val.notEmptyText,
                                  rules.maxLengthAsunto]">

                      <template v-slot:label>
                                <div>
                                  {{ $t('lSubject') }} 
                                  <span class="red-text">*</span>
                                </div>
                      </template>
                    </v-text-field>
                  </v-col>
                </v-row>
                <v-row>
                  <v-col>
                    <!-- Comprobar cómo recupera la información -->
                    <quill-editor :options="quillOptions" ref="textEditorPeriodicCreate" v-model="plantillaPeriodicEdit">
                    </quill-editor>
                  </v-col>
                </v-row>
              </v-form>
              <v-row class="py-4 justificacion-botonera mr-1">
                <v-btn class="ml-3 mr-5" color="primary" @click="savePeriodicAlarm" :disabled="!this.editedAlarmPeriodica.nombre || !this.editedAlarm.tipoNotificacion || 
                  !this.editedAlarm.periodicidad || !this.editedAlarm.columnasEmail || !this.editedAlarm.fechaInicio || !this.editedAlarm.tiempoInicio || 
                  !this.editedAlarmPeriodica.descripcion || !this.editedAlarm.consulta || !this.editedAlarm.asunto">{{ $t("bSave") }}</v-btn>
                <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="cancelSave">
                  {{ $t("bCancel") }}
                </v-btn>
              </v-row>
            </v-card>
          </v-tab-item>
          <!-- Tabulacion de alarma de evento -->
          <v-tab-item>
            <v-card tile color="background3">
              <v-row class="pb-4 pt-6">
                <h3 class="ml-3" v-if="!editAlarm">{{ $t("tNewEventAlarm") }}</h3>
                <h3 class="ml-3" v-else>{{ $t("tEditEventAlarm") }}</h3>
              </v-row>
              <v-form ref="eventForm" @submit="saveEventAlarm">
                <v-row justify="space-between">
                  <!-- Cuadro de texto de nombre-->
                  <v-col cols="12" md="6">
                    <v-autocomplete class="text-field-class" outlined v-model="editedAlarmEvent.nombre"
                                    :rules="[rules.val.required]" :items="nombresEventos" append-icon="mdi-alarm"
                                    @change="changeDescriptionEvent" :disabled="nombresEventos.length ===0"
                    >
                     <template v-slot:label>
                                <div>
                                  {{ $t('lName') }} 
                                  <span class="red-text">*</span>
                                </div>
                      </template>
                    </v-autocomplete>
                  </v-col>
                </v-row>
                <v-row>
                  <!-- Cuadro de texto de descripcion-->
                  <v-col cols="12" md="12">
                    <v-textarea class="text-field-class" outlined
                                rows="1" :counter="150"
                                v-model="editedAlarmEvent.descripcion"
                                :rules="[
                                  rules.val.required,
                                  rules.val.notEmptyText,
                                  rules.maxLengthDescripcion,
                                ]">
                      <template v-slot:label>
                                <div>
                                  {{ $t('lDescription') }} 
                                  <span class="red-text">*</span>
                                </div>
                      </template>
                    </v-textarea>
                  </v-col>
                </v-row>
                <v-row class="pb-4">
                  <h3 class="ml-3">{{ $t("tNotificationEmail") }}</h3>
                </v-row>
                <v-row>
                  <v-col>
                    <v-text-field class="text-field-class" outlined
                                  append-icon="mdi-mail"
                                  v-model="editedAlarm.asunto"
                                  :rules="[
                                  rules.val.required,
                                  rules.val.notEmptyText,
                                  rules.maxLengthAsunto,
                                ]">

                      <template v-slot:label>
                                <div>
                                  {{ $t('lSubject') }} 
                                  <span class="red-text">*</span>
                                </div>
                      </template>
                    </v-text-field>
                  </v-col>
                </v-row>
                <v-row>
                  <v-col>
                    <quill-editor :options="quillOptions" ref="textEditorEventCreate" v-model="plantillaEvent">
                    </quill-editor>
                  </v-col>
                </v-row>
              </v-form>
              <v-row class="py-4 justificacion-botonera mr-1">
                <v-btn class="ml-3 mr-5" color="primary" @click="saveEventAlarm" :disabled=" !this.editedAlarmEvent.nombre || !this.editedAlarmEvent.descripcion || !this.editedAlarm.asunto">{{ $t("bSave") }}</v-btn>
                <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="cancelSave">
                  {{ $t("bCancel") }}
                </v-btn>
              </v-row>
            </v-card>
          </v-tab-item>
        </v-tabs-items>
      </v-card>
    </v-dialog>

    <componente-tabla :elements="filteredElements"
                      :headers="headers"
                      :call-edit="editItem"
                      :viewAlarm="true"
                      :call-delete="deleteItem"
                      :call-active-item="activateItem"></componente-tabla>
  </div>
</template>

<script>
import "quill/dist/quill.core.css";
import "quill/dist/quill.snow.css";
import "quill/dist/quill.bubble.css";
import {alarmaService} from "@/services/mantenimiento/alarma.service.js";
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
import componenteTabla from "@/components/ComponenteTabla";
import {quillEditor} from "vue-quill-editor";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import validations from "@/mixins/validations";
import dateFormatting from "@/mixins/dateFormatting";


export default {
  mixins: [dateFormatting],
  name: "Alarmas",
  components: {
    componenteTabla,
    quillEditor,
    ComponenteCabecera,
    LoadSpinner,
    dialogAvisos
  },
  data() {

    return {
      dialogKey: 0,
      fieldKey: 0,
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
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
      disableEvent:false,
      disablePeriodic:false,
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
      editedAlarmEvent: {
        nombre: "",
        descripcion: "",
      },
      editedAlarmPeriodica: {
        nombre: "",
        descripcion:"",
      },
      headers: [
        {
          text: this.$t("lName"),
          value: "nombre",
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          class: "headerTableColor"
        },
        {text: this.$t("lAlarmType"), value: "tipoAlarma", align: 'left', class: "headerTableColor"},
        {text: this.$t("lPeriodicity"), value: "periodicidad", align: "left", class: "headerTableColor"},
        {text: this.$t("lNotificationType"), value: "tipoNotificacion", align: 'left', class: "headerTableColor"},
        {text: this.$t("lState"), value: "estadoAlarma", align: 'left', sortable: false, class: "headerTableColor"},
        {value: "actions", align: 'right', sortable: false, filterable: false, class: "headerTableColor"},
      ],
      // alarmSend:{}
      editAlarm: false,


      tab: null,
      dirtyTextField: false,
      modalTime: false,
      form: true,
      modalDate: false,

      fechaInicio: '',
      tiempoInicio: '',

      rules: {
        val: validations,
        maxLengthDescripcion: (value) => {
          return ((value && value.trim().length <= 150) || this.$t("lMaxLengthDefault"))
        },
        maxLengthNombre: (value) => {
          return ((value && value.trim().length <= 45) || this.$t("lMaxLengthDefault"))
        },
        maxLengthConsulta: (value) => {
          return ((value && value.trim().length <= 3000) || this.$t("lMaxLengthDefault"))
        },
        maxLengthNumero: (value) => {
          return (value && value <= 2147483648) || this.$t("lMaxLengthDefault");
        },
        minNumero: (value) => {
          return (value && value >= 0) || this.$t("lMinValue")
        },
        minNumeroPeriodicidad: (value) => {
          return (value && value >= 1 ) || this.$t("lMinValuePeriodicidad")
        },
        maxLengthAsunto: (value) => {
          return ((value && value.trim().length <= 100) || this.$t("lMaxLengthDefault"))
        }
      },
      tiposNotificacion: [{tipo: this.$t("lNotificationTypeEmailSent"), valor: "Mail"}],
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [5, 10, 20, {text: this.$t("lAll"), value: -1}],
      },
      defaultAlarm: {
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
      nombresEventos: [
        this.$t("lModifiedProject"),
        this.$t("lCreatedProject"),
        this.$t("lModifiedIA"),
        this.$t("lRejectedIA"),
      ],

      quillOptions: {
        modules: {
          toolbar: [
            ["bold", "italic", "underline", "strike"],
            ["blockquote", "code-block"],
            [{header: 1}, {header: 2}],
            [{list: "ordered"}, {list: "bullet"}],
            [{script: "sub"}, {script: "super"}],
            [{indent: "-1"}, {indent: "+1"}],
            [{direction: "rtl"}],
            [{size: ["small", false, "large", "huge"]}],
            [{header: [1, 2, 3, 4, 5, 6, false]}],
            [{color: []}, {background: []}],
            [{align: []}],
            ["clean"],
            ["link"],
          ],
        },
        placeholder: "",
      }
    }
  },
  methods: {
    forceReRender(){
      this.dialogKey += 1;
      this.editedAlarmEvent.nombre = "";
      this.editedAlarmEvent.descripcion = "";
      this.editedAlarmPeriodica.nombre = "";
      this.editedAlarmPeriodica.descripcion = "";
    },
    activarSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivarSpinner() {
      this.dialogLoadSpinner = false
    },
    cancelSave() {
      this.forceReRender();
      this.openCloseDialog()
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
    filterSearchFunction(search) {
      this.search = search
    },
    addItem() {
      this.editAlarm = false
      this.plantillaPeriodicEdit = "";
      this.editedAlarm = {}
      this.clearValidations()
      this.dialog = true
    },
    openCloseDialog() {
      this.editAlarm=false;
      this.dialog = !this.dialog
      if (!this.dialog){
        this.tab = 0;
        this.disableEvent=false;
        this.disablePeriodic=false;
      }
        
      if (this.editedAlarm.idAlarma)
        this.getAlarms(this.filterActive)
    },
    /**
     * Edita un registro de la tabla
     * @param item item de la tabla
     */
    editItem(item) {
      this.editAlarm = true;
      this.editedIndex = this.elements.indexOf(item)
      this.editedAlarm = Object.assign({}, item)

      if (this.editedAlarm.tipoAlarma) {
        if(this.editAlarm){
          this.tab = 0;
          this.disableEvent=true;
          this.editedAlarmPeriodica.nombre = this.editedAlarm.nombre;
          this.editedAlarmPeriodica.descripcion = this.editedAlarm.descripcion;
          this.plantillaPeriodicEdit = item.plantilla
        }
        else{
          this.plantillaPeriodicEdit = "";
        }
        
        this.dialogPeriodicEdit = true
      } else {
        if (this.editAlarm){
          this.tab = 1;
          this.editedAlarmEvent.nombre = this.editedAlarm.nombre;
          this.editedAlarmEvent.descripcion = this.editedAlarm.descripcion;
        }
        this.disablePeriodic=true;
        this.plantillaEventEdit = item.plantilla
        this.dialogEventEdit = true
      }
      this.editAlarm = true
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
     * Llama  al servicio de recoger todos los tipos de proyecto pasandole el filtro correspondiente
     * @param filterActive determina si entran todos los tipos de proyecto o no
     */
    getAlarms(filterActive) {
      //activamos el LoadSpinner
      this.activarSpinner()
      this.message = this.$t('lPerformingSearch')
      this.filterActive = this.$refs.componenteCabecera.filterActive

      alarmaService
          .retrieveAlarmas(this.filterActive)
          .then((response) => {
            this.elements = response.data
            this.elements.forEach(el => {
              el.tooltip = el.descripcion
            });
            this.shortenDateStringAndHours()
            this.desactivarSpinner()
          })
          .catch((error) => {
            this.desactivarSpinner()
            this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"], false, false));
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
                "error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"], false, false)
            );
          });
    },
    /**
     * Metodo que si se actualiza el check del filtro se vuelve a llamar al metodo
     */
    toggleFilterCheckbox() {
      this.getAlarms(this.filterActive)
    },
    shortenDateStringAndHours() {
      for (let element of this.elements) {
        let horasAux = ''
        let minutosAux = ''

        horasAux = Number.parseInt(element.fechaInicio.slice(11, 13))
        minutosAux = Number.parseInt(element.fechaInicio.slice(14, 16))
        element.tiempoInicio = (horasAux < 10 ? "0" + (horasAux + 2) : (horasAux + 2)) + ":" + (minutosAux < 10 ? "0" + minutosAux : minutosAux)
        element.fechaInicio = element.fechaInicio ? element.fechaInicio.split('T')[0] : null
      }
    },

    savePeriodicAlarm() {
      if (this.$refs.periodicForm.validate()) {
        this.editedAlarm.plantilla = this.plantillaPeriodicEdit;
        this.editedAlarm.nombre = this.editedAlarmPeriodica.nombre;
        this.editedAlarm.descripcion = this.editedAlarmPeriodica.descripcion;
        if (!this.editAlarm) {
          this.plantillaPeriodicEdit = ""; // Solo limpiar cuando estás creando una nueva alarma
        }
        this.editedAlarm.tipoAlarma = true
        this.saveItemConfirm()
      }

      /*****************************************************************************************************
       * Modificación: se ha añadido un mensaje de error en el caso de que se intente guardar con campos   *
       * obligatorios vacíos en el formulario de la alarma.                                                *
       *****************************************************************************************************/

      else{
        this.gestionAvisos(
                "error",
                this.$t("tErrorAlert"),
                this.$t("tErrorCamposAlarmas"),
                false,
                false
            );
      }
      this.getAlarms(this.filterActive)
    },

    saveEventAlarm() {
      if (this.$refs.eventForm.validate()) {
        this.editedAlarm.plantilla = this.plantillaEventEdit;
        this.editedAlarm.nombre = this.editedAlarmEvent.nombre;
        this.editedAlarm.descripcion = this.editedAlarmEvent.descripcion;
        if (!this.editAlarm) {
          this.plantillaEvent = ""; // Solo limpiar cuando estás creando una nueva alarma
        }
        this.editedAlarm.tipoAlarma = false
        this.editItemConfirm();
      }
    },


    /**
     * Metodo que resetea las validaciones
     */
    clearValidations() {
      //If any of the forms is undefined (not written in yet) we reset it
      if (this.$refs.periodicForm) {
        this.$refs.periodicForm.reset()
      }
      if (this.$refs.eventForm) {
        this.$refs.eventForm.reset()
      }
    },
    /**
     * Metodo que cambia la descripcion del evento, se triggerea cuando se cambia el selector del nombre
     */
    changeDescriptionEvent() {
      if (this.editedAlarmEvent.nombre === this.$t("lModifiedProject"))
        this.editedAlarmEvent.descripcion = this.$t("lDescriptionEventModifiedProject")
      else if (this.editedAlarmEvent.nombre === this.$t("lCreatedProject"))
        this.editedAlarmEvent.descripcion = this.$t("lDescriptionEventCreatedProject")
      else if (this.editedAlarmEvent.nombre === this.$t("lModifiedIA"))
        this.editedAlarmEvent.descripcion = this.$t("lDescriptionEventModifiedIA")
      else
        this.editedAlarmEvent.descripcion = this.$t("lDescriptionEventRejectedIA")
    },
    /**
     * Cierra el dialogo de guardar/editar un registro
     */
    close() {
      this.tabs = null
      this.editedAlarm = this.defaultAlarm
      this.editedIndex = -1
      this.clearValidations()
    },

    /**
     * Llama al metodo de guardar/editar un registro y cierra ese dialogo
     */
    saveItemConfirm() {
      this.sendAlarm()
    },
    editItemConfirm() {
      this.sendAlarm()
      this.dirtyTextField = false
    },
    /**
     * Metodo que llama al servicio de guardar o editar un tipo de proyecto en funcion de si se está en la ventana de guardar o de editar
     */
    sendAlarm() {

      
      //CAMBIOS PARA RESOLUCION DE LA PRIMERA PARTE DE LA INCIDENCIA 916
      /*************************************************************
       * En este método dónde se envía la información              *
       * a la BBDD, se ha realizado una modificación para          *
       * el objeto de tipo "Date", se envían directamente          *
       * "editedAlarm.fechaInicio" y "editedAlarm.tiempoInicio"    *
       * para solucionar el error de que se recibieran en el back  *
       * ambos con valor Null.                                     *
       * ***********************************************************/


 //Construir un nuevo objeto de tipo "Date" con estos dos parámetros.

      let fecha = this.fechaInicio
      let hora = this.tiempoInicio

      let date = new Date(this.editedAlarm.fechaInicio + "T" + this.editedAlarm.tiempoInicio + ":00") //Se concatenan ambos con cero segundos.

      this.editedAlarm.fechaInicio = date

      //this.editedAlarm.fechaInicio = date.getTime() --> Al hacer lo anterior, esta línea ya no es necesaria. 

      this.message = this.$t('lOnlySaving')
      this.activarSpinner()
      if (!this.editedAlarm.columnasEmail || this.editedAlarm.columnasEmail == "")
        this.editedAlarm.columnasEmail = "0";
      if (!this.editedAlarm.periodicidad || this.editedAlarm.periodicidad == "")
        this.editedAlarm.periodicidad= "0";
      if (this.editedAlarm.idAlarma === undefined || this.editedAlarm.idAlarma === -1) {
        alarmaService.addAlarma(this.editedAlarm)
            .then(() => {
              this.getAlarms(this.filterActive)
              this.openCloseDialog(true)
              this.tab = 0;
              this.gestionAvisos("success", this.$t("tOkAlert"), this.$t("lRegisterAlert"), false, false);
              this.forceReRender();
            })
            .catch((error) => { //Se han unido los avisos de "alarma existente" con "consulta errónea".
              this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("tAlarmaErrorConsExist"), false, false);
            })
            .finally(() => {
              this.desactivarSpinner()
            })
      } else {
        alarmaService
            .updateAlarma(this.editedAlarm)
            .then(() => {
              this.openCloseDialog(true)
              this.gestionAvisos("success", this.$t("tOkAlert"), this.$t("lEditAlert"), false, false)
              this.forceReRender();
            })
            .catch((error) => { //Se han unido los avisos de "alarma existente" con "consulta errónea".         
                this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("tAlarmaErrorConsExist"), false, false);
            })
            .finally(() => {
              this.desactivarSpinner();
            })
      }
    },
    /**
     * Metodo que valida los requisitos al crear una alarma
     * @returns {*}
     */
    
    validate() {
      return this.editedAlarm.tipoAlarma ? this.$refs.formPeriodic.validate() : this.$refs.formEvent.validate();
    },
    activateItem(item) {
      this.gestionAvisos('question', this.$t('tActivateItem'), this.$t('lActivateItem'), true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.activateAlarma(item)
            } else if (result.isDenied) {
              this.isPersistent = false
            }
          })
    },
    activateAlarma(item) {
      this.message = this.$t('lActivatingItem')
      this.activarSpinner()
      alarmaService.activateAlarma(item)
          .then(() => {
            this.getAlarms()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lActivateAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.data["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivarSpinner()
          })
    },
  },
  computed: {
    // isValidForm(){
    //   if (!this.editedAlarm.tipoAlarma){
    //     return !this.editedAlarm.nombre || !this.editedAlarm.descripcion || !this.editedAlarm.asunto
    //   }
    //   return !this.editedAlarm.nombre || !this.editedAlarm.tipoNotificacion || !this.editedAlarm.periodicidad 
    //   || !this.editedAlarm.columnasEmail || !this.editedAlarm.fechaInicio || !this.editedAlarm.tiempoInicio
    //   || !this.editedAlarm.descripcion || !this.editedAlarm.consulta || !this.editedAlarm.asunto;
    // },
    itemDialogTitle() {
      return this.editedAlarm.tipoAlarma
          ? this.$t("tEditPeriodicAlarm")
          : this.$t("tEditEventAlarm")
    },
    pageTitle() {
      return this.$route.meta.title;
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
    filteredElements() {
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
<style scoped>
.active-tab-alarm {
  background-color: white;
  border-radius: 10px;
  height: 35px !important;
  margin-top: 7px !important;
  font-weight: bold;
}
.v-date-picker-table .v-btn {
  padding: 4px 8px !important; /* Ajusta el padding para reducir el tamaño */
}

.v-date-picker-table .v-btn:hover {
  background-color: transparent !important; /* Elimina el fondo en hover */
  box-shadow: none !important; /* Evita que haya sombra en hover */
  padding: 4px 8px !important; /* Mantiene el padding reducido en hover */
}
.si{color:black;
    background-color: rgb(255, 255, 255);}
/* Iconos SVG en la barra de herramientas */ 
.ql-toolbar .ql-formats svg { stroke: red !important; fill: red !important; } 
/* Iconos en botones personalizados (textos como "H1", "H2") */ 
.ql-toolbar .ql-picker-label { color: red !important; } 
/* Para los iconos de color y fondo (quill usa pseudoelementos) */ 
.ql-toolbar .ql-color-picker .ql-picker-item::before, 
.ql-toolbar .ql-background .ql-picker-item::before { color: red !important; } 
/* Para asegurarnos de que las opciones de las listas también se ven en rojo */ 
.ql-toolbar .ql-picker-item { color: red !important; } 
/* Iconos específicos para asegurar cobertura */ 
.ql-toolbar .ql-bold .ql-stroke, 
.ql-toolbar .ql-italic .ql-stroke, 
.ql-toolbar .ql-underline .ql-stroke, 
.ql-toolbar .ql-strike .ql-stroke, 
.ql-toolbar .ql-blockquote .ql-fill, 
.ql-toolbar .ql-code-block .ql-fill, 
.ql-toolbar .ql-link .ql-fill { stroke: red !important; fill: red !important; }   
</style>
