<template>
<div class="vista-mantenimiento">
<componente-cabecera
ref="componenteCabecera"
:pageTitle="pageTitle"
:search="search"
:flag-search="true"
:addFunction="addItem"
>
</componente-cabecera>
<componente-tabla>
    
</componente-tabla>

</div>
    
</template>
<script>
import ComponenteCabecera from '../../components/ComponenteCabecera.vue'
import ComponenteTabla from '../../components/ComponenteTabla.vue'
export default {
  components: { ComponenteCabecera, ComponenteTabla },
    name:'gestionPermisos',
    data(){
            return{
                search:''
            }
    },
    methods:{
        addItem(){

        }
    },
    computed:{
        pageTitle(){
            return this.$route.meta.title
        },
        isDark() {
      return this.$vuetify.theme.dark;
    },


    },
}
</script>