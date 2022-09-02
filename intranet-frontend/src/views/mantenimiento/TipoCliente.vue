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
                        :flag-search="true"
                        :filter-search-function="filterSearchFunction"
                        :flag-filter-active="true"
                        :filter-active-function="getAllTipoCliente"
                        :add-function="addItem">
  </componente-cabecera>
   <v-dialog v-model="dialogSave" persistent max-width="500px">
     <v-form ref="form">
       <v-card tile color="background1" class="pa-5">
         <v-row class="ml-3 py-3"><h3>{{ itemDialogTitle }}</h3></v-row>
         <div>
           <v-container>
             <v-row justify="space-between">
               <v-col cols="12" md="12">
                 <v-text-field
                     outlined
                     class="text-field-class"
                     v-model.trim="editedItem.nombre"
                     :rules="[rules.validations.required,rules.maxLengthName,rules.validations.alphabetic]"
                     :placeholder="$t('lRequiredPlaceholder')"
                     :label="$t('lName')"
                 ></v-text-field>
               </v-col>
             </v-row>
           </v-container>
         </div>


           <v-row class="justify-start mx-2 mb-3">
               <v-btn color="primary" class="ml-1 mr-3" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
               <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"  @click="close">{{ $t('bCancel') }}</v-btn>
           </v-row>

       </v-card>
     </v-form>
   </v-dialog>
   <componente-tabla :elements="filteredElements" :headers="headers" :call-edit="editItem"
                     :call-delete="deleteItem"></componente-tabla>
  </div>
</template>

<script>
import { tipoclientesService } from '@/services/mantenimiento/tipoClientes.service'
import validations from '@/mixins/validations'
import componenteTabla from "@/components/ComponenteTabla"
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

      filtroActivo: true,
      elements: [],
      dialogSave: false,
      search: '',
      rules: {
        validations: validations,
        maxLengthName: value =>  value.trim().length <= 50 || this.$t('lMaxLengthDefault'),
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]
      },
      editedIndex: -1,
      editedItem: {
        idTipoCliente: -1,
        nombre: '',
        idCiaUsuarioAlta: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCiaUsuarioModi: ''
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, filterable: true ,class: "headerTableColor"},
        { value: 'actions', align: 'right', filterable: false, width: '5%',class: "headerTableColor" }
      ],
      defaultTypeClient: {
        idTipoCliente: -1,
        nombre: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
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
              .then((result) =>
                {
                  if (result.isConfirmed) {
                    this.deleteItemConfirm()
                  } else if (result.isDismissed) {
                    this.closeDelete()
                  }
                })
    },
    close () {
      this.dialogSave = false
      this.editedItem = Object.assign({}, this.defaultTypeClient)
      this.editedIndex = -1
      this.clearValidations()
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultTypeClient)
      this.editedIndex = -1
      this.clearValidations()
    },
    deleteItemConfirm () {
      this.deleteTipocliente(this.filtroActivo)
      this.closeDelete()
    },
    saveItemConfirm () {
      if (this.validate()) {
        this.addTipoCliente(this.filtroActivo)
        this.close()
      }
    },
    getAllTipoCliente () {
      this.filtroActivo=this.$refs.componenteCabecera.filterActive
      tipoclientesService.getAllTipoCliente(this.filtroActivo)
        .then((response) => {
          this.elements = response.data
        })
        .catch(() => {
          this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]),false, false)
        })
    },
    deleteTipocliente (filtroActivo) {
      this.filtroActivo=filtroActivo
      tipoclientesService.bajaTipoCliente(this.editedItem.idTipoCliente)
        .then(() => {
          this.getAllTipoCliente(this.filtroActivo)
          this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lDeactivateAlert'))
        })
        .catch(() => {
          this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]),false, false)
        })
    },
    addTipoCliente (filtroActivo) {
      this.filtroActivo=filtroActivo
      if (this.editedItem.idTipoCliente === -1) {
        tipoclientesService.createTipoCliente(this.editedItem)
          .then(() => {
            this.getAllTipoCliente(this.filtroActivo)
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'), false, false)
          })
          .catch(() => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]),false, false)
          })
      } else {
        tipoclientesService.updateTipoCliente(this.editedItem)
          .then(() => {
            this.getAllTipoCliente(this.filtroActivo)
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'), false, false)
          })
          .catch(() => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]),false, false)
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
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex === -1 ? this.$t('tNewTypeClient') : this.$t('tEditTypeClient')
    },
    pageTitle() {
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
    this.getAllTipoCliente(this.filtroActivo)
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
