<template>
  <span class="badge" :class="type" justify="center">
    {{text}}
  </span>
</template>
<script>
export default {
  props: {
    type: {Type: String},
    title:{Type:String, required: true}
  },
  computed:{
    text(){
      return this.title
    }
  }
}
</script>
