# Smart Dine ER 图（mermaid 源码）

> 渲染方式：把下方代码块贴到 https://mermaid.live 或支持 mermaid 的编辑器（Typora / Obsidian / VS Code 插件）即可出图，截图放入报告第 5 节。

```mermaid
erDiagram
    MEMBERS ||--o{ MEMBER_POINTS_LOG : "1:N 积分流水"
    MEMBERS ||--o{ CART_ITEMS : "1:N 购物车"
    MEMBERS ||--o{ ORDERS : "1:N 订单"
    DISH_CATEGORIES ||--o{ DISHES : "1:N 菜品"
    DISHES ||--o{ CART_ITEMS : "1:N 被加购"
    ORDERS ||--|{ ORDER_ITEMS : "1:N 明细"
    ORDERS ||--o{ ORDER_STATUS_LOGS : "1:N 状态历史"
    ORDERS ||--o{ PAYMENTS : "1:N 支付记录"
    ADMINS ||--o{ ORDER_STATUS_LOGS : "操作订单(可选)"

    MEMBERS {
        bigint id PK
        varchar phone UK
        varchar password_hash
        varchar nickname
        varchar avatar
        decimal points_balance
        tinyint status
        timestamp created_at
        timestamp updated_at
    }
    MEMBER_POINTS_LOG {
        bigint id PK
        bigint user_id FK
        tinyint change_type
        decimal points
        decimal balance_after
        varchar source_type
        bigint source_id
        varchar remark
        timestamp created_at
    }
    DISH_CATEGORIES {
        int id PK
        varchar name
        int sort_order
        tinyint status
        timestamp created_at
    }
    DISHES {
        bigint id PK
        int category_id FK
        varchar name
        text description
        decimal price
        varchar image_url
        int stock
        tinyint status
        timestamp created_at
        timestamp updated_at
    }
    CART_ITEMS {
        bigint id PK
        bigint user_id FK
        bigint dish_id FK
        int quantity
        varchar spec_info
        timestamp created_at
        timestamp updated_at
    }
    ORDERS {
        bigint id PK
        varchar order_no UK
        bigint user_id FK
        decimal total_amount
        tinyint status
        decimal points_earned
        varchar remark
        timestamp paid_at
        timestamp created_at
        timestamp updated_at
    }
    ORDER_ITEMS {
        bigint id PK
        bigint order_id FK
        bigint dish_id
        varchar dish_name
        decimal dish_price
        int quantity
        varchar spec_info
    }
    ORDER_STATUS_LOGS {
        bigint id PK
        bigint order_id FK
        tinyint from_status
        tinyint to_status
        tinyint operator_type
        bigint operator_id
        varchar remark
        timestamp created_at
    }
    PAYMENTS {
        bigint id PK
        bigint order_id FK
        varchar pay_no UK
        decimal amount
        varchar channel
        tinyint status
        timestamp paid_at
        timestamp created_at
    }
    ADMINS {
        bigint id PK
        varchar username UK
        varchar password_hash
        varchar role
        tinyint status
        timestamp created_at
    }
```

## 关系说明（报告文字素材）

- **会员 1:N 积分流水**：每次积分变动追加一行流水，`members.points_balance` 为冗余的当前余额（以流水为准可对账）。
- **会员 1:N 订单，订单 1:N 明细**：明细表保存下单时的菜品名称与单价快照，菜品后续改价不影响历史订单。
- **订单 1:N 状态日志**：记录每次状态流转（谁、何时、从什么状态改成什么状态），保证订单生命周期可追溯。
- **订单 1:N 支付记录**：支持一单多次支付尝试；`pay_no` 唯一约束保证回调幂等。
- **管理员与会员分表**：两者属性与生命周期完全不同，分表满足第三范式，避免 members 表混入角色字段。

## 范式与反范式说明（报告素材）

- 所有表均满足 **3NF**：非主属性完全依赖主键、无传递依赖；分类名只存于 `dish_categories`，菜品表只存 `category_id` 外键。
- 两处**有意的受控冗余**：`members.points_balance`（查询免聚合）与 `order_items` 的价格/名称快照（保证历史数据稳定），均通过事务/流水保证一致性，属于经典反范式权衡，可在报告中作为讨论点。
