<template>
        <v-card @click="$emit('click')"
            class="ma-3 text-center"
            width="250"
                height="auto"
                color="#F5F5F5"
                style="overflow: auto"
        >
            <v-carousel v-if="props.project.imageUrlDtoList.length" show-arrows="hover" style="height: 250px">

                <v-carousel-item v-for="imageUrl in props.project.imageUrlDtoList"
                >
                    <img class="srcImg" :src="imageStore.getImage(imageUrl.imageUrl).value">
                </v-carousel-item>
            </v-carousel>
            <div v-else>
                <v-img
                    class="align-end text-white"
                    width="250"
                    height="250"
                    src="https://cdn.vuetifyjs.com/images/cards/docks.jpg"
                    cover
                >
                </v-img>
            </div>
            <v-card-title>{{ props.project.projectName }}</v-card-title>

            <v-card-actions >
                <v-btn v-if="!project.finished" color="primary" @click="projectDetailsDialog = true">
                    Details
                </v-btn>

                <v-btn v-if="!project.finished" color="red" @click="deleteProject()">
                    Löschen
                </v-btn>

                    <v-chip v-if="hasConfirmed && !props.project.finished" color="green" class="overflow-y-auto">
                        Bereit zum Abschluss
                    </v-chip>
                <v-chip v-if="hasConfirmed && !props.project.finished" color="green" class="overflow-y-auto">
                        Angebot wählen
                    </v-chip>



                <v-chip v-if="props.project.finished" color="green">
                    PROJEKT ABGESCHLOSSEN
                </v-chip>


                <v-btn v-if="props.project?.offers?.length > 0 &&!props.project.finished &&isMapPath" color="#146C94" class="mx-1"
                       @click="show = !show">Angebote einsehen
                    <v-icon :icon="show ? 'mdi-chevron-up' : 'mdi-chevron-down'"/>
                </v-btn>

                <v-chip v-if="props.project?.offers?.length==0 || !props.project?.offers" color="blue">
                    Noch keine Angebote erhalten
                </v-chip>
                <div v-if="!props.project.rated&&props.project.finished&&isMapPath">
                    <RateProjectDialog
                        v-if="!props.project.rated&&props.project.finished" :project="project"
                        @rateProject="rateProject"/>
                </div>
                <v-chip v-if="props.project.rated" color="green">
                    BEWERTET
                </v-chip>


            </v-card-actions>

            <v-expand-transition>

                <div v-show="show">
                    <v-divider></v-divider>
                    <v-card-text :style="{ height: dynamicHeight + 'px' }" style="overflow: auto">
                        <v-list v-for="offer in project.offers">
                            <v-btn block
                                       :color="offer.accepted && offer.confirmed ? 'green darken-4' : (offer.accepted && !offer.confirmed ? 'blue' : (!offer.accepted && !offer.confirmed ? 'yellow' : 'default'))"
                                       @click="emitOffer(offer)">
                                    ANGEBOT: {{offer.price}} €
                                </v-btn>
                        </v-list>

                    </v-card-text>
                </div>

                {{props.project}}

            </v-expand-transition>
        </v-card>
    <ProjectDetailsDialog :project="project" @save="updateProject" v-model="projectDetailsDialog"/>
</template>

<script setup>
import ProjectDetailsDialog from "@/components/ProjectDetailsDialog.vue";
import {computed, ref, toRaw} from "vue";
import OfferDetailsDialog from "@/components/OfferDetailsDialog";
import {useOfferStore} from "@/store/offerStore";
import {useProjectsStore} from "@/store/projectStore";
import {useImageStore} from "@/store/imageStore";
import RateProjectDialog from "@/components/RateProjectDialog";
import {useMessageStore} from "@/store/messageStore";
import {useAuthStore} from "@/store/authStore";
import {useRoute} from "vue-router";
const imageStore = useImageStore()
const messageStore = useMessageStore()
const authStore = useAuthStore()

const props = defineProps(['project'])
const emit = defineEmits(['updateProject', 'delete', 'rateProject', 'click', 'selectOffer'])
const show = ref(false)
const offerStore = useOfferStore()
const projectStore = useProjectsStore()
const projectDetailsDialog = ref(false)
const route=useRoute();
let isMapPath = false;


const path = computed(() =>route.path)
if(path.value==="/user/my-projects") {
    isMapPath = false
} else {
    isMapPath = true
}

const hasConfirmed = computed(() => {
    if(props.project?.offers) {
        return props?.project?.offers.some(obj => obj?.confirmed);
    } else {
        return false
    }
});

let dynamicHeight = computed(()=> {
    if (props.project?.offers) {
        return props.project?.offers?.length * 102 + 50
    } else {

    }
})

function test() {

}
function finishProject() {
    props.project.finished = true
    emit('updateProject', props.project)
}

function emitOffer(offer) {
    emit('selectOffer', offer)
}

function updateProject(updateProject) {

    props.project.projectName = updateProject.projectName
    props.project.projectText = updateProject.projectText
    props.project.trades = updateProject.tradeList
    props.project.startDate = updateProject.startDate
    props.project.endDate= updateProject.endDate
    emit('updateProject', props.project)
}

function rateProject(ratedProject, images, projectId) {
    props.project.rated = true
    emit('rateProject', ratedProject, images, projectId)
}

function deleteProject() {
    emit('delete', props.project)
}

async function updateOffer(offer) {
    await offerStore.updateOffer(offer)
    await projectStore.getUserProjectsWithOffer()

}

async function deleteOffer(offer) {
    await offerStore.deleteOffer(offer)
    await projectStore.getUserProjectsWithOffer()
}

async function createChatroom(offers){
    const confirmedOffer = offers.find(offer=>offer.confirmed==true)
    const userIdArray= [authStore.user.userId, confirmedOffer.companyDto.companyUserId]
    const chatIdString = Math.min(...userIdArray)+'_'+Math.max(...userIdArray)
    const chat = messageStore.chats.find(chat=>chat.chatIdString==chatIdString)
    if (!!chat){
        messageStore.activeChat=chat
    }else{
        messageStore.createChatroom({offerId:confirmedOffer.offerId})
    }
}

</script>

<style scoped>
.srcImg {
    object-fit: cover;
    width: 100%;
    height: 100%;
}

.v-card-actions {
    flex-wrap: wrap;
    justify-content: center;
}

</style>
