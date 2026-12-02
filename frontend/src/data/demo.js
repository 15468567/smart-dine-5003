import { CATEGORIES, DISHES } from '../i18n/catalog'
import { dishImagePath } from './dishPhotos'

const seedMeta = {
  1: { categoryId: 1, price: 32, stock: 100 },
  2: { categoryId: 1, price: 58, stock: 60 },
  3: { categoryId: 1, price: 88, stock: 40 },
  4: { categoryId: 1, price: 98, stock: 25 },
  5: { categoryId: 2, price: 48, stock: 80 },
  6: { categoryId: 2, price: 68, stock: 35 },
  7: { categoryId: 2, price: 26, stock: 120 },
  8: { categoryId: 2, price: 52, stock: 50 },
  9: { categoryId: 2, price: 38, stock: 90 },
  10: { categoryId: 2, price: 88, stock: 20 },
  11: { categoryId: 3, price: 12, stock: 200 },
  12: { categoryId: 3, price: 28, stock: 70 },
  13: { categoryId: 3, price: 16, stock: 150 },
  14: { categoryId: 3, price: 36, stock: 45 },
  15: { categoryId: 4, price: 22, stock: 110 },
  16: { categoryId: 4, price: 25, stock: 95 },
  17: { categoryId: 4, price: 18, stock: 130 },
  18: { categoryId: 4, price: 15, stock: 140 },
  19: { categoryId: 5, price: 16, stock: 85 },
  20: { categoryId: 5, price: 12, stock: 160 },
  21: { categoryId: 5, price: 15, stock: 75 },
  22: { categoryId: 5, price: 14, stock: 60 },
  23: { categoryId: 6, price: 28, stock: 55 },
  24: { categoryId: 6, price: 18, stock: 65 },
  25: { categoryId: 6, price: 32, stock: 30 },
  26: { categoryId: 2, price: 22, stock: 105 },
  27: { categoryId: 1, price: 42, stock: 48 },
  28: { categoryId: 4, price: 19, stock: 88 },
  29: { categoryId: 3, price: 22, stock: 72 },
  30: { categoryId: 5, price: 20, stock: 40 }
}

export const demoCategories = Object.entries(CATEGORIES).map(([id, item], index) => ({
  id: Number(id),
  name: item.name.zh,
  nameEn: item.name.en,
  nameZh: item.name.zh,
  sortOrder: index * 10,
  status: 1
}))

export const demoDishes = Object.entries(DISHES).map(([id, item]) => {
  const meta = seedMeta[id]
  return {
    id: Number(id),
    categoryId: meta.categoryId,
    name: item.name.zh,
    nameEn: item.name.en,
    nameZh: item.name.zh,
    description: item.description.zh,
    descriptionEn: item.description.en,
    descriptionZh: item.description.zh,
    tag: item.tag?.zh || '',
    tagEn: item.tag?.en || '',
    tagZh: item.tag?.zh || '',
    price: meta.price,
    imageUrl: dishImagePath(id),
    stock: meta.stock,
    status: 1,
    emoji: item.emoji
  }
})
