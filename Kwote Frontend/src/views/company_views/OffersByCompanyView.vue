<template>
    <v-container>
        <v-row>
            <v-col v-for="offer in offerStore.offersForCompany.offers" :key="offer.offer.offerId"
            cols="12"
            md="4">
                <MyOfferComponent @action="reload" :offer="offer"/>
            </v-col>
        </v-row>
    </v-container>
    <v-snackbar v-model="reported" location="bottom end">
        Auftrag gemeldet
    </v-snackbar>
</template>

<script setup>
import {useOfferStore} from "@/store/offerStore";
import MyOfferComponent from "@/components/MyOfferComponent.vue"
import {ref} from "vue";
const offerStore = useOfferStore()
const reported = ref(false)
function reload() {
    offerStore.getOffersForCompany()
    reported.value = true
}

</script>



<style scoped>

</style>
