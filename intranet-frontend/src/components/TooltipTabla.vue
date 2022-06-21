<template>
    <v-tooltip
        bottom
        open-delay="200"
        close-dealy="200"
        content-class="custom-tooltip"
        :disabled="tooltipText && tooltipText.length < textMaxLength"
    >
        <template v-slot:activator="{ on, attr }">
            <span
                v-bind="attr"
                v-on="on"
            >
                <span class="truncate " style="max-width: 230px;">{{ tooltipText }}</span>
            </span>
        </template>  
        <span  >{{ conditionalText ? conditionalText : tooltipText }}</span>
    </v-tooltip>    
</template>

<script>
export default {
    name: "TooltipTabla",
    props: {
        tooltipText: {
            type: String
        },
        textMaxLength: {
            type: String
        },
        conditionalText: {
            type: String,
            require: false
        }
    }
}
</script>
<style>
    .truncate {
     display: inline-block !important;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
  </style>


