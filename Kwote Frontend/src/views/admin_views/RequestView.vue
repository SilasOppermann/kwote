<template>

    <div class="mt-16 ml-8">
        <v-row>
            <v-layout class="drawer">
                <v-navigation-drawer
                    color="#0d6256"
                    permanent
                    theme="dark"
                >
                    <v-list nav>
                        <v-list-item prepend-icon="mdi-shape" value="Rubriken" @click="showTable(0)">
                            <template v-slot:title>
                                <span class="title-text">Rubriken <span class="red-number">({{ filteredTradeArrayLength }})</span></span>
                            </template>
                        </v-list-item>
                        <v-list-item prepend-icon="mdi-domain" value="Firmen" @click="showTable(1)">
                            <template v-slot:title>
                                <span class="title-text">Firmen <span class="red-number">({{ filteredTrialArrayLength }})</span></span>
                            </template>
                        </v-list-item>

                    </v-list>
                </v-navigation-drawer>
                <v-main class="mr-8">
                    <data-table-component :objects="requests" :header="newHeader">
                        {{title}}
                    </data-table-component>
                </v-main>
            </v-layout>
        </v-row>
    </div>

</template>
<script setup>
import {useTradeStore} from "@/store/tradeStore";
import DataTableComponent from "@/components/DataTableComponent.vue";
import {computed, onMounted, ref} from "vue";
import {useUserStore} from "@/store/userStore";

const tradeStore = useTradeStore()
const userStore = useUserStore()
const requests = ref([])

let title = "Rubrikanfragen"
let lastFilter;

const tradeHeader = [
    {
        title: 'Rubrik Id',
        align: 'start',
        key: 'tradeId'
    },

    {
        title: 'Erstellt am',
        align: 'start',
        key: 'createdAt'
    },
    {
        title: 'Rubrikname',
        align: 'start',
        key: 'trade'
    },
    {
        title: 'Detailansicht',
        align: 'start',
        key: 'tradeDetails'
    },
    {
        title: 'Aktionen',
        align: 'start',
        key: 'tradeActions'
    },
    {
        title: 'Status',
        align: 'start',
        key: 'valid'
    },
]

const approvalHeader = [
    {
        title: 'Firmen Id',
        align: 'start',
        key: 'companyDto.companyId'
    },
    {
        title: 'Firmenbuchnummer',
        align: 'start',
        key: 'companyDto.registerNumber'
    },
        {
        title: 'Firmenname',
        align: 'start',
        key: 'companyDto.companyName'
    },
    {
        title: 'Detailansicht',
        align: 'start',
        key: 'companyDetails'
    },
    {
        title: 'Aktionen',
        align: 'start',
        key: 'companyActions'
    },
    {
        title: 'Status',
        align: 'start',
        key: 'userDto.role'
    }

]
let newHeader = tradeHeader

const filteredCompanyAndTrialArray = computed(() => {
    return userStore.allUsersWithCompanyAndAddress.filter(item => item.userDto.role === 'TRIAL' || item.userDto.role ==='COMPANY')
})
const filteredTrialArrayLength = computed(() => {
    return userStore.allUsersWithCompanyAndAddress.filter(item => item.userDto.role === 'TRIAL').length
})


const filteredTradeArrayLength = computed(() => {
    return tradeStore.trades.filter(item => !item.valid).length;
});


function showTable(filter) {
    lastFilter = filter
    if(filter === 0) {
        title = "Rubrikfreigaben"
        newHeader = tradeHeader
        requests.value = tradeStore.trades
    } else if(filter ===1) {
        title = "Firmenfreigaben"
        newHeader = approvalHeader
        requests.value = filteredCompanyAndTrialArray.value
    }
}
</script>

<style scoped>
.drawer {
    min-height: calc(100vh - 96px - 64px) !important;
}

.title-text {
    display: inline-block;
    margin-right: 8px;
}

.red-number {
    color: orange;
}
</style>
