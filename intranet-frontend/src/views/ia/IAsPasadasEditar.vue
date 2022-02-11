<template>
  <div>
    <div class="mt-5 ml-5" >
      <h1>{{this.pageTitle}}</h1>
    </div>
    <v-card v-if="this.pageTitle === 'IAs Pasadas'" class="ma-5" title elevation="4">
      <v-card-title class="pb-0" v-for="(user,i) in user" :key="i">
        {{ user.idCiaEmpleado }} - {{ user.nombre }} {{ user.primerApellido }} {{ user.segundoApellido }}
      </v-card-title>
      <ImputacionesActividad :selectedIA = "this.selectedIA"></ImputacionesActividad>
    </v-card>
  </div>
</template>
<script>
import ImputacionesActividad from "@/components/ImputacionesActividad";
import {empleadosService} from "@/services/mantenimiento/empleados.service";

export default{
  components: {
    ImputacionesActividad
  },
  data(){
    return{
      name: 'IAsPasadasEditar',
      iaDialog: false,
      user:[],
    }
  },
  methods:{
    getUserLoggedIn(){
      empleadosService.getUserLoggedIn().then((user)=>{
        this.user.push(user.data)
      }).catch((error) => {
            console.log(error)
          })
    },
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title;
    }
  },
  props: ["selectedIA"],
  mounted() {
    this.getUserLoggedIn()
  }
}
</script>