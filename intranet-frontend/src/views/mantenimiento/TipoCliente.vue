<template>
 <div>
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
       <v-card tile>
         <v-card-title>
           <h3>{{ itemDialogTitle }}</h3></v-card-title>
         <v-card-text>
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
         </v-card-text>

         <v-card-actions>
           <v-row class="justify-start mx-2 mb-3">
              <v-col cols="auto">
               <v-btn color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
             </v-col>
             <v-col cols="auto">
               <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"  @click="close">{{ $t('bCancel') }}</v-btn>
             </v-col>
           </v-row>
         </v-card-actions>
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
import {mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";

export default {
  components:{
    componenteTabla,
    ComponenteCabecera
  },
  data () {
    return {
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
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeactivateItem'),this.$t('lDeactivateItem'),
          this.$t('bCancel'),this.$t('bAccept')).then((result) =>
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
          this.showErrorMessage()
        })
    },
    deleteTipocliente (filtroActivo) {
      this.filtroActivo=filtroActivo
      tipoclientesService.bajaTipoCliente(this.editedItem.idTipoCliente)
        .then(() => {
          this.getAllTipoCliente(this.filtroActivo)
          this.showSuccessMessage(this.$t('lDeactivateAlert'))
        })
        .catch(() => {
          this.showErrorMessage()
        })
    },
    addTipoCliente (filtroActivo) {
      this.filtroActivo=filtroActivo
      if (this.editedItem.idTipoCliente === -1) {
        tipoclientesService.createTipoCliente(this.editedItem)
          .then(() => {
            this.getAllTipoCliente(this.filtroActivo)
            this.showSuccessMessage(this.$t('lRegisterAlert'))
          })
          .catch(() => {
            this.showErrorMessage()
          })
      } else {
        tipoclientesService.updateTipoCliente(this.editedItem)
          .then(() => {
            this.getAllTipoCliente(this.filtroActivo)
            this.showSuccessMessage(this.$t('lEditAlert'))
          })
          .catch(() => {
            this.showErrorMessage()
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
    showErrorMessage () {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
      })
    },
    showSuccessMessage (message) {
      this.$swal({
        icon: 'success',
        title: this.$t('tOkAlert'),
        text: message
      })
    }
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

          return !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p))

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
