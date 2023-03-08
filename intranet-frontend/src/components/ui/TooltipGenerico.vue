<template>
    <v-tooltip
        bottom
        open-delay="200"
        close-dealy="200"
        content-class="custom-tooltip"
        :disabled="!tooltipText"
    >
        <template v-slot:activator="{ on, attr }">
            <span
                v-bind="attr"
                v-on="on"
            >
                <span>{{ descriptionText }}</span>
            </span>
        </template>  
        <span>{{ tooltipText }}</span>
    </v-tooltip>    
</template>

<script>
export default {
    name: "TooltipValidators",
    props: {
        tooltipText: {
            type: String
        },
        descriptionText: {
            type: String,
        }
    }
}
</script>