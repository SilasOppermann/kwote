<template>
    <v-container>
        <div class="mapContainer">
            <row v-if="projectStore.unratedProjects.length>0">
                <div class="cardDiv">
                <v-col cols="12" md="12">
                    <v-sheet

                        class="mx-auto "
                        elevation="8"
                        max-width="800"
                    >
                        <v-slide-group
                            v-model="test"
                            class="pa-2"
                            center-active
                            show-arrows
                        >
                            <v-slide-group-item
                                v-for="project in projectStore.unratedProjects"
                                v-slot="{ isSelected, toggle }"
                            >
                                <v-card
                                    :color="isSelected ? 'primary' : 'grey-lighten-1'"
                                    class="ma-1"
                                    height="360"
                                    width="250"
                                    @click="toggle"
                                >
                                    <div class="d-flex fill-height align-center justify-center">
                                        <v-scale-transition>
                                            <project-card-component @rateProject="rateProject" @updateProject="updateProject" @selectOffer="selectOffer" @click=renderMap(project) :project="project"/>
                                            <v-icon
                                                v-if="isSelected"
                                                color="white"
                                                size="48"
                                                icon="mdi-close-circle-outline"
                                            ></v-icon>
                                        </v-scale-transition>
                                    </div>
                                </v-card>
                            </v-slide-group-item>
                        </v-slide-group>
                    </v-sheet>
                </v-col>
                </div>

            </row>
            <v-row>
                <v-col cols="12" md="12">
                    <div id="map"/>
                </v-col>
        </v-row>
        </div>
        <offer-details-dialog @offer="updateOffer" @finishProject="finishProject" :directionsData="directionsData" v-model="offerDetailsDialog" :offer="offer"></offer-details-dialog>
    </v-container>
</template>
<script setup>

const test = ref()
import {Loader} from "@googlemaps/js-api-loader";
import {computed, onMounted, ref, watch} from "vue";
import {useAddressStore} from "@/store/addressStore";
import {useProjectsStore} from "@/store/projectStore";
import OpenOffersComponent from "@/components/OpenOffersComponent.vue";
import {useOfferStore} from "@/store/offerStore";
import MyOfferComponent from "@/components/MyOfferComponent.vue";
import ProjectCardComponent from "@/components/ProjectCardComponent.vue";
import {MarkerClusterer} from "@googlemaps/markerclusterer";
import OfferDetailsDialog from "@/components/OfferDetailsDialog.vue";
let markerCluster
const routes = []
let markers = []
const offerDetailsDialog = ref(false)
const offer = ref({})
const project = ref()
const radius = ref()
const addressStore = useAddressStore()
const offerStore = useOfferStore()
const projectStore = useProjectsStore()
const searchRadius = ref();

let map;
let givenIcon
let mapCircleClose
let mapCircleWide
const chosenProject = ref({})
let directionsRenderer;
let directionsService;
let maximumRadius;
const directionsData = ref()
const mapsApiKey = 'AIzaSyCp0i8_XEfUwDiSvy8JvIPqOMqVLkoakFk'
const loader = new Loader({
    apiKey: mapsApiKey,
    libraries: ['places']
})

onMounted(async () => {
    await loader.load()
    await initMap()
});

watch(
    radius,
    debounce(() => {
        mapCircleClose.setRadius(radius.value)
        mapCircleWide.setRadius(searchRadius.value)
        map.fitBounds(mapCircleClose.getBounds());
    }, 500)
);

async function finishProject(offer) {
    await offerStore.updateOffer(offer)
    chosenProject.value.finished=true
    offerDetailsDialog.value = false
    await updateProject(chosenProject.value)
}

function debounce(func, wait) {
    let timeout;
    return function () {
        clearTimeout(timeout);
        timeout = setTimeout(func, wait);
    };
}

function initMap() {
    if(addressStore.address) {
        map = new google.maps.Map(document.getElementById('map'), {
            center: {lat: addressStore.address.latitude, lng: addressStore.address.longitude}, // Initial map center
            zoom: 13,
        });

    } else {
        map = new google.maps.Map(document.getElementById('map'), {
            center: {lat: 47.20001, lng: 9.765700},
            zoom: 7,
        })
    }
    markerCluster = new MarkerClusterer({ markers, map });
}

async function updateOffer(offer) {
    await offerStore.updateOffer(offer)
    await projectStore.getUserProjectsWithOffer()
    chosenProject.value= projectStore.projectsWithOffer.find(project => project.projectId === chosenProject.value.projectId)
    directionsRenderer?.set('directions', null)
    await renderMap(chosenProject.value)
}

async function rateProject(ratedProject, imageArray, projectId) {
    await projectStore.rateProject(ratedProject, imageArray, projectId)
}

function selectOffer(selectedOffer) {
    offer.value = selectedOffer
    getRoute(chosenProject.value.addressDto.latitude, chosenProject.value.addressDto.longitude, selectedOffer.companyDto.addressDto.latitude, selectedOffer.companyDto.addressDto.longitude)
    offerDetailsDialog.value = true
}

async function renderMap(selectedProject) {
    directionsRenderer?.set('directions', null)
    chosenProject.value = selectedProject
    clearMarkers()
    searchRadius.value = selectedProject.searchRadius * 1000
    radius.value = (2 + getBiggestDistance(selectedProject)) * 1000
    addMyMarker(selectedProject.addressDto.latitude, selectedProject.addressDto.longitude)
    addOfferMarker(selectedProject)
}

async function updateProject(project) {
    await projectStore.updateProject(project)
    await projectStore.getUserProjectsWithOffer()

}


function getBiggestDistance(object) {
    let biggestDistance = 1;
    let index = 0;
    object?.offers?.forEach(item =>{
        let currentDistance = calculateDistance(object.addressDto.latitude, object.addressDto.longitude, item.companyDto.addressDto.latitude, item.companyDto.addressDto.longitude)
        index++;
        if(currentDistance > biggestDistance) {
            biggestDistance = currentDistance
        }
    })
    return Math.round(biggestDistance)
}

function addOfferMarker(project) {
    const offerIcon = {
        url: "https://i.ibb.co/xGNMpFQ/offer.png",
        scaledSize: new google.maps.Size(40, 40)
    }
    const waitingForResponseIcon = {
        url: "https://i.ibb.co/hH0bsQf/waiting-response.png",
        scaledSize: new google.maps.Size(40, 40)
    }
    const offerAcceptedIcon = {
        url: "https://i.ibb.co/8YfwhTw/deal.png",
        scaledSize: new google.maps.Size(40, 40)
    }
    project?.offers?.forEach(object => {
        if(!object.accepted) {
             givenIcon = offerIcon
        } else if(object.confirmed) {
            givenIcon = offerAcceptedIcon
        } else {
            givenIcon = waitingForResponseIcon
        }
            let marker = new google.maps.Marker({
                position: {
                    lat: object.companyDto.addressDto.latitude,
                    lng: object.companyDto.addressDto.longitude
                },
                icon: givenIcon,
                map: map
            })
            marker.addListener("click", () => {
                getRoute(project.addressDto.latitude, project.addressDto.longitude, object.companyDto.addressDto.latitude, object.companyDto.addressDto.longitude)
                offer.value = object
                offerDetailsDialog.value = true
            })
            markers.push(marker)
        })
    deClusterMarks()
    markerCluster.addMarkers(markers)
}




function addMyMarker(lat, long) {
    const myLocationIcon = {
        url: "https://i.ibb.co/cDsZgJv/mylocation.png",
        scaledSize: new google.maps.Size(40, 40)
    };

     let marker = new google.maps.Marker({
        position: {
            lat: lat,
            lng: long
        },
        icon: myLocationIcon,
        map: map
    });

    mapCircleClose = new google.maps.Circle({
        strokeColor: "#FF0000",
        strokeOpacity: 0.0,
        strokeWeight: 0,
        fillColor: "#FF0000",
        fillOpacity: 0.0,
        map: map,
        center: {
            lat: lat,
            lng: long
        },
        radius: radius.value,
    });

    mapCircleWide = new google.maps.Circle({
        strokeColor: "#FF0000",
        strokeOpacity: 0.0,
        strokeWeight: 0,
        fillColor: "#FF0000",
        fillOpacity: 0.12,
        map: map,
        center: {
            lat: lat,
            lng: long
        },
        radius: searchRadius.value,
    });

    deClusterMarks()
    markerCluster.addMarker(marker)
    map.fitBounds(mapCircleClose.getBounds());

}
function getRoute(lat1, lng1, lat2, lng2) {
    directionsRenderer?.set('directions', null)

    directionsService = new google.maps.DirectionsService()
    directionsRenderer = new google.maps.DirectionsRenderer()

    directionsRenderer.setMap(map)
    const route = {
        origin: {lat: lat1, lng: lng1},
        destination: {lat: lat2, lng: lng2},
        travelMode: 'DRIVING'
    }
    directionsService.route(route, function(response, status) {
        if (status !== 'OK') {
            window.alert('Directions request failed due to ' + status);
            return;
        } else {
            directionsRenderer.setDirections(response)
            directionsData.value = response.routes[0].legs[0];
        }
    })
    routes.push(route)
}

function clearMarkers() {
    markers.forEach(marker => {
        marker.setMap(null);
    });
    if(mapCircleClose) {
        mapCircleClose.setMap(null)
        mapCircleWide.setMap(null)
    }
    markers = []
    if(markerCluster) {
        markerCluster.clearMarkers()
    }
}



function deClusterMarks() {
    for (let i = 0; i < markers.length; i++) {
        const currentObject = markers[i];
        for (let j = i + 1; j < markers.length; j++) {
            const nextObject = markers[j];
            if (currentObject.position.lat() === nextObject.position.lat() && currentObject.lng === nextObject.lng) {
                currentObject.setPosition(new google.maps.LatLng(currentObject.position.lat() + -.00001
                    , currentObject.position.lng() + -.00001))
            }
        }
    }
}


function calculateDistance(lat1, lon1, lat2, lon2) {
    let distance
    const earthRadius = 6371;

    const dLat = toRadians(lat2 - lat1)
    const dLon = toRadians(lon2 - lon1)

    const a =
        Math.sin(dLat / 2) * Math.sin(dLat / 2) +
        Math.cos(toRadians(lat1)) *
        Math.cos(toRadians(lat2)) *
        Math.sin(dLon / 2) *
        Math.sin(dLon / 2)
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    const calculatedDistance = earthRadius * c

    distance = calculatedDistance.toFixed(2);
    return distance
}
function toRadians(degrees) {
    return degrees * (Math.PI / 180);
}

</script>

<style scoped>
#map {
    height: 450px;
    width: 100%;
    position: absolute;
    bottom: 0;
}

.mapContainer {
    width: 100%;
    background-color: white;
    border-radius: 10px;
    border: 1px grey solid;
    height: 870px;
    position: relative;
}

.projectCard {
    width: 100%;
}


.cardDiv {
    height: 300px;
}


</style>
