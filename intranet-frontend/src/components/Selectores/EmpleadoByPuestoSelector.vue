<template>
  <div>
    <v-dialog
        v-model="dialogEmpleadoByPuestoSelector"
        persistent
        max-width="70%"
        hide-overlay
        transition="dialog-bottom-transition"
        @click:outside="cancel">
      <v-card color="background3" class="pa-10">
        <v-row class="pb-4" v-if="pageTitle">
          <h2 class="ml-3">{{this.pageTitle}}</h2>
        </v-row>
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-row>
          <v-col cols="12">
            <v-text-field
                outlined
                class="text-field-class"
                v-model="search"
                append-icon="mdi-magnify"
                :label="$t('lFilter')"
                single-line
                hide-details
            ></v-text-field>
          </v-col>
        </v-row>
        <!-- Componente tabla del selector -->
        <componente-tabla-selecable
                ref="tablaSelecable"
                :headers="headers"
                :elements="empleados"
                :search="search"
                :item-key="itemKey"
                :selection="singleSelection"
                :loading-data="loadingData"
                @saveObjects="saveEmpleados">
        </componente-tabla-selecable>
        <v-row class="mt-4 justificacion-botonera">
            <v-btn
                class="ml-3 mr-4"
                color="primary"
                @click="save">
              {{ $t('bSave') }}
            </v-btn>
            <v-btn
                class="mr-2"
                :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" 
                @click="cancel">
              {{ $t('bCancel') }}
            </v-btn>
        </v-row>
      </v-card>
    </v-dialog>
  </div>
</template>
<script>
import {empleadosService} from '@/services/mantenimiento/empleados.service.js'
import componenteTablaSelecable from '../ComponenteTablaSelecable.vue'

export default {
  name:'empleadoByPuestoSelector',
  components:{
    componenteTablaSelecable
  },  
  props: {
    dialogEmpleadoByPuestoSelector: {
      type: Boolean,
      default: false
    },
    empleadoSelected: null,

    // Multi-selection enable
    singleSelection: {
      type: Boolean,
      default: false
    },

  },
  data () {
    return {
      selectedObject: [],
      empleados: [],
      search: '',
      itemKey: 'idCiaEmpleado',
      loadingData: false,
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      selectedEmpleado: [{}],
      defaultEmpleado: [{}],
      afterSelectionEmpleado: [{}],
      headers: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left', sortable: true, filterable: false, width: 'auto', class:'headerTableColor' },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: true, filterable: true, width: 'auto' , class:'headerTableColor'},
        { text: this.$t('lSurname'), value: 'primerApellido', align: 'left', sortable: true, filterable: true, width: 'auto', class:'headerTableColor' },
        { text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'left', sortable: true, filterable: true, width: 'auto', class:'headerTableColor' },
        { text: this.$t('lEmail'), value: 'email', align: 'left', sortable: true, filterable: false, width: 'auto', class:'headerTableColor' }
      ],
    }
  },
  methods: {
    retrieveEmpleadosByIdPuestoTamSdm () {
      this.loadingData = true
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      empleadosService.getEmployeesByIdPuestoTamSdm(userLogged)
            .then((response) => {
                this.empleados = response.data
                this.loadingData = false
            })
            .catch((error) => {
              this.gestionAvisos("error",this.$t("tErrorAlert"),this.$t("e" + error.response.headers["errorKey"]), false, false);
            })
    },
    cancel(){
      this.$emit('cancel')
      this.search = '';
      this.selectedEmpleado = this.afterSelectionEmpleado
    },
    /**Almacena los elementos traídos desde el hijo */
    saveEmpleados(empleados){
      this.selectedEmpleado = empleados
    },
    save(){
      this.search = '';
      if(this.singleSelection) {
        this.$emit('save', this.selectedEmpleado[0])
        this.afterSelectionEmpleado[0] = this.selectedEmpleado[0]
      }
      else {
        let realSelectedEmpleado = this.selectedEmpleado
        realSelectedEmpleado = realSelectedEmpleado.filter((empleado) => {
          return typeof empleado['idCiaEmpleado'] !== 'undefined'
        })
        this.$emit('save', realSelectedEmpleado)
        this.afterSelectionEmpleado = this.selectedEmpleado
      }
      this.selectedEmpleado = this.defaultEmpleado
    },
  },
  computed: {
    pageTitle () {
      return this.$t('tSelectEmployeeTamSdm')
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  watch: {
    empleadoSelected(newVal) {
      if (newVal) {
        if (this.singleSelection) {
          this.afterSelectionEmpleado[0] = this.selectedEmpleado[0] = newVal
        } else {
          this.afterSelectionEmpleado = this.selectedEmpleado = newVal
        }
      }
    },
    dialogEmpleadoByPuestoSelector(newVal) {
      if (newVal && this.$refs.tablaSelecable) {
        this.$refs.tablaSelecable.selectedObject = []
      }
    }
  },
  
  mounted () {
    this.retrieveEmpleadosByIdPuestoTamSdm()
  }
}
</script>