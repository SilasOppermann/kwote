<template>
    <form @submit.prevent="getRegistrationData">
        <v-card-item v-if="basics">
            <h1 class="mb-4">Registrieren</h1>
            <v-alert color="error" class="mb-4" closable v-model="showEmailWarning">
                <p>Diese E-Mail-Adresse ist bereits vorhanden</p>
            </v-alert>
            <v-text-field label="Vorname" type="text" required variant="outlined" maxlength="255"
                          autocomplete="given-name" v-model="registration.firstName"/>
            <v-text-field label="Nachname" type="text" required variant="outlined" maxlength="255"
                          autocomplete="family-name" v-model="registration.lastName"/>
            <v-text-field label="E-Mail-Adresse" type="email" required variant="outlined" maxlength="255"
                          autocomplete="email" v-model="registration.email" :rules="[emailValidation]"
                          hint="Geben Sie eine gültige E-Mail Adresse ein"/>
            <v-text-field label="Passwort" type="password" required variant="outlined" maxlength="255"
                          autocomplete="new-password" class="mb-4" v-model="registration.password" :rules="[counter]"
            />
            <v-select
                label="Role" required variant="outlined" v-model="registration.role"
                :items="['USER', 'ADMIN', 'COMPANY']"
            ></v-select>
            <ImageUploadComponent @addPicture="savePicture" :label="'Profilbild(< 2MB)'"></ImageUploadComponent>
            <v-btn type="submit" color="primary" block class="mb-2">Registrieren</v-btn>
            <v-btn to="/login" variant="text" color="primary" block exact>Login</v-btn>
        </v-card-item>

        <v-card-item v-if="companyBasics">
            <h1 class="mb-4">Registrieren</h1>
            <v-alert color="error" class="mb-4" closable v-model="showRegisterNumberWarning">
                <p>Diese Firmenbuchnummer ist bereits vorhanden</p>
            </v-alert>
            <v-text-field
                label="Firmenname" type="text" required variant="outlined" maxlength="255"
                          autocomplete="company-name" v-model="company.companyName" class="ma-1"/>
            <v-text-field label="Homepage" type="text" variant="outlined" maxlength="30"
                          autocomplete="company-homepage" class="ma-1" v-model="company.homepage"/>
            <v-textarea
                clearable
                counter
                required
                label="Beschreibung" type="text" variant="outlined" maxlength="255"
                          autocomplete="company-homepage" class="ma-1" v-model="company.description"/>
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
        <v-card-item v-if="!companyBasics && !basics && !success">
            <h1 class="mb-4">Registrieren</h1>
            <address-component @wrong="showWrongAddress=true" @update="getRegistrationData" :address="address">

                <template v-slot:action>
                    <div class="text-center ma-1">
                        <v-btn type="submit" color="primary" class="text-center">Weiter</v-btn>
                    </div>
                </template>
            </address-component>
        </v-card-item>
        <v-card-item v-if="success">
            <h1 class="mb-4">Registrieren</h1>
            <v-card-text>
                Ihre Firma wurde erfolgreich angelegt und wird von einem Administrator innerhalb von 24h freigegeben.
            </v-card-text>
            <div class="text-center ma-1">
                        <v-btn to="/" color="primary" class="text-center">Weiter</v-btn>
                    </div>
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
import {useAuthStore} from '@/store/authStore'
import {useImageStore} from "@/store/imageStore";
import {ref} from 'vue'
import {isAxiosError} from 'axios'
import {useRouter} from 'vue-router'
import ImageUploadComponent from '@/components/ImageUploadComponent'
import {useCompanyStore} from "@/store/companyStore";
import {useTradeStore} from "@/store/tradeStore";
import {useAddressStore} from "@/store/addressStore";
import AddressComponent from "@/components/AddressComponent.vue";


const success = ref(false)
const showEmailWarning = ref(false)
const companyBasics = ref(false)
const showWrongAddress = ref(false)
const showAddressCreationSuccess = ref(false)
const showRegisterNumberWarning = ref(false)
const showUnknownError = ref(false)
const companyStore = useCompanyStore()
const authStore = useAuthStore()
const tradeStore = useTradeStore()
const imageStore = useImageStore()
const address = ref({})
const addressStore = useAddressStore()
const basics = ref(true)
const profileImage = ref()
const companyImage = ref()

const company = ref({
    companyName: null,
    registerNumber: null,
    homepage: null,
    description: null,
    trades: null,
    userId: null
})
const router = useRouter()
const counter = value => value.length >= 8 || 'Passwort muss mindestens 8 Zeichen lang sein'
const emailPattern = /^(([^<>()[\]\\.,;:\s@"]+(\.[^<>()[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
const emailValidation = value => emailPattern.test(value) || 'Ungültige E-Mail Adresse.';
const registration = ref({
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    role: 'ADMIN'
})

async function register() {
    try {
        await authStore.register(registration.value, profileImage.value)
        if (authStore.isTrial) {
            address.value.userId = authStore.user.userId
            address.value.primaryAddress = true
            await addressStore.createAddress(address.value)

            company.value.userId = authStore.user.userId
            await companyStore.createCompany(company.value, companyImage.value)
            await useAuthStore().loadResources()

            success.value = true;
        } else if (authStore.isUser) {
            await router.push('/')
        } else if (authStore.isAdmin) {
            await router.push('/admin/reports')
        }
    } catch (err) {
        if (isAxiosError(err) && err.response?.status === 409) {
            return showEmailWarning.value = true
        } else {
            console.error(err)
            showUnknownError.value = true
        }
    }
}

    function savePicture(image) {
        if (basics.value) {
            profileImage.value = image
        } else {
            companyImage.value = image

        }
    }

    async function getRegistrationData(object) {

        if (registration.value.role === "COMPANY") {

            if (basics.value) {
                basics.value = false
                await tradeStore.getTrades()
                companyBasics.value = true

            } else if (companyBasics.value) {
                companyBasics.value = false
                console.log(companyBasics.value)
                console.log(basics.value)
            } else {
                address.value = object
                await register()
            }
        } else {
            await register()
        }
    }

</script>
