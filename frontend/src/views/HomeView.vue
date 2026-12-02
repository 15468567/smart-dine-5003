<template>
  <div class="home-page">
    <AppHeader />
    <main>
      <section class="hero-section">
        <div class="container hero-grid">
          <div class="hero-copy">
            <span class="eyebrow"><i></i> {{ locale.t('home.eyebrow') }}</span>
            <h1>{{ locale.t('home.headline') }}<br><em>{{ locale.t('home.headlineAccent') }}</em></h1>
            <p>{{ locale.t('home.intro') }}</p>
            <div class="hero-actions">
              <RouterLink to="/menu" class="button button-dark">{{ locale.t('home.orderNow') }}</RouterLink>
            </div>
            <div class="hero-stats">
              <div><strong>{{ locale.t('home.statsQuality') }}</strong><span>{{ locale.t('home.statsQualityHint') }}</span></div>
              <div><strong>{{ locale.t('home.statsFresh') }}</strong><span>{{ locale.t('home.statsFreshHint') }}</span></div>
              <div><strong>{{ locale.t('home.statsSimple') }}</strong><span>{{ locale.t('home.statsSimpleHint') }}</span></div>
            </div>
          </div>
          <div class="hero-visual">
            <article class="hero-showcase" @mouseenter="pause" @mouseleave="resume">
              <div class="hero-showcase-media">
                <img
                  :src="slidePhoto"
                  :alt="slideName"
                  @error="onSlideImageError"
                >
                <span v-if="slideTag" class="hero-showcase-tag">{{ slideTag }}</span>
              </div>
              <div class="hero-showcase-caption">
                <div>
                  <span class="hero-showcase-label">{{ locale.t('home.heroCaption') }}</span>
                  <strong>{{ slideName }}</strong>
                </div>
                <b>¥{{ slidePrice }}</b>
              </div>
              <div class="hero-showcase-controls">
                <button type="button" class="hero-nav-btn" :aria-label="locale.t('home.prevSlide')" @click="prev">‹</button>
                <div class="hero-dots">
                  <button
                    v-for="(dish, index) in slides"
                    :key="dish.id"
                    type="button"
                    class="hero-dot"
                    :class="{ active: index === active }"
                    :aria-label="localizedDishName(dish, locale.locale)"
                    @click="go(index)"
                  />
                </div>
                <button type="button" class="hero-nav-btn" :aria-label="locale.t('home.nextSlide')" @click="next">›</button>
              </div>
            </article>
          </div>
        </div>
      </section>
    </main>
    <SiteFooter />
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import AppHeader from '../components/AppHeader.vue'
import SiteFooter from '../components/SiteFooter.vue'
import { menuApi } from '../api'
import { demoDishes } from '../data/demo'
import { dishPhoto, PLACEHOLDER_PHOTO } from '../data/dishPhotos'
import { useLocaleStore } from '../stores/locale'
import { localizedDishName, localizedDishTag } from '../i18n/catalog'

const INTERVAL_MS = 2500
const locale = useLocaleStore()
const slides = ref(demoDishes.filter((dish) => Number(dish.categoryId) === 1).slice(0, 5))
const active = ref(0)
const failed = ref({})
const timer = ref(null)

const current = computed(() => slides.value[active.value] || slides.value[0] || {})
const slideName = computed(() => localizedDishName(current.value, locale.locale))
const slideTag = computed(() => localizedDishTag(current.value, locale.locale) || locale.t('home.popularTag'))
const slidePrice = computed(() => Number(current.value?.price || 0).toFixed(2))
const slidePhoto = computed(() => {
  const id = Number(current.value?.id)
  if (failed.value[id]) return PLACEHOLDER_PHOTO
  return dishPhoto(current.value)
})

function go(index) {
  if (!slides.value.length) return
  active.value = (index + slides.value.length) % slides.value.length
}

function next() {
  go(active.value + 1)
}

function prev() {
  go(active.value - 1)
}

function pause() {
  if (timer.value) {
    clearInterval(timer.value)
    timer.value = null
  }
}

function resume() {
  pause()
  if (slides.value.length < 2) return
  timer.value = setInterval(next, INTERVAL_MS)
}

function onSlideImageError(event) {
  if (String(event?.target?.src || '').includes('placeholder')) return
  const id = Number(current.value?.id)
  if (id) failed.value = { ...failed.value, [id]: true }
}

async function loadSlides() {
  const pick = (list) => (list || []).filter(Boolean).slice(0, 5)
  try {
    const bestsellers = await menuApi.dishes({ categoryId: 1, page: 1, size: 5 })
    const fromCategory = pick(bestsellers?.records)
    if (fromCategory.length) {
      slides.value = fromCategory
      return
    }
    const all = await menuApi.dishes({ page: 1, size: 30 })
    const records = all?.records || []
    const popular = pick(records.filter((dish) => Number(dish.categoryId) === 1))
    slides.value = popular.length ? popular : pick(records)
  } catch {
    slides.value = demoDishes.filter((dish) => Number(dish.categoryId) === 1).slice(0, 5)
  }
}

onMounted(async () => {
  await loadSlides()
  if (!slides.value.length) {
    slides.value = demoDishes.filter((dish) => Number(dish.categoryId) === 1).slice(0, 5)
  }
  active.value = 0
  resume()
})

onUnmounted(pause)
</script>
