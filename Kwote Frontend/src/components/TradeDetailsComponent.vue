<template>
    <div class="text-center">

        <v-dialog v-model="tradeDetailsDialog" width="500px">
            <v-card>
                <v-card-title>Rubrikdetails</v-card-title>
                <v-card-text>

                    <v-text-field label="Rubrikname" type="text" required variant="outlined" maxlength="255"
                                  v-model="trade.trade"/>
                    <v-text-field label="Banner-URL" type="url"  variant="outlined" maxlength="255"
                                  v-model="trade.bannerImageUrl"/>
                    <v-text-field label="Cheeky Name" type="text"  variant="outlined" maxlength="255"
                                  v-model="trade.cheekyName"/>
                    <v-text-field label="Icon Name" type="text"  variant="outlined" maxlength="255"
                                  v-model="trade.iconName"/>
                </v-card-text>
                <v-card-actions class="ma-auto">
                    <v-btn  color="green" text @click="saveTrade">Rubrik speichern</v-btn>
                    <v-btn color="red" text @click="tradeDetailsDialog=false">Zurück</v-btn>
                </v-card-actions>
            </v-card>
        </v-dialog>
        {{trade}}
        <v-snackbar v-model="showTradeUpdateConfirmation" location="bottom end">
            Rubrik erfolgreich aktualisiert
        </v-snackbar>
    </div>
</template>

<script setup>
import {computed, ref} from "vue";
import {useTradeStore} from "@/store/tradeStore";
const showTradeUpdateConfirmation = ref(false)
const emit = defineEmits(['update:modelValue', 'updateTrade'])
const props = defineProps(['trade', 'modelValue'])
const tradeStore = useTradeStore()
const tradeDetailsDialog = computed({
    get() {
        return props.modelValue
    },
    set(value) {
        emit('update:modelValue', value)
    }
})

 function saveTrade() {
    emit('updateTrade', props.trade)
    showTradeUpdateConfirmation.value = true


}
</script>
