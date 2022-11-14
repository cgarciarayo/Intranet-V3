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
  <v-dialog v-model="dialog" @click:outside="cancelSave" persistent max-width="900px">
    <v-card class="pa-10" color="background3">
      <v-tabs v-model="tab"
              class="rounded-lg"
              grow
              hide-slider
              background-color="background1"
              active-class="active-tab-alarm">
        <v-tab class="tab-all-alarm ml-2">{{ $t("lPeriodicAlarm") }}</v-tab>
        <v-tab class="tab-all-alarm mr-2">{{ $t("lEventAlarm") }}</v-tab>
      </v-tabs>
      <v-tabs-items v-model="tab">
        <!-- Tabulacion de alarma Periodica -->
        <v-tab-item>
          <v-card color="background3">
            <v-row class="pb-4 pt-6">
              <h3 class="ml-3" v-if="!editAlarm">{{$t("tNewPeriodicAlarm") }}</h3>
              <h3 class="ml-3" v-else>{{$t("tEditPeriodicAlarm") }}</h3>
            </v-row>
              <v-form ref="periodicForm" @submit="savePeriodicAlarm">
                <v-row>
                  <v-col cols="12" md="4">
                    <v-text-field class="text-field-class" outlined
                                  append-icon="mdi-alarm"
                                  v-model.trim="editedAlarm.nombre"
                                  :rules="[rules.val.required,rules.val.notEmptyText,rules.maxLengthNombre]"
                                  :placeholder="$t('lRequiredPlaceholder')" :label="$t('lName')">
                    </v-text-field>
                  </v-col>
                  <!-- Cuadro de texto de tipo de notificacion-->
                  <v-col cols="12" md="4">
                    <v-autocomplete class="text-field-class" append-icon="mdi-notification-clear-all" outlined v-model="editedAlarm.tipoNotificacion"
                                    :rules="[rules.val.required]" :items="tiposNotificacion" item-text="tipo" item-value="valor"
                                    :placeholder="$t('lRequiredPlaceholder')" :label="$t('lNotificationType')"
                                    :disabled="tiposNotificacion.length === 0">
                    </v-autocomplete>
                  </v-col>
                  <!-- Campo de periodicidad-->
                  <v-col cols="12" md="4">
                    <v-text-field class="text-field-class" append-icon="mdi-table-clock" outlined v-model.trim="editedAlarm.periodicidad"
                                  :rules="[rules.val.required,rules.val.numeric,rules.maxLengthNumero,rules.minNumero]"
                                  :placeholder="$t('lRequiredPlaceholder')" :label="$t('lPeriodicity')" type="number"
                    ></v-text-field>
                  </v-col>
                  <!-- Cuadro de texto de columna email-->
                </v-row>
                <v-row>
                  <v-col cols="12" md="4">
                    <v-tooltip content-class="custom-tooltip" max-width="600px" bottom>
                      <template v-slot:activator="{ on, attrs }">
                        <v-text-field class="text-field-class" outlined append-icon="mdi-email-outline"
                                      v-on="on" v-bind="attrs" :label="$t('lEmailColumn')"
                                      v-model="editedAlarm.columnasEmail" type="number"
                                      :rules="[rules.val.requiredNumeric,rules.val.numeric,rules.maxLengthNumero]">
                        </v-text-field>
                      </template>
                      <span>{{ $t("ttEmailColumn") }}</span>
                    </v-tooltip>
                  </v-col>
                  <!-- Campo de fecha de inicio-->
                  <v-col cols="12" md="4">
                    <v-menu class="px-4 ma-4" v-model="modalDate"
                            ref="fechaInicio" :close-on-content-click="false"
                            transition="scale-transition" offset-y min-width="auto">
                      <template v-slot:activator="{ on, attrs }">
                        <v-text-field outlined
                                      class="text-field-class" append-icon="mdi-calendar" @click:append="on.click"
                                      :value="setSeparatorToDatePickerDays(fechaInicio)" :placeholder="$t('lRequiredPlaceholder')"
                                      :label="$t('lStartDate')"
                                      :rules="[rules.val.required,rules.val.notBeforeCurrentDate(fechaInicio, true)]"
                                      v-bind="attrs" v-on="on">
                        </v-text-field>
                      </template>
                      <v-date-picker v-model="fechaInicio"
                                    width="300" locale="es-ES" :first-day-of-week="1"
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
                            :rules="[rules.val.required,rules.val.notBeforeCurrentTime(tiempoInicio,
                            fechaInicio,true)]"
                            append-icon="access_time" :label="$t('lInitialHour')"
                            v-bind="attrs" v-on="on"  :placeholder="$t('lRequiredPlaceholder')">
                        </v-text-field>
                      </template>
                      <v-time-picker width="300" locale="es-ES" v-model="tiempoInicio"
                                    @input="modalTime = false" format="ampm">
                      </v-time-picker>
                    </v-menu>
                  </v-col>
                </v-row>
                <v-row>
                  <!-- Cuadro de texto de descripcion-->
                  <v-col cols="12" md="4">
                    <v-textarea class="text-field-class" outlined rows="1" :counter="150"
                                v-model.trim="editedAlarm.descripcion"
                                :rules="[rules.val.required,rules.val.notEmptyText,rules.maxLengthDescripcion]"
                                :placeholder="$t('lRequiredPlaceholder')" :label="$t('lDescription')"
                    ></v-textarea>
                  </v-col>
                  <!-- Campo de consulta SQL (Posiblemente se acabe cambiando)-->
                  <v-col cols="12" md="8">
                    <v-textarea class="text-field-class" outlined :label="$t('lQuery')"
                                :counter="3000" :placeholder="$t('lRequiredPlaceholder')"
                                rows="1" v-model="editedAlarm.consulta"
                                :rules="[rules.val.required,rules.val.notEmptyText,rules.maxLengthConsulta]">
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
                                  :label="$t('lSubject')" :placeholder="$t('lRequiredPlaceholder')"
                                  v-model="editedAlarm.asunto" :rules="[rules.val.required,rules.val.notEmptyText,
                                  rules.maxLengthAsunto]">
                    </v-text-field>
                  </v-col>
                </v-row>
                <!--<v-row>
                  <v-col>
                    <p>{{ $t("lEmailTemplate") }}</p>
                  </v-col>
                </v-row>-->
                <v-row>
                  <v-col>
                    <quill-editor :options="quillOptions" ref="textEditorPeriodicCreate" v-model="plantillaPeriodic">
                    </quill-editor>
                  </v-col>
                </v-row>
              </v-form>
              <v-row class="py-4 justify-start">
                  <v-btn class="ml-3 mr-5" color="primary" @click="savePeriodicAlarm">{{ $t("bSave") }}</v-btn>
                  <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="cancelSave">{{ $t("bCancel") }}</v-btn>
              </v-row>
          </v-card>
        </v-tab-item>
        <!-- Tabulacion de alarma de evento -->
        <v-tab-item>
          <v-card tile color="background3">
            <v-row class="pb-4 pt-6">
              <h3 class="ml-3" v-if="!editAlarm">{{$t("tNewEventAlarm") }}</h3>
              <h3 class="ml-3" v-else>{{$t("tEditEventAlarm") }}</h3>
            </v-row>
            <v-form ref="eventForm" @submit="saveEventAlarm">
              <v-row justify="space-between">
                <!-- Cuadro de texto de nombre-->
                <v-col cols="12" md="6">
                  <v-autocomplete class="text-field-class" outlined v-model="editedAlarm.nombre"
                                  :rules="[rules.val.required]" :items="nombresEventos" append-icon="mdi-alarm"
                                  :placeholder="$t('lRequiredPlaceholder')" :label="$t('lName')"
                                  @change="changeDescriptionEvent" :disabled="nombresEventos.length ===0"
                  ></v-autocomplete>
                </v-col>
              </v-row>
              <v-row>
                <!-- Cuadro de texto de descripcion-->
                <v-col cols="12" md="12">
                  <v-textarea class="text-field-class" outlined
                              rows="1" :counter="150"
                              v-model="editedAlarm.descripcion"
                              :rules="[
                                  rules.val.required,
                                  rules.val.notEmptyText,
                                  rules.maxLengthDescripcion,
                                ]"
                              :label="$t('lDescription')">
                  </v-textarea>
                </v-col>
              </v-row>
              <v-row class="pb-4">
                <h3 class="ml-3" >{{ $t("tNotificationEmail") }}</h3>
              </v-row>
              <v-row>
                <v-col>
                  <v-text-field class="text-field-class" outlined
                                append-icon="mdi-mail"
                                :label="$t('lSubject')" :placeholder="$t('lRequiredPlaceholder')"
                                v-model="editedAlarm.asunto"
                                :rules="[
                                  rules.val.required,
                                  rules.val.notEmptyText,
                                  rules.maxLengthAsunto,
                                ]">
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
            <v-row class="py-4 justify-start">
              <v-btn class="ml-3 mr-5" color="primary" @click="saveEventAlarm">{{ $t("bSave") }}</v-btn>
              <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="cancelSave">{{ $t("bCancel") }}</v-btn>
            </v-row>
          </v-card>
        </v-tab-item>
      </v-tabs-items>
    </v-card>
  </v-dialog>
  </div>
</template>

<script>
import validations from "@/mixins/validations";
import {alarmaService} from "@/services/mantenimiento/alarma.service";
import {quillEditor} from "vue-quill-editor";
import dateFormatting from "../../mixins/dateFormatting";
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: "FormularioAlarmas",
  mixins:[dateFormatting],
  props: {
    dialog:{type:Boolean},
    plantillaEvent:{type:String},
    plantillaPeriodic:{type:String},
    editAlarm:{type:Boolean},
  },
  components: {
    quillEditor,
    dialogAvisos
  },
  data(){
    return{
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

      tab: null,
      dirtyTextField: false,
      modalTime: false,
      form:true,
      modalDate: false,
      editedAlarm: '',
      fechaInicio: '',
      tiempoInicio: '',
      editedIndex: null,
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
        minNumero: (value) => {return (value && value >= 0 ) || this.$t("lMinValue")
        },
        maxLengthAsunto: (value) => {
          return ((value && value.trim().length <= 100) || this.$t("lMaxLengthDefault"))
        }
      },
      tiposNotificacion: [{ tipo: this.$t("lNotificationTypeEmailSent"), valor: "Mail" }],
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [5, 10, 20, { text: this.$t("lAll"), value: -1 }],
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
            [{ header: 1 }, { header: 2 }],
            [{ list: "ordered" }, { list: "bullet" }],
            [{ script: "sub" }, { script: "super" }],
            [{ indent: "-1" }, { indent: "+1" }],
            [{ direction: "rtl" }],
            [{ size: ["small", false, "large", "huge"] }],
            [{ header: [1, 2, 3, 4, 5, 6, false] }],
            [{ color: [] }, { background: [] }],
            [{ align: [] }],
            ["clean"],
            ["link"],
          ],
        },
        placeholder: "",
      },
    }
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    savePeriodicAlarm(){
      if(this.$refs.periodicForm.validate()){
        this.editedAlarm.plantilla = this.plantillaPeriodic
        this.editedAlarm.tipoAlarma = true
        this.saveItemConfirm()
      }
    },
    saveEventAlarm(){
     if(this.$refs.eventForm.validate()){
       this.editedAlarm.plantilla = this.plantillaEvent
       this.editedAlarm.tipoAlarma = false
       this.editItemConfirm()
     }
    },
    cancelSave(){
      this.openCloseDialog()
    },
    // gestionErrores(error) {
    //   this.gestionAvisos(
    //        "error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"], false, false)
    //   )
    // },
    /**
     * Metodo que resetea las validaciones
     */
    clearValidations() {
      //If any of the forms is undefined (not written in yet) we reset it
      if(this.$refs.periodicForm){
        this.$refs.periodicForm.reset()
      }
      if(this.$refs.eventForm){
        this.$refs.eventForm.reset()
      } 
    },
    openCloseDialog() {
      this.close()
      this.$emit('openCloseDialog')
    },
    /**
     * Metodo que cambia la descripcion del evento, se triggerea cuando se cambia el selector del nombre
     */
    changeDescriptionEvent() {
      if (this.editedAlarm.nombre === this.$t("lModifiedProject"))
        this.editedAlarm.descripcion = this.$t("lDescriptionEventModifiedProject")
      else if (this.editedAlarm.nombre === this.$t("lCreatedProject"))
        this.editedAlarm.descripcion = this.$t("lDescriptionEventCreatedProject")
      else if (this.editedAlarm.nombre === this.$t("lModifiedIA"))
        this.editedAlarm.descripcion = this.$t("lDescriptionEventModifiedIA")
      else
        this.editedAlarm.descripcion = this.$t("lDescriptionEventRejectedIA")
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
     * Metodo que llama al servicio de guardar o ediatr un tipo de proyecto en funcion de si se está en la ventana de guardar o de editar
     */
    sendAlarm() {
      let fecha = this.fechaInicio
      let hora = this.tiempoInicio

      let date = new Date(fecha +","+ hora)
      let time = date.getTime()
      this.editedAlarm.fechaInicio = time

      if (this.editedAlarm.idAlarma === undefined || this.editedAlarm.idAlarma === -1) {
        alarmaService.addAlarma(this.editedAlarm)
            .then(() => {
              console.log('1')
              this.openCloseDialog()
              this.gestionAvisos("success", this.$t("tOkAlert"), this.$t("lRegisterAlert"), false, false);
            })
            .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false,false)
          })
      } else {
        alarmaService
            .updateAlarma(this.editedAlarm)
            .then((response) => {
              console.log(response.data)
              this.openCloseDialog()
              this.gestionAvisos("success", this.$t("tOkAlert"), this.$t("lEditAlert"), false, false)
            })
            .catch((error) => {
              console.log(error.response)
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false,false)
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
  },
  created() {
    this.clearValidations()
  },
  computed: {
    isDark(){
      return this.$vuetify.theme.dark;
    },
  }
}

</script>

<style scoped>
.active-tab-alarm{
  background-color: white;
  border-radius: 10px;
  height: 35px !important;
  margin-top: 7px !important;
  font-weight: bold;
}
.tab-all-alarm:hover{
 background-color: transparent !important;
}
.tab-all-alarm{
  color: #026fc1 !important;
  max-width: 200px !important;
 
}
</style>