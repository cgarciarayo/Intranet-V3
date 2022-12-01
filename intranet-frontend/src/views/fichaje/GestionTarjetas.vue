<template>
  <div>
    <componente-cabecera  :page-title="this.pageTitle"
                          :search="search"
                          :add-tarj-emp-function="addTarjetaEmpleado"
                          :add-tarj-inv-function="addTarjetaInvitado"
                          :filter-search-function="filterSearchFunction"
                          :flag-search="true">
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

    <!-- Alta tarjeta invitado-->
    <FormGestionTarjetas :title-tarjeta="$t('tNewGestCard')"
                         :dialog-tarjeta="dialogAltaTarjetaInvitado"
                         :is-new-invitado="true"
                         :edited-tarjeta="tarjeta"
                         @saveTarjeta="saveGuestCards"
                         @cancel="closeTarjeta">
    </FormGestionTarjetas>


    <!-- Editar tarjeta invitado-->
    <FormGestionTarjetas :title-tarjeta="$t('ttEditGuestCard')"
                         :dialog-tarjeta="dialogEditTarjetaInvitado"
                         :is-edit-invitado="true"
                         :edited-tarjeta="tarjeta"
                         @saveTarjeta="updateGuestCards"
                         @cancel="closeTarjeta">
    </FormGestionTarjetas>

    <!-- Carga de dialog para alta de tarjeta temporal para empleados-->
    <FormGestionTarjetas :title-tarjeta="$t('tNewTemporaryCard')"
                         :dialog-tarjeta="dialogAltaTarjetaEmpleado"
                         :is-new-empleado="true"
                         :edited-tarjeta="tarjeta"
                         @saveTarjeta="saveTarjetaEmpleado"
                         @cancel="closeTarjeta">
    </FormGestionTarjetas>

    <!-- Carga de dialog para edición de tarjeta de empleado -->
    <FormGestionTarjetas :title-tarjeta="$t('tEditEmployee')"
                         :dialog-tarjeta="dialogEditTarjetaEmpleado"
                         :is-edit-empleado="true"
                         :edited-tarjeta="tarjeta"
                         @saveTarjeta="updateCard"
                         @cancel="closeTarjeta">
    </FormGestionTarjetas>

    <!--TODO-->
    <!-- Esta parte de código es una 'chapuza' que se ha tenido que realizar
    para poder sacar un diseño impuesto tarde, es decir, este diseño conllevaría
    cambiar muchas más cosas que en el estado actual del proyecto no se valoran,
    por tanto se valorará en próximos evolutivos -->

    <v-card elevation="0" color="background3" class="pa-4 mx-3 mb-n10 rounded-xl" tile>
      <v-tabs v-model="tab"
              show-arrows
              hide-slider
              background-color="background1"
              active-class="active-tab"
              class="pb-2 mb-2 rounded-lg">
        <v-tabs-slider></v-tabs-slider>
        <v-tab class="tab-all ml-2 mb-1">{{ $t('lEmployees') }}</v-tab>
        <v-tab class="tab-all ml-2 mb-1">{{ $t('lGuests') }}</v-tab>
      </v-tabs>
    </v-card>


      <v-tabs-items v-model="tab" class="transparent" >
        <v-tab-item class="mb-3">
          <componente-tabla v-if="filteredCards && filteredCards.length > 0" :elements="filteredCards" :headers="headersEmployees" :call-edit="editTarjetaEmpleado"
                            :call-delete="deleteTarjetaEmpleado">
          </componente-tabla>
        </v-tab-item>
        <v-tab-item class="mb-3">
          <componente-tabla v-if="filteredGuestCards && filteredGuestCards.length > 0" :elements="filteredGuestCards" :headers="headersGuestCards" :call-edit="editTarjetaInvitado"
                            :call-delete="deleteInvitado">
          </componente-tabla>
        </v-tab-item>
      </v-tabs-items>

  </div>
</template>

<script>
import componenteTabla from "@/components/ComponenteTabla"
import {gestionTarjetasService} from "@/services/fichaje/gestionTarjetas.service";
import dateFormatting from "@/mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera";
import FormGestionTarjetas from "@/components/Formularios/FormGestionTarjetas";
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: "GestionTarjetas",

  mixins:[dateFormatting],
  components: {
    componenteTabla,
    ComponenteCabecera,
    FormGestionTarjetas,
    dialogAvisos
  },

  data(){
    return{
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

      tarjeta:{},

      // Boolean para activar los formularios
      dialogAltaTarjetaInvitado: false,
      dialogEditTarjetaInvitado: false,
      dialogAltaTarjetaEmpleado: false,
      dialogEditTarjetaEmpleado: false,

      employeeCards: {
        accesoAlmacen: false,
        accesoCPD: false,
        descripcion: null,
        fechaAlta: null,
        fechaAltaTarjeta: null,
        fechaBajaTarjeta: null,
        fechaModi: null,
        idCiaEmpleado: -1,
        idCiaUsuarioAlta: -1,
        idCiaUsuarioModi: -1,
        idTarjeta: -1,
        idUsuario: -1,
        procedencia: null,
        tarjeta: null,
        tarjetaControlAcceso: null,
        tipoTarjeta: null,
      },

      //raspberryCards: [],
      GuestCards: [],
      Cards: [],
      tab: null,
      search: '',

      headersEmployees: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left', width: 100,  class: 'headerTableColor'},
        { text: this.$t('lProcedence'), value: 'procedencia', align: 'left', sortable: true, filterable: true, width: 100 , class: 'headerTableColor'},
        { text: this.$t('lCard'), value: 'tarjeta', cellClass: 'text-truncate truncate-config', align: 'left', sortable: true, filterable: true, width: 100 , class: 'headerTableColor'},
        { text: this.$t('lName'), value: 'descripcion', cellClass: 'text-truncate truncate-config', align: 'left', sortable: true, filterable: true, width: 100 , class: 'headerTableColor'},
        { text: this.$t('lCardType'), value: 'tipoTarjeta', align: 'left', sortable: true, filterable: false, width: 100, class: 'headerTableColor' },
        {  value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%', class: 'headerTableColor' }
      ],

      headersGuestCards: [
        { text: this.$t('lCode'), value: 'idUsuario', align: 'left', width: 100, class: 'headerTableColor' },
        { text: this.$t('lProcedence'), value: 'procedencia', align: 'left', sortable: true, filterable: true, width: 100 , class: 'headerTableColor'},
        { text: this.$t('lCard'), value: 'tarjeta', cellClass: 'text-truncate truncate-config', align: 'left', sortable: true, filterable: true, width: 100, class: 'headerTableColor' },
        { text: this.$t('lDescription'), value: 'descripcion', cellClass: 'text-truncate truncate-config', align: 'left', sortable: true, filterable: true, width: 100 , class: 'headerTableColor'},
        { text: this.$t('lCardType'), value: 'tipoTarjeta', align: 'left', sortable: true, filterable: false, width: 100, class: 'headerTableColor' },
        { text: this.$t(''), value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%', class: 'headerTableColor' }
      ],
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

    // FUNCIONES OBTENCION TARJETAS //
    getAllEmployeeCards () {
      gestionTarjetasService.retrieveEmployeeCards()
          .then((response) => {
            this.employeeCards = response.data

          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          });
      // gestionTarjetasService.retrieveRaspberryCards()
      //     .then((response) => {
      //       this.raspberryCards = response.data

      //       for(let row of this.employeeCards) {
      //         this.Cards.push({
      //           ...row,
      //           ...(this.raspberryCards.find((itmInner) => itmInner.idUsuario === row.idCiaEmpleado))}
      //         );
      //       }
      //     })
      //     .catch((error) => {
      //       this.gestionAvisos( 'error', this.$t('tErrorAlert'),
      //           this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
      //     });
    },

    getGuestCards(){
      gestionTarjetasService.retrieveGestCards()
          .then((response) => {
            this.GuestCards = response.data
          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },

    // FUNCIONES FORMULARIOS TARJETAS
    addTarjetaInvitado(){
      this.dialogAltaTarjetaInvitado = true
    },

    editTarjetaInvitado(item){
      Object.assign(this.tarjeta, item)
      this.dialogEditTarjetaInvitado = true
    },

    addTarjetaEmpleado(){
      this.dialogAltaTarjetaEmpleado = true
    },

    editTarjetaEmpleado(item){
      Object.assign(this.tarjeta, item)
      this.dialogEditTarjetaEmpleado = true
    },

    closeTarjeta() {
      this.dialogAltaTarjetaInvitado = false
      this.dialogEditTarjetaInvitado = false
      this.dialogAltaTarjetaEmpleado = false
      this.dialogEditTarjetaEmpleado = false
      this.resetObject()
    },

    resetObject(){
      delete this.tarjeta.accesoAlmacen
      delete this.tarjeta.accesoCPD
      delete this.tarjeta.descripcion
      delete this.tarjeta.fechaAlta
      delete this.tarjeta.fechaAltaTarjeta
      delete this.tarjeta.fechaBajaTarjeta
      delete this.tarjeta.fechaModi
      delete this.tarjeta.idCiaEmpleado
      delete this.tarjeta.idCiaUsuarioAlta
      delete this.tarjeta.idCiaUsuarioModi
      delete this.tarjeta.idTarjeta
      delete this.tarjeta.idUsuario
      delete this.tarjeta.procedencia
      delete this.tarjeta.tarjeta
      delete this.tarjeta.tipoTarjeta
    },

    saveGuestCards(tarjeta) {
      gestionTarjetasService.createGuestCards(tarjeta)
          .then(() => {
            this.getGuestCards()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },

    updateGuestCards(tarjeta){
      gestionTarjetasService.updateGuestCard(tarjeta)
          .then(() => {
            this.getGuestCards()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },

    saveTarjetaEmpleado(tarjeta) {
      if (tarjeta.accesoCPD == null){
        tarjeta.accesoCPD = false
      }
      if (tarjeta.accesoAlmacen == null){
        tarjeta.accesoAlmacen = false
      }
      gestionTarjetasService.createTemporaryEmployeeCards(tarjeta)
          .then(() => {
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            this.updateView()
          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },

    updateCard(tarjeta){
      gestionTarjetasService.updateEmployeeCard(tarjeta)
          .then(() => {
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'), false, false)
            this.updateView()
          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },


    // FUNCIONES BORRADO TARJETA INVITADO //
    deleteInvitado (item) {
      this.gestionAvisos('question',this.$t('tDeleteItem'),this.$t('lDeleteItem'),
          true, true)
          this.$refs.modalDialog.popUpPromise()
              .then((result) =>
              {
                if (result.isConfirmed) {
                  this.deleteExternalUserCard(item)
                }
              })
    },

    deleteExternalUserCard(item){
      gestionTarjetasService.deleteExternalUserCards(item.idUsuario)
          .then(() => {
            this.getGuestCards()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },

    // FUNCIONES BORRADO TARJETA EMPLEADO //
    deleteTarjetaEmpleado (item) {
      this.gestionAvisos('question',this.$t('tDeleteItem'),this.$t('lDeleteItem'),
          true, true)
          .then((result) => {
            if (result.isConfirmed) {
              this.deleteEmployeeCards(item)
            }
          })
    },

    deleteEmployeeCards(item){
      gestionTarjetasService.deleteEmployeeCards(item.idCiaEmpleado)
          .then(() => {
            this.updateView()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },

    updateView(){
      this.Cards = []
      this.getAllEmployeeCards()
    },

  },

  computed: {
    pageTitle () {
      return this.$route.meta.title
    },

    filteredCards(){
      return this.Cards.filter((element) => {
          let toSearch = element.descripcion

          return (this.search ? !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : ' ')

        })
    },

    filteredGuestCards(){
      return this.GuestCards.filter((element) => {
          let toSearch = element.descripcion

          return (this.search ? !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : ' ')

        })
    }
  },

  created(){
    this.getAllEmployeeCards()
    this.getGuestCards()
  }
}

</script>
