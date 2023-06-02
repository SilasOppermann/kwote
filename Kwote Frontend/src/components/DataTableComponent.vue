<template>
        <v-card>
            <v-card-title>
                <slot/>

                <v-spacer></v-spacer>
                <v-text-field
                    v-model="search"
                    append-icon="mdi-magnify"
                    label="Search"
                    single-line
                    hide-details
                ></v-text-field>
            </v-card-title>
        <v-data-table
            v-model:items-per-page="itemsPerPage"
            :headers="props.header"
            :items="props.objects"
            :search="search"
            item-value="name"
            class="elevation-1">

            <template v-slot:item.reportedByUser="row">
            </template>

            <template v-slot:item.reportedUser="row">
            </template>
            <template v-slot:item.details="row">
                <td v-if="!row.item.value.finished">
                    <v-btn class="ma-1" color="primary" @click="showUserDetails(row.item.value.reportedByUser)">Verfasser</v-btn>
                    <v-btn v-if="row.item.value.reportedUser.userId!=0" class="ma-1" color="secondary" @click="showUserDetails(row.item.value.reportedUser)">Gemeldete Benutzer
                    </v-btn>
                    <v-btn v-if="row.item.value.reportedOffer.offerId!=0" class="ma-1" color="info" @click="showReportedOffer(row.item.value.reportedOffer)">Gemeldetes Angebot</v-btn>
                    <v-btn v-if="row.item.value.reportedProject.projectId!=0" class="ma-1" color="#B3E5FC" @click="showReportedProject(row.item.value.reportedProject)">Gemeldeter Auftrag</v-btn>
                </td>
            </template>
            <template v-slot:item.actions="row">
                <td>
                    <v-btn v-if="!row.item.value.finished" @click="finishReport(row.item.value)" color="green">Abschließen</v-btn>
                    <v-btn v-if="row.item.value.finished" @click="deleteAll(row.item.value)" color="red">Alles löschen</v-btn>
                </td>
            </template>


            <template v-slot:item.finished="row">
                <td>
                    <v-icon size="x-large" icon="mdi-circle" :color="row.item.value.finished ? 'green' : (row.item.value?.reportedOffer?.deleted || row.item.value?.reportedUser?.deleted || row.item.value?.reportedProject.deleted) ? 'yellow' : 'red'"/>

                </td>
            </template>

            <template v-slot:item.userDto.locked="row">
                    <td>
                        <v-icon size="x-large" icon="mdi-circle" :color="row.item.value.userDto.locked ? 'red' : 'green'"/>
                    </td>
                </template>
            <template v-slot:item.userAction="row">
                <td>
                    <v-btn v-if="row.item.value.companyDto" class="ma-1" @click="showUserDetails(row.item.value.userDto)" color="primary">Firmenseite</v-btn>
                    <v-btn v-if="!row.item.value.userDto.locked" class="ma-1" @click="lockUser(row.item.value.userDto, true)" color="red">Sperren</v-btn>
                    <v-btn v-if="row.item.value.userDto.locked" @click="lockUser(row.item.value.userDto, false)" color="green">Entsperren</v-btn>

                </td>
            </template>

            <template v-slot:item.valid="row">
                <td>
                    <v-icon size="x-large" icon="mdi-circle" :color="row.item.value.valid ? 'green' : 'red'"></v-icon>
                </td>
            </template>
            <template v-slot:item.tradeDetails="row">
                <td>
                    <v-btn color="primary" @click="trade=row.item.value; showTradeDetailsDialog=true">Details</v-btn>

                </td>
            </template>
            <template v-slot:item.tradeActions="row">
                <td>
                    <v-btn class="ma-1" color="red" @click="deleteTrade(row.item.value)">Löschen</v-btn>
                    <v-btn class="ma-1" v-if="!row.item.value.valid" color="green" @click="row.item.value.valid=true; updateTrade(row.item.value)">Freigeben</v-btn>
                </td>
            </template>

            <template v-slot:item.companyDetails="row">
                <td>
                    <v-btn @click="goToProfile(row.item.value.companyDto.companyId)" color="primary">Zum Profil</v-btn>
                </td>
            </template>

            <template v-slot:item.userDto.role="row">
                <td>
                    <v-icon size="x-large" icon="mdi-circle" :color="row.item.value.userDto.role==='COMPANY' ? 'green' : 'red'"/>
                </td>
            </template>
            <template v-slot:item.companyActions="row">
                <td>
                    <v-btn class="ma-1" v-if="row.item.value.userDto.role==='TRIAL'" color="green" @click="enableCompanyUser(row.item.value.userDto)">Freigeben</v-btn>

                </td>

            </template>

        </v-data-table>
        </v-card>

    <reported-offer-details-dialog :offer="offer" v-model="showOfferDetailsDialog" @companyDetails="showUserDetails"/>

    <user-details-dialog :user="user" @updateUser="lockUser" v-model="showUserDetailsDialog"/>

    <project-details-dialog :project="project" v-model="showProjectDialog">
        <v-btn v-if="!project.deleted" color="green" text @click="updateProject(project, true)">Zum Löschen markieren </v-btn>
        <v-btn v-if="project.deleted" color="green" text @click="updateProject(project, false)">Markierung aufheben </v-btn>
        <v-btn  color="primary" text @click="showUserDetails(project.userDto)">Benutzer Profil </v-btn>
    </project-details-dialog>

    <trade-details-component @updateTrade="updateTrade" :trade="trade" v-model="showTradeDetailsDialog"/>

    <v-snackbar v-model="userStatusChange" location="bottom end">
        Benutzerstatus geändert
    </v-snackbar>
    <v-snackbar v-model="showInvalidDeleteRequest" location="bottom end">
        Löschen nicht möglich, da die Rubrik noch in Verwendung ist
    </v-snackbar>
    <v-dialog v-model="showCompanyDetailsDialog">
        <v-container>
    <CompanyForOverviewComponent :company="company" ></CompanyForOverviewComponent>
        </v-container>
    </v-dialog>
</template>

<script setup>
import {computed, ref, toRaw} from "vue";
import ReportedOfferDetailsDialog from "@/components/ReportedOfferDetailsDialog.vue";
import UserDetailsDialog from "@/components/UserDetailsDialog.vue";
import {useCompanyStore} from "@/store/companyStore";
import {useReportStore} from "@/store/reportStore";
import ProjectDetailsDialog from "@/components/ProjectDetailsDialog.vue";
import axios, {isAxiosError} from "axios";
import {useProjectsStore} from "@/store/projectStore";
import {useOfferStore} from "@/store/offerStore";
import {useUserStore} from "@/store/userStore";
import TradeDetailsComponent from "@/components/TradeDetailsComponent.vue";
import {useTradeStore} from "@/store/tradeStore";
import CompanyForOverviewComponent from "@/components/CompanyForOverviewComponent";
import router from "@/router";

const showTradeDetailsDialog = ref(false)
const userStatusChange = ref(false)
const showOfferDetailsDialog = ref(false)
const showProjectDialog = ref(false)
const showUserDetailsDialog = ref(false)
const search = ref('')
const props = defineProps({
    objects: {
        type: Array,
        default: () => [],
    },

    header: {
        type: Array,
        default: () => []
    },
    companies: {
        type: Array,
        default: () => []
    }
})
const itemsPerPage = ref(10);
const trade = ref()
const company = ref()
const report = ref()
const offer = ref()
const user = ref()
const project = ref()
const showInvalidDeleteRequest = ref(false)
const companyStore = useCompanyStore()
const reportStore = useReportStore()
const projectStore = useProjectsStore()
const tradeStore = useTradeStore()
const offerStore = useOfferStore()
const userStore = useUserStore()
const emits = defineEmits(['action'])


function editReport(reportedId) {
    report.value = props.object.find(item => item.reportId === reportedId)
    console.log(report.value)
}


function showReportedOffer(reportedOffer) {
    offer.value = reportedOffer
    showOfferDetailsDialog.value = true
}

async function showUserDetails(selectedUser) {
    if (selectedUser.role === "COMPANY") {
        await companyStore.getCompanyByUserId(selectedUser.userId)
    }
    user.value = selectedUser
    showUserDetailsDialog.value = true
}

function showReportedProject(reportedProject) {
    console.log(reportedProject)
    project.value = reportedProject
    console.log(project.value)
    showProjectDialog.value = true
}

function goToProfile(companyId) {
    router.push("/company/" + companyId)
}

async function finishReport(report) {
    report.finished = true
    await reportStore.updateReport(report)

}

async function updateProject(project, value) {
    project.deleted = value;
    await projectStore.updateProject(project)
}

async function enableCompanyUser(companyUser) {
    companyUser.role="COMPANY"
    await userStore.updateUser(companyUser)
}

async function deleteAll(report) {
    if(report.reportedOffer.offerId >0) {
        report.reportedOffer.reported=false
        await offerStore.updateOffer(report.reportedOffer)
        await offerStore.deleteOffer(report.reportedOffer)

    } else if(report.reportedProject.projectId>0) {
        report.reportedProject.reported=false

        await projectStore.updateProject(report.reportedProject)
        // await projectStore.deleteProject(report.reportedProject)

    }

    await reportStore.deleteReport(report.reportId)
    await userStore.getAllUserWithCompanyAndAddress()

    emits('action')
}

async function lockUser(updateUser, value) {

    updateUser.locked = value;
    await userStore.updateUser(updateUser)
    await userStore.getAllUserWithCompanyAndAddress()
    userStatusChange.value = true
}
async function updateTrade(trade) {
    await tradeStore.updateTrade(trade)
}

async function deleteTrade(trade) {
    try {
        await tradeStore.deleteTrade(trade)
    } catch (err) {
        if (isAxiosError(err) && err.response?.status === 409) {
            return showInvalidDeleteRequest.value = true
        } else {
            console.error(err.response.status)

        }
    }
}


</script>
