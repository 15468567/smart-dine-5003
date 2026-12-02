import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import en from '../i18n/en'
import zh from '../i18n/zh'

const STORAGE_KEY = 'smartdine_locale'
const messages = { en, zh }

function readLocale() {
  const saved = localStorage.getItem(STORAGE_KEY)
  return saved === 'zh' ? 'zh' : 'en'
}

function lookup(dict, path) {
  return path.split('.').reduce((value, key) => (value == null ? value : value[key]), dict)
}

function interpolate(text, params) {
  if (!params) return text
  return Object.entries(params).reduce(
    (result, [key, value]) => result.replaceAll(`{${key}}`, String(value ?? '')),
    text
  )
}

export const useLocaleStore = defineStore('locale', () => {
  const locale = ref(readLocale())
  const dictionary = computed(() => messages[locale.value] || messages.en)
  const dateLocale = computed(() => (locale.value === 'zh' ? 'zh-CN' : 'en-SG'))
  const htmlLang = computed(() => (locale.value === 'zh' ? 'zh-CN' : 'en'))

  function applyDocumentLang() {
    document.documentElement.lang = htmlLang.value
  }

  function t(key, params) {
    const text = lookup(dictionary.value, key) ?? lookup(messages.en, key)
    if (typeof text !== 'string') return key
    return interpolate(text, params)
  }

  function setLocale(next) {
    locale.value = next === 'zh' ? 'zh' : 'en'
    localStorage.setItem(STORAGE_KEY, locale.value)
    applyDocumentLang()
  }

  applyDocumentLang()

  return { locale, dictionary, dateLocale, htmlLang, t, setLocale, applyDocumentLang }
})
