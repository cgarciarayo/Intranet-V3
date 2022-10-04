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
    <componente-cabecera  ref="componenteCabecera"
                          :page-title="pageTitle" 
                          :search="search" 
                          :filter-search-function="filterSearchFunction"
                          :flag-filter-active="true"
                          :filter-active-function="toggleFilterCheckbox" 
                          :flag-search="true"
                          :add-function="addItem">
    </componente-cabecera>
    <v-dialog v-model="dialogSave" @click:outside="close" persistent max-width="500px">
      <v-form ref="form">
        <v-card tile color="background3" class="pa-8">
          <v-row>
            <h3 class="ml-6 mb-4 mt-2">{{ itemDialogTitle }}</h3>
          </v-row>
          <div class="py-4">
            <v-container>
              <v-row justify="space-between">
                <v-col cols="12" md="12">
                  <v-text-field class="text-field-class" outlined
                                v-model.trim="editedItem.nombre"
                                :rules="[rules.validations.required, rules.validations.notEmptyText, rules.maxLengthName]"
                                :placeholder="$t('lRequiredPlaceholder')"
                                :label="$t('lCommitment')"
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
              <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"  @click="close">{{ $t('bCancel') }}</v-btn>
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
import { compromisosService } from '@/services/mantenimiento/compromisos.service'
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
      rules: {
        validations: validations,
        maxLengthName: value => {
          return ((value) && (value.trim().length <= 30)) || this.$t('lMaxLengthDefault')
        },
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      editedIndex: -1,
      editedItem: {
        nombre: '',
        idCompromiso: -1
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: 100,class: "headerTableColor" },
        {  value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%',class: "headerTableColor" }
      ],
      defaultCommitment: {
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCompromiso: -1,
        idCiaUsuarioAlta: '',
        idCiaUsuarioModi: ''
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
      this.gestionAvisos('question',this.$t('tDeactivateItem'), this.$t('lDeactivateItem'),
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
      this.editedItem = Object.assign({}, this.defaultCommitment)
      this.editedIndex = -1
      this.clearValidations()
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultCommitment)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm () {
      this.deleteCommitment()
      this.closeDelete()
    },
    saveItemConfirm () {
      if (this.validate()) {
        this.sendCommitment()
        this.close()
      }
    },
    getCommitments (filterActive) {

      this.elements = []
      compromisosService.retrieveCommitments(filterActive)
        .then((response) => {
          this.elements = response.data
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    deleteCommitment () {
      compromisosService.deleteCommitment(this.editedItem.idCompromiso)
        .then(() => {

          this.getCommitments(this.filterActive)
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'), false, false)
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    sendCommitment () {
      if (this.editedItem.idCompromiso === -1) {
        compromisosService.addCommitment(this.editedItem)
          .then(() => {
            this.getCommitments(this.filterActive)
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
      } else {
        compromisosService.updateCommitment(this.editedItem)
          .then(() => {
            this.getCommitments(this.filterActive)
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
      this.getCommitments(this.filterActive)
    },
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewCommitment') : this.$t('tEditCommitment')
    },
    pageTitle () {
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
    this.getCommitments(this.filterActive)
  }
}
</script>

<style>
tbody tr:nth-of-type(odd) {
   background-color: rgba(0, 0, 0, .03) !important;
}

.v-data-table > .v-data-table__wrapper > table > thead > tr > th
{
   font-size: 18px !important;
}


:focus {
    outline: none;
}

</style>
