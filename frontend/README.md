# Smart Dine 前端

Smart Dine 是 DSC5003 Group Project 的顾客点餐端与管理员后台前端项目。

## 技术栈

- Vue 3 + Vite
- Vue Router
- Pinia
- Element Plus
- Axios
- JavaScript

## 环境要求

- Node.js LTS（建议 Node.js 20 或更新的 LTS 版本）
- npm
- 后端 Spring Boot 默认运行在 `http://localhost:8080`
- MySQL 数据库按后端项目的 `application.yml` 配置启动

## 安装与运行

在 Cursor 中打开本文件夹，打开 Terminal，执行：

```bash
npm install
npm run dev
```

浏览器访问：

```text
http://localhost:5173
```

## 连接后端

`vite.config.js` 已配置开发代理：

- 前端 `/api/*`
- 转发至 `http://localhost:8080/api/*`

启动后端后，前端会尝试调用真实 API。如果后端或数据库暂不可用，首页和菜单会显示内置的示例菜品，菜单页会显示示例数据提示。

## 已对接的后端接口

顾客端：
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/categories`
- `GET /api/dishes`
- `GET /api/dishes/{id}`
- `GET /api/cart`
- `POST /api/cart/items`
- `PUT /api/cart/items/{id}`
- `DELETE /api/cart/items/{id}`
- `DELETE /api/cart`
- `POST /api/orders`
- `GET /api/orders`
- `POST /api/orders/{id}/cancel`
- `POST /api/orders/{id}/pay`
- `GET /api/members/me`
- `PUT /api/members/me`
- `GET /api/members/me/points/logs`

管理员端：
- `POST /api/admin/auth/login`
- `POST /api/admin/dishes`
- `PUT /api/admin/dishes/{id}/status`
- `PUT /api/admin/dishes/{id}/stock`
- `POST /api/admin/categories`
- `GET /api/admin/orders`
- `PUT /api/admin/orders/{id}/status`
- `GET /api/admin/stats/summary`
- `GET /api/admin/stats/sales`
- `GET /api/admin/stats/top-dishes`

## Language

- Default language: English
- Secondary language: Simplified Chinese
- Switch: `EN | 中文` in the customer header and admin top bar
- Preference is stored as `smartdine_locale` and survives refresh
- Seeded dishes and categories (ids 1–30 / 1–6) are mapped to both languages in the frontend; the database still stores a single name

## 页面

- Home, menu, cart
- Member login, register, member centre, points log
- My orders, simulated pay, cancel unpaid orders
- Admin overview, dishes, categories, orders, sales report

## 注意事项

1. 顾客注册接口要求手机号符合中国大陆 11 位手机号格式。
2. 管理员账号需由后端数据库预先创建；前端不提供管理员注册。
3. 支付为后端提供的模拟支付，不是真实微信/支付宝支付。
4. 购物车访客模式暂存在浏览器 localStorage；登录后尝试同步到后端。
5. 当前项目不包含真实配送、真实支付、菜品图片上传功能。顾客端使用前端菜品摄影图；后端 `imageUrl` 仅作回退。
6. 本项目尚需在实际小组后端和数据库环境中完成联调验收。
