<template>
  <div style="height: 800px !important;">

    <v-row>
      <v-col cols="12" lg="6">
        <v-row></v-row>
        <v-row></v-row>
      </v-col>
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

export default {
  name: "DashboardVacacionesManager",
  components: {
    CalendarioDasboard,
  },
  data() {
    return {
      vacacionesEmpleadosPorManager: []
    }
  },
  methods: {
    getVacacionesEmpleadosManager() {
      vacacionesService.solicitudesVacacionesByManager()
          .then((result) => {
            console.log(result.data)

            this.vacacionesEmpleadosPorManager = this.mapeoEventos(result.data)


          })
          .catch((error) => {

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
  },
  computed: {
    getEvents() {
      return []
    }
  },
  mounted() {
    this.getVacacionesEmpleadosManager()
  }
}
</script>

<style scoped>

</style>