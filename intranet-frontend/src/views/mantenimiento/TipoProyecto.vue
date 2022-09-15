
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
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h2>{{this.pageTitle}}</h2>
    </div>
    <div class="ma-5" >
      <v-card tile elevation="1" color="background2">
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field
              outlined
              class="text-field-class mr-6"
              v-model="search"
              append-icon="mdi-magnify"
              :label="$t('lFilter')"
              single-line
              hide-details
          ></v-text-field>
          <v-checkbox
              v-model="filterActive"
              hide-details
              class="mb-4"
              :label="$t('lSeeActive')"
              @change="toggleFilterCheckbox"
          ></v-checkbox>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-tooltip content-class="custom-tooltip" top>
            <template v-slot:activator="{ attrs }">
              <v-btn
                  right
                  hide-details
                  color="primary"
                  v-bind="attrs"
                  @click="addItem()"
              >{{ $t('bAdd') }}
              </v-btn>
            </template>
          </v-tooltip>
        </v-card-title>

        <!-- Data table con configuración de cabeceras, elementos, filtro de búsqueda, loading y texto de carga y de footer personalizados-->
        <v-data-table
            :headers="headers"
            :items="elements"
            :search="search"
            :loading="this.elements.length === 0"
            :loading-text="$t('lLoading')"
            sort-by="nombre"
            :footer-props="footerProps"
        >
          <!-- Carga de dialog para alta y edición, con texto título y botón personalizado según acción de carga -->
          <template v-slot:top>
            <v-dialog v-model="dialogSave" @click:outside="close" persistent max-width="35%">
              <v-form ref="form">
                <v-card tile>
                  <v-card-title>
                    <span class="headline">{{ itemDialogTitle }}</span></v-card-title>
                  <v-card-text>
                    <v-container>
                      <v-row justify="space-between">
                        <v-col
                            cols="12"
                            md="12"
                        >
                          <v-text-field
                              outlined
                              class="text-field-class mr-6"
                              v-model.trim="editedProjectType.nombre"
                              :rules="[rules.validations.required,rules.validations.notEmptyText,rules.maxLengthNombre]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lName')"
                          ></v-text-field>
                        </v-col>
                      </v-row>
                    </v-container>
                  </v-card-text>

                  <v-card-actions>
                    <v-spacer></v-spacer>
                    <v-btn color="primary" @click="close">{{ $t('bCancel') }}</v-btn>
                    <v-btn color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
                    <v-spacer></v-spacer>
                  </v-card-actions>
                </v-card>
              </v-form>
            </v-dialog>
          </template>

          <!-- Personalización de columna de acciones con los botones de edición y baja -->
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip content-class="custom-tooltip" top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    :color="item.fechaBaja? 'secondary':'primary'"
                    :disabled="item.fechaBaja?true:false"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                    @click="editItem(item)"
                >
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t('ttEdit') }}</span>
            </v-tooltip>
            <v-tooltip content-class="custom-tooltip" top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    :color="item.fechaBaja? 'secondary':'error'"
                    :disabled="item.fechaBaja?true:false"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                    @click="deleteItem(item)"
                >
                  mdi-delete
                </v-icon>
              </template>
              <span>{{ $t('ttDeactivate') }}</span>
            </v-tooltip>
          </template>

          <!-- Personalización de footer de tabla para locale -->
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>
      </v-card>
    </div>
  </div>
</template>

<script>
import { tiposProyectosService } from '@/services/mantenimiento/tipoProyectos.service.js'
import validations from '@/mixins/validations'
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  components:{
    dialogAvisos
  },
  data () {
    return {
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
      elements: [],
      dialogSave: false,
      search: '',
      rules: {
        validations,
        maxLengthNombre: value => {
          return (!value || (value) && (value.trim().length <= 50)) || this.$t('lMaxLengthDefault')
        }
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      editedIndex: -1,
      editedProjectType: {
        idTipoProyecto: -1,
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModificacion: 0,
        idCiaUsuarioAlta: 0,
        idCiaUsuarioModificacion: 0,
        idCiaUsuarioBaja: 0
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', align: 'left', width: '50%' ,class: "headerTableColor"},
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' ,class: "headerTableColor"}
      ],
      defaultProjectType: {
        idTipoProyecto: -1,
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModificacion: 0,
        idCiaUsuarioAlta: 0,
        idCiaUsuarioModificacion: 0,
        idCiaUsuarioBaja: 0
      }
    }
  },
  methods: {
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
    /**
     * Crea un nuevo registro en la tabla
     */
    addItem () {
      this.editItem(this.editedProjectType)
    },
    /**
     * Edita un registro de la tabla
     * @param item item de la tabla
     */
    editItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedProjectType = Object.assign({}, item)
      this.dialogSave = true
    },
    /**
     * Elimina un registro de la tabla y muestra un mensaje de error o de confirmacion de la eliminacion
     * @param item item que se pretende eliminar
     */
    deleteItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedProjectType = Object.assign({}, item)
      this.gestionAvisos('question',this.$t('tDeactivateItem'),this.$t('lDeactivateItem'),
          true, true)
          this.$refs.modalDialog.popUpPromise()
              .then((result) =>
                {
                  if (result.isConfirmed) {
                    this.deleteItemConfirm()
                  } else if (result.isDismissed) {
                    this.closeDelete()
                  }
                })
    },
    /**
     * Cierra el dialogo de guardar/editar un registro
     */
    close () {
      this.dialogSave = false
      this.editedProjectType = Object.assign({}, this.defaultProjectType)
      this.editedIndex = -1
      this.clearValidations()
    },
    /**
     * Cierra el dialogo de eliminar un registro, y resetea las validaciones
     */
    closeDelete () {
      this.editedProjectType = Object.assign({}, this.defaultProjectType)
      this.editedIndex = -1
      this.clearValidations()
    },
    /**
     * LLama al metodo de eliminar un registro y cierra ese dialogo
     */
    deleteItemConfirm () {
      this.deleteProjectType()
      this.closeDelete()
    },
    /**
     * Llama al metodo de guardar/editar un registro y cierra ese dialogo
     */
    saveItemConfirm () {
      if (this.validate()) {
        this.sendProjectType()
        this.close()
      }
    },
    /**
     * Llama  al servicio de recoger todos los tipos de proyecto pasandole el filtro correspondiente
     * @param filterActive determina si entran todos los tipos de proyecto o no
     */
    getProjectTypes (filterActive) {
      this.elements = []
      tiposProyectosService.retrieveTiposProyectos(filterActive)
          .then((response) => {
            this.elements = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },

    /**
     * Metodo que llama al servicio de eliminar los tipos de proyecto, mostrando un mensaje si ha ido bien o mal
     */
    deleteProjectType () {
      tiposProyectosService.deleteTipoProyecto(this.editedProjectType.idTipoProyecto)
          .then(() => {
            this.getProjectTypes(this.filterActive)
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    /**
     * Metodo que llama al servicio de guardar o ediatr un tipo de proyecto en funcion de si se esstá en la ventana de guardar o de editar
     */
    sendProjectType () {
      if (this.editedProjectType.idTipoProyecto === -1) {
        tiposProyectosService.addTipoProyecto(this.editedProjectType)
            .then(() => {
              this.getProjectTypes(this.filterActive)
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            })
      } else {
        tiposProyectosService.updateTipoProyecto(this.editedProjectType)
            .then(() => {
              this.getProjectTypes(this.filterActive)
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            })
      }
    },
    /**
     * Metodo que valida los requisitos
     * @returns {*}
     */
    validate () {
      return this.$refs.form.validate()
    },
    /**
     * Metodo que resetea las validaciones
     * @returns {*}
     */
    clearValidations () {
      if (this.$refs.form) {
        return this.$refs.form.reset()
      }
    },
    /**
     * Metodo que si se actualiza el check del filtro se vuelve a llamar al metodo
     */
    toggleFilterCheckbox () {
      this.getProjectTypes(this.filterActive)
    },
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewProjectType') : this.$t('tEditProjectType')
    },
    pageTitle () {
      return this.$route.meta.title
    }
  },
  mounted () {
    this.getProjectTypes(this.filterActive)
  }
}
</script>
