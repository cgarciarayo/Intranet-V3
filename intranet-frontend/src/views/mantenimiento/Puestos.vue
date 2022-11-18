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
                         :flag-search="true"
                         :filter-search-function="filterSearchFunction"
                         :flag-filter-active="true"
                         :filter-active-function="toggleFilterCheckbox"
                         :add-function="addItem">
    </componente-cabecera>
    <v-dialog v-model="dialogSave" @click:outside="close" persistent max-width="500px">
      <v-form ref="form">
        <v-card tile color="background3" class="pa-10">
          <v-row class="pb-4"><h3 class="ml-3">{{ itemDialogTitle }}</h3></v-row>
          <v-row>
            <v-col cols="12" md="6" sm="6">
              <v-text-field outlined class="text-field-class"
                            append-icon="mdi-account-tie-outline"
                            v-model.trim="editedItem.nombre"
                            :rules="[rules.validations.required, rules.validations.notEmptyText, rules.maxLengthName]"
                            :placeholder="$t('lRequiredPlaceholder')" :label="$t('lPosition')">
              </v-text-field>
            </v-col>
            <v-col cols="12" md="6" sm="6">
              <v-text-field outlined
              append-icon="mdi-currency-eur"
                            class="text-field-class" v-model.number="editedItem.costeHora"
                            :rules="[(editedItem.conRentabilidad === false) || rules.validations.required, rules.validations.noNegativeValue ]"
                            :label="$t('lCostpHour')" :placeholder="$t('lRequiredPlaceholder')"
              ></v-text-field>
            </v-col>
          </v-row>
          <v-row class="ml-1">
            <v-checkbox class="pt-n2" v-model="editedItem.conRentabilidad"
                        :label="$t('lWithProfitability')" append-icon="mdi-clipboard-text-outline">
            </v-checkbox>
          </v-row>
          <v-row class="justify-start pt-2">
              <v-btn class="mr-5 ml-3" color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
              <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="close">{{ $t('bCancel') }}</v-btn>
          </v-row>
        </v-card>
      </v-form>
    </v-dialog>
    <componente-tabla :elements="filteredElements" :headers="headers" :call-edit="editItem"
                      :call-delete="deleteItem"></componente-tabla>
  </div>
</template>

<script>
import { puestosService } from '@/services/mantenimiento/puestos.service'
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
      profitUpdate: false,
      conRentabilidad: false,
      elements: [],
      dialogSave: false,
      search: '',
      rules: {
        validations: validations,
        maxLengthName: value => {
          return ((value) && (value.trim().length <= 60)) || this.$t('lMaxLengthDefault')
        },

      },
      editedIndex: -1,
      editedItem: {
        costeHora: null,
        nombre: '',
        conRentabilidad: false,
        idPuesto: -1,
        idCiaUsuarioAlta: ''
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate ', align: 'left', width: '50%',class: "headerTableColor" },
        { text: this.$t('lCostpHour'), value: 'costeHora', align: 'left', sortable: false, filterable: false, width: '25%' ,class: "headerTableColor"},
        { text: this.$t('lWithProfitability'), value: 'conRentabilidad', align: 'left', width: '25%', type: 'checkbox',class: "headerTableColor"},
        { value: 'actions', align: 'right', sortable: false, filterable: false, width: '20%' ,class: "headerTableColor"}
      ],
      defaultPosition: {
        costeHora: null,
        nombre: '',
        conRentabilidad: false,
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idPuesto: -1,
        idCiaUsuarioAlta: '',
        idCiaUsuarioModi: '',
        profitUpdate: false,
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

      if(item.conRentabilidad){
        this.profitUpdate = true
      }

      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogSave = true
    },
    deleteItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)

      this.gestionAvisos('question',this.$t('tDeactivateItem'),this.$t('lDeactivateItem'), true, true)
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
      this.editedItem = Object.assign({}, this.defaultPosition)
      this.editedIndex = -1
      this.clearValidations()
      this.editedItem.conRentabilidad=false
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultPosition)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm () {

      this.deletePosition()
      this.closeDelete()
    },
    saveItemConfirm () {
        this.gestionAvisos('warning',this.$t('tWarning'),this.$t('lWithoutProfitability'),
            true, true)
        this.$refs.modalDialog.popUpPromise()
            .then((result) => {
                if (result.isConfirmed) {
                  if (this.validate()) {
                    this.sendPosition()
                    this.close()
                  }
                } else if (result.isDismissed) {
                  this.close()
                }
        })
    },
    getPositions (filterActive) {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')

      this.elements = []
      puestosService.retrievePositions(filterActive)
        .then((response) => {
          this.elements = response.data
          this.dialogLoadSpinner = false
        })
        .catch((error) => {
          this.dialogLoadSpinner = false
          this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    deletePosition () {
      this.editedItem.conRentabilidad=false
      puestosService.deletePosition(this.editedItem.idPuesto)
        .then(() => {
          this.getPositions(this.filterActive)
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'), false, false)
        })
        .catch((error) => {

          this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)

        })
    },
    sendPosition () {
      if (this.editedItem.idPuesto === -1) {
        puestosService.addPosition(this.editedItem)
          .then(() => {
            this.getPositions(this.filterActive)
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
          })
          .catch((error) => {

            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)          })
      } else {
        puestosService.updatePosition(this.editedItem)
          .then(() => {
            this.getPositions(this.filterActive)
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
          })
          .catch((error) => {

            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)          })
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
      this.getPositions(this.filterActive)
    }

  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewPosition') : this.$t('tEditPosition')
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
    this.getPositions(this.filterActive)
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
