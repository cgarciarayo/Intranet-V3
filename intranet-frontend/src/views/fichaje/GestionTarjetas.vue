<template>
  <div>
    <componente-cabecera :page-title="this.pageTitle" :search="search" :add-tarj-emp-function="addTarjetaEmpleado"
      :add-tarj-inv-function="addTarjetaInvitado" :filter-search-function="filterSearchFunction" :flag-search-tarjetas="true">
    </componente-cabecera>
    <dialog-avisos ref="modalDialog" :string="stringAviso" :title="titleAviso" :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon" :flag-button-cancel-or-reject="buttonAccpetOrReject" :flag-text-area="flagTextArea"
      :text-area-validation="textAreaValidation" :text-area-label="labelTextArea" :persistent="isPersistent">
    </dialog-avisos>

    <v-card elevation="0" color="background3" class="pa-4 mx-3 mb-n12 rounded-xl" tile>
      <v-tabs v-model="tab" show-arrows hide-slider background-color="background1" active-class="active-tab" centered
        class="pb-5 mb-2 rounded-lg">
        <v-tabs-slider></v-tabs-slider>
        <v-tab>{{ $t('lEmployees') }}</v-tab>
        <v-tab>{{ $t('lGuests') }}</v-tab>
      </v-tabs>
    </v-card>


    <v-tabs-items v-model="tab" class="transparent">
      <v-tab-item class="mb-3">
        <componente-tabla :elements="filteredCards" :headers="headersEmployees" :call-edit="editTarjetaEmpleado"
          :call-delete="deleteTarjetaEmpleado">
        </componente-tabla>
      </v-tab-item>
      <v-tab-item class="mb-3">
        <componente-tabla :elements="filteredGuestCards" :headers="headersGuestCards" :call-edit="editTarjetaInvitado"
          :call-delete="deleteInvitado">
        </componente-tabla>
      </v-tab-item>
    </v-tabs-items>

    <!-- Alta tarjeta invitado-->
    <FormGestionTarjetas :title-tarjeta="$t('tNewGestCard')" :dialog-tarjeta="dialogAltaTarjetaInvitado"
      :is-new-invitado="true" :edited-tarjeta="tarjeta" @saveTarjeta="saveGuestCards" @cancel="closeTarjeta">
    </FormGestionTarjetas>

    <!-- Editar tarjeta invitado-->
    <FormGestionTarjetas :title-tarjeta="$t('ttEditGuestCard')" :dialog-tarjeta="dialogEditTarjetaInvitado"
      :is-edit-invitado="true" :edited-tarjeta="tarjeta" @saveTarjeta="updateGuestCards" @cancel="closeTarjeta">
    </FormGestionTarjetas>

    <!-- Carga de dialog para alta de tarjeta temporal para empleados-->
    <FormGestionTarjetas :title-tarjeta="$t('tNewTemporaryCard')" :dialog-tarjeta="dialogAltaTarjetaEmpleado"
      :is-new-empleado="true" :edited-tarjeta="tarjeta" @saveTarjeta="saveTarjetaEmpleado" @cancel="closeTarjeta">
    </FormGestionTarjetas>

    <!-- Carga de dialog para edición de tarjeta de empleado -->
    <FormGestionTarjetas :title-tarjeta="$t('tEditEmployee')" :dialog-tarjeta="dialogEditTarjetaEmpleado"
      :is-edit-empleado="true" :edited-tarjeta="tarjeta" @saveTarjeta="updateCard" @cancel="closeTarjeta">
    </FormGestionTarjetas>

  </div>
</template>

<script>
import componenteTabla from "@/components/ComponenteTabla"
import { gestionTarjetasService } from "@/services/fichaje/gestionTarjetas.service";
import dateFormatting from "@/mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera";
import FormGestionTarjetas from "@/components/Formularios/FormGestionTarjetas";
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: "GestionTarjetas",

  mixins: [dateFormatting],
  components: {
    componenteTabla,
    ComponenteCabecera,
    FormGestionTarjetas,
    dialogAvisos
  },

  data() {
    return {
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
      tarjeta: {},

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
        nombre: null,
        procedencia: null,
        tarjeta: null,
        tarjetaControlAcceso: null,
        tipoTarjeta: null,
      },

      GuestCards: [],
      Cards: [],
      tab: null,
      search: '',

      headersEmployees: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left', width: 100, class: 'headerTableColor' },
        { text: this.$t('lName'), value: 'nombre', align: 'left', width: 100, class: 'headerTableColor' },
        { text: this.$t('lProcedence'), value: 'procedencia', align: 'left', sortable: true, filterable: true, width: 100, class: 'headerTableColor' },
        { text: this.$t('lCard'), value: 'tarjeta', cellClass: 'text-truncate truncate-config', align: 'left', sortable: true, filterable: true, width: 100, class: 'headerTableColor' },
        { text: this.$t('lDescription'), value: 'descripcion', cellClass: 'text-truncate truncate-config', align: 'left', sortable: true, filterable: true, width: 100, class: 'headerTableColor' },
        { text: this.$t('lCardType'), value: 'tipoTarjeta', align: 'left', sortable: true, filterable: false, width: 100, class: 'headerTableColor' },
        { value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%', class: 'headerTableColor' }
      ],

      headersGuestCards: [
        { text: this.$t('lCode'), value: 'idUsuario', align: 'left', width: 100, class: 'headerTableColor' },
        { text: this.$t('lName'), value: 'nombre', align: 'left', width: 100, class: 'headerTableColor' },
        { text: this.$t('lProcedence'), value: 'procedencia', align: 'left', sortable: true, filterable: true, width: 100, class: 'headerTableColor' },
        { text: this.$t('lCard'), value: 'tarjeta', cellClass: 'text-truncate truncate-config', align: 'left', sortable: true, filterable: true, width: 100, class: 'headerTableColor' },
        { text: this.$t('lDescription'), value: 'descripcion', cellClass: 'text-truncate truncate-config', align: 'left', sortable: true, filterable: true, width: 100, class: 'headerTableColor' },
        { text: this.$t('lCardType'), value: 'tipoTarjeta', align: 'left', sortable: true, filterable: false, width: 100, class: 'headerTableColor' },
        { text: this.$t(''), value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%', class: 'headerTableColor' }
      ],
    }
  },

  methods: {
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

    // FUNCIONES OBTENCION TARJETAS //
    getAllEmployeeCards(mensaje) {
      gestionTarjetasService.retrieveEmployeeCards()
        .then((response) => {
          this.employeeCards = response.data
/* 
          for (let row of this.employeeCards) {
                this.Cards.push({
                  ...row,
                }
                );
              }
  */         

  /********** Para que los registros se muestren en los entornos **********/
        /*  gestionTarjetasService.retrieveRaspberryCards()
            .then((response2) => {
              this.raspberryCards = response2.data

              for (let row of this.employeeCards) {
                this.Cards.push({
                  ...row,
                  ...(this.raspberryCards.find((itmInner) => itmInner.idUsuario === row.idCiaEmpleado))
                }
                );
              }
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
            });
            */
           
  /****** Para que los registros se muestren en Local *****/
            this.Cards = this.employeeCards;

        })
        .catch((error) => {
          if(mensaje){
            this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
          }

        });
    },

    getGuestCards() {
      gestionTarjetasService.retrieveGestCards()
        .then((response) => {
          this.GuestCards = response.data
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },

    // FUNCIONES FORMULARIOS TARJETAS
    addTarjetaInvitado() {
      this.dialogAltaTarjetaInvitado = true
    },

    editTarjetaInvitado(item) {
      Object.assign(this.tarjeta, item)
      this.dialogEditTarjetaInvitado = true
    },

    addTarjetaEmpleado() {
      this.dialogAltaTarjetaEmpleado = true
    },

    editTarjetaEmpleado(item) {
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

    resetObject() {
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
      console.log("hola estoy dentro de guardar tarjeta de invitado")
      console.log("Tarjeta: ")
      console.log("AccesoCPD: " + tarjeta.accesoCPD)
      console.log("descripcion: "+tarjeta.descripcion)
      console.log("fechaAlta: "+tarjeta.fechaAlta)
      console.log("fechaAltaTarjeta: "+tarjeta.fechaAltaTarjeta)
      console.log("fechaBajaTarjeta: "+tarjeta.fechaBajaTarjeta)
      console.log("fechaModi: "+tarjeta.fechaModi)
      console.log("idCiaEmpleado: "+tarjeta.idCiaEmpleado)
      console.log("idCiaUsuarioAlta: "+tarjeta.idCiaUsuarioAlta)
      console.log("idCiaUsuarioModi: "+tarjeta.idCiaUsuarioModi)
      console.log("idTarjeta: "+tarjeta.idTarjeta)
      console.log("idUsuario: "+tarjeta.idUsuario)
      console.log("procedencia: "+tarjeta.procedencia)
      console.log("tarjeta: "+tarjeta.tarjeta)
      console.log("tipoTarjeta: "+tarjeta.tipoTarjeta)
      if(tarjeta.tipoTarjeta == "Temporal"){
        tarjeta.tipoTarjeta = 0
      }
      else{
        tarjeta.tipoTarjeta = 1
      }
      gestionTarjetasService.createGuestCards(tarjeta)
        .then(() => {
          this.getGuestCards()
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },

    updateGuestCards(tarjeta) {
      console.log("hola estoy dentro de actualizar tarjeta de invitado")
      console.log("Tarjeta: "+ tarjeta)
      gestionTarjetasService.updateGuestCard(tarjeta)
        .then(() => {
          this.getGuestCards()
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },

    saveTarjetaEmpleado(tarjeta) {
      if (tarjeta.accesoCPD == null) {
        tarjeta.accesoCPD = false
      }
      if (tarjeta.accesoAlmacen == null) {
        tarjeta.accesoAlmacen = false
      }
      gestionTarjetasService.createTemporaryEmployeeCards(tarjeta)
        .then(() => {
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
          this.updateView()
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },

    updateCard(tarjeta) {
      gestionTarjetasService.updateEmployeeCard(tarjeta)
        .then(() => {
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
          this.updateView()
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },

    // FUNCIONES BORRADO TARJETA INVITADO //
    deleteInvitado(item) {
      this.gestionAvisos('question', this.$t('tDeleteItem'), this.$t('lDeleteItem'),
        true, true)
      this.$refs.modalDialog.popUpPromise()
        .then((result) => {
          if (result.isConfirmed) {
            this.deleteExternalUserCard(item)
          }
        })
    },

    deleteExternalUserCard(item) {
      gestionTarjetasService.deleteExternalUserCards(item.idUsuario)
        .then(() => {
          this.getGuestCards()
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },

    // FUNCIONES BORRADO TARJETA EMPLEADO //
    deleteTarjetaEmpleado(item) {
      this.gestionAvisos('question', this.$t('tDeleteItem'), this.$t('lDeleteItem'), true, true)
      this.$refs.modalDialog.popUpPromise()
        .then((result) => {
          if (result.isConfirmed) {
            this.deleteEmployeeCards(item)
          }
        })
    },

    deleteEmployeeCards(item) {
      gestionTarjetasService.deleteEmployeeCards(item.idCiaEmpleado)
        .then(() => {
          this.updateView()
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },

    updateView() {
      this.Cards = []
      this.getAllEmployeeCards(true)
    },

  },

  computed: {
    pageTitle() {
      return this.$route.meta.title
    },

    filteredCards() {
      return this.Cards.filter((element) => {
        let toSearch = element.idCiaEmpleado.toString()  // modified line
        if (toSearch == undefined || toSearch == null)
        {toSearch=""}
        let toSearch2 = element.tarjeta  // modified line
        if (toSearch2 == undefined || toSearch2 == null)
        {toSearch2=""}
        let toSearch3 = element.descripcion?.normalize("NFD").replace(/[\u0300-\u036f]/g, "");  // modified line
        if (toSearch3 == undefined || toSearch3 == null)
        {toSearch3=""}
        let toSearch4 = element.nombre.normalize("NFD").replace(/[\u0300-\u036f]/g, "");
        if (toSearch4 == undefined || toSearch4 == null)
        {toSearch4=""}

        let searchLower = this.search?.toLowerCase() || "";
        searchLower = searchLower.normalize("NFD").replace(/[\u0300-\u036f]/g, "");

        //.normalize("NFD").replace(/[\u0300-\u036f]/g, "") se usa para obviar las tildes

        return this.search ?
        (
          toSearch.toLowerCase().includes(searchLower) || 
          toSearch2.toLowerCase().includes(searchLower) || 
          toSearch3.toLowerCase().includes(searchLower) || 
          toSearch4.toLowerCase().includes(searchLower)) : true
      })
    },
    
    filteredGuestCards() {
      return this.GuestCards.filter((element) => {
        let toSearch = element.idCiaEmpleado.toString()
        if (toSearch == undefined || toSearch == null)
        {toSearch=""}
        let toSearch2 = element.tarjeta
        if (toSearch2 == undefined || toSearch2 == null)
        {toSearch2=""} // modified line
        let toSearch3 = element.descripcion?.normalize("NFD").replace(/[\u0300-\u036f]/g, "");
        if (toSearch3 == undefined || toSearch3 == null)
        {toSearch3=""}
        let toSearch4 = element.nombre.normalize("NFD").replace(/[\u0300-\u036f]/g, "");
        if (toSearch4 == undefined || toSearch4 == null)
        {toSearch4=""}

        let searchLower = this.search?.toLowerCase() || "";
        searchLower = searchLower.normalize("NFD").replace(/[\u0300-\u036f]/g, "");

        //.normalize("NFD").replace(/[\u0300-\u036f]/g, "") se usa para obviar las tildes

        return this.search ?
        (
          toSearch.toLowerCase().includes(searchLower) || 
          toSearch2.toLowerCase().includes(searchLower) || 
          toSearch3.toLowerCase().includes(searchLower) ||
          toSearch4.toLowerCase().includes(searchLower)) : true
      })
    }
  },

  created() {
    this.getAllEmployeeCards(false)
    this.getGuestCards()
  }
}

</script>
