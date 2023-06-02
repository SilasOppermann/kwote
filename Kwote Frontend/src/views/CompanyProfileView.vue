<template>
    <v-container class="profileContainer">
<!--        <v-btn v-if="authStore.isAdmin || authStore.isUser" @click="$router.back()" color="primary">Zurück</v-btn>-->

        <div class="editPanel"
             v-if="showEditPanel">

            <button
                v-if="!editInfo"
                @click="editInfo=!editInfo"
                style="margin-left: 10px">
                <div
                     class="editButton">
                    <h4>
                        Bearbeiten
                    </h4>
                    <v-icon
                        icon="mdi-pencil-circle"
                        size="30px"
                    />
                </div>
            </button>
            <button
                v-if="editInfo"
                @click="saveChanges()"
                style="margin-left: 10px">
                <div
                     class="editButton">
                    <h4>
                        Speichern
                    </h4>
                    <v-icon
                        icon="mdi-check-circle"
                        size="30px"
                    />
                </div>
            </button>

            <button
                @click="userCanEdit=!userCanEdit"
                style="margin-left: 10px">
                <div v-if="userCanEdit"
                     class="editButton"
                >
                    <h4>
                        Nutzeransicht
                    </h4>
                    <v-icon
                        icon="mdi-eye"
                        size="30px"
                    />
                </div>
                <div v-if="!userCanEdit"
                     class="editButton"
                >
                    <h4>
                        Zurück
                    </h4>
                    <v-icon
                        icon="mdi-eye-remove"
                        size="30px"
                    />
                </div>

            </button>
        </div>
        <div class="profileHeader">
            <div class="profileImageContainer">
                <img class="profileImage" :src="imageStore.getImage(profile.companyProfileUrl).value">
                <div v-if="userCanEdit" class="overlay">
                    <EditProfilePictureComponent @saveImage="saveCompanyProfileImage"/>
                </div>
            </div>
            <div class="profileHeaderContent">
                <v-text-field
                    v-if="userCanEdit"
                    label="Firmenname"
                    v-model="profile.companyDto.companyName"
                    :readonly="!editInfo"
                />

                <h2 v-if="!userCanEdit">
                    {{ profile.companyDto.companyName }}
                </h2>
                <div v-if="!!profile.companyRating">
                    <div class="profileHeaderRating">
                        <v-icon icon="mdi-star"/>
                        <p><span> {{ profile.companyRating.toFixed(1) }}</span>/5</p>
                        <p> ({{ profile.numberOfRatings }} Bewertungen)</p>
                    </div>

                </div>

                <div v-else class="profileHeaderRating">
                    <p> Noch keine Bewertungen</p>
                </div>
                <div class="chips">
                    <v-chip v-for="trade in profile.companyDto.trade">
                        {{ trade }}
                    </v-chip>
                </div>
            </div>

        </div>
<div v-if="authStore.isTrial">
    <h1>Firma wurde noch nicht freigeschaltet</h1>
</div>
        <div class="profileBody">
            <div class="companyDescription">
                <h2>Beschreibung</h2>
                <v-textarea
                    v-if="userCanEdit"
                    v-model="profile.companyDto.description"
                    :readonly="!editInfo"
                    counter
                    maxlength="255"
                />
                <p v-if="!userCanEdit">
                    {{ profile.companyDto.description }}
                </p>
            </div>
            <div class="companyDescription">
                <h2>Homepage</h2>
                <v-text-field
                    v-if="userCanEdit"
                    v-model="profile.companyDto.homepage"
                    :readonly="!editInfo"
                    counter
                    maxlength="100"
                />
                <p v-if="!userCanEdit">
                    <a :href="'https://www.'+ profile.companyDto.homepage">{{ profile.companyDto.homepage }}</a>
                </p>
            </div>
            <div class="companyDescription">
                <h2>Firmenbuchnummer</h2>
                <p >
                    {{ profile.companyDto.registerNumber }}
                </p>
            </div>
            <div class="companyDescription">
                <h2>Addresse</h2>
                <p >
                        {{profile.companyDto.addressDto.streetName}} {{profile.companyDto.addressDto.streetNumber}} <br>

                        {{ profile.companyDto.addressDto.zip }},  {{ profile.companyDto.addressDto.city}} <br>

                        {{ profile.companyDto.addressDto.country }}

                </p>
            </div>
            <div>
                <h2 v-if="profile.portfolioImageUrls.length>0">Portfolio-Bilder</h2>
                <h2 v-else>Noch keine Bilder</h2>
                <div class="portfolioPictures">

                    <v-row>
                        <v-col
                            v-for="(imageUrl, index) in profile.portfolioImageUrls"
                            cols="4"
                            md="3"
                        >
                            <EnlargePictureDialogComponent
                                @deleteImage="deleteImage(imageUrl, index)"
                                :imageUrl="imageUrl"
                                :canEdit="userCanEdit"/>
                        </v-col>
                        <v-col
                            cols="4"
                            md="3"
                        >
                            <AddPortFolioPictureComponent
                                v-if="userCanEdit&&profile.portfolioImageUrls.length<=12"
                                @saveImage="saveImage"/>
                        </v-col>
                    </v-row>
                </div>
            </div>
            <div v-if="profile.ratingResponseDtos.length>0" class="ratingsContainer">
                <h2> Bewertungen </h2>
                <CompanyProfileRatingsComponent v-for="rating in profile.ratingResponseDtos" :rating="rating"/>
            </div>
        </div>
    </v-container>
</template>

<script setup>
import AddPortFolioPictureComponent from "@/components/AddPortFolioPictureComponent";
import EnlargePictureDialogComponent from "@/components/EnlargePictureDialogComponent";
import CompanyProfileRatingsComponent from "@/components/CompanyProfileRatingsComponent";
import {useStatisticsStore} from "@/store/statisticsStore";
import {ref} from "vue";
import {useImageStore} from "@/store/imageStore";
import {useAuthStore} from "@/store/authStore";
import EditProfilePictureComponent from "@/components/EditProfilePictureComponent";
import {useCompanyStore} from "@/store/companyStore";

const statisticsStore = useStatisticsStore()
const imageStore = useImageStore()
const authStore = useAuthStore()
const companyStore = useCompanyStore()
const profile = ref(statisticsStore.companyProfile)
const userCanEdit = ref(profile.value.companyDto.companyUserId === authStore.user?.userId)
const showEditPanel = ref(profile.value.companyDto.companyUserId === authStore.user?.userId)
const editInfo = ref(false)

async function saveChanges(){
    const {companyId,companyName, homepage, description }=profile.value.companyDto
    await companyStore.editCompany({companyId, companyName, homepage, description})
    editInfo.value=!editInfo.value
}

async function saveImage(image) {
    await imageStore.postPortfolioImage(image, profile.value.companyDto.companyId)
}

async function deleteImage(imageUrl, index) {
    const imageId = parseInt(imageUrl.match(/\d+$/)[0]);
    await imageStore.deletePortfolioImage(imageId, index)
}

async function saveCompanyProfileImage(image) {
    await imageStore.postCompanyImage(image)
}


</script>

<style scoped lang="scss">
/*Hier wird das SCSS in variables importiert und entfernt den präfix variables (scheißerklärung)*/
@use "@/assets/styles/variables.scss" as *;
/*Utiliy klasse aus dem Key-value Store*/
@use "sass:map";

span {
    font-weight: bolder;
}

.profileContainer {
    margin-top: 10px;
    padding: 0 30px;
    @media (min-width: map.get($grid-breakpoints, md)) {
        padding: 0 150px;
        margin-top: 40px;
    }
}

.editPanel {
    padding: 5px;
    display: flex;
    justify-content: space-around;
    align-items: center;
}

.editButton {
    display: flex;
    align-items: center;
}

.editButton > * {
    margin: 3px;
}

.profileHeader {
    display: flex;
    align-items: center;
    margin: 20px 10px;
}

.profileImageContainer {
    position: relative;
}

.profileImage {
    object-fit: cover;
    height: 150px;
    width: 150px;
    border-radius: 9999px;
}

.overlay {
    display: flex;
    justify-content: center;
    align-items: center;
    border-radius: 80px;
    background-color: rgba(255, 255, 255, 0.47);
    height: 50px;
    width: 50px;
    position: absolute;
    bottom: 20px;
    right: 20px;
}

.overlay:hover {
    background-color: white;
}

.profileHeaderContent {
    margin-left: 30px;
}

.profileHeaderRating {
    display: flex;
    flex-wrap: wrap;

}

.profileHeaderRating > * {
    padding: 0 5px;
}

.chips {
    margin-top: 5px;

}

.chips > * {
    margin-right: 5px;
    margin-top: 2px;
    margin-bottom: 2px;
}

.companyDescription {
    margin: 20px 0;
}
.companyDescription>p {
    margin-left: 20px;
}

.portfolioPictures {
    margin: 20px 0;
    padding: 0 30px;
}
</style>
