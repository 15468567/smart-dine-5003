<template>
  <AdminLayout>
    <div class="admin-toolbar">
      <span class="muted">{{ locale.t('admin.orderHelp') }}</span>
      <el-select v-model="status" clearable :placeholder="locale.t('admin.allStatus')" @change="load" style="width:180px">
        <el-option :label="locale.t('status.0')" :value="0" />
        <el-option :label="locale.t('status.1')" :value="1" />
        <el-option :label="locale.t('status.2')" :value="2" />
        <el-option :label="locale.t('status.3')" :value="3" />
        <el-option :label="locale.t('status.4')" :value="4" />
      </el-select>
    </div>
    <div class="admin-panel">
      <el-table :data="orders" stripe style="width:100%">
        <el-table-column prop="orderNo" :label="locale.t('admin.orderNo')" min-width="190" />
        <el-table-column prop="userId" :label="locale.t('admin.memberId')" width="110" />
        <el-table-column :label="locale.t('admin.amount')" width="120">
          <template #default="{ row }">¥{{ Number(row.totalAmount).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column :label="locale.t('admin.colStatus')" width="150">
          <template #default="{ row }"><el-tag>{{ statusText(row.status) }}</el-tag></template>
        </el-table-column>
        <el-table-column :label="locale.t('admin.createdAt')" min-width="180">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column :label="locale.t('admin.colActions')" width="170">
          <template #default="{ row }">
            <el-button v-if="row.status === 1" link type="primary" @click="updateStatus(row, 2)">{{ locale.t('admin.startCook') }}</el-button>
            <el-button v-if="row.status === 2" link type="success" @click="updateStatus(row, 3)">{{ locale.t('admin.complete') }}</el-button>
            <span v-if="row.status !== 1 && row.status !== 2" class="muted">{{ locale.t('common.dash') }}</span>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!orders.length" :description="locale.t('admin.noOrders')" />
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import AdminLayout from '../../components/AdminLayout.vue'
import { adminApi } from '../../api'
import { useLocaleStore } from '../../stores/locale'

const locale = useLocaleStore()
const orders = ref([])
const status = ref()

function statusText(s) {
  const key = `status.${s}`
  const text = locale.t(key)
  return text === key ? locale.t('status.unknown') : text
}

function formatDate(s) {
  return s ? new Date(s).toLocaleString(locale.dateLocale) : locale.t('common.dash')
}

async function load() {
  try {
    const d = await adminApi.orders({ page: 1, size: 50, status: status.value })
    orders.value = d?.records || []
  } catch {}
}

async function updateStatus(row, next) {
  try {
    await adminApi.orderStatus(row.id, next)
    ElMessage.success(locale.t('admin.statusChanged'))
    load()
  } catch {}
}

onMounted(load)
</script>
