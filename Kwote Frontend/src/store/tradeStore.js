import { defineStore } from 'pinia'
import axios from 'axios'
import { API_URL } from '@/api'
import {ref, toRaw} from "vue";
import {tr} from "vuetify/locale";


export const useTradeStore = defineStore('trade', () => {

    const trades = ref([])

    async function getValidTrades() {
        const {data} = await axios.get(API_URL + "trade/")
        trades.value = data.tradeList
    }

    async function postTrade(trade) {
        await axios.post(API_URL + "trade/", trade)
    }

    async function getAllTrades() {
        const {data} = await axios.get(API_URL + "trade/admin")
        trades.value = data
    }

    async function updateTrade(updatedTrade) {
        const {data} = await axios.put(API_URL + "trade/", updatedTrade)
        let index = this.trades.findIndex(trade => trade.tradeId === data.tradeId);
        if(index !== -1) {
            this.trades[index] = data
        }
    }
    async function deleteTrade(trade) {
        await axios.delete(API_URL + "trade/" + trade.tradeId)
        let index = this.trades.findIndex(trade => trade.reportId === trade.tradeId);
        if (index !== -1) {
            this.reports.splice(index, 1)
        }
    }
    return {trades, getTrades: getValidTrades, postTrade, getAllTrades, updateTrade, deleteTrade}
});
