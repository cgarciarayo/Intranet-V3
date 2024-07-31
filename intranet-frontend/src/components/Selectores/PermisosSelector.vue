<template>
<div>
    
    
    <v-dialog
    v-model="dialogListaPermisos"
    max-width="70%"
    hide-overlay
    transition="dialog-bottom-transition"
    @click:outside="cancel"
    >
    <v-card color="background3" class="pa-10">
        <v-row class="pb-4">
            <h2>{{this.pageTitle}}</h2>
        </v-row>
        <v-row>
        <v-col cols="12">
            <v-text-field
            persistent
            outlined
            class="text-field-class"
            append-icon="mdi-magnify"
            :label="$t('lFilterRequests')"
            single-line
            hide-details
            >
            </v-text-field>

        </v-col>
        </v-row>
        <componente-tabla-selecable

                ref="ComponenteTablaSelecable"
                :selection="singleSelect"
                :headers="headers"     
                :itemKey="itemKey"
                :elements="permisos"
                >
                

        </componente-tabla-selecable>
        <v-row class="mt-4 justificacion-botonera">


                    <v-btn
                    class="ml-3 mr-4"
                    color="primary"
                    >
                    {{ $t('bSave') }}
                    </v-btn>
                    <v-btn 
                    class="mr-2"
                    :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="cancel" >
                        {{ $t('bCancel') }}
                    </v-btn>
                </v-row>
        

    </v-card>

    </v-dialog>
</div>
    
</template>
<script>
import componenteTablaSelecable from '../ComponenteTablaSelecable.vue';
export default {

    name:"PermisosSelector",
    components:{
        componenteTablaSelecable,
    },
    props:{
        dialogListaPermisos:{type:Boolean,default:false},
        singleSelect: {type: Boolean,default: false},
    },
    data(){
        return{
          headers:[
            {text:"Permisos",value:"permisos",align:'center'}
          ],
            permisos:[

            ],
            itemKey:"idPermiso"
        }
    },
    methods:{
     cancel(){
        this.$emit('cancel')
     }
       

    },
    computed:{
        isDark(){
        return this.$vuetify.theme.dark;
    },
    pageTitle(){
        return this.$t('tSelectRequest') 
    },
    
    
    
    
    }
    

    
}
</script>