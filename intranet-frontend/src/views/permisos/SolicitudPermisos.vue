 <template>
 <div>
 <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
    <v-row class="mt-5 mb-5 ml-0">
        <div>
          <h2>{{ this.pageTitle }}</h2>
        </div>
      </v-row>
      <v-row>
        <v-select
        outlined
        class="v-selector-class"
        :items="permissions"
        :label="$t('tPermissionsManteinance')"
        :rules="[rules.val.required]"
        >
        </v-select>
      </v-row>
      <v-row class="justificacion-botonera mr-1">
          <v-btn class="mr-5 ml-3" color="primary">

            {{this.$t("bRequest")}}
          </v-btn>

      </v-row>
 </v-card>
  <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
    <v-row class="pt-5 ml-3 pb-5">
     <h2 class="font-weight-bold mt-1 "> {{ this.$t("lRecordPermissions") }} </h2>
     <div  class="ml-2 mt-n1" v-show="!record">
        <v-btn icon plain @click="recordTrue" large>
            <v-icon>
              mdi-menu-down
            </v-icon>
          </v-btn>
     </div>
     <div class="ml-2 mt-n1" v-show="record">
        <v-btn icon plain @click="recordFalse" large>
            <v-icon>
              mdi-menu-up
            </v-icon>
          </v-btn>

     </div>
     </v-row>

     <v-data-table 
     :items="recordItems"
     v-if="record" 
     :headers="headers"
     hide-default-footer
      fixed-header
      class="elevation-0 table mt-3 mb-3"
      :no-data-text="this.$t('tNoDataAvailable')"
      :class="{
          headerTablaDark: isDark,
          headerTablaLight: !isDark,
          scrollBarHorizontal1_dark: isDark,
          scrollBarHorizontal1_light: !isDark,
        }"
     
     
     
     >
     
     <template  v-slot:[`item.actions`]="{}">
        <v-menu offset-y transition="slide-y-transition">
        <template v-slot:activator="{ on }">
            <v-btn  :disabled="disableProofUpload" v-if="!showProofDownload" icon v-on="on">
                <v-icon>
                    mdi-file-plus 
                </v-icon>
              </v-btn>
              <v-btn   v-if="showProofDownload" icon v-on="on">
                <v-icon>
                   mdi-file-download
                </v-icon>
              </v-btn>
        </template>
        </v-menu>
     </template>
     </v-data-table>
  </v-card>
     
 </div>
  
</template>

<script>

import validations from '@/mixins/validations'
export default {
    name:'solicitudPermisos',
    data(){
        return{
            user:{},
            record:true,
            permissions:["Permiso 1", "Permiso 2","Permiso 3","Permiso 4 ","Permiso 5", "Permiso 6","Permiso 7","Permiso 8"],
             rules:{
                val:validations,


            },
            headers:[
                {text:this.$t("lPermissionName"),value:"permissionsName",class: "headerTableColor",cellClass: 'text-truncate truncate-config'},
                {text:this.$t("lDateRequest"),value:"dateRequest",class: "headerTableColor",cellClass: 'text-truncate truncate-config'},
                {text:this.$t("lPermissionPeriod"),value:"permissionPeriod",class: "headerTableColor",cellClass: 'text-truncate truncate-config'},
                {text:this.$t("lProof"), value:'actions', align: 'right',class: "headerTableColor" }
            ],
            recordItems:[{permissionsName:"Permiso 1",dateRequest:"20/05/2023",permissionPeriod:"21/05/2023-24/05/2023"}],
            disableProofUpload:true,
            showProofDownload:false,
            
        }
        
    },
    methods:{
        getUserLoggedIn(){
            this.user = JSON.parse(this.$store.getters.user)
        },
        recordTrue(){
            this.record=true;
        },
        recordFalse(){
            this.record=false;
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
    mounted(){
        this.getUserLoggedIn();
    }

}
</script>

<style>

</style>