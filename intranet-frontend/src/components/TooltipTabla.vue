<template>
    <v-tooltip
        bottom
        open-delay="200"
        close-delay="200"
        content-class="custom-tooltip"
        :disabled="tooltipText && tooltipText.length < textMaxLength"
    >
        <template v-slot:activator="{ on, attr }">
            <span
                v-bind="attr"
                v-on="on"
            >
                <span class="truncate-table-control" :style="{maxWidth: textMaxLength*18 +'px', textDecoration: lineThroughText ? lineThrough : none}">{{ tooltipText }}</span>
            </span>
        </template>  
        <span>{{ conditionalText ? conditionalText : tooltipText }}</span>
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
        },
        lineThroughText: {
            type: Boolean,
            require: false
        },
    },
    data() {
        return{
            lineThrough: "line-through",
            none: "none"
        }
    }
}
</script>


