 <template>
 <div>
   <componente-cabecera
   ref="componenteCabecera"
   :pageTitle="pageTitle"
   :flagPermisos="true"
   
   >
   </componente-cabecera>
     
   
   


 </div>
  
</template>

<script>
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import componenteCabecera from '../../components/ComponenteCabecera.vue';
export default {
    name:'solicitudPermisos',
    components:{
        ComponenteCabecera
       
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