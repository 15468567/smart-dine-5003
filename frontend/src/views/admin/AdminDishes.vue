<template>
  <AdminLayout>
    <div class="admin-toolbar">
      <span class="muted">{{ locale.t('admin.dishHelp') }}</span>
      <el-button type="primary" @click="openCreate">＋ {{ locale.t('admin.addDish') }}</el-button>
    </div>
    <div class="admin-panel">
      <el-table :data="dishes" stripe style="width:100%">
        <el-table-column prop="id" :label="locale.t('admin.colId')" width="70" />
        <el-table-column :label="locale.t('admin.colName')" min-width="180">
          <template #default="{ row }">{{ localizedDishName(row, locale.locale) }}</template>
        </el-table-column>
        <el-table-column :label="locale.t('admin.colCategory')" min-width="150">
          <template #default="{ row }">{{ localizedCategoryName({ id: row.categoryId }, locale.locale) || row.categoryId }}</template>
        </el-table-column>
        <el-table-column :label="locale.t('admin.colPrice')" width="100">
          <template #default="{ row }">¥{{ Number(row.price).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="stock" :label="locale.t('admin.colStock')" width="90" />
        <el-table-column :label="locale.t('admin.colStatus')" width="130">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'info' : 'success'">{{ row.status === 0 ? locale.t('status.offSale') : locale.t('status.onSale') }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="locale.t('admin.colActions')" min-width="210">
          <template #default="{ row }">
            <el-button link type="primary" @click="edit(row)">{{ locale.t('admin.edit') }}</el-button>
            <el-button link @click="changeStock(row)">{{ locale.t('admin.stock') }}</el-button>
            <el-button link :type="row.status === 0 ? 'success' : 'warning'" @click="toggle(row)">{{ row.status === 0 ? locale.t('admin.list') : locale.t('admin.unlist') }}</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!dishes.length" :description="locale.t('admin.noDishes')" />
    </div>
    <el-dialog v-model="dialog" :title="form.id ? locale.t('admin.editDish') : locale.t('admin.newDish')" width="560px">
      <el-form :model="form" label-position="top">
        <el-form-item :label="locale.t('admin.storedName')"><el-input v-model="form.name" /></el-form-item>
        <el-form-item :label="locale.t('admin.englishName')"><el-input v-model="form.nameEn" /></el-form-item>
        <el-form-item :label="locale.t('admin.chineseName')"><el-input v-model="form.nameZh" /></el-form-item>
        <el-form-item :label="locale.t('admin.category')">
          <el-select v-model="form.categoryId" style="width:100%">
            <el-option v-for="c in categories" :key="c.id" :label="localizedCategoryName(c, locale.locale)" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item :label="locale.t('admin.colPrice')"><el-input-number v-model="form.price" :min="0.01" :precision="2" /></el-form-item>
        <el-form-item :label="locale.t('admin.colStock')"><el-input-number v-model="form.stock" :min="0" /></el-form-item>
        <el-form-item :label="locale.t('admin.imageUrl')"><el-input v-model="form.imageUrl" /></el-form-item>
        <el-form-item :label="locale.t('admin.storedDescription')"><el-input v-model="form.description" type="textarea" /></el-form-item>
        <el-form-item :label="locale.t('admin.englishDescription')"><el-input v-model="form.descriptionEn" type="textarea" /></el-form-item>
        <el-form-item :label="locale.t('admin.chineseDescription')"><el-input v-model="form.descriptionZh" type="textarea" /></el-form-item>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminLayout from '../../components/AdminLayout.vue'
import { menuApi, adminApi } from '../../api'
import { useLocaleStore } from '../../stores/locale'
import { catalogPair, localizedCategoryName, localizedDishName, saveCatalogOverlay } from '../../i18n/catalog'

const locale = useLocaleStore()
const dishes = ref([])
const categories = ref([])
const dialog = ref(false)
const form = ref({})

const empty = () => ({
  id: null,
  name: '',
  nameEn: '',
  nameZh: '',
  categoryId: 1,
  price: 20,
  stock: 20,
  imageUrl: '',
  description: '',
  descriptionEn: '',
  descriptionZh: '',
  status: 1
})

async function load() {
  try {
    const [d, c] = await Promise.all([menuApi.dishes({ page: 1, size: 100 }), menuApi.categories()])
    dishes.value = d?.records || []
    categories.value = c || []
  } catch {}
}

function openCreate() {
  form.value = empty()
  dialog.value = true
}

function edit(row) {
  const pair = catalogPair('dish', row.id)
  form.value = {
    ...row,
    nameEn: pair.nameEn,
    nameZh: pair.nameZh || row.name,
    descriptionEn: pair.descriptionEn,
    descriptionZh: pair.descriptionZh || row.description
  }
  dialog.value = true
}

async function save() {
  try {
    const payload = {
      id: form.value.id,
      categoryId: form.value.categoryId,
      name: form.value.name,
      description: form.value.description,
      price: form.value.price,
      imageUrl: form.value.imageUrl,
      stock: form.value.stock,
      status: form.value.status
    }
    const saved = await adminApi.dishes(payload)
    const id = saved?.id || form.value.id
    if (id) {
      saveCatalogOverlay('dish', id, {
        name: { en: form.value.nameEn, zh: form.value.nameZh || form.value.name },
        description: { en: form.value.descriptionEn, zh: form.value.descriptionZh || form.value.description }
      })
    }
    ElMessage.success(locale.t('admin.saved'))
    dialog.value = false
    load()
  } catch {}
}

async function toggle(row) {
  try {
    await adminApi.dishStatus(row.id, row.status === 0 ? 1 : 0)
    ElMessage.success(locale.t('admin.statusUpdated'))
    load()
  } catch {}
}

async function changeStock(row) {
  try {
    const { value } = await ElMessageBox.prompt(
      locale.t('admin.stockPrompt'),
      locale.t('admin.stockTitle'),
      { inputValue: String(row.stock), inputPattern: /^\d+$/, inputErrorMessage: locale.t('admin.stockError') }
    )
    await adminApi.dishStock(row.id, Number(value))
    ElMessage.success(locale.t('admin.stockUpdated'))
    load()
  } catch {}
}

onMounted(load)
</script>
