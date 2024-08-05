<template>
  <div >
    <componente-cabecera ref="componenteCabecera"
                         :page-title="pageTitle"
                         :search="search"
                         :flag-search="true"
                         :filter-search-function="filterSearchFunction"
                         :flag-filter-active="true"
                         :filter-active-function="getAllValues"
                         :add-function="addItem"
                         :key="componentKeyDialogHeader">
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
    <componente-dialogo ref="componenteDialogo"
                        :ancho="ancho"
                        :cerrar="close"
                        :dialogo="dialogSave"
                        :flagValor="true"
                        @guardarDatos="saveItemConfirm"
                        :titulo="itemDialogTitle"
                        :key="componentKeyDialog">
    </componente-dialogo>
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner"
                  :message="message"
    />

    <componente-tabla :elements="filteredElements" 
                      :headers="headers" 
                      :call-edit="editItem"
                      :call-active-item="activateItem"
                      :call-delete="deleteItem" 
                      :key="componentKey"
                      ></componente-tabla>
                      

  </div>
</template>


<script>

import validations from '@/mixins/validations'
import {valoresService} from "@/services/mantenimiento/valores.service";
import componenteTabla from "@/components/ComponenteTabla";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteDialogo from '../../components/ComponenteDialogo.vue';


export default {
  components: {
    componenteTabla,
    ComponenteCabecera,
    ComponenteDialogo,
    LoadSpinner,
    dialogAvisos
  },
  data() {
    return {
      componentKey: 0,
      componentKeyDialog: 1,
      componentKeyDialogHeader: 2,
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,

      filtroActivo: true,
      elements: [],
      dialogSave: false,
      ancho: '900px',
      search: '',
      rules: {
        validations: validations,
        maxLengthDescripcion: value => {
          return (!value || (value) && (value.trim().length <= 500)) || this.$t('lMaxLengthDefault')
        },
      },
      editedIndex: -1,
      editedItem: {
        idValor: -1,
        descripcion: '',
        tipo: '',
        clave: '',
        valor: '',
        idCiaUsuarioAlta: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCiaUsuarioModi: ''
      },
      headers: [
        {
          text: this.$t('lDescription'),
          value: 'descripcion',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          class: "headerTableColor"
        },
        {
          text: this.$t('lKey'),
          value: 'clave',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: 100,
          filterable: true,
          class: "headerTableColor"
        },
        {
          text: this.$t('lValue'),
          value: 'valor',
          align: 'left',
          sortable: false,
          filterable: false,
          width: '30%',
          class: "headerTableColor"
        },
        //{text: this.$t('lState'),value: 'estado', cellClass: 'text-truncate truncate-config', align: 'left', width: 100,class: "headerTableColor"},
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%', class: "headerTableColor"}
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
        idCiaUsuarioModi: ''
      },

    }
  },
  methods: {

    /*****************************************************************************************
     * Modificación: se han añadido los métodos "forceRerender" para refrescar el formulario *
     * y que no se muestren de partida los campos obligatorios en rojo o rellenos.           *
     *****************************************************************************************/

    forceRerender() {
      this.componentKey += 1;  
    },
    forceRerenderDialog() {
      this.componentKeyDialog += 1;  
      this.componentKeyDialogHeader += 1;  
    },
    activarSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivarSpinner() {
      this.dialogLoadSpinner = false
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp() : ''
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
      this.$refs.componenteDialogo.editedItem = this.editedItem
      this.$refs.componenteDialogo.editedIndex = this.editedIndex
      this.dialogSave = true
    },

    /**************************************************************************************
     * Modificación: se han implementado los métodos "activateItem y activateValor" para  *
     * la opción de "Activar" del formulario. Una vez activado, este se refresca.         *
     **************************************************************************************/

    activateItem(item) {
      this.gestionAvisos('question', this.$t('tActivateItem'), this.$t('lActivateItem'), true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.activateValor(item)
              this.forceRerender()
            } else if (result.isDenied) {
              this.isPersistent = false
            }
          })
    },
    activateValor(item) {
      this.message = this.$t('lActivatingItem')
      this.activarSpinner()
      valoresService.activateValor(item)
          .then(() => {
            this.getAllValues()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lActivateAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivarSpinner()
          })
    },
    deleteItem(item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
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
      if (this.dialogSave) {
        this.dialogSave = false; // Cierra el diálogo de guardado sin restablecer los valores
      } else {
        if (!this.nuevo) {
          this.editedIndex = -1;
          this.editedItem = Object.assign({}, {});
        }
        this.nuevo = false;
        this.dialogSave = false;
      }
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
      this.forceRerenderDialog()
      this.addValue()
      this.close()
    },
    getAllValues() {
      //activamos el LoadSpinner
      this.activarSpinner()
      this.message = this.$t('lPerformingSearch')
      this.filtroActivo = this.$refs.componenteCabecera.filterActive
      valoresService.getAllValues(this.filtroActivo)
          .then((response) => {
            this.elements = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivarSpinner()
          })
    },
    deleteValue() {
      this.activarSpinner()
      this.message = this.$t('lPerformingOperation')
      valoresService.bajaValues(this.editedItem.idValor)
          .then(() => {
            this.getAllValues()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert1'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivarSpinner()
          })
    },
    addValue() {
      this.message = this.$t('lSaving')
      this.activarSpinner()
      if (this.editedItem.idValor === -1) {
        valoresService.createValues(this.editedItem)
            .then(() => {
              this.getAllValues()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
              this.editedItem = null //Para conseguir que tras dar de alta y volver a pulsar en el botón de "Alta", no salga el formulario relleno.
            })
            .catch((error) => {
              this.gestionAvisos('warning', this.$t('tWarning'), this.$t('tValorExistente'),
                                  false, false)
            })
            .finally(() => {
              this.desactivarSpinner()
            })
      } else {
        valoresService.updateValues(this.editedItem)
            .then(() => {
              this.getAllValues()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert2'), false, false)
            })
            .catch((error) => {

              /*****************************************************************************
               * Modificación: se ha tenido en cuenta que el campo "valor" no puede tener  *
               * mas de diez dígitos, por lo que se mostrará un aviso cada vez que el      *
               * usuario introduzca más dígitos de lo debido.                              *
               *****************************************************************************/

              if(this.editedItem.valor.length >= 10)
              {
                this.gestionAvisos('error', this.$t('tErrorValores'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
              }
              else //Se mantiene el aviso genérico para otro tipo de errores.
              {
                this.gestionAvisos('warning', this.$t('tWarning'), this.$t('tValorExistente'),
                                    false, false)
              }
            })
            .finally(() => {
              this.desactivarSpinner()
              this.forceRerenderDialog() //Se refresca el formulario para que no se muestren campos obligatorios en rojo. 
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
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewValue') : this.$t('tEditValue')
    },
    pageTitle() {
      return this.$route.meta.title
    },
    filteredElements() {
      return this.elements.filter((element) => {
        let toSearch = element.descripcion

        return (this.search ? !this.search.toLowerCase().split(' ').some(
            p => !toSearch.toLowerCase().includes(p)) : ' ')
      })
    },
    isDark() {
      return this.$vuetify.theme.dark;
    }
  },
  mounted() {
    this.getAllValues()
  }
}
</script>
<style>
tbody tr:nth-of-type(odd) {
  background-color: rgba(0, 0, 0, .03) !important;
}

.v-data-table > .v-data-table__wrapper > table > thead > tr > th {
  font-size: 18px !important;
}

:focus {
  outline: none;
}

</style>

