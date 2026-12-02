<template>
  <AdminLayout>
    <div class="admin-toolbar">
      <span class="muted">{{ locale.t('admin.welcome') }}</span>
      <el-button @click="load">{{ locale.t('admin.refresh') }}</el-button>
    </div>
    <div class="stat-grid">
      <div class="stat-card">
        <span>{{ locale.t('admin.todaySales') }}</span>
        <strong>¥{{ money(summary.todaySales) }}</strong>
        <small>{{ locale.t('admin.todaySalesHint') }}</small>
        <i>↗</i>
      </div>
      <div class="stat-card">
        <span>{{ locale.t('admin.totalOrders') }}</span>
        <strong>{{ summary.totalOrders ?? locale.t('common.dash') }}</strong>
        <small>{{ locale.t('admin.totalOrdersHint') }}</small>
        <i>▤</i>
      </div>
      <div class="stat-card">
        <span>{{ locale.t('admin.pending') }}</span>
        <strong>{{ summary.pendingOrders ?? locale.t('common.dash') }}</strong>
        <small>{{ locale.t('admin.pendingHint') }}</small>
        <i>◷</i>
      </div>
      <div class="stat-card">
        <span>{{ locale.t('admin.members') }}</span>
        <strong>{{ summary.memberCount ?? locale.t('common.dash') }}</strong>
        <small>{{ locale.t('admin.membersHint') }}</small>
        <i>♙</i>
      </div>
    </div>
    <div class="admin-panel">
      <div class="panel-heading">
        <div>
          <span class="eyebrow">{{ locale.t('admin.quick') }}</span>
          <h3>{{ locale.t('admin.quickTitle') }}</h3>
        </div>
      </div>
      <div class="quick-grid">
        <RouterLink to="/admin/dishes"><span>◈</span><strong>{{ locale.t('admin.dishes') }}</strong><small>{{ locale.t('admin.dishesHint') }}</small></RouterLink>
        <RouterLink to="/admin/categories"><span>▣</span><strong>{{ locale.t('admin.categories') }}</strong><small>{{ locale.t('admin.categoriesHint') }}</small></RouterLink>
        <RouterLink to="/admin/orders"><span>▤</span><strong>{{ locale.t('admin.orders') }}</strong><small>{{ locale.t('admin.ordersHint') }}</small></RouterLink>
      </div>
    </div>
    <div class="admin-panel">
      <div class="panel-heading">
        <div>
          <span class="eyebrow">{{ locale.t('admin.salesOverview') }}</span>
          <h3>{{ locale.t('admin.salesTitle') }}</h3>
        </div>
      </div>
      <div v-if="sales.length" class="sales-bars">
        <div v-for="p in sales" :key="p.day" class="sales-bar-item">
          <div class="bar-track"><i :style="{ height: `${Math.max(5, Number(p.sales) / maxSales * 100)}%` }"></i></div>
          <strong>¥{{ money(p.sales) }}</strong>
          <small>{{ String(p.day).slice(5) }}</small>
        </div>
      </div>
      <el-empty v-else :description="locale.t('admin.noSales')" />
    </div>
    <div class="admin-panel">
      <div class="panel-heading">
        <div>
          <span class="eyebrow">{{ locale.t('admin.topDishes') }}</span>
          <h3>{{ locale.t('admin.topTitle') }}</h3>
        </div>
      </div>
      <el-table v-if="topDishes.length" :data="topDishes" stripe style="width:100%">
        <el-table-column :label="locale.t('admin.colName')" min-width="180">
          <template #default="{ row }">{{ localizedDishName({ id: row.dishId, name: row.dishName }, locale.locale) }}</template>
        </el-table-column>
        <el-table-column :label="locale.t('admin.qtySold')" width="140">
          <template #default="{ row }">{{ locale.t('admin.sold', { count: row.totalQuantity }) }}</template>
        </el-table-column>
        <el-table-column :label="locale.t('admin.amount')" width="140">
          <template #default="{ row }">¥{{ money(row.sales) }}</template>
        </el-table-column>
      </el-table>
      <el-empty v-else :description="locale.t('admin.noTop')" />
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import AdminLayout from '../../components/AdminLayout.vue'
import { adminApi } from '../../api'
import { useLocaleStore } from '../../stores/locale'
import { localizedDishName } from '../../i18n/catalog'

const locale = useLocaleStore()
const summary = ref({})
const sales = ref([])
const topDishes = ref([])
const maxSales = ref(1)
const money = (v) => Number(v || 0).toFixed(2)

async function load() {
  try {
    summary.value = await adminApi.summary()
    const to = new Date()
    const from = new Date()
    from.setDate(to.getDate() - 6)
    const fmt = (d) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    sales.value = await adminApi.sales(fmt(from), fmt(to)) || []
    maxSales.value = Math.max(1, ...sales.value.map((x) => Number(x.sales) || 0))
    topDishes.value = await adminApi.topDishes(fmt(from), fmt(to), 10) || []
  } catch {}
}

onMounted(load)
</script>
