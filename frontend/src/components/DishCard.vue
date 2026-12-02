<template>
  <article class="dish-card">
    <div class="dish-image">
      <img :src="photo" :alt="name" @error="onImageError">
      <span v-if="tag" class="dish-tag dish-tag-overlay">{{ tag }}</span>
      <span v-if="dish.stock === 0" class="sold-out">{{ locale.t('menu.soldOut') }}</span>
    </div>
    <div class="dish-info">
      <div class="dish-title-row">
        <h3>{{ name }}</h3>
        <span class="dish-price">¥{{ money(dish.price) }}</span>
      </div>
      <p>{{ description || locale.t('dish.fallback') }}</p>
      <div class="dish-bottom">
        <span v-if="tag" class="dish-tag dish-tag-inline">{{ tag }}</span>
        <span class="dish-meta">{{ locale.t('menu.meta') }}</span>
        <button class="add-button" :disabled="dish.stock === 0" @click="$emit('add', dish)"><span>+</span></button>
      </div>
    </div>
  </article>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useLocaleStore } from '../stores/locale'
import { localizedDishDescription, localizedDishName, localizedDishTag } from '../i18n/catalog'
import { dishPhoto, PLACEHOLDER_PHOTO } from '../data/dishPhotos'

const props = defineProps({ dish: { type: Object, required: true } })
defineEmits(['add'])

const locale = useLocaleStore()
const imageFailed = ref(false)

const name = computed(() => localizedDishName(props.dish, locale.locale))
const description = computed(() => localizedDishDescription(props.dish, locale.locale))
const tag = computed(() => localizedDishTag(props.dish, locale.locale))
const photo = computed(() => (imageFailed.value ? PLACEHOLDER_PHOTO : dishPhoto(props.dish)))

watch(() => props.dish?.id, () => {
  imageFailed.value = false
})

function onImageError(event) {
  if (String(event?.target?.src || '').includes('placeholder')) return
  imageFailed.value = true
}

const money = (v) => Number(v || 0).toFixed(2).replace(/\.00$/, '')
</script>
