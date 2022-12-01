<template>
  <div>
    <componente-cabecera ref="componenteCabecera"
                         :page-title="pageTitle"
                         :search="search"
                         :flag-search="true"
                         :filter-search-function="filterSearchFunction"
                         :flag-filter-active="true"
                         :filter-active-function="getAllValues"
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
    <componente-tabla :elements="filteredElements" 
                      :headers="headers" 
                      :call-edit="editItem"></componente-tabla>
                      
          <!-- Carga de dialog para alta y edición, con texto título y botón personalizado según acción de carga -->
           
            <v-dialog v-model="dialogSave" @click:outside="close" persistent max-width="500px">
              <v-form ref="form">
                <v-card tile color="background3" class="pa-10">
                    <v-row class="pb-4"><h3 class="ml-3">{{ itemDialogTitle }}</h3></v-row>
                      <v-row>
                        <v-col cols="12" md="9">
                          <v-text-field
                              v-model.trim="editedItem.descripcion"
                              :rules="[rules.required,rules.notEmptyText,rules.maxLengthDescripcion]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lDescription')"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="12" md="3">
                        <v-text-field
                            v-model.trim="editedItem.tipo"
                            :rules="[rules.required,rules.notEmptyText]"
                            :placeholder="$t('lRequiredPlaceholder')"
                            :label="$t('lType')"
                        ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row justify="space-between">
                        <v-col cols="12" md="9">
                          <v-text-field
                              v-model.trim="editedItem.clave"
                              :rules="[rules.required,rules.notEmptyText]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lKey')"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="12" md="3">
                        <v-text-field
                            v-model.trim="editedItem.valor"
                            :rules="[rules.required,rules.notEmptyText]"
                            :placeholder="$t('lRequiredPlaceholder')"
                            :label="$t('lValue')"
                        ></v-text-field>
                        </v-col>
                      </v-row>
                  <v-row class="justify-start">
                      <v-btn class="mr-5 ml-3" color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
                      <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="close">{{ $t('bCancel') }}</v-btn>
                  </v-row>
                </v-card>
              </v-form>
            </v-dialog>
           
    </div>
</template>


<script>

import validations from '@/mixins/validations'
import { valoresService } from "@/services/mantenimiento/valores.service";
import componenteTabla from "@/components/ComponenteTabla";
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
  data() {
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

      filtroActivo: true,
      elements: [],
      dialogSave: false,
      search: '',
      rules: {
        validations: validations,
        maxLengthDescripcion: descripcion => {
          return ((descripcion) && (descripcion.trim().length <= 500)) || this.$t('lMaxLengthDefault')
        },
      },
      editedIndex: -1,
      editedItem: {
        idValor: -1,
        descripcion: '',
        tipo: 0,
        clave: '',
        valor: 0,
        idCiaUsuarioAlta: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCiaUsuarioModi: ''
      },
      headers: [
        {text: this.$t('lType'), value: 'tipo', align: 'left', width: '5%',class: "headerTableColor"},
        {text: this.$t('lDescription'), value: 'descripcion', cellClass: 'text-truncate truncate-config', align: 'left', width: 100,class: "headerTableColor"},
        {text: this.$t('lKey'), value: 'clave', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, filterable: true,class: "headerTableColor"},
        {text: this.$t('lValue'), value: 'valor', align: 'left', sortable: false, filterable: false, width: '30%',class: "headerTableColor"},
        { value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%',class: "headerTableColor"}
      ],
      defaultValue: {
        idValor: -1,
        descripcion: '',
        tipo: 0,
        clave: '',
        valor: 0,
        fechaBaja: null,
        fechaAlta: 0,
        fechaModi: 0,
        idCiaUsuarioAlta: '',
        idCiaUsuarioModi:''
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
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    filterSearchFunction(search) {
      this.search = search
    },
    addItem() {
      this.editItem(this.editedItem)
    },
    editItem(item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogSave = true
    },
    deleteItem(item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      console.log(this.editItem)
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
    close() {
      this.dialogSave = false
      this.editedItem = Object.assign({}, this.defaultValue)
      this.editedIndex = -1
      this.clearValidations()
    },
    closeDelete() {
      this.editedItem = Object.assign({}, this.defaultValue)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm() {
      this.deleteValue()
      this.closeDelete()
    },
    saveItemConfirm() {
      if (this.validate()) {
        this.addValue()
        this.close()
      }
    },
    getAllValues () {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')

      this.filtroActivo=this.$refs.componenteCabecera.filterActive
      valoresService.getAllValues(this.filtroActivo)
          .then((response) => {
            this.dialogLoadSpinner = false
            this.elements = response.data
          })
          .catch(() => {
            this.dialogLoadSpinner = false
            this.gestionAvisos(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    deleteValue() {
      valoresService.bajaValues(this.editedItem.idValor)
          .then(() => {
            this.getAllValues()
            this.showSuccessMessage(this.$t('lDeactivateAlert'))
          })
          .catch(() => {
            this.gestionAvisos(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    addValue() {
      if (this.editedItem.idValor === -1) {
        valoresService.createValues(this.editedItem)
            .then(() => {
              this.getAllValues()
              this.showSuccessMessage(this.$t('lRegisterAlert'))
            })
            .catch(() => {
              this.gestionAvisos(error, 'error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            })
      } else {
        console.log(this.editedItem)
        valoresService.updateValues(this.editedItem)
            .then(() => {
              this.getAllValues()
              this.showSuccessMessage(this.$t('lEditAlert'))
            })
            .catch(() => {
              this.gestionAvisos(error, 'error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            })
      }
    },
    validate() {
      return this.$refs.form.validate()
    },
    clearValidations() {
      if (this.$refs.form) {
        return this.$refs.form.reset()
      }
    },
    showErrorMessage() {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
      })
    },
    showSuccessMessage(message) {
      this.$swal({
        icon: 'success',
        title: this.$t('tOkAlert'),
        text: message
      })
    }
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewValue') : this.$t('tEditValue')
    },
    pageTitle() {
      return this.$route.meta.title
    },
    filteredElements(){
      return this.elements.filter((element) => {
          let toSearch = element.descripcion

          return (this.search ? !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : ' ')

        })
    }
  },
  mounted () {
    this.getAllValues()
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

