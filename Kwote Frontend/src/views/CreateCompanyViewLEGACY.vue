<template>
    <form @submit.prevent="createCompany">
        <v-card-item v-if="!basics">
            <h1 class="mb-4">Registrieren</h1>
            <v-alert color="error" class="mb-4" closable v-model="showRegisterNumberWarning">
                <p>Diese Firmenbuchnummer ist bereits vorhanden</p>
            </v-alert>
            <v-text-field label="Firmenname" type="text" required variant="outlined" maxlength="255"
                          autocomplete="company-name" v-model="company.companyName" class="ma-1"/>
            <v-text-field label="Homepage" type="text" variant="outlined" maxlength="30"
                          autocomplete="company-homepage" class="ma-1" v-model="company.homepage"/>
            <v-text-field label="Firmenbuchnummer" class="ma-1" type="number" required variant="outlined" min="1"
                          autocomplete="registration number" v-model.number="company.registerNumber"/>
            <v-combobox class="ma-1"
                        v-model="company.trades"
                        :items="tradeStore.trades"
                        label="Firmenbranche"
                        multiple
                        closable-chips
                        chips
            ></v-combobox>
            <ImageUploadComponent @addPicture="savePicture" :label="'Profilbild(< 2MB)'"></ImageUploadComponent>
            <div class="text-center ma-3">
                <v-btn type="submit" color="primary" class="text-center">Weiter</v-btn>
            </div>
        </v-card-item>
        <v-card-item v-else>
            <h1 class="mb-4">Registrieren</h1>
            <address-component @wrong="showWrongAddress=true" @update="createCompany" :address="address">

                <template v-slot:action>
                    <div class="text-center ma-1">
                        <v-btn type="submit" color="primary" class="text-center">Weiter</v-btn>
                    </div>
                </template>
            </address-component>
        </v-card-item>
    </form>
    <v-snackbar v-model="showUnknownError" location="bottom end">
        Ein unbekannter Fehler ist aufgetreten. Bitte versuchen Sie es später erneut.
    </v-snackbar>
    <v-snackbar v-model="showWrongAddress" location="bottom end">
        Geben sie eine gültige Adresse ein
    </v-snackbar>
    <v-snackbar v-model="showAddressCreationSuccess" location="bottom end">
        Adresse erfolgreich angelegt
    </v-snackbar>
</template>

<script setup>
import {useRoute} from "vue-router";
import {computed, onBeforeMount, onMounted, ref} from "vue";
import {useCompanyStore} from "@/store/companyStore";
import {isAxiosError} from "axios";
import {useAuthStore} from "@/store/authStore";
import {useTradeStore} from "@/store/tradeStore";
import router from "@/router";
import ImageUploadComponent from "@/components/ImageUploadComponent"
import {useImageStore} from "@/store/imageStore";
import AddressComponent from "@/components/AddressComponent";
import {useAddressStore} from "@/store/addressStore";

const showWrongAddress = ref(false)
const showAddressCreationSuccess = ref(false)
const showRegisterNumberWarning = ref(false)
const showUnknownError = ref(false)
const companyStore = useCompanyStore()
const authStore = useAuthStore()
const tradeStore = useTradeStore()
const imageStore = useImageStore()
const address = ref({})
const isAddressCreated = ref(false)
const addressStore = useAddressStore()
const basics = ref(false)
let companyForRegistry;

const companyImage = ref()

const company = ref({
    companyName: null,
    registerNumber: null,
    homepage: null,
    trades: null,
    userId: null
})

function savePicture(image) {
    companyImage.value = image
}

function setAddress(newAddress) {
    address.value = newAddress
    address.value.userId = authStore.user.userId
    isAddressCreated.value = true;
    showAddressCreationSuccess.value = true;
}

async function createCompany(address) {

    if (!basics.value) {
        company.value.userId = authStore.user.userId;
        basics.value = true
    } else {
        address.userId = authStore.user.userId;
        address.primaryAddress = true
        try {
            await addressStore.createAddress(address)
            await companyStore.createCompany(company.value, companyImage.value)
            await addressStore.getAddress()
            await useAuthStore().loadResources()
            await router.push('/')
        } catch (err) {
            if (isAxiosError(err) && err.response?.status === 409) {
                return showRegisterNumberWarning.value = true
            }
            console.error(err)
            showUnknownError.value = true
        }
    }

}


</script>
