<template>
  <AdminLayout>
    <div class="admin-toolbar">
      <span class="muted">{{ locale.t('admin.catHelp') }}</span>
      <el-button type="primary" @click="openCreate">＋ {{ locale.t('admin.addCategory') }}</el-button>
    </div>
    <div class="admin-panel">
      <el-table :data="categories" stripe style="width:100%">
        <el-table-column prop="id" :label="locale.t('admin.colId')" width="80" />
        <el-table-column :label="locale.t('admin.colCategoryName')" min-width="200">
          <template #default="{ row }">{{ localizedCategoryName(row, locale.locale) }}</template>
        </el-table-column>
        <el-table-column prop="sortOrder" :label="locale.t('admin.colSort')" width="120" />
        <el-table-column :label="locale.t('admin.colStatus')" width="140">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'info' : 'success'">{{ row.status === 0 ? locale.t('status.offSale') : locale.t('status.onSale') }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!categories.length" :description="locale.t('admin.noCategories')" />
    </div>
    <el-dialog v-model="dialog" :title="locale.t('admin.newCategory')" width="480px">
      <el-form :model="form" label-position="top">
        <el-form-item :label="locale.t('admin.catName')"><el-input v-model="form.name" /></el-form-item>
        <el-form-item :label="locale.t('admin.englishName')"><el-input v-model="form.nameEn" /></el-form-item>
        <el-form-item :label="locale.t('admin.chineseName')"><el-input v-model="form.nameZh" /></el-form-item>
        <el-form-item :label="locale.t('admin.sortOrder')"><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">{{ locale.t('admin.cancel') }}</el-button>
        <el-button type="primary" @click="save">{{ locale.t('admin.save') }}</el-button>
      </template>
    </el-dialog>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import AdminLayout from '../../components/AdminLayout.vue'
import { menuApi, adminApi } from '../../api'
import { useLocaleStore } from '../../stores/locale'
import { localizedCategoryName, saveCatalogOverlay } from '../../i18n/catalog'

const locale = useLocaleStore()
const categories = ref([])
const dialog = ref(false)
const form = ref({ name: '', nameEn: '', nameZh: '', sortOrder: 0 })

async function load() {
  try {
    categories.value = await menuApi.categories() || []
  } catch {
    categories.value = []
  }
}

function openCreate() {
  form.value = { name: '', nameEn: '', nameZh: '', sortOrder: (categories.value.length + 1) * 10 }
  dialog.value = true
}

async function save() {
  try {
    const saved = await adminApi.category({ name: form.value.name, sortOrder: form.value.sortOrder })
    if (saved?.id) {
      saveCatalogOverlay('category', saved.id, {
        name: { en: form.value.nameEn || form.value.name, zh: form.value.nameZh || form.value.name }
      })
    }
    ElMessage.success(locale.t('admin.catSaved'))
    dialog.value = false
    load()
  } catch {}
}

onMounted(load)
</script>
