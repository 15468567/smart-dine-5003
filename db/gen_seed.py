#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""生成 seed.sql：管理员/会员/分类/菜品/购物车/订单/支付/积分流水 全链路演示数据"""
import random
import bcrypt

random.seed(42)

pw_member = bcrypt.hashpw(b"123456", bcrypt.gensalt(rounds=10)).decode()
pw_admin = bcrypt.hashpw(b"admin123", bcrypt.gensalt(rounds=10)).decode()

lines = []
add = lines.append
add("-- ============================================================================")
add("-- Smart Dine 种子数据 (seed.sql)  --  在 schema.sql 之后执行")
add("-- 演示账号: 会员 13800000001~13800000008 密码 123456 ; 管理员 admin 密码 admin123")
add("-- ============================================================================")
add("USE `restaurant_system_db`;")
add("SET NAMES utf8mb4;")
add("")

# ---- admins ----
add("-- 管理员")
add("INSERT INTO `admins` (`id`,`username`,`password_hash`,`role`,`status`) VALUES")
add(f"(1,'admin','{pw_admin}','admin',1),")
add(f"(2,'manager','{pw_admin}','admin',1);")
add("")

# ---- members ----
nicknames = ["小林", "阿哲", "Momo", "老周", "Cici", "大熊", "Luna", "阿豪"]
avatars = [None] * 8
add("-- 会员 (密码均为 123456)")
vals = []
for i in range(8):
    phone = f"1380000000{i+1}"
    vals.append(f"({i+1},'{phone}','{pw_member}','{nicknames[i]}',NULL,0.00,1)")
add("INSERT INTO `members` (`id`,`phone`,`password_hash`,`nickname`,`avatar`,`points_balance`,`status`) VALUES")
add(",\n".join(vals) + ";")
add("")

# ---- dish_categories ----
cats = ["热销推荐", "招牌热菜", "清凉凉菜", "主食点心", "饮品甜品", "汤羹煲类"]
add("-- 菜品分类")
vals = [f"({i+1},'{name}',{i*10},1)" for i, name in enumerate(cats)]
add("INSERT INTO `dish_categories` (`id`,`name`,`sort_order`,`status`) VALUES")
add(",\n".join(vals) + ";")
add("")

# ---- dishes ----
dishes = [
    # (cat, name, desc, price, stock)
    (1, "宫保鸡丁", "经典川味，微辣带甜，花生香脆", 32.00, 100),
    (1, "水煮牛肉", "麻辣鲜香，牛肉嫩滑", 58.00, 60),
    (1, "蒜蓉小龙虾", "当季爆款，蒜香浓郁", 88.00, 40),
    (1, "香辣蟹", "重口味必选，配啤酒一绝", 98.00, 25),
    (2, "红烧肉", "肥而不腻，入口即化", 48.00, 80),
    (2, "清蒸鲈鱼", "鲜活鲈鱼，清蒸锁鲜", 68.00, 35),
    (2, "干煸四季豆", "干香下饭，微辣", 26.00, 120),
    (2, "孜然羊肉", "西北风味，孜然提香", 52.00, 50),
    (2, "回锅肉", "川味经典，肥瘦相间", 38.00, 90),
    (2, "松鼠桂鱼", "酸甜适口，造型美观", 88.00, 20),
    (3, "凉拌黄瓜", "清爽解腻，蒜香开胃", 12.00, 200),
    (3, "口水鸡", "麻辣鲜香，鸡肉嫩滑", 28.00, 70),
    (3, "凉拌木耳", "爽脆可口，低脂健康", 16.00, 150),
    (3, "卤味拼盘", "鸭脖鸭翅拼盘，香辣入味", 36.00, 45),
    (4, "扬州炒饭", "粒粒分明，配料丰富", 22.00, 110),
    (4, "牛肉拉面", "汤清味美，面条劲道", 25.00, 95),
    (4, "小笼包", "皮薄汁多，一笼六只", 18.00, 130),
    (4, "葱油拌面", "葱香四溢，简单美味", 15.00, 140),
    (5, "杨枝甘露", "芒果西柚，经典港式甜品", 16.00, 85),
    (5, "珍珠奶茶", "香浓奶茶，Q弹珍珠", 12.00, 160),
    (5, "鲜榨橙汁", "现榨橙汁，无添加", 15.00, 75),
    (5, "红豆双皮奶", "奶香浓郁，红豆绵密", 14.00, 60),
    (6, "玉米排骨汤", "清甜滋补，慢火熬制", 28.00, 55),
    (6, "酸辣汤", "酸辣开胃，暖胃首选", 18.00, 65),
    (6, "老火靓汤", "广式煲汤，每日限量", 32.00, 30),
    (2, "麻婆豆腐", "麻辣下饭，豆腐嫩滑", 22.00, 105),
    (1, "辣子鸡", "辣子多于鸡，越嚼越香", 42.00, 48),
    (4, "担担面", "川味小吃，麻酱浓香", 19.00, 88),
    (3, "泡椒凤爪", "酸辣爽口，停不下来", 22.00, 72),
    (5, "抹茶千层", "抹茶微苦，层次分明", 20.00, 40),
]
add("-- 菜品 (30 道)")
vals = []
for i, (cat, name, desc, price, stock) in enumerate(dishes):
    vals.append(
        f"({i+1},{cat},'{name}','{desc}',{price:.2f},"
        f"'https://picsum.photos/seed/dish{i+1}/400/300',{stock},1)"
    )
add("INSERT INTO `dishes` (`id`,`category_id`,`name`,`description`,`price`,`image_url`,`stock`,`status`) VALUES")
add(",\n".join(vals) + ";")
add("")

# ---- cart_items (member 1 & 2) ----
add("-- 购物车")
add("INSERT INTO `cart_items` (`id`,`user_id`,`dish_id`,`quantity`,`spec_info`) VALUES")
add("(1,1,1,2,'{\"辣度\":\"微辣\"}'),")
add("(2,1,17,1,NULL),")
add("(3,1,20,2,'{\"冰度\":\"少冰\"}'),")
add("(4,2,3,1,'{\"辣度\":\"中辣\"}'),")
add("(5,2,23,1,NULL);")
add("")

# ---- orders + items + payments + status logs + points logs ----
STATUS = {0: "待支付", 1: "已支付", 2: "制作中", 3: "已完成", 4: "已取消"}
add("-- 订单链路 (25 单，近30天分布)")

oid = 0
iid = 0
sid = 0
pid = 0
lid = 0
order_vals, item_vals, log_vals, pay_vals, pts_vals = [], [], [], [], []
points_balance = {m: 0.0 for m in range(1, 9)}

import datetime
base = datetime.datetime(2026, 11, 8, 21, 0, 0)

for n in range(25):
    user = random.choice([1, 1, 1, 2, 2, 3, 4, 5, 6, 7, 8])  # 会员1最活跃
    days_ago = random.randint(0, 29)
    created = base - datetime.timedelta(days=days_ago, hours=random.randint(0, 8))
    ts = created.strftime("%Y-%m-%d %H:%M:%S")
    n_items = random.randint(1, 3)
    chosen = random.sample(range(1, 31), n_items)
    total = sum(dishes[d - 1][3] * random.randint(1, 2) for d in chosen)
    total = round(total, 2)
    # 越近的订单越可能已完成/已支付
    if days_ago > 20:
        status = random.choice([3, 3, 3, 4])
    elif days_ago > 7:
        status = random.choice([1, 2, 3, 3, 4])
    else:
        status = random.choice([0, 1, 1, 2, 3, 3, 3])
    oid += 1
    order_no = f"SD{created.strftime('%Y%m%d')}{oid:06d}"
    earned = round(total // 10, 2) if status in (1, 2, 3) else 0.00
    remark = random.choice(["NULL", "'少放辣'", "'打包带走'", "'不要香菜'", "NULL", "NULL"])
    paid_at = f"'{ts}'" if status in (1, 2, 3) else "NULL"
    order_vals.append(
        f"({oid},'{order_no}',{user},{total:.2f},{status},{earned:.2f},{remark},{paid_at},'{ts}','{ts}')"
    )
    for d in chosen:
        iid += 1
        qty = random.randint(1, 2)
        item_vals.append(
            f"({iid},{oid},{d},'{dishes[d-1][1]}',{dishes[d-1][3]:.2f},{qty},NULL)"
        )
    # status logs
    sid += 1
    log_vals.append(f"({sid},{oid},NULL,0,1,{user},'下单成功','{ts}')")
    if status != 0:
        ts_pay = (created + datetime.timedelta(minutes=random.randint(2, 20))).strftime("%Y-%m-%d %H:%M:%S")
        sid += 1
        log_vals.append(f"({sid},{oid},0,1,1,{user},'支付成功','{ts_pay}')")
        if status in (2, 3):
            sid += 1
            log_vals.append(f"({sid},{oid},1,{status},2,1,'{'开始制作' if status==2 else '出餐完成'}','{ts_pay}')")
        if status == 4:
            sid += 1
            log_vals.append(f"({sid},{oid},0,4,1,{user},'超时未支付取消','{ts_pay}')")
    # payments
    if status in (1, 2, 3):
        pid += 1
        pay_no = f"PAY{created.strftime('%Y%m%d')}{pid:06d}"
        pay_vals.append(
            f"({pid},{oid},'{pay_no}',{total:.2f},'mock',1,'{ts}','{ts}')"
        )
    # points logs
    if earned > 0:
        lid += 1
        points_balance[user] += earned
        pay_vals_pts = f"{points_balance[user]:.2f}"
        pts_vals.append(
            f"({lid},{user},1,{earned:.2f},{pay_vals_pts},'order_pay',{oid},'订单支付返积分','{ts}')"
        )

add("INSERT INTO `orders` (`id`,`order_no`,`user_id`,`total_amount`,`status`,`points_earned`,`remark`,`paid_at`,`created_at`,`updated_at`) VALUES")
add(",\n".join(order_vals) + ";")
add("")
add("INSERT INTO `order_items` (`id`,`order_id`,`dish_id`,`dish_name`,`dish_price`,`quantity`,`spec_info`) VALUES")
add(",\n".join(item_vals) + ";")
add("")
add("INSERT INTO `order_status_logs` (`id`,`order_id`,`from_status`,`to_status`,`operator_type`,`operator_id`,`remark`,`created_at`) VALUES")
add(",\n".join(log_vals) + ";")
add("")
add("INSERT INTO `payments` (`id`,`order_id`,`pay_no`,`amount`,`channel`,`status`,`paid_at`,`created_at`) VALUES")
add(",\n".join(pay_vals) + ";")
add("")
add("INSERT INTO `member_points_log` (`id`,`user_id`,`change_type`,`points`,`balance_after`,`source_type`,`source_id`,`remark`,`created_at`) VALUES")
add(",\n".join(pts_vals) + ";")
add("")

# sync members.points_balance
add("-- 同步会员积分余额（与流水一致）")
for m, bal in points_balance.items():
    add(f"UPDATE `members` SET `points_balance` = {bal:.2f} WHERE `id` = {m};")
add("")
add("-- 种子数据完成")

with open("/Users/maxwell1/Documents/kimi/workspace/smart-dine/db/seed.sql", "w", encoding="utf-8") as f:
    f.write("\n".join(lines) + "\n")
print(f"seed.sql written: {len(order_vals)} orders, {len(item_vals)} items, {len(pay_vals)} payments, {len(pts_vals)} points logs")
