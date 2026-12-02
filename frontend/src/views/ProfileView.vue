<template>
  <div>
    <AppHeader />
    <main class="container page-main">
      <div class="page-intro profile-page-intro">
        <h1>{{ locale.t('profile.title') }}</h1>
        <p>{{ locale.t('profile.intro') }}</p>
      </div>
      <div class="profile-grid">
        <section class="profile-card">
          <div class="profile-avatar">{{ (profile.nickname || 'S').slice(0, 1) }}</div>
          <span class="eyebrow">{{ locale.t('profile.member') }}</span>
          <h2>{{ profile.nickname || locale.t('profile.guest') }}</h2>
          <p class="muted">{{ profile.phone }}</p>
          <div class="points-panel">
            <span>{{ locale.t('profile.points') }}</span>
            <strong>{{ Number(profile.pointsBalance || 0).toFixed(0) }}</strong>
            <small>{{ locale.t('profile.thanks') }}</small>
          </div>
        </section>
        <section class="profile-details">
          <div class="panel-heading">
            <div>
              <span class="eyebrow">{{ locale.t('profile.details') }}</span>
              <h3>{{ locale.t('profile.detailsTitle') }}</h3>
            </div>
          </div>
          <el-form :model="form" label-position="top">
            <el-form-item :label="locale.t('profile.nickname')"><el-input v-model="form.nickname" maxlength="20" /></el-form-item>
            <el-form-item :label="locale.t('profile.avatar')"><el-input v-model="form.avatar" placeholder="https://..." /></el-form-item>
            <el-button type="primary" @click="save">{{ locale.t('profile.save') }}</el-button>
          </el-form>
          <div class="points-log">
            <div class="panel-heading">
              <div>
                <span class="eyebrow">{{ locale.t('profile.pointsHistory') }}</span>
                <h3>{{ locale.t('profile.pointsTitle') }}</h3>
              </div>
            </div>
            <div v-for="log in logs" :key="log.id" class="points-log-row">
              <div>
                <strong>{{ phrase(log.remark) || locale.t('profile.pointsDefault') }}</strong>
                <small>{{ formatDate(log.createdAt) }}</small>
              </div>
              <b :class="Number(log.points) >= 0 ? 'positive' : 'negative'">{{ Number(log.points) > 0 ? '+' : '' }}{{ log.points }}</b>
            </div>
            <p v-if="!logs.length" class="muted">{{ locale.t('profile.noPoints') }}</p>
          </div>
        </section>
      </div>
    </main>
    <SiteFooter />
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import AppHeader from '../components/AppHeader.vue'
import SiteFooter from '../components/SiteFooter.vue'
import { memberApi } from '../api'
import { useLocaleStore } from '../stores/locale'
import { translatePhrase } from '../i18n/catalog'

const locale = useLocaleStore()
const profile = ref({})
const form = reactive({ nickname: '', avatar: '' })
const logs = ref([])

function phrase(text) {
  return translatePhrase(text, locale.locale)
}

function formatDate(s) {
  return s ? new Date(s).toLocaleString(locale.dateLocale) : ''
}

async function load() {
  try {
    profile.value = await memberApi.profile()
    form.nickname = profile.value.nickname || ''
    form.avatar = profile.value.avatar || ''
    const p = await memberApi.points({ page: 1, size: 10 })
    logs.value = p?.records || []
  } catch {}
}

async function save() {
  try {
    await memberApi.update(form)
    ElMessage.success(locale.t('profile.saved'))
    load()
  } catch {}
}

onMounted(load)
</script>
