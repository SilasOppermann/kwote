<template>
    <v-col cols="12"
    sm="4"
    >
        <v-card
        >
            <v-carousel
                v-if="testimonial.projectDto.imageUrlDtoList.length"
                show-arrows="hover"
                style="height: 250px"
                delimiter-icon="mdi-square"
                hide-delimiters
                progress
            >

                <v-carousel-item
                    v-for="imageUrl in testimonial.projectDto.imageUrlDtoList"
                >
                    <v-img :class= "'srcImg'" :src="imageStore.getImage(imageUrl.imageUrl).value">
                        <v-card-title class="img-title">{{imageUrl.beforeAfter}}</v-card-title>
                    </v-img>
                </v-carousel-item>
            </v-carousel>
            <div class="cardheader">
                <v-card-title>{{testimonial.projectDto.projectName}}</v-card-title>
                <v-card-subtitle>
                    <v-rating
                        :model-value="testimonial.rating"
                        color="amber"
                        density="compact"
                        half-increments
                        readonly
                        size="small"
                    ></v-rating>
                </v-card-subtitle>

            </div>
<!--            <v-card-subtitle>-->

<!--            </v-card-subtitle>-->

            <v-card-text>
                <div style="height: 60px">
                    " {{testimonial.ratingText.slice(0, 110)}} ... "
                </div>
            </v-card-text>
            <v-container>
                <h4> Durchgeführt von <router-link :to="'/company/'+testimonial.testimonialCompanyDto.companyId">{{testimonial.testimonialCompanyDto.companyName}}</router-link></h4>
                <div class="flex">
                    <v-rating
                        :model-value="testimonial.testimonialCompanyDto.companyScore"
                        color="amber"
                        density="compact"
                        half-increments
                        readonly
                        size="small"
                    ></v-rating> <h5>({{testimonial.testimonialCompanyDto.companyScoreNumber}})</h5>
                </div>

            </v-container>
        </v-card>
    </v-col>
</template>

<script setup>
const props = defineProps(["testimonial"])
import {useImageStore} from "@/store/imageStore";
const imageStore = useImageStore()

</script>

<style scoped>
.cardheader{
    margin-top: 10px;
    display: flex;
    justify-content: space-between;
    align-items: center;
}
.v-rating{
    margin-right: 10px;
}
.v-container{
    display: flex;
    flex-wrap: wrap;
    justify-content: space-evenly;
}
.flex{
    display: flex;
    align-items: center;
}

.img-title{
    margin: 5px;
    width: 150px;
    background-color: #24bfa3;
    border-radius: 111px;
    margin: 5px;
    text-align: center;
}
.before{
    background-color: #00342b;
}
.after{
    background-color: #00342b;
}
</style>
