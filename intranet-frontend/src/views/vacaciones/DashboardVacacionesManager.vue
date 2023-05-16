<template>
  <div style="height: 800px !important;">

    <v-row>
      <v-col cols="12" lg="6" class="py-4"> <!-- Añadir padding vertical -->
        <v-row></v-row>
        <v-row>
          <componenteManagerVacacionesPendientes :employeesData="validationManager" 
                                                :empleados="empleados"
                                                :validacionesVacacionesDTOList="validacionesVacacionesDTOList"
                                                @getValidations="getValidations"
          >
          </componenteManagerVacacionesPendientes>
        </v-row>
      </v-col>

      <v-divider vertical></v-divider> <!-- Separador vertical -->

      <v-col cols="12" lg="6" style="height: 100%">
        <v-row>
          <CalendarioDasboard :events="vacacionesEmpleadosPorManager"></CalendarioDasboard>
        </v-row>
      </v-col>
    </v-row>

  </div>
</template>

<script>

import CalendarioDasboard from "@/components/Calendario/CalendarioDasboard";
import {vacacionesService} from "@/services/vacaciones/vacaciones.service";
import componenteManagerVacacionesPendientes from '@/components/ComponenteManagerVacacionesPendientes.vue';

export default {
  name: "DashboardVacacionesManager",
  components: {
    CalendarioDasboard,
    componenteManagerVacacionesPendientes,
  },
  data() {
    return {
      vacacionesEmpleadosPorManager: [],

      validationManager : [],
      validacionesVacacionesDTOList:[],
      empleados:[]
    }
  },
  methods: {
    getVacacionesEmpleadosManager() {
      vacacionesService.solicitudesVacacionesByManager()
          .then((result) => {
            this.vacacionesEmpleadosPorManager = this.mapeoEventos(result.data)

          })
          .catch(() => {

          })
    },
    mapeoEventos(solicitudesPeriodo) {
      let eventos = []

      solicitudesPeriodo.forEach(solicitud => {

        eventos.push({
          name: solicitud.nombre + ' ' + solicitud.primerApellido + ' ' + solicitud.segundoApellido,
          details:
              solicitud.rtsPorValidar.length !== 0 ?

                  'ID Solicitud: ' + solicitud.idSolicitudVacaciones + '\n' +
                  'Fecha Inicio: ' + solicitud.fechaInicioPeriodo + '\n' +
                  'Fecha Fin: ' + solicitud.fechaFinPeriodo + '\n' +
                  'Periodos: ' + solicitud.periodos + '\n' +
                  'Estado: ' + solicitud.estadosVacaciones.descripcion + '\n' +
                  'RTs por validar: ' + solicitud.rtsPorValidar + '\n'
                  :
                  'ID Solicitud: ' + solicitud.idSolicitudVacaciones + '\n' +
                  'Fecha Inicio: ' + solicitud.fechaInicioPeriodo + '\n' +
                  'Fecha Fin: ' + solicitud.fechaFinPeriodo + '\n' +
                  'Periodos: ' + solicitud.periodos + '\n' +
                  'Estado: ' + solicitud.estadosVacaciones.descripcion + '\n',


          start: new Date(solicitud.fechaInicioPeriodo),
          end: new Date(solicitud.fechaFinPeriodo),
          estado: solicitud.estadosVacaciones.estado,
        })
      })

      return eventos
    },

    getValidations() {
      this.empleados = []
      this.validacionesVacacionesDTOList = []
      vacacionesService.getValidateByManager()
          .then((response) => {
            this.validacionManager = response.data
            console.log(this.validacionManager)
            if (this.validacionManager.length === 0) {
              this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoHolidaysValidation'), false, false)
            }

            for(let i = 0; i < this.validacionManager.length; i++){
              this.empleados.push( this.validacionManager[i].empleado );

              for (let a = 0; a < this.validacionManager[i].validacionesVacacionesDTOList.length; a++){
                this.validacionesVacacionesDTOList.push( this.validacionManager[i].validacionesVacacionesDTOList[a] );
              }

            }

            console.log("empleados:")
            console.log(this.empleados)
            console.log("validacionesVacacionesDTOList:")
            console.log(this.validacionesVacacionesDTOList)

          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
  },
  mounted() {
    this.getVacacionesEmpleadosManager()
    this.getValidations()
  }
}
</script>

<style scoped>

</style>