<template>
  <div>
    <v-dialog v-model="dialogo"
              persistent
              :max-width="ancho"
              @click:outside="cerrarDialogo">
      <v-form ref="form">
        <v-card tile color="background3" class="pa-8">
          <v-row class="pb-4">
            <h3 class="ml-3">{{ titulo }}</h3>
          </v-row>
          <v-row v-if="flagNombre">
            <v-col cols="12" md="12">
              <v-text-field outlined
                            class="text-field-class"
                            v-model.trim="editedItem.nombre"
                            :rules="[rules.validations.required,rules.validations.notEmptyText, rules.maxLengthName]"
                            :placeholder="$t('lRequiredPlaceholder')"
                            :label="$t('lName')"
                            append-icon="mdi-text">
              </v-text-field>
            </v-col>
          </v-row>
          <v-row v-if="flagProbabilidad">
            <v-col cols="12" md="12">
              <v-text-field outlined
                            class="text-field-class"
                            append-icon="mdi-percent"
                            v-model.trim="editedItem.probabilidad"
                            :rules="[rules.validations.required,rules.validations.notEmptyText,rules.validations.probability]"
                            :placeholder="$t('lRequiredPlaceholder')"
                            :label="$t('lProbability')">
              </v-text-field>
            </v-col>
          </v-row>
          <v-row v-if="flagPuestos">
            <v-col cols="12" sm="6">
              <v-text-field outlined 
                            class="text-field-class pt-1"
                            append-icon="mdi-account-tie-outline"
                            v-model.trim="editedItem.nombre"
                            :rules="[rules.validations.required, rules.validations.notEmptyText, rules.maxLengthName]"
                            :placeholder="$t('lRequiredPlaceholder')" 
                            :label="$t('lPosition')">
              </v-text-field>
            </v-col>
            <v-col cols="12" sm="6">
              <v-text-field outlined
                            append-icon="mdi-currency-eur"
                            class="text-field-class pt-1" 
                            v-model.number="editedItem.costeHora"
                            :rules="[(editedItem.conRentabilidad === false) || rules.validations.required, rules.validations.noNegativeValue ]"
                            :label="$t('lCostpHour')" 
                            :placeholder="$t('lRequiredPlaceholder')">
              </v-text-field>
            </v-col>
          </v-row>
          <v-checkbox v-if="flagPuestos"
                      class="mb-3 mt-n4" 
                      v-model="editedItem.conRentabilidad"
                      :label="$t('lWithProfitability')">
          </v-checkbox>
          <v-row v-if="flagAltaRoles">
            <v-col cols="12" md="6" sm="6">
              <v-autocomplete outlined 
                              class="text-field-class"
                              append-icon="mdi-account-tie-outline"
                              :items="roles" 
                              v-model="rolSeleccionado"
                              item-text="label" 
                              item-value="idRol"
                              :label="$t('lSelectRol')" 
                              v-on:change="guardarRolSelector">
              </v-autocomplete>
            </v-col>
            <v-col cols="12" md="6" v-if="rolSeleccionado">
              <v-text-field outlined
                            class="text-field-class"
                            v-model="search"
                            append-icon="mdi-magnify"
                            :label="$t('lFilterEUCode')"
                            single-line
                            hide-details>
              </v-text-field>
            </v-col>
          </v-row>
          <v-row v-if="rolSeleccionado">
            <v-col cols="12" md="12">
              <componente-tabla-selecable :headers="headers"
                                          :elements="elementos"
                                          :search="search"
                                          :item-key="itemKey"
                                          :selection="singleSelection"
                                          @saveObjects="guardarRolesEmpleado">
              </componente-tabla-selecable>
            </v-col>
          </v-row>
          <v-row v-if="flagEditarRoles">
            <v-col v-for="rol in roles" v-bind:key="rol.idRol" class="my-n7" cols="12" md="12">
              <span>
                <v-checkbox v-model="rolSeleccionadoCheck" 
                            :label="rol.label"
                            :value="rol.idRol" 
                            :key="rol.idRol"
                            @change="guardarRolSeleccionadoCheck">
                </v-checkbox>
              </span>
            </v-col>
          </v-row>
          <v-row>
            <v-col cols="12" md="12">
              <v-autocomplete outlined
                              class="text-field-class"
                              :items="directores"
                              :rules="[rules.validations.required]"
                              item-value="idCiaEmpleado"
                              append-icon="mdi-account-tie-outline"
                              v-model.number="editedItem.idCiaDirector"
                              :item-text="item => item.idCiaEmpleado +' - '+ item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido"
                              :label="$t('lDirector')"
                              :placeholder="directorPlaceholder">
              </v-autocomplete>
            </v-col>
          </v-row>
          <v-row>
            <v-col cols="12" md="12">
              <v-autocomplete outlined
                              class="text-field-class"
                              :items="productManagers"
                              item-value="idCiaEmpleado"
                              append-icon="mdi-account-tie-outline"
                              v-model.number="editedItem.idCiaPM"
                              :item-text="item => item.idCiaEmpleado +' - '+ item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido"
                              :label="$t('lProductManager')"
                              :placeholder="pmPlaceholder">
              </v-autocomplete>
            </v-col>
          </v-row>
          <v-row class="justify-start">
              <v-btn class="mr-5 ml-3" color="primary" @click="guardarDatos">{{ $t('bSave') }}</v-btn>
              <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"  @click="cerrarDialogo">{{ $t('bCancel') }}</v-btn>
          </v-row>
        </v-card>
      </v-form>
    </v-dialog>
  </div>
</template>
<script>
import validations from "@/mixins/validations";
import componenteTablaSelecable from "@/components/ComponenteTablaSelecable"

export default {
  components:{
    componenteTablaSelecable
  },
  props:{
    ancho: {type: String},
    cerrar: {type: Function},
    dialogo: {type: Boolean},
    directores: {type: Array},
    directorPlaceholder: {type: String},
    headers: {type: Array},
    itemPorDefecto: {type: Object},
    itemKey: {type: String},
    guardar: {type: Function},
    productManagers: {type: Array},
    pmPlaceholder: {type: String},
    roles: {type: Array},
    singleSelection: {type: Boolean},
    titulo: {type: String},
    // Flags 
    flagNombre: {type: Boolean},
    flagProbabilidad: {type: Boolean},
    flagPuestos: {type: Boolean},
    flagAltaRoles: {type: Boolean},
    flagEditarRoles: {type: Boolean},
  },
  data () {
    return{
      editedItem: {},
      editedIndex: -1,
      elementos: [],
      rolSeleccionado: '',
      rolSeleccionadoCheck: [],
      rules: {
        validations: validations,
        maxLengthName: value => {
          return (!value || (value) && (value.trim().length <= 50)) || this.$t('lMaxLengthDefault')
        },
        maxLengthNameTipoAct: value => {
          return ((value) && (value.trim().length <= 100)) || this.$t('lMaxLengthDefault')
        },
      },
      search: '',
    }
  },
  methods: {
    guardarDatos() {
      if (this.validar()) {
        this.$emit('guardarDatos', this.editedItem)
        this.cerrarDialogo()
      }
    },
    cerrarDialogo() {
      this.dialogSave = false
      this.editedItem = Object.assign({}, this.itemPorDefecto)
      this.editedIndex = -1
      this.elementos = []
      this.rolSeleccionado = ''
      this.rolSeleccionadoCheck = []
      this.search = ''
      this.limpiarValidacion()
      this.cerrar()
    },
    /**
     * Metodo que valida los requisitos
     */
    validar () {
      return this.$refs.form.validate()
    },
    /**
     * Metodo que resetea los requisitos
     */
    limpiarValidacion () {
      return this.$refs.form.reset()
    },
    guardarRolSelector(){
      this.$emit('guardarRolSelector', this.rolSeleccionado)
    },
    guardarRolesEmpleado(empleados){
      this.$emit('guardarRolesEmpleado', empleados)
    },
    guardarRolSeleccionadoCheck(){
      this.$emit('guardarRolSeleccionadoCheck', this.rolSeleccionadoCheck)
    }
  },
  computed: {
    isDark(){
      return this.$vuetify.theme.dark
    },
  }
}
</script>
