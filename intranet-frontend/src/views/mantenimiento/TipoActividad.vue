<template>
  <div>
    <componente-cabecera ref="componenteCabecera"
                         :page-title="pageTitle"
                         :search="search"
                         :flag-search="true"
                         :filter-search-function="filterSearchFunction"
                         :flag-filter-active="true"
                         :filter-active-function="toggleFilterCheckbox"
                         :add-function="addItem">
    </componente-cabecera>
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
    <v-dialog v-model="dialogSave" @click:outside="close" persistent max-width="500px">
      <v-form ref="form">
        <v-card tile color="background3" class="pa-10">
          <v-row class="pb-4">
            <h3 class="ml-3">{{ itemDialogTitle }}</h3>
          </v-row>
          <v-row>
            <v-col cols="12" md="12">
              <v-text-field
                outlined
                class="text-field-class"
                append-icon="mdi-text"
                v-model.trim="editedItem.nombre"
                :rules="[rules.validations.required,rules.validations.notEmptyText,rules.maxLengthName, rules.validations.alphanumericPlus]"
                :placeholder="$t('lRequiredPlaceholder')"
                :label="$t('lActivity')"
              ></v-text-field>
            </v-col>
          </v-row>
          <v-row class="justify-start">
              <v-btn class="mr-5 ml-3" color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
              <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"  @click="close">{{ $t('bCancel') }}</v-btn>
          </v-row>
        </v-card>
      </v-form>
    </v-dialog>
    <componente-tabla v-if="filteredElements && filteredElements.length > 0" :elements="filteredElements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem"></componente-tabla>
  </div>
</template>

<script>
import { tipoActividadService } from '@/services/mantenimiento/tipoActividades.service'
import validations from '@/mixins/validations'
import componenteTabla from "@/components/ComponenteTabla"
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  components:{
    componenteTabla,
    ComponenteCabecera,
    LoadSpinner,
    dialogAvisos
  },
  data () {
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
      elements: [],
      dialogSave: false,
      search: '',
      rules: {
        validations: validations,
        maxLengthName: value => {
          return ((value) && (value.trim().length <= 100)) || this.$t('lMaxLengthDefault')
        },
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      editedIndex: -1,
      editedItem: {
        nombre: '',
        idTipoActividad: -1,
        idCiaUsuarioAlta: -1
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: 100,class: "headerTableColor" },
        { value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' ,class: "headerTableColor"}
      ],
      defaultActivity: {
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idTipoActividad: -1,
        idCiaUsuarioAlta: -1,
        idCiaUsuarioModi: -1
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
    addItem () {
      this.editItem(this.editedItem)
    },
    editItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogSave = true
    },
    deleteItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.gestionAvisos('question',this.$t('tDeactivateItem'),this.$t('lDeactivateItem'),
          true, true)
          this.$refs.modalDialog.popUpPromise()
              .then((result) => {
                if (result.isConfirmed) {
                  this.deleteItemConfirm()
                } else if (result.isDismissed) {
                  this.closeDelete()
                }
              })
    },
    close () {
      this.dialogSave = false
      this.editedItem = Object.assign({}, this.defaultActivity)
      this.editedIndex = -1
      this.clearValidations()
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultActivity)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm () {
      this.deleteActivity()
      this.closeDelete()
    },
    saveItemConfirm () {
      if (this.validate()) {
        this.sendActivity()
        this.close()
      }
    },
    getActivities (filterActive) {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')

      this.filterActive=filterActive
      this.elements = []
      tipoActividadService.retrieveActivities(this.filterActive)
        .then((response) => {
          this.elements = response.data
          this.dialogLoadSpinner = false
        })
        .catch((error) => {
          this.dialogLoadSpinner = false
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    deleteActivity () {
      tipoActividadService.deleteActivity(this.editedItem.idTipoActividad)
        .then(() => {
          this.getActivities(this.filterActive)
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'), false, false)
        })
        .catch((error) => {
          this.gestionAvisos( 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    sendActivity () {
      if (this.editedItem.idTipoActividad === -1) {
        tipoActividadService.addActivity(this.editedItem)
          .then(() => {
            this.getActivities(this.filterActive)
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)

          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
      } else {
        tipoActividadService.updateActivity(this.editedItem)
          .then(() => {
            this.getActivities(this.filterActive)
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
      }
    },
    validate () {
      return this.$refs.form.validate()
    },
    clearValidations () {
      if (this.$refs.form) {
        return this.$refs.form.reset()
      }
    },
    toggleFilterCheckbox () {
      this.filterActive=this.$refs.componenteCabecera.filterActive
      this.getActivities(this.filterActive)
    },
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewActivity') : this.$t('tEditActivity')
    },
    pageTitle: function () {
      return this.$route.meta.title
    },
    filteredElements(){
      return this.elements.filter((element) => {
          let toSearch = element.nombre

          return (this.search ? !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : ' ')

        })
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  mounted () {
    this.getActivities(this.filterActive)
  }
}
</script>
