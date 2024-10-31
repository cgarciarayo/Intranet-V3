<template>
  <div>
  <v-dialog  :persistent="persistent" v-model="active" @click:outside="handleClickOutside" width="500px" >
    <v-card color="background3">
      <div class="py-10 px-5">
        <v-row class="d-flex flex-row justify-center mb-3">
          <v-icon v-if="icon == 'question'" size="90" class="text_light">mdi-help-circle-outline</v-icon>
          <v-icon v-else-if="icon == 'success'" size="90" style="color: yellowgreen">mdi-check-circle-outline</v-icon>
          <v-icon v-else-if="icon == 'error'" size="90" style="color: red">mdi-close-circle-outline</v-icon>
          <v-icon v-else-if="icon == 'warning'" size="90" style="color: goldenrod">mdi-alert-circle-outline</v-icon>
        </v-row>
        <v-row class="d-flex flex-row justify-center mb-3">
          <h3 class="mx-5" style="text-align: center !important;">{{this.title}}</h3>
        </v-row>
        <v-row class="d-flex flex-row justify-center mb-5">
          <span class="mx-5" style="text-align: center !important;">{{this.string}}</span>
        </v-row>
        <v-row v-if="flagTextArea" class="d-flex flex-row justify-center">
          <v-col cols="12">
            <v-textarea
                class="mx-5 textAreaDialog"
                solo
                flat
                :rules="[rules.validations.notEmptyText]"
                :label="textAreaLabel"
                :placeholder="$t('lRequiredPlaceholder')"
                v-model="textAreaText"
                background-color="headerTableColor"
                hide-details
            >
            </v-textarea>
          </v-col>
          <p v-if="!textAreaIsValid" style="color: red; text-align: center;" class="mx-5">{{textAreaValidation != '' ? textAreaValidation: 'Este campo no puede estar vacío o tener más de 50 caracteres.'}}</p>

        </v-row>
        <v-row v-else-if="flagTextAreaWithLength" class="d-flex flex-row justify-center">
          <v-col cols="12">
            <v-textarea
                class="mx-5 textAreaDialog"
                solo
                flat
                :rules="[rules.validations.notEmptyAndMaxLength200]"
                :label="textAreaLabel"
                :placeholder="$t('lRequiredPlaceholder')"
                v-model="textAreaText"
                background-color="headerTableColor"
                hide-details
            >
            </v-textarea>
          </v-col>
          <p v-if="!textAreaWithLengthIsValid" style="color: red; text-align: center;" class="mx-5">{{textAreaValidation != '' ? textAreaValidation: 'Este campo no puede estar vacío o tener más de 200 caracteres.'}}</p>

        </v-row>
        

        <v-row v-if="flagButtonYesOrNoPermiso" class="d-flex flex-row justify-center  mt-5">
            <v-btn class="mr-4" color="primary" @click="reject">{{ this.$t('bRejectJustificante') }}</v-btn>
        </v-row>
        <v-row v-if="flagButtonYesOrNoPermiso" class="d-flex flex-row justify-center  mt-5">
            <v-btn class="mr-4" color="primary" @click="rejectPermiso">{{ this.$t('bRejectPermiso') }}</v-btn>
        </v-row>
        <v-row v-if="flagButtonYesOrNoPermiso" class="d-flex flex-row justify-center mt-5">
          <v-btn :class="{ btn_selector_light: !isDark, btn_selector_dark: isDark }" @click="cancel">{{ $t('bCancel') }}</v-btn>
        </v-row>
	
        <v-row v-else-if="flagButtonYesOrNo" class="d-flex flex-row justify-center">
          <v-btn class="mr-3" color="primary" @click="confirm">{{ this.$t('bYes') }}</v-btn>
          <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="denied">{{ this.$t('bNo') }}</v-btn>
        </v-row>
        <v-row v-else-if="flagButtonCancelOrReject" class="d-flex flex-row justify-center">
          <v-btn class="mr-3" color="primary" @click="reject" >{{ this.$t('bReject') }}</v-btn>
          <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="cancel" >{{ this.$t('bCancel')}}</v-btn>
        </v-row>
      </div>
    </v-card>
  </v-dialog>
  </div>
</template>
<script>
import validations from "@/mixins/validations";

export default {
  name: 'DialogAvisos',
  props:{
    persistent: {Type: Boolean, default: false},//Prop de persistencia
    title: {Type: String, required: false},//Prop de titulo
    outside: {Type: Boolean, required: false},//Prop de mandar una ubicación atrás al pulsar fuera
    string:{Type: String, required: false},//Prop de texto que acompaña al título
    icon:{Type: String, required: false},//Prop de icono
    flagButtonYesOrNo:{Type: Boolean, required:false, default: false},//Flag para activar botonera de si o no
    flagButtonCancelOrReject:{Type: Boolean, required:false, default: false},//flag para activar botonera de cancelar o rechazar
    flagButtonYesOrNoPermiso:{Type: Boolean, required:false, default: false},//flag para activar botonera de cancelar o rechazar permiso cuando esta pendiente de justificar
    flagTextArea:{Type:Boolean, required:false, default:false},//Flag para activar text area
    flagTextAreaWithLength:{Type:Boolean, required:false},
    textAreaLabel:{Type: String, required: false, default: ''},// Prop para string por defecto del area de texto
    textAreaValidation:{Type:String, required: false, default: 'Este campo no puede estar vacío'},//Prop para texto del mensaje de validación

  },
  data(){
    return{
      //Objetos que retorna el componente en función de la respuesta
      resultYesOrNo:{//En caso de que espre respuesta
        value:'',
        isConfirmed:'',
        isDenied:'',
        isDimissed:''
      },
      resultDimissed:{//En caso de que no espere respuesta
        dimiss:'',
        isConfirmed:'',
        isDenied:'',
        isDimissed:''
      },
      active: false, //activdor del v-dialog
      resolve: null,//función que se usará para enviar la respuesta del pop up
      textAreaWithLengthIsValid: true,
      textAreaText: '', //Texto que aparece por defecto en el area de texto
      textAreaIsValid: true, //Variable para saber si el texto introducido es válido
      rules: {
        validations: validations,
      }
    }
  },
  methods:{
    popUp(){//Activar pop up sin esperar respuesta
      this.active = true
    },
    popUpPromise(){//Activar pop up creando promesa ya que se espera una respuesta
      this.active = true
      return new Promise( (resolve, reject) => { this.resolve = resolve })
    },
    confirm() {//Método que se ejecuta cuando se acepta el dialog
      this.active = false
      this.resultYesOrNo.isConfirmed = true
      this.resultYesOrNo.isDenied = false
      this.resultYesOrNo.isDismissed = false
      this.resultYesOrNo.value = true
      this.resolve(this.resultYesOrNo)
    },
    denied(){//Método que se ejecuta cuando se cancela el dialog
      this.active = false
      this.resultYesOrNo.isConfirmed = false
      this.resultYesOrNo.isDenied = true
      this.resultYesOrNo.isDismissed = false
      this.resultYesOrNo.value = false
      this.resolve(this.resultYesOrNo)
    },
    isDimissed(){//Método que se ejecuta cuando se pincha fuera del dialog, sólo en caso de que el dialog permita ser cancelado
      if(this.flagButtonYesOrNo){
        this.resultDimissed.dimiss = 'backdrop'
        this.resultDimissed.isConfirmed = false
        this.resultDimissed.isDenied = false
        this.resultDimissed.isDimissed = true
        this.resolve(this.resultDimissed)
      }
    },
    cancel(){//Metodo que se ejecuta cuando se aprieta el boton cancelar
      this.active = false
      this.textAreaIsValid = true
      this.textAreaWithLengthIsValid = true;
      this.textAreaText = ''
    },
    reject(){//Método que se ejecuta cuando se aprieta el botón rechazar
      this.resultYesOrNo.isConfirmed = true
      this.resultYesOrNo.isDenied = false
      this.resultYesOrNo.isDimissed = false

      if(this.flagTextArea && (this.textAreaText == '' || this.textAreaText.trim().length === 0 ||this.textAreaText.trim().length > 200)){
        this.textAreaIsValid = false
      }
      else if (this.flagTextAreaWithLength && (this.textAreaText == '' || this.textAreaText.trim().length === 0 || this.textAreaText.length > 200))
        this.textAreaWithLengthIsValid = false
      else{
        this.active=false
        this.resultYesOrNo.value = this.textAreaText
        this.textAreaText = ''
        this.textAreaIsValid = true
        this.textAreaWithLengthIsValid = true
        this.resolve(this.resultYesOrNo)
      }
    },
    rejectPermiso(){//Método que se ejecuta cuando se aprieta el botón rechazar permiso
      this.resultYesOrNo.isConfirmed = true
      this.resultYesOrNo.isDenied = false
      this.resultYesOrNo.isDimissed = false
      this.resultYesOrNo.rechazoPermiso = true

      if(this.textAreaText == '' || this.textAreaText.trim().length === 0 ||this.textAreaText.trim().length > 200){
        this.textAreaIsValid = false
      }else{
        this.active=false
        this.resultYesOrNo.value = this.textAreaText
        this.textAreaText = ''
        this.textAreaIsValid = true
        this.resolve(this.resultYesOrNo)
      }
    },
    handleClickOutside(){
      if (this.outside){
        this.$router.go(-1)
      }
    }
  },
  computed:{
    isDark(){//Propiedad computada para el tema dark
      return this.$vuetify.theme.dark
    }
  }
}
</script>
<style>


</style>