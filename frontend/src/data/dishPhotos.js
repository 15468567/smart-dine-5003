import { DISHES } from '../i18n/catalog'

export const PLACEHOLDER_PHOTO = '/images/dishes/placeholder.svg'
export const HERO_PLACEHOLDER = '/images/hero/placeholder.svg'

const DISH_COUNT = 30

export const DISH_IMAGE_FILES = Object.fromEntries(
  Array.from({ length: DISH_COUNT }, (_, index) => {
    const id = index + 1
    return [id, `dish-${id}.jpg`]
  })
)

let nameIndex

function dishNameIndex() {
  if (nameIndex) return nameIndex
  nameIndex = new Map()
  Object.entries(DISHES).forEach(([id, meta]) => {
    const numericId = Number(id)
    ;[meta.name?.en, meta.name?.zh].forEach((value) => {
      const key = String(value || '').trim().toLowerCase()
      if (key) nameIndex.set(key, numericId)
    })
  })
  return nameIndex
}

function resolveDishId(dish) {
  const id = Number(dish?.id ?? dish?.dishId)
  if (id && DISH_IMAGE_FILES[id]) return id
  const index = dishNameIndex()
  for (const value of [dish?.dishName, dish?.name, dish?.nameEn, dish?.nameZh]) {
    const key = String(value || '').trim().toLowerCase()
    if (key && index.has(key)) return index.get(key)
  }
  return 0
}

export function dishImagePath(id) {
  const key = Number(id)
  if (!DISH_IMAGE_FILES[key]) return PLACEHOLDER_PHOTO
  return `/images/dishes/${DISH_IMAGE_FILES[key]}`
}

export function dishPhoto(dish) {
  const id = resolveDishId(dish)
  if (!id) return PLACEHOLDER_PHOTO
  return dishImagePath(id)
}
