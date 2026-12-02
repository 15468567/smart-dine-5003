import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useLocaleStore } from '../stores/locale'
import { translatePhrase } from '../i18n/catalog'

function localizeMessage(message) {
  if (!message) return message
  try {
    const locale = useLocaleStore()
    const mapped = locale.t(`phrases.${message}`)
    if (mapped && mapped !== `phrases.${message}`) return mapped
    return translatePhrase(message, locale.locale)
  } catch {
    return message
  }
}

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 12000
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('smartdine_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

request.interceptors.response.use(
  (response) => {
    const result = response.data
    if (result && typeof result.code === 'number') {
      if (result.code !== 0) {
        const message = localizeMessage(result.message || 'Request failed')
        ElMessage.error(message)
        return Promise.reject(new Error(message))
      }
      return result.data
    }
    return result
  },
  (error) => {
    const raw = error.response?.data?.message || error.message || 'Network request failed'
    const message = localizeMessage(raw)
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default request
