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

        <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
        />

        <componente-tabla :elements="validacionesVacacionesDTOList" :headers="headers" :flag-empleado-data="true"
                            :loading-data="loading"
                            :empleado-data="getDataEmpleados(empleados)"
                            :flag-validacion-vacaciones-manager="true"
                            :call-accept="confirmarAceptacion"
                            :call-reject="confirmarRechazo"
        >
        </componente-tabla>

    </div>

</template>

<script>

import {vacacionesService} from '@/services/vacaciones/vacaciones.service'
import componenteTabla from "@/components/ComponenteTabla";
import dialogAvisos from "@/components/Avisos/Dialog";
import LoadSpinner from "@/components/LoadSpinner";

export default {

    components:{
        LoadSpinner,
        componenteTabla,
        dialogAvisos
    },

    props:{
        employeesData:[],

        validacionesVacacionesDTOList:[],
        empleados:[]

    },

    data(){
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

            //Variables del dialog spiner
            progressColor: 'blue',
            search: '',
            dialogLoadSpinner: false,

            loading: false,

            validacionManager: [],

            headers: [
        {
          text: this.$t('lCode'),
          value: 'solicitudesVacaciones.idCiaEmpleado',
          align: 'left',
          sortable: false,
          width: '5%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lEmployee'),
          value: 'solicitudesVacaciones.empleado',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          sortable: false,
          width: '15%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lNumPeriod'),
          value: 'periodosVacaciones',
          align: 'left',
          width: '20%',
          class: "headerTableColor"
        },
        {text: this.$t('lNumDaysHolidays'), value: 'diasTotalesPeriodo', width: '10%', class: "headerTableColor"},
        {
          text: this.$t('lState'),
          value: 'solicitudesVacaciones.estadoVacaciones',
          align: 'left',
          width: '10%',
          class: "headerTableColor"
        },
        {
          text: this.$t('tValidate'),
          value: 'validar',
          align: 'left',
          filterable: false,
          width: '5%',
          class: 'headerTableColor'
        },

      ],

        }
    },

    methods:{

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
    confirmaOperacionConTextArea(icon, title, message, label, textAreaValidation, textArea, persistent, buttonAcceptOrReject) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.labelTextArea = label
      this.flagTextArea = textArea
      this.textAreaValidation = textAreaValidation
      this.isPersistent = persistent
      this.buttonAccpetOrReject = buttonAcceptOrReject
      this.buttonYesOrNo = false
    },

    getDataEmpleados(employee) {

        let empleadosObj = []

        for(let i = 0; i < employee.length; i++){
            console.log("hola")
            console.log(employee)
            console.log(employee[i].idCiaEmpleado)
            empleadosObj.push( {idCiaEmpleado: employee[i].idCiaEmpleado,
                                nombreCompleto: employee[i].nombre + ' ' + employee[i].primerApellido + ' ' + employee[i].segundoApellido
            } )
        }
        console.log(empleadosObj)
      return empleadosObj
    },

    confirmarAceptacion(item) {
        this.gestionAvisos('question', this.$t('tHolidaysValidation'), this.$t('lHolidaysValidationAccept'), true, true)
        this.$refs.modalDialog.popUpPromise()
            .then((result) => {
                if (result.isConfirmed) {
                this.validateSolicitud(item)
                }
            })
        },

    confirmarRechazo(item) {
        this.confirmaOperacionConTextArea('question', this.$t('tHolidaysReject'), this.$t('lHolidaysValidationReject'),
            this.$t('lVacationRefuseTextAreaMessage'), this.$t('lVacationRefuseTextAreaMessageCanNotBeEmptyOrMaxLength'), true,
            true, true)
        this.$refs.modalDialog.popUpPromise()
            .then((result) => {
                if (result.isConfirmed) {
                    this.rejectSolicitud(item, result.value)
                }
            })
            .finally(() => {
                this.buttonAccpetOrReject = false
            })

        },

    getValidations() {
        this.validacionManager = []
        vacacionesService.getValidateByManager()
            .then((response) => {
                this.validacionManager = response.data
                if (this.validacionManager.length === 0) {
                this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoHolidaysValidation'), false, false)
                }
            })
            .catch((error) => {
                this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                    this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
        },

    validateSolicitud(item) {
        this.dialogLoadSpinner = true
        vacacionesService.responseValidationRequestFormManager(
            item.solicitudesVacaciones.idSolicitudVacaciones, true, '')

            .then(() => {
                this.dialogLoadSpinner = false
                this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                this.getValidations()
                this.$emit("getValidations")
            }).catch((error) => {
                this.dialogLoadSpinner = false
                this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                    this.$t('e' + error.response.headers["errorKey"]), false, false)
                this.$emit("getValidations")
        })
        },
    rejectSolicitud(item, comment) {
        this.dialogLoadSpinner = true
        console.log("dialogLoadSpiner:", this.dialogLoadSpinner)
        vacacionesService.responseValidationRequestFormManager(
            item.solicitudesVacaciones.idSolicitudVacaciones, false, comment)
            .then(() => {
                this.dialogLoadSpinner = true
                console.log("dialogLoadSpiner después del then:", this.dialogLoadSpinner)
                this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                console.log("dialogLoadSpiner después de gestionAvisos:", this.dialogLoadSpinner)
                this.getValidations()
                console.log("dialogLoadSpiner después de getValidations:", this.dialogLoadSpinner)
                this.$emit("getValidations")
                console.log("dialogLoadSpiner FALSE")
                console.log("dialogLoadSpiner:", this.dialogLoadSpinner)
                this.dialogLoadSpinner = false
                console.log("dialogLoadSpiner:", this.dialogLoadSpinner)
            }).catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
        this.dialogLoadSpinner = false
        },

    filteredValidacionRRHH() {

            return this.employeesData.filter((element) => {
            let toSearch = element.validacionesVacacionesDTOList.empleado.nombre + element.validacionesVacacionesDTOList.empleado.primerApellido + " " + element.validacionesVacacionesDTOList.empleado.segundoApellido
            return !this.search.toLowerCase().split(' ').some(
                p => !toSearch.toLowerCase().includes(p))

            })
            },

    },

    computed:{
        message: function () {
            return this.$t('tProcessingValidationResponse')
        },
    }



}

</script>