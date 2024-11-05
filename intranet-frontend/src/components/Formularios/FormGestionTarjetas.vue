<template>
  <div justify="center">
    <v-dialog v-model="dialogTarjeta" @click:outside="closeTarjeta" persistent width="50%"
              content-class="dialog-class" height="360px">

      <v-card color="background3" class="pa-8">
        <v-card-title>
          <v-row class="mb-3">
            <h2 class="ml-3">{{ titleTarjeta }}</h2>
          </v-row>
        </v-card-title>
        <v-card-text>
          <v-form ref="form">


            <v-row v-if="isEditEmpleado">
              <v-col cols="6">
                <v-text-field
                    v-model="editedTarjeta.idCiaEmpleado"
                    outlined
                    class="text-field-class"
                    :label="$t('lCode')"
                    append-icon="mdi-numeric"
                    :disabled="true"
                ></v-text-field>
              </v-col>
              <v-col cols="6">
                <v-text-field
                    class="text-field-class"
                    outlined
                    :value="formatDate(editedTarjeta.fechaAltaTarjeta)"
                    :label="$t('lEmployeeJoiningDate')"
                    append-icon="event"
                    :disabled="true"
                ></v-text-field>
              </v-col>
            </v-row>
            <v-row v-if="isNewEmpleado || isEditEmpleado">
              <v-col cols="6" v-if="isNewEmpleado">
                <v-text-field class="text-field-class" outlined :value="selectedId[0]"
                              :label="$t('lEmployee')" :rules="[rules.val.required]"
                              readonly append-icon="mdi-magnify" @click="openDialogEmpleados()"
                              :placeholder="$t('lRequiredPlaceholder')">
                </v-text-field>
              </v-col>
              <v-col cols="6" v-if="isEditEmpleado">
                <v-text-field
                    v-model="editedTarjeta.descripcion"
                    outlined
                    class="text-field-class"
                    :label="$t('lDescription')"
                    append-icon="mdi-account-outline"
                    :disabled="true"
                ></v-text-field>
              </v-col>
              <v-col cols="6">
                <v-autocomplete class="text-field-class" outlined
                                v-model="editedTarjeta.procedencia" :items="offices"
                                :item-text="item => item.nombre" @change='changeOffice'
                                item-value="idOficina" :label="$t('lOffice')"
                                :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
                                append-icon="mdi-office-building-marker-outline">
                </v-autocomplete>
              </v-col>
            </v-row>
            <v-row v-if="isNewEmpleado || isEditEmpleado">
              <v-col cols="12">
                <v-text-field class="text-field-class" outlined v-model="editedTarjeta.tarjeta"
                              :label="$t('lCard')" :rules="[rules.val.required,rules.maxLength50]"
                              :placeholder="$t('lRequiredPlaceholder')" append-icon="mdi-smart-card-outline">
                </v-text-field>
              </v-col>
            </v-row>
            <v-row v-if="isNewEmpleado || isEditEmpleado">
                <v-tooltip content-class="custom-tooltip" top>
                  <template v-slot:activator="{ on }">
                    <div v-on="on">
                      <v-checkbox class="mt-0 ml-3" v-model="editedTarjeta.accesoCPD"
                                  :label="$t('lAccessCPD')"
                                  :disabled="editedTarjeta.procedencia === 'Cuenca' || checksCPDAlmacenDisabled"
                                  style="width: fit-content">
                      </v-checkbox>
                    </div>
                  </template>
                  <span>{{ $t('tAccessCPDOnlyMadrid') }}</span>
                </v-tooltip>
                <v-tooltip content-class="custom-tooltip" top>
                  <template v-slot:activator="{ on }">
                    <div v-on="on">
                      <v-checkbox class="mt-0 ml-5" v-model="editedTarjeta.accesoAlmacen"
                                  :label="$t('lAccessAlmacen')"
                                  :disabled="editedTarjeta.procedencia === 'Cuenca' || checksCPDAlmacenDisabled"
                                  style="width: fit-content">
                      </v-checkbox>
                    </div>
                  </template>
                  <span>{{ $t('tAccessAlmacenOnlyMadrid') }}</span>
                </v-tooltip>
            </v-row>
            <v-row v-if="isNewEmpleado">
              <v-col class="text-center pa-3 e red--text">
                {{ $t('tMessageCard') }}
              </v-col>
            </v-row>





            <v-row v-if="isNewInvitado || isEditInvitado">
              <v-col cols="6">
                <v-autocomplete v-model="editedTarjeta.tipoTarjeta" :items="tipoTarjeta"
                                :item-text="item => item.nombre"
                                item-value="tipoTarjeta" :label="$t('lCardType')"
                                :placeholder="$t('lRequiredPlaceholder')"
                                :rules="[rules.val.required]" append-icon="mdi-graph-outline"
                                outlined class="text-field-class" @change="tipoTarjetaChangeAdd()">
                </v-autocomplete>
              </v-col>
              <v-col cols="6">
                <v-text-field class="text-field-class" outlined v-model="editedTarjeta.descripcion"
                              :rules="[rules.val.required,rules.maxLength100]"
                              :label="$t('lDescription')" :placeholder="$t('lRequiredPlaceholder')"
                              append-icon="mdi-account-outline">
                </v-text-field>
              </v-col>
            </v-row>
            <v-row v-if="isNewInvitado || isEditInvitado">
              <v-col cols="6" class="">
                <v-text-field class="text-field-class" outlined v-model="editedTarjeta.tarjeta"
                              :label="$t('lCard')" :rules="[rules.val.required,rules.maxLength50]"
                              :placeholder="$t('lRequiredPlaceholder')" :disabled="isEditInvitado"
                              append-icon="mdi-smart-card-outline">
                </v-text-field>
              </v-col>
              <v-col cols="6">
                <v-autocomplete v-model="editedTarjeta.procedencia" :items="offices" :disabled="isEditInvitado"
                                :item-text="item => item.nombre" item-value="idOficina" :label="$t('lOffice')"
                                :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
                                append-icon="mdi-office-building-marker-outline" class="text-field-class" outlined
                ></v-autocomplete>
              </v-col>
            </v-row>
            <v-row v-if="isNewInvitado || isEditInvitado">
              <v-col cols="6">
                <v-menu
                    v-model="modalFechaInicio"
                    :close-on-content-click="false"
                    :nudge-right="40"
                    transition="scale-transition"
                    offset-y
                    min-width="350px"
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field
                        class="text-field-class"
                        outlined
                        :value="formatDate(editedTarjeta.fechaAltaTarjeta)"
                        :rules="[rules.val.required]"
                        :placeholder="$t('lRequiredPlaceholder')"
                        :disabled="disablefechaAltaTarjeta || isEditInvitado"
                        append-icon="event"
                        :label="$t('lEmployeeJoiningDate')"
                        readonly
                        v-bind="attrs"
                        v-on="on"
                        @click:append="on.click"
                    ></v-text-field>
                  </template>
                  <v-date-picker
                      @input="modalFechaInicio = false"
                      v-model="editedTarjeta.fechaAltaTarjeta"
                      :max="editedTarjeta.fechaBajaTarjeta"
                      width="350px"
                      locale="es-ES"
                      :first-day-of-week="1"
                  >
                  </v-date-picker>
                </v-menu>
              </v-col>

              <v-col cols="6">
                <v-menu
                    v-model="modalFechaFin"
                    :close-on-content-click="false"
                    :nudge-right="40"
                    transition="scale-transition"
                    offset-y
                    min-width="350px"
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field
                        class="text-field-class"
                        outlined
                        :value="formatDate(editedTarjeta.fechaBajaTarjeta)"
                        :rules="!disablefechaBajaTarjeta ? [rules.val.required]:[]"
                        :placeholder="$t('lRequiredPlaceholder')"
                        :disabled="editedTarjeta.tipoTarjeta !== 'Temporal' || disablefechaBajaTarjeta"
                        append-icon="event"
                        :label="$t('lEmployeeLeavingDate')"
                        readonly
                        v-bind="attrs"
                        v-on="on"
                    ></v-text-field>
                  </template>
                  <v-date-picker
                      @input="modalFechaFin = false"
                      v-model="editedTarjeta.fechaBajaTarjeta"
                      :min="now > editedTarjeta.fechaAltaTarjeta ? now : editedTarjeta.fechaAltaTarjeta"
                      width="350px"
                      locale="es-ES"
                      :first-day-of-week="1"
                  >
                  </v-date-picker>
                </v-menu>
              </v-col>
            </v-row>


          </v-form>
        </v-card-text>
        <v-card-actions class="mr-4">
          <v-row class="justificacion-botonera">
            <v-btn class="mr-2" color="primary" @click="saveTarjeta">{{ $t('bSave') }}</v-btn>
            <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="closeTarjeta">
              {{ $t('bCancel') }}
            </v-btn>
          </v-row>
        </v-card-actions>
      </v-card>

    </v-dialog>
    <!-- Dialog de seleccion de empleado-->
    <empleado-selector v-if="isNewEmpleado"
                       :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                       :singleSelection="true"
                       @cancel="dialogEmpleadoSelector = false"
                       @save="saveEmpleadoSelector"
                       class="elevation-2">
    </empleado-selector>
  </div>
</template>

<script>
import dateFormatting from "@/mixins/dateFormatting";
import validations from "@/mixins/validations";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import EmpleadoSelector from "@/components/Selectores/EmpleadoSelector";

export default {
  name: "FormGestionTarjetas",

  mixins: [dateFormatting],
  components: {
    EmpleadoSelector,
  },

  props: {
    dialogTarjeta: {type: Boolean, required: true},
    isNewInvitado: {type: Boolean, default: false},
    isEditInvitado: {type: Boolean, default: false},
    isNewEmpleado: {type: Boolean, default: false},
    isEditEmpleado: {type: Boolean, default: false},
    titleTarjeta: {type: String, required: true},
    editedTarjeta: {type: Object},
  },

  data() {
    return {
      modalFechaInicio: false,
      modalFechaFin: false,
      now: null,

      // Ids of selected employees
      selectedId: [],
      disablefechaAltaTarjeta: true,
      disablefechaBajaTarjeta: false,
      checksCPDAlmacenDisabled: false,

      // Dialog of empleadoSelector
      dialogEmpleadoSelector: false,

      tarjeta: {},
      offices: ['Madrid', 'Cuenca'],
      tipoTarjeta: ['Temporal', 'Permanente'],

      // Rules of validation
      rules: {
        val: validations,
        maxLength100: value => {
          return (!value || (value) && (value.trim().length <= 100)) || this.$t('lMaxLengthDefault')
        },
        maxLength50: value => {
          return (!value || (value) && (value.trim().length <= 50)) || this.$t('lMaxLengthDefault')
        },
      },
    }
  },

  methods: {
    // FUNCIONES SELECTOR EMPLEADOS //
    openDialogEmpleados() {
      this.selectedId = []
      this.dialogEmpleadoSelector = true
    },

    saveEmpleadoSelector(empleados) {
      let idCiaEmpleadoLogged=JSON.parse(this.$store.getters.user).idCiaEmpleado;
      this.selectedId = []
      if (typeof empleados[0].idCiaEmpleado !== "undefined") {
        empleadosService.getEmployeesByIdCia(empleados[0].idCiaEmpleado,idCiaEmpleadoLogged)
            .then((response) => {
              this.employee = response.data
              if (this.employee.editedTarjeta != null) {
                this.editedTarjeta.descripcion = "Cesion Temporal. La tiene el empleado: " + this.employee.nombre + ' ' + this.employee.primerApellido + ' '
                    + this.employee.segundoApellido + " (" + this.employee.tarjeta + ")"
              } else {
                this.editedTarjeta.descripcion = "Cesion Temporal. La tiene el empleado: " + this.employee.nombre + ' ' + this.employee.primerApellido + ' '
                    + this.employee.segundoApellido
              }
            })
        this.selectedId.push(empleados[0].idCiaEmpleado + ' - ' + empleados[0].nombre + ' ' + empleados[0].primerApellido + ' ' + empleados[0].segundoApellido)
        this.editedTarjeta.idCiaEmpleado = empleados[0].idCiaEmpleado
      }
      this.dialogEmpleadoSelector = false
    },

    // FUNCIONES TARJETAS //
    saveTarjeta() {
      if (this.$refs.form.validate()) {
        this.$emit('saveTarjeta', this.editedTarjeta)
        this.closeTarjeta()
      }
    },

    closeTarjeta() {
      this.disablefechaAltaTarjeta = true
      this.disablefechaBajaTarjeta = false
      this.checksCPDAlmacenDisabled = false
      this.$refs.form.reset()
      this.$emit('cancel')
    },

    tipoTarjetaChangeAdd() {
      if (this.editedTarjeta.tipoTarjeta === 'Permanente') {
        this.disablefechaAltaTarjeta = false
        this.disablefechaBajaTarjeta = true
        this.editedTarjeta.fechaBajaTarjeta = null
      } else {
        this.disablefechaBajaTarjeta = true
        this.disablefechaBajaTarjeta = false
        this.disablefechaAltaTarjeta = false
      }
    },

    changeOffice() {
      if (this.editedTarjeta.procedencia === 'Cuenca') {
        this.editedTarjeta.accesoAlmacen = this.editedTarjeta.accesoCPD = false
        this.checksCPDAlmacenDisabled = true
      } else {
        this.checksCPDAlmacenDisabled = true
        this.checksCPDAlmacenDisabled = false
      }
    },

    formatDate(date) {
      if (date != null) {
        this.d = new Date(date);
        this.month = '' + (this.d.getMonth() + 1);
        this.day = '' + this.d.getDate();
        this.year = this.d.getFullYear();
        if (this.month.length < 2) {
          this.month = '0' + this.month;
        }
        if (this.day.length < 2) {
          this.day = '0' + this.day;
        }
        return [this.day, this.month, this.year].join('.');
      } else {
        return null;
      }
    },
    dateNow() {
      this.now = new Date();
      this.month = '' + (this.now.getMonth() + 1);
      this.day = '' + this.now.getDate();
      this.year = this.now.getFullYear();

      if (this.month.length < 2) {
        this.month = '0' + this.month;
      }
      if (this.day.length < 2) {
        this.day = '0' + this.day;
      }
      this.now = [this.year, this.month, this.day].join('-')

    },
  },
  mounted() {
    this.dateNow()
  },
  computed: {
    isDark() {
      return this.$vuetify.theme.dark;
    },
  }
}
</script>

<style>
.v-date-picker-table .v-btn {
  padding: 4px 8px !important; /* Ajusta el padding para reducir el tamaño */
}

.v-date-picker-table .v-btn:hover {
  background-color: transparent !important; /* Elimina el fondo en hover */
  box-shadow: none !important; /* Evita que haya sombra en hover */
  padding: 4px 8px !important; /* Mantiene el padding reducido en hover */
}
</style>

