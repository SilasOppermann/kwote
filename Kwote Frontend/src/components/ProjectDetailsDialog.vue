<template>
    <v-dialog v-model="projectDetailsDialog" width="20%" class="text-center">
        <v-card>
            <v-icon class="ml-auto" @click="projectDetailsDialog = false">mdi-close</v-icon>
            {{ props.project.project }}

            <v-card-text>
                <v-card-title>Auftragsdetails</v-card-title>
                <v-text-field label="Name" type="text" required variant="outlined"
                              v-model="updatedProject.projectName"/>
                <v-text-field label="Beschreibung" type="text" required variant="outlined"
                              v-model="updatedProject.projectText"/>
                <v-combobox
                    v-model="updatedProject.tradeList"
                    :items="tradeStore.trades"
                    label="Bereich"
                    chips
                    multiple
                ></v-combobox>
                <h4 style="margin-bottom: 5px">Durchführungszeitraum</h4>
                <input type="date"
                       :min="formattedDate"
                       :value="props.project.startDate"
                       ref="startDate"
                >
                -
                <input type="date"
                       :min="formattedDate"
                       :value="props.project.endDate"
                       ref="endDate"
                >
            </v-card-text>
            <v-card-actions class="ma-auto">
                <slot>
                    <v-btn class="mx-1" color="primary" @click="updateProject()"
                           v-if="!props.project?.offers?.length>0">
                        Änderungen speichern
                    </v-btn>
                </slot>
                <v-btn class="mx-1" color="red" @click="projectDetailsDialog=false">Zurück</v-btn>
            </v-card-actions>
        </v-card>
    </v-dialog>
</template>
<script setup>

import {computed, ref, toRaw, watch} from "vue";
import {useTradeStore} from "@/store/tradeStore";

const currentDate = new Date();
const year = currentDate.getFullYear();
const month = String(currentDate.getMonth() + 1).padStart(2, '0'); // Pad month with leading zero if necessary
const day = String(currentDate.getDate()).padStart(2, '0'); // Pad day with leading zero if necessary

const formattedDate = `${year}-${month}-${day}`;

const startDate= ref()
const endDate= ref()

const tradeStore = useTradeStore()
const props = defineProps({
    project: {
        required: true,
    },
    modelValue:
        {}
})
const emit = defineEmits(['save', 'modelValue'])
const projectDetailsDialog = computed({
    get() {
        return props.modelValue
    },
    set(value) {
        emit('update:modelValue', value)
    }
})

const updatedProject = ref({})

watch(() => props.project, () => {
    if (props.project) {
        updatedProject.value.projectName = props.project.projectName
        updatedProject.value.projectText = props.project.projectText
        updatedProject.value.tradeList = props.project.trades
    }
}, {immediate: true})

function updateProject() {
    updatedProject.value.startDate=startDate.value.value
    updatedProject.value.endDate=endDate.value.value
    emit('save', toRaw(updatedProject.value))
    projectDetailsDialog.value = false
}

</script>
