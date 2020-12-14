<template>
  <div>
    <v-card-text>
      {{element}}
    </v-card-text>
  </div>
</template>

<script>
import {ProyectoService} from '@/services/proyectos/proyecto.service'


export default {
  name: 'Proyecto',
  data () {
    return {
      element: [],
      editedItem: {
        idProyecto:-1
      },
      defaultProject: {
        idProyecto:-1
      }
    }
  },
  methods: {
    getProjectInfo () {
      this.element = []
      ProyectoService.retrieveProjectInfo(this.$route.params.id)
          .then((response) => {
            this.element = response.data
            console.log(this.element)
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
    },
    showErrorMessage () {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
      })
    }
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    }
  },
  mounted () {
    this.getProjectInfo(this.$route.params.id)
  }
}
</script>

