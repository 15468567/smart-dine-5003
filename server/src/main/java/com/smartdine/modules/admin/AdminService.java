package com.smartdine.modules.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartdine.common.BizException;
import com.smartdine.entity.*;
import com.smartdine.modules.admin.dto.AdminDtos.*;
import com.smartdine.modules.admin.mapper.AdminMapper;
import com.smartdine.modules.menu.mapper.CategoryMapper;
import com.smartdine.modules.menu.mapper.DishMapper;
import com.smartdine.modules.order.OrderService;
import com.smartdine.modules.order.mapper.OrderItemMapper;
import com.smartdine.modules.order.mapper.OrderMapper;
import com.smartdine.modules.order.mapper.StatusLogMapper;
import com.smartdine.security.JwtUtil;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AdminService {

    private final AdminMapper adminMapper;
    private final DishMapper dishMapper;
    private final CategoryMapper categoryMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final StatusLogMapper statusLogMapper;
    private final OrderService orderService;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AdminService(AdminMapper adminMapper, DishMapper dishMapper,
                        CategoryMapper categoryMapper, OrderMapper orderMapper,
                        OrderItemMapper orderItemMapper, StatusLogMapper statusLogMapper,
                        OrderService orderService, JwtUtil jwtUtil) {
        this.adminMapper = adminMapper;
        this.dishMapper = dishMapper;
        this.categoryMapper = categoryMapper;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.statusLogMapper = statusLogMapper;
        this.orderService = orderService;
        this.jwtUtil = jwtUtil;
    }

    // ---------------- 认证 ----------------

    public LoginResp login(AdminLoginReq req) {
        Admin admin = adminMapper.selectOne(
                new LambdaQueryWrapper<Admin>().eq(Admin::getUsername, req.username()));
        if (admin == null || !encoder.matches(req.password(), admin.getPasswordHash())) {
            throw new BizException(40101, "用户名或密码错误");
        }
        if (admin.getStatus() != 1) {
            throw new BizException(40301, "管理员账号已停用");
        }
        return new LoginResp(jwtUtil.generate(admin.getId(), JwtUtil.ROLE_ADMIN), admin.getId(), admin.getUsername());
    }

    // ---------------- 菜品/分类管理（写操作后失效缓存） ----------------

    @CacheEvict(cacheNames = "categories", allEntries = true)
    public Dish saveDish(DishSaveReq req) {
        Dish dish = req.id() == null ? new Dish() : requireDish(req.id());
        dish.setCategoryId(req.categoryId());
        dish.setName(req.name());
        dish.setDescription(req.description());
        dish.setPrice(req.price());
        dish.setImageUrl(req.imageUrl());
        if (req.id() == null) {
            dish.setStock(req.stock() == null ? 0 : req.stock());
            dish.setStatus(req.status() == null ? 1 : req.status());
            dishMapper.insert(dish);
        } else {
            dishMapper.updateById(dish);
        }
        return dish;
    }

    public void updateDishStatus(Long id, Integer status) {
        requireDish(id);
        dishMapper.update(null, new LambdaUpdateWrapper<Dish>()
                .eq(Dish::getId, id).set(Dish::getStatus, status));
    }

    public void updateDishStock(Long id, Integer stock) {
        requireDish(id);
        if (stock < 0) {
            throw new BizException("库存不能为负数");
        }
        dishMapper.update(null, new LambdaUpdateWrapper<Dish>()
                .eq(Dish::getId, id).set(Dish::getStock, stock));
    }

    @CacheEvict(cacheNames = "categories", allEntries = true)
    public DishCategory saveCategory(CategorySaveReq req) {
        DishCategory cat = req.id() == null ? new DishCategory() : requireCategory(req.id());
        cat.setName(req.name());
        cat.setSortOrder(req.sortOrder() == null ? 0 : req.sortOrder());
        if (req.id() == null) {
            cat.setStatus(1);
            categoryMapper.insert(cat);
        } else {
            categoryMapper.updateById(cat);
        }
        return cat;
    }

    // ---------------- 订单管理 ----------------

    public Page<AdminOrderVO> orderPage(Integer status, long page, long size) {
        Page<Order> p = orderMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Order>()
                        .eq(status != null, Order::getStatus, status)
                        .orderByDesc(Order::getId));
        Page<AdminOrderVO> vo = new Page<>(p.getCurrent(), p.getSize(), p.getTotal());
        vo.setRecords(p.getRecords().stream().map(o -> new AdminOrderVO(
                o.getId(), o.getOrderNo(), o.getUserId(), o.getTotalAmount(),
                o.getStatus(), o.getCreatedAt())).toList());
        return vo;
    }

    /** 订单状态流转（制作中 -> 已完成），写入状态日志 */
    @Transactional
    public void updateOrderStatus(Long orderId, Integer toStatus, Long adminId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        if (!isValidTransition(order.getStatus(), toStatus)) {
            throw new BizException("不允许的状态流转: " + order.getStatus() + " -> " + toStatus);
        }
        orderService.changeStatus(order, toStatus, 2, adminId, "管理员更新状态");
    }

    private boolean isValidTransition(Integer from, Integer to) {
        if (from == null || to == null) {
            return false;
        }
        return (from == OrderService.STATUS_PAID && to == OrderService.STATUS_MAKING)
                || (from == OrderService.STATUS_MAKING && to == OrderService.STATUS_DONE);
    }

    // ---------------- 销售统计 ----------------

    public List<SalesPointVO> salesStats(String from, String to) {
        return orderMapper.dailySales(from, to);
    }

    public List<TopDishVO> topDishes(String from, String to, int limit) {
        return orderItemMapper.topDishes(from, to, limit);
    }

    public SummaryVO summary() {
        BigDecimal todaySales = orderMapper.sumPaidAmount(java.time.LocalDate.now().toString());
        Long pendingOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderService.STATUS_UNPAID));
        Long totalOrders = orderMapper.selectCount(null);
        return new SummaryVO(todaySales, totalOrders, pendingOrders, 0L);
    }

    private Dish requireDish(Long id) {
        Dish d = dishMapper.selectById(id);
        if (d == null) {
            throw BizException.notFound("菜品不存在");
        }
        return d;
    }

    private DishCategory requireCategory(Integer id) {
        DishCategory c = categoryMapper.selectById(id);
        if (c == null) {
            throw BizException.notFound("分类不存在");
        }
        return c;
    }
}
