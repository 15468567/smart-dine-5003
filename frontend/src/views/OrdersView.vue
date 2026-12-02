<template>
  <div>
    <AppHeader />
    <main class="container page-main">
      <div class="order-tabs">
        <button
          v-for="tab in tabs"
          :key="String(tab.value)"
          :class="{ active: status === tab.value }"
          @click="status = tab.value; load()"
        >{{ tab.label }}</button>
      </div>
      <div v-if="orders.length" class="orders-list">
        <article v-for="o in orders" :key="o.id" class="order-card">
          <div class="order-card-top">
            <div>
              <span class="order-no">{{ locale.t('orders.orderNo', { no: o.orderNo }) }}</span>
              <small>{{ formatDate(o.createdAt) }}</small>
            </div>
            <span class="status-pill" :class="`status-${o.status}`">{{ statusText(o.status) }}</span>
          </div>
          <div class="order-items-preview">
            <div
              v-for="(it, index) in (o.items || [])"
              :key="it.dishId || it.id || `${o.id}-${index}`"
              class="order-mini-item"
            >
              <div class="order-mini-thumb">
                <img
                  :src="photoFor(it, o, index)"
                  :alt="localizedDishName(it, locale.locale)"
                  @error="onPhotoError(o, it, index)"
                >
              </div>
              <div class="order-mini-copy">
                <span class="order-mini-name">{{ localizedDishName(it, locale.locale) }}</span>
                <small>× {{ it.quantity }}</small>
              </div>
            </div>
          </div>
          <div class="order-card-bottom">
            <span>{{ locale.t('orders.items', { count: (o.items || []).length }) }}</span>
            <strong>¥{{ Number(o.totalAmount || 0).toFixed(2) }}</strong>
            <div class="order-card-actions">
              <button v-if="o.status === 0" class="button button-dark button-small" @click="pay(o)">{{ locale.t('orders.pay') }}</button>
              <button v-if="o.status === 0" class="button button-outline button-small" @click="cancel(o)">{{ locale.t('orders.cancel') }}</button>
            </div>
          </div>
        </article>
      </div>
      <div v-else class="empty-state">
        <span>🧾</span>
        <h3>{{ locale.t('orders.emptyTitle') }}</h3>
        <p>{{ locale.t('orders.emptyText') }}</p>
        <RouterLink to="/menu" class="button button-dark">{{ locale.t('orders.goMenu') }}</RouterLink>
      </div>
    </main>
    <SiteFooter />
  </div>
</template>

<script setup>
import { computed, reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '../components/AppHeader.vue'
import SiteFooter from '../components/SiteFooter.vue'
import { orderApi } from '../api'
import { useLocaleStore } from '../stores/locale'
import { localizedDishName } from '../i18n/catalog'
import { dishPhoto, PLACEHOLDER_PHOTO } from '../data/dishPhotos'

const locale = useLocaleStore()
const tabs = computed(() => [
  { label: locale.t('orders.all'), value: null },
  { label: locale.t('status.0'), value: 0 },
  { label: locale.t('status.1'), value: 1 },
  { label: locale.t('status.2'), value: 2 },
  { label: locale.t('status.3'), value: 3 }
])
const status = ref(null)
const orders = ref([])
const failedPhotos = reactive({})

function photoKey(order, item, index) {
  return `${order?.id}-${item?.dishId ?? item?.id ?? item?.dishName}-${index}`
}

function photoFor(item, order, index) {
  if (failedPhotos[photoKey(order, item, index)]) return PLACEHOLDER_PHOTO
  return dishPhoto(item)
}

function onPhotoError(order, item, index) {
  failedPhotos[photoKey(order, item, index)] = true
}

async function load() {
  try {
    const data = await orderApi.list({ page: 1, size: 30, status: status.value ?? undefined })
    orders.value = data?.records || []
  } catch {
    orders.value = []
  }
}

function statusText(s) {
  const key = `status.${s}`
  const text = locale.t(key)
  return text === key ? locale.t('status.unknown') : text
}

function formatDate(s) {
  return s ? new Date(s).toLocaleString(locale.dateLocale) : locale.t('common.dash')
}

async function pay(o) {
  try {
    await orderApi.pay(o.id)
    ElMessage.success(locale.t('orders.paid'))
    load()
  } catch {}
}

async function cancel(o) {
  try {
    await ElMessageBox.confirm(locale.t('orders.cancelConfirm'), locale.t('common.prompt'))
    await orderApi.cancel(o.id)
    ElMessage.success(locale.t('orders.cancelled'))
    load()
  } catch {}
}

onMounted(load)
</script>
