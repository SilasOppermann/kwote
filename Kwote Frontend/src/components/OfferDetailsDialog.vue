<template>
    <v-dialog v-model="offerDetailsDialog" width="auto" content-class="my-custom-dialog">
        <slot/>
            <div class="d-flex justify-end" style="background: lightgrey">
                <div>
                    <v-btn icon class="ma-2" @click="showReportDialog=true">
                    <v-icon>mdi-alert-circle-outline</v-icon>
                    </v-btn>

                <v-tooltip
                    activator="parent"
                    location="end"
                >Angebot melden
                </v-tooltip>
                </div>

                <v-btn icon class="cancel-button ma-2" @click="offerDetailsDialog = false">
                    <v-icon>mdi-close</v-icon>
                </v-btn>            </div>
        <v-card>
            <v-card-title>
                <div style="display: flex; justify-content: start" class="ml-2 mb-4 mt-4">
                    <v-btn  elevation="4" color="primary" @click="router.push('/company/'+props.offer?.companyDto?.companyId)">Firma {{ props.offer?.companyDto?.companyName }}
                    </v-btn>
                </div>
            </v-card-title>
            <v-card-text>
                <v-text-field variant="outlined" type="text" label="Preis"  readonly v-model="props.offer.price"/>
                <v-textarea variant="outlined" type="text" label="Details" readonly v-model="props.offer.offerText"/>
            <v-card-text v-if="directionsData"><b>
                Distanz: {{directionsData?.distance.text}}<br>
                Fahrdauer: {{directionsData?.duration.text}}
            </b>
            </v-card-text>
            </v-card-text>

                <v-btn v-if="!offer.accepted"  color="green"  class="ma-auto mb-2" width="200" text @click="updateOffer">Angebot akzeptieren</v-btn>
                <v-btn v-if="!offer.accepted" color="red"  class="ma-auto mb-3" width="200"  text @click="declineOffer">Angebot ablehnen</v-btn>
                <div v-else-if="offer.accepted && !offer.confirmed">
                <v-chip color="blue">Bestätigung gesendet. Warten auf Antwort</v-chip>
                </div>
            <div v-else>
                <v-btn  color="green"
                       class="ma-auto mb-3"
                       width="200"
                       @click="finishProject">
                    Projekt abschließen
                </v-btn>
                                <v-btn @click="createChatroom(offer)">
                                    Firma Kontaktieren
                                </v-btn>
            </div>
        </v-card>
    </v-dialog>

    <report-dialog @confirmReport="sendReport" v-model="showReportDialog">
        <v-card-title>
        Angebot melden
    </v-card-title>
    </report-dialog>

    <v-snackbar v-model="offerAccepted" location="bottom end">
        Angebot angenommen, warten auf Bestätigung
    </v-snackbar>
    <v-snackbar v-model="reported" location="bottom end">
        Angebot gemeldet
    </v-snackbar>
    <v-snackbar v-model="reportedFailed" location="bottom end">
        Fehler! Sie haben das Angebot bereits gemeldet.
    </v-snackbar>
</template>

<script setup>
import {computed, ref, toRaw} from 'vue';
import axios, {isAxiosError} from "axios";
import {useReportStore} from "@/store/reportStore";
import ReportDialog from "@/components/ReportDialog";
import router from "@/router";
import {useMessageStore} from "@/store/messageStore";
import {useAuthStore} from "@/store/authStore";

const showReportDialog = ref(false)

const props = defineProps(['offer', 'modelValue', 'directionsData'])
const emit = defineEmits(['update:modelValue', 'offer', 'finishProject'])

const offerDetailsDialog = computed({
    get() {
        return props.modelValue
    },
    set(value) {
        emit('update:modelValue', value)
    }
})
const price = ref(props.offer.price)
const accepted = ref(props.offer.accepted)
const confirmed = ref(props.offer.confirmed)
const offerAccepted = ref(false)
const reportOffer = ref({})
const reportStore = useReportStore()
const reported = ref(false)
const reportedFailed = ref(false)
const messageStore = useMessageStore()
const authStore = useAuthStore()

const dialog = ref(false);


function updateOffer() {

    accepted.value = true
    props.offer.accepted = true
    emit('offer', toRaw(props.offer))
    // offerAccepted.value = true
    offerDetailsDialog.value = false
}

function declineOffer() {
    props.offer.rejected = true
    emit('offer', toRaw(props.offer))
    offerDetailsDialog.value = false}

async function sendReport(report) {

    try {

        reportOffer.value.reportedOfferId = props.offer.offerId
        reportOffer.value.reportText = report.value.reportText
        await reportStore.reportOffer(reportOffer.value)
        props.offer.rejected = true
        props.offer.accepted = false
        props.offer.reported = true
        reported.value = true
        emit('offer', toRaw(props.offer))
        offerDetailsDialog.value = false
    } catch (err) {
        if (isAxiosError(err) && err.response?.status === 403) {
            return reportedFailed.value = true
        }
    }

}

async function createChatroom(offer){
    const userIdArray= [authStore.user.userId, offer.companyDto.companyUserId]
    const chatIdString = Math.min(...userIdArray)+'_'+Math.max(...userIdArray)
    const chat = messageStore.chats.find(chat=>chat.chatIdString==chatIdString)
    if (!!chat){
        messageStore.activeChat=chat
    }else{
        messageStore.createChatroom({offerId:offer.offerId})
    }
}

    function finishProject() {
    props.offer.finished=true
        emit('finishProject', props.offer)
    }
</script>

<style scoped>
.cancel-btn {
    color: red;
}

.submit-btn {
    color: green;
}

>>> .my-custom-dialog {
    position: absolute;
    top: 200px;
    right: 530px;
}
</style>
