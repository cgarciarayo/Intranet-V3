 <template>
 <div>
   <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle pb-7">
    <v-row class="mt-5 mb-5 ml-0">
        <div><h2>{{this.pageTitle}}</h2></div>
    </v-row>
    <v-col cols="12" md="3" sm="6">
                    <v-autocomplete
                        outlined
                        class="text-field-class"
                        item-text="nombre"
                        append-icon="mdi-form-select"
                        :label="$t('lPermissionsType')"
                     
                    ></v-autocomplete>
                  </v-col>
                 
    
   </v-card>
     
   
   


 </div>
  
</template>

<script>
//import componenteCabecera from '../../components/ComponenteCabecera.vue';
export default {
    name:'solicitudPermisos',
    components:{
       
    },
    data(){
        return{
            user:{}
        }
        
    },
    methods:{
        getUserLoggedIn(){
            this.user = JSON.parse(this.$store.getters.user)

        }

    },
    computed:{
        pageTitle(){
            return this.$route.meta.title
        }
    },
    mounted(){
        this.getUserLoggedIn();
    }

}
</script>

<style>

</style>