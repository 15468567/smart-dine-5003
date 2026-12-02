<template>
  <div>
    <AppHeader />
    <main class="container page-main">
      <div class="menu-toolbar">
        <div class="category-pills">
          <button :class="{ active: selected === 'all' }" @click="selectCategory('all')">{{ locale.t('menu.all') }}</button>
          <button
            v-for="c in categories"
            :key="c.id"
            :class="{ active: selected === c.id }"
            @click="selectCategory(c.id)"
          >{{ localizedCategoryName(c, locale.locale) }}</button>
        </div>
        <el-input
          v-model="keyword"
          :placeholder="locale.t('menu.search')"
          clearable
          class="menu-search"
          @keyup.enter="loadDishes"
        >
          <template #prefix>
            <span class="menu-search-icon" aria-hidden="true">
              <svg viewBox="0 0 20 20" width="18" height="18" fill="none">
                <circle cx="8.5" cy="8.5" r="5.5" stroke="currentColor" stroke-width="1.8" />
                <path d="M12.5 12.5 17 17" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" />
              </svg>
            </span>
          </template>
        </el-input>
      </div>
      <div v-if="demoMode" class="demo-notice">{{ locale.t('menu.demo') }}</div>
      <div class="dish-grid menu-dish-grid">
        <DishCard v-for="dish in filteredDishes" :key="dish.id" :dish="dish" @add="addDish" />
      </div>
      <div v-if="!filteredDishes.length" class="empty-state">
        <span>🍽️</span>
        <h3>{{ locale.t('menu.emptyTitle') }}</h3>
        <p>{{ locale.t('menu.emptyText') }}</p>
      </div>
      <div class="menu-bottom">
        <span>{{ locale.t('menu.count', { count: filteredDishes.length }) }}</span>
        <RouterLink to="/cart" class="button button-dark">{{ locale.t('menu.viewCart', { count: cart.count }) }}</RouterLink>
      </div>
    </main>
    <SiteFooter />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppHeader from '../components/AppHeader.vue'
import SiteFooter from '../components/SiteFooter.vue'
import DishCard from '../components/DishCard.vue'
import { menuApi } from '../api'
import { demoCategories, demoDishes } from '../data/demo'
import { useCartStore } from '../stores/cart'
import { useLocaleStore } from '../stores/locale'
import { catalogSearchText, localizedCategoryName, localizedDishName } from '../i18n/catalog'

const route = useRoute()
const cart = useCartStore()
const locale = useLocaleStore()
const categories = ref(demoCategories)
const dishes = ref(demoDishes)
const selected = ref(route.query.category ? Number(route.query.category) : 'all')
const keyword = ref('')
const demoMode = ref(true)

const filteredDishes = computed(() => dishes.value.filter((d) => {
  const inCategory = selected.value === 'all' || Number(d.categoryId) === Number(selected.value)
  const q = keyword.value.trim().toLowerCase()
  const matches = !q || catalogSearchText(d).includes(q)
  return inCategory && matches
}))

function selectCategory(id) {
  selected.value = id
  loadDishes()
}

async function loadDishes() {
  try {
    const [cs, ds] = await Promise.all([
      menuApi.categories(),
      menuApi.dishes({
        categoryId: selected.value === 'all' ? undefined : selected.value,
        keyword: keyword.value || undefined,
        page: 1,
        size: 100
      })
    ])
    if (cs?.length) categories.value = cs
    if (ds?.records) {
      dishes.value = ds.records
      demoMode.value = false
    }
  } catch {
    demoMode.value = true
  }
}

async function addDish(dish) {
  try {
    await cart.add(dish)
    ElMessage.success(locale.t('menu.added', { name: localizedDishName(dish, locale.locale) }))
  } catch {}
}

onMounted(loadDishes)
</script>
