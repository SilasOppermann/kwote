<template>
    <v-container>
        <div class="bannerImage"
             :style="{backgroundImage: 'url('+statisticsStore.companiesByTrade.bannerUrl+')'}"
        >
            <h1 class="bannerHeader">
                {{ statisticsStore.companiesByTrade.trade }}
            </h1>
        </div>
        <div class="companies">
            <v-row>
                <v-col
                    v-for="company in companies"
                    cols="12"
                    sm="6"
                >
                    <CompanyForOverviewComponent
                        :company="company"/>
                </v-col>
            </v-row>
        </div>
    </v-container>
</template>

<script setup>
import CompanyForOverviewComponent from "@/components/CompanyForOverviewComponent.vue";
import {useStatisticsStore} from "@/store/statisticsStore";
import {useTradeStore} from "@/store/tradeStore";

const tradestore = useTradeStore()
const statisticsStore = useStatisticsStore()

const companies = statisticsStore.companiesByTrade.companies
</script>

<style scoped lang="scss">
/*Hier wird das SCSS in variables importiert und entfernt den präfix variables (scheißerklärung)*/
@use "@/assets/styles/variables.scss" as *;
/*Utiliy klasse aus dem Key-value Store*/
@use "sass:map";

.bannerImage {
    display: flex;
    justify-content: center;
    height: 200px;
    border-radius: 20px;
    background-size: cover;
    background-position: center center;
}

.bannerHeader {
    height: 100px;
    //background: linear-gradient(0deg, rgba(255, 255, 255, 0), rgba(0,0,0, 1) 100% );
    margin-right: 30px;
    margin-top: 30px;
    padding: 20px 50px;
    border-radius: 20px;
    font-size: 40px
}

h1 {
    color: white;
}

.companies {
    margin-top: -50px;
    padding: 10px 10px;
    @media (min-width: map.get($grid-breakpoints, md)) {
        padding: 10px 100px;

    }
}

</style>
