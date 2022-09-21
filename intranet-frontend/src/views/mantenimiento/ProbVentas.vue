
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
    <componente-cabecera ref="componenteCabecera"
                         :page-title="pageTitle"
                         :search="search"
                         :flag-search="true"
                         :filter-search-function="filterSearchFunction"
                         :flag-filter-active="true"
                         :filter-active-function="toggleFilterCheckbox"
                         :add-function="addItem">
    </componente-cabecera>
    <v-dialog v-model="dialogSave" @click:outside="close" persistent max-width="500px">
      <v-form ref="form">
        <v-card tile color="background3" class="pa-8">
          <v-row><h3 class="ml-6 mb-4 mt-2">{{ itemDialogTitle }}</h3></v-row>
          <div class="py-4">
            <v-container>
              <v-row justify="space-between">
                <v-col cols="12" md="12">
                  <v-text-field  outlined
                                  class="text-field-class"
                                  v-model.trim="editedProbVentas.probabilidad"
                                  :rules="[rules.required,rules.notEmptyText,rules.probability]"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  :label="$t('lProbability')"
                  ></v-text-field>
                </v-col>
              </v-row>
            </v-container>
          </div>
          <v-row class="justify-start">
            <v-col cols="12" md="6" sm="6">
              <v-btn color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
            </v-col>
            <v-col cols="12" md="6" sm="6">
              <v-btn  :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"  @click="close">{{ $t('bCancel') }}</v-btn>
            </v-col>
          </v-row>
        </v-card>
      </v-form>
    </v-dialog>
    <componente-tabla :elements="filteredElements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem"></componente-tabla>
  </div>
</template>

<script>
import { probVentasService } from '@/services/mantenimiento/probVentas.service'
import validations from '@/mixins/validations'
import componenteTabla from "@/components/ComponenteTabla";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  components:{
    componenteTabla,
    ComponenteCabecera,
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
      rules: validations,
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      editedIndex: -1,
      editedProbVentas: {
        idProbabilidadesVentas: -1,
        probabilidad: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModificacion: 0,
        idCiaUsuarioAlta: 0,
        idCiaUsuarioModificacion: 0,
        idCiaUsuarioBaja: 0
      },
      headers: [
        { text: this.$t('lProbability'), value: 'probabilidad', align: 'left', width: '50%',class: "headerTableColor" },
        { value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' ,class: "headerTableColor"}
      ],
      defaultProbVentas: {
        idProbabilidadesVentas: -1,
        probabilidad: '',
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
    filterSearchFunction(search) {
      this.search = search
    },
    /**
     * Crea un nuevo registro en la tabla
     */
    addItem () {
      this.editItem(this.editedProbVentas)
    },
    /**
     * Edita un registro de la tabla
     * @param item item de la tabla
     */
    editItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedProbVentas = Object.assign({}, item)
      this.dialogSave = true
    },
    /**
     * Elimina un registro de la tabla y muestra un mensaje de error o de confirmacion de la eliminacion
     * @param item item que se pretende eliminar
     */
    deleteItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedProbVentas = Object.assign({}, item)
      this.gestionAvisos('question',this.$t('tDeleteItem'),this.$t('lDeleteItem'),
          true, true)
          this.$refs.modalDialog.popUpPromise()
            .then((result) => {
              if (result.isConfirmed) {
                this.deleteItemConfirm(item.idProbabilidadesVenta)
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
      this.editedProbVentas = Object.assign({}, this.defaultProbVentas)
      this.editedIndex = -1
      this.clearValidations()
    },
    /**
     * Cierra el dialogo de eliminar un registro, y resetea las validaciones
     */
    closeDelete () {
      this.editedProbVentas = Object.assign({}, this.defaultProbVentas)
      this.editedIndex = -1
      this.clearValidations()
    },
    /**
     * LLama al metodo de eliminar un registro y cierra ese dialogo
     */
    deleteItemConfirm (idProbabilidadesVenta) {
      this.deleteProbVentas(idProbabilidadesVenta)
      this.closeDelete()
    },
    /**
     * Llama al metodo de guardar/editar un registro y cierra ese dialogo
     */
    saveItemConfirm () {
      if (this.validate()) {
        this.sendProbVentas()
        this.close()
      }
    },
    /**
     * Llama  al servicio de recoger todos las probabilidades de ventas pasandole el filtro correspondiente
     * @param filterActive determina si entran todos las probabilidades de ventas o no
     */
    getProbVentas (filterActive) {
      this.elements = []
      probVentasService.retrieveProbVentas(filterActive)
        .then((response) => {
          this.elements = response.data
          for(let elemento of this.elements)
            elemento.probabilidad = String(elemento.probabilidad + '%')
        })
        .catch((error) => {
          console.log(error)
          this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]),false, false)
        })
    },
    /**
     * Metodo que llama al servicio de eliminar las probabilidades de ventas, mostrando un mensaje si ha ido bien o mal
     */
    deleteProbVentas (idProbabilidadesVenta) {
      probVentasService.deleteProbVentas(idProbabilidadesVenta)
        .then(() => {
          this.getProbVentas(this.filterActive)
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lDeactivateAlert'), false, false)
        })
        .catch((error) => {
          console.log(error)
          this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]),false, false)
        })
    },
    /**
     * Metodo que llama al servicio de guardar o ediatr una probabilidad de venta en funcion de si se esstá en la ventana de guardar o de editar
     */
    sendProbVentas () {
        this.editedProbVentas.probabilidad = Number(this.editedProbVentas.probabilidad.split('%')[0])
      if (this.editedProbVentas.idProbabilidadesVentas === -1) {
        probVentasService.addProbVentas(this.editedProbVentas)
          .then(() => {
            this.getProbVentas(this.filterActive)
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'), false, false)
          })
          .catch((error) => {
            console.log(error)
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]),false, false)
          })
      } else {
        probVentasService.updateProbVentas(this.editedProbVentas)
          .then(() => {
            this.getProbVentas(this.filterActive)
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'), false, false)
          })
          .catch((error) => {
            console.log(error)
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]),false, false)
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
     * Metodo que resetea los requisitos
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
      this.filterActive=this.$refs.componenteCabecera.filterActive
      this.getProbVentas(this.filterActive)
    },
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewSellProbability') : this.$t('tEditSellProbability')
    },
    pageTitle () {
      return this.$route.meta.title
    },
    filteredElements(){
      return this.elements.filter((element) => {
          let toSearch = element.probabilidad

          return (this.search ? !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : ' ')

        })
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  mounted () {
    this.getProbVentas(this.filterActive)
  }
}
</script>
