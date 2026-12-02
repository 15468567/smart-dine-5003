const OVERLAY_KEY = 'smartdine_catalog_overlay'

export const CATEGORIES = {
  1: { name: { en: 'Bestsellers', zh: '热销推荐' } },
  2: { name: { en: 'Signature Hot Dishes', zh: '招牌热菜' } },
  3: { name: { en: 'Cold Appetizers', zh: '清凉凉菜' } },
  4: { name: { en: 'Rice, Noodles and Dim Sum', zh: '主食点心' } },
  5: { name: { en: 'Drinks and Desserts', zh: '饮品甜品' } },
  6: { name: { en: 'Soups and Claypots', zh: '汤羹煲类' } }
}

export const DISHES = {
  1: {
    name: { en: 'Kung Pao Chicken', zh: '宫保鸡丁' },
    description: { en: 'Classic Sichuan: mild heat, a little sweetness, crisp peanuts.', zh: '经典川味，微辣带甜，花生香脆' },
    tag: { en: "Chef's pick", zh: '店长推荐' },
    emoji: '🍗'
  },
  2: {
    name: { en: 'Poached Beef in Chili Oil', zh: '水煮牛肉' },
    description: { en: 'Numbing, spicy, and fragrant, with tender beef.', zh: '麻辣鲜香，牛肉嫩滑' },
    tag: { en: 'Signature', zh: '招牌' },
    emoji: '🥩'
  },
  3: {
    name: { en: 'Garlic Crayfish', zh: '蒜蓉小龙虾' },
    description: { en: 'A seasonal favourite, rich with garlic.', zh: '当季爆款，蒜香浓郁' },
    tag: { en: 'Seasonal', zh: '当季' },
    emoji: '🦞'
  },
  4: {
    name: { en: 'Spicy Crab', zh: '香辣蟹' },
    description: { en: 'Bold heat, the one to order with a cold beer.', zh: '重口味必选，配啤酒一绝' },
    emoji: '🦀'
  },
  5: {
    name: { en: 'Red-Braised Pork', zh: '红烧肉' },
    description: { en: 'Glossy, rich, and melting.', zh: '肥而不腻，入口即化' },
    emoji: '🥩'
  },
  6: {
    name: { en: 'Steamed Sea Bass', zh: '清蒸鲈鱼' },
    description: { en: 'Fresh bass, steamed to keep it delicate.', zh: '鲜活鲈鱼，清蒸锁鲜' },
    emoji: '🐟'
  },
  7: {
    name: { en: 'Dry-Fried Green Beans', zh: '干煸四季豆' },
    description: { en: 'Fragrant, lightly spicy, and good with rice.', zh: '干香下饭，微辣' },
    emoji: '🥬'
  },
  8: {
    name: { en: 'Cumin Lamb', zh: '孜然羊肉' },
    description: { en: 'Northwest spice, fragrant with cumin.', zh: '西北风味，孜然提香' },
    emoji: '🍖'
  },
  9: {
    name: { en: 'Twice-Cooked Pork', zh: '回锅肉' },
    description: { en: 'A Sichuan classic, succulent and savory.', zh: '川味经典，肥瘦相间' },
    emoji: '🥩'
  },
  10: {
    name: { en: 'Squirrel-Shaped Mandarin Fish', zh: '松鼠桂鱼' },
    description: { en: 'Sweet and sour, beautifully presented.', zh: '酸甜适口，造型美观' },
    tag: { en: 'Banquet', zh: '宴客' },
    emoji: '🐟'
  },
  11: {
    name: { en: 'Smashed Cucumber Salad', zh: '凉拌黄瓜' },
    description: { en: 'Cool, garlicky, and refreshing.', zh: '清爽解腻，蒜香开胃' },
    emoji: '🥒'
  },
  12: {
    name: { en: 'Mouthwatering Chicken', zh: '口水鸡' },
    description: { en: 'Chili oil, numbing spice, and tender chicken.', zh: '麻辣鲜香，鸡肉嫩滑' },
    emoji: '🍗'
  },
  13: {
    name: { en: 'Wood Ear Mushroom Salad', zh: '凉拌木耳' },
    description: { en: 'Crisp, light, and refreshing.', zh: '爽脆可口，低脂健康' },
    emoji: '🍄'
  },
  14: {
    name: { en: 'Braised Appetizer Platter', zh: '卤味拼盘' },
    description: { en: 'Duck neck and wings, deeply spiced.', zh: '鸭脖鸭翅拼盘，香辣入味' },
    emoji: '🦆'
  },
  15: {
    name: { en: 'Yangzhou Fried Rice', zh: '扬州炒饭' },
    description: { en: 'Separate grains and a generous mix.', zh: '粒粒分明，配料丰富' },
    emoji: '🍚'
  },
  16: {
    name: { en: 'Beef Noodle Soup', zh: '牛肉拉面' },
    description: { en: 'Clear, savory broth and springy noodles.', zh: '汤清味美，面条劲道' },
    emoji: '🍜'
  },
  17: {
    name: { en: 'Soup Dumplings', zh: '小笼包' },
    description: { en: 'Thin wrappers and plenty of broth, six to a basket.', zh: '皮薄汁多，一笼六只' },
    tag: { en: 'House signature', zh: '招牌' },
    emoji: '🥟'
  },
  18: {
    name: { en: 'Scallion Oil Noodles', zh: '葱油拌面' },
    description: { en: 'Fragrant scallion, simply delicious.', zh: '葱香四溢，简单美味' },
    emoji: '🍜'
  },
  19: {
    name: { en: 'Mango Pomelo Sago', zh: '杨枝甘露' },
    description: { en: 'Mango and pomelo, a Hong Kong classic.', zh: '芒果西柚，经典港式甜品' },
    emoji: '🥭'
  },
  20: {
    name: { en: 'Bubble Milk Tea', zh: '珍珠奶茶' },
    description: { en: 'Rich milk tea with chewy pearls.', zh: '香浓奶茶，Q弹珍珠' },
    emoji: '🧋'
  },
  21: {
    name: { en: 'Fresh Orange Juice', zh: '鲜榨橙汁' },
    description: { en: 'Squeezed to order, nothing added.', zh: '现榨橙汁，无添加' },
    emoji: '🍊'
  },
  22: {
    name: { en: 'Red Bean Double-Skin Milk', zh: '红豆双皮奶' },
    description: { en: 'Creamy custard with soft red beans.', zh: '奶香浓郁，红豆绵密' },
    emoji: '🍮'
  },
  23: {
    name: { en: 'Corn and Pork Rib Soup', zh: '玉米排骨汤' },
    description: { en: 'Lightly sweet, simmered slowly.', zh: '清甜滋补，慢火熬制' },
    emoji: '🍲'
  },
  24: {
    name: { en: 'Hot and Sour Soup', zh: '酸辣汤' },
    description: { en: 'Bright, warming, and appetizing.', zh: '酸辣开胃，暖胃首选' },
    emoji: '🥣'
  },
  25: {
    name: { en: 'Slow-Simmered Cantonese Soup', zh: '老火靓汤' },
    description: { en: 'A daily limited pot.', zh: '广式煲汤，每日限量' },
    tag: { en: 'Limited', zh: '限量' },
    emoji: '🍲'
  },
  26: {
    name: { en: 'Mapo Tofu', zh: '麻婆豆腐' },
    description: { en: 'Numbing, spicy, and silken.', zh: '麻辣下饭，豆腐嫩滑' },
    emoji: '🍲'
  },
  27: {
    name: { en: 'Chongqing Chili Chicken', zh: '辣子鸡' },
    description: { en: 'More chilli than chicken, deeply aromatic.', zh: '辣子多于鸡，越嚼越香' },
    emoji: '🍗'
  },
  28: {
    name: { en: 'Dan Dan Noodles', zh: '担担面' },
    description: { en: 'Sesame and chilli, a Sichuan street classic.', zh: '川味小吃，麻酱浓香' },
    emoji: '🍜'
  },
  29: {
    name: { en: 'Pickled Pepper Chicken Feet', zh: '泡椒凤爪' },
    description: { en: 'Sour, spicy, and hard to stop eating.', zh: '酸辣爽口，停不下来' },
    emoji: '🍗'
  },
  30: {
    name: { en: 'Matcha Mille Crepe', zh: '抹茶千层' },
    description: { en: 'Gentle bitterness and clear, thin layers.', zh: '抹茶微苦，层次分明' },
    emoji: '🍰'
  }
}

function readOverlay() {
  try {
    return JSON.parse(localStorage.getItem(OVERLAY_KEY) || '{}')
  } catch {
    return {}
  }
}

export function saveCatalogOverlay(kind, id, payload) {
  const overlay = readOverlay()
  const key = kind === 'category' ? 'categories' : 'dishes'
  overlay[key] = overlay[key] || {}
  overlay[key][id] = { ...(overlay[key][id] || {}), ...payload }
  localStorage.setItem(OVERLAY_KEY, JSON.stringify(overlay))
}

function pickLocale(map, locale) {
  if (!map) return ''
  return map[locale] || map.en || map.zh || ''
}

function overlayEntry(kind, id) {
  const overlay = readOverlay()
  const key = kind === 'category' ? 'categories' : 'dishes'
  return overlay[key]?.[id] || {}
}

export function localizedCategoryName(category, locale = 'en') {
  const id = Number(category?.id ?? category?.categoryId)
  const overlay = overlayEntry('category', id)
  if (overlay.name?.[locale]) return overlay.name[locale]
  if (CATEGORIES[id]?.name) return pickLocale(CATEGORIES[id].name, locale)
  if (locale === 'en' && category?.nameEn) return category.nameEn
  if (locale === 'zh' && category?.nameZh) return category.nameZh
  return category?.name || ''
}

export function localizedDishName(dish, locale = 'en') {
  const id = Number(dish?.id ?? dish?.dishId)
  const overlay = overlayEntry('dish', id)
  if (overlay.name?.[locale]) return overlay.name[locale]
  if (DISHES[id]?.name) return pickLocale(DISHES[id].name, locale)
  if (locale === 'en' && dish?.nameEn) return dish.nameEn
  if (locale === 'zh' && dish?.nameZh) return dish.nameZh
  return dish?.name || dish?.dishName || ''
}

export function localizedDishDescription(dish, locale = 'en') {
  const id = Number(dish?.id ?? dish?.dishId)
  const overlay = overlayEntry('dish', id)
  if (overlay.description?.[locale]) return overlay.description[locale]
  if (DISHES[id]?.description) return pickLocale(DISHES[id].description, locale)
  if (locale === 'en' && dish?.descriptionEn) return dish.descriptionEn
  if (locale === 'zh' && dish?.descriptionZh) return dish.descriptionZh
  return dish?.description || ''
}

export function localizedDishTag(dish, locale = 'en') {
  const id = Number(dish?.id ?? dish?.dishId)
  if (DISHES[id]?.tag) return pickLocale(DISHES[id].tag, locale)
  if (locale === 'en' && dish?.tagEn) return dish.tagEn
  if (locale === 'zh' && dish?.tagZh) return dish.tagZh
  return dish?.tag || ''
}

export function dishTagKind(dish) {
  const en = String(localizedDishTag(dish, 'en') || '').toLowerCase()
  const zh = String(localizedDishTag(dish, 'zh') || '')
  if (!en && !zh) return 'default'
  if (en.includes('chef') || zh.includes('店长')) return 'chef'
  if (en.includes('seasonal') || zh.includes('当季')) return 'seasonal'
  if (en.includes('signature') || zh.includes('招牌')) return 'signature'
  if (en.includes('banquet') || zh.includes('宴客')) return 'banquet'
  if (en.includes('limited') || zh.includes('限量')) return 'limited'
  return 'default'
}

export function dishEmoji(dish) {
  const id = Number(dish?.id ?? dish?.dishId)
  return dish?.emoji || DISHES[id]?.emoji || '🍽️'
}

export function catalogSearchText(dish) {
  const id = Number(dish?.id ?? dish?.dishId)
  const mapped = DISHES[id] || {}
  const overlay = overlayEntry('dish', id)
  return [
    dish?.name,
    dish?.dishName,
    dish?.description,
    dish?.nameEn,
    dish?.nameZh,
    dish?.descriptionEn,
    dish?.descriptionZh,
    mapped.name?.en,
    mapped.name?.zh,
    mapped.description?.en,
    mapped.description?.zh,
    overlay.name?.en,
    overlay.name?.zh,
    overlay.description?.en,
    overlay.description?.zh
  ].filter(Boolean).join(' ').toLowerCase()
}

export function catalogPair(kind, id) {
  const mapped = kind === 'category' ? CATEGORIES[id] : DISHES[id]
  const overlay = overlayEntry(kind === 'category' ? 'category' : 'dish', id)
  return {
    nameEn: overlay.name?.en || mapped?.name?.en || '',
    nameZh: overlay.name?.zh || mapped?.name?.zh || '',
    descriptionEn: overlay.description?.en || mapped?.description?.en || '',
    descriptionZh: overlay.description?.zh || mapped?.description?.zh || ''
  }
}

export function translatePhrase(text, locale = 'en') {
  if (!text) return text
  const phrases = locale === 'zh'
    ? null
    : {
      '打包带走': 'Takeaway',
      '少放辣': 'Less chilli',
      '不要香菜': 'No coriander',
      '订单支付返积分': 'Points from a paid order',
      '辣度': 'Heat',
      '冰度': 'Ice',
      '微辣': 'Mild',
      '中辣': 'Medium',
      '少冰': 'Less ice',
      '下单成功': 'Order placed',
      '用户名或密码错误': 'Incorrect username or password',
      '管理员账号已停用': 'This admin account is disabled',
      '购物车为空，无法下单': 'The cart is empty, so an order cannot be placed',
      '菜品已下架，请从购物车移除后再下单': 'A dish is off the menu. Remove it from the cart and try again',
      '请求失败': 'Request failed',
      '网络请求失败': 'Network request failed'
    }
  if (!phrases) return text
  let result = String(text)
  Object.entries(phrases).forEach(([source, target]) => {
    result = result.replaceAll(source, target)
  })
  return result
}

export function formatSpec(specInfo, locale = 'en') {
  if (!specInfo) return ''
  let parsed = specInfo
  if (typeof specInfo === 'string') {
    try { parsed = JSON.parse(specInfo) } catch { return translatePhrase(specInfo, locale) }
  }
  if (!parsed || typeof parsed !== 'object') return translatePhrase(String(specInfo), locale)
  return Object.entries(parsed)
    .map(([key, value]) => `${translatePhrase(key, locale)}: ${translatePhrase(value, locale)}`)
    .join(' · ')
}
