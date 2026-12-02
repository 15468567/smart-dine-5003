package com.smartdine.modules.cart;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartdine.common.BizException;
import com.smartdine.entity.CartItem;
import com.smartdine.entity.Dish;
import com.smartdine.modules.cart.dto.CartDtos.AddItemReq;
import com.smartdine.modules.cart.dto.CartDtos.CartItemVO;
import com.smartdine.modules.cart.dto.CartDtos.UpdateItemReq;
import com.smartdine.modules.cart.mapper.CartMapper;
import com.smartdine.modules.menu.mapper.DishMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CartService {

    private final CartMapper cartMapper;
    private final DishMapper dishMapper;

    public CartService(CartMapper cartMapper, DishMapper dishMapper) {
        this.cartMapper = cartMapper;
        this.dishMapper = dishMapper;
    }

    /** 购物车列表：联查菜品现价、上架状态与库存 */
    public List<CartItemVO> list(Long userId) {
        List<CartItem> items = cartMapper.selectList(
                new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId)
                        .orderByDesc(CartItem::getUpdatedAt));
        if (items.isEmpty()) {
            return List.of();
        }
        List<Long> dishIds = items.stream().map(CartItem::getDishId).distinct().toList();
        Map<Long, Dish> dishMap = dishMapper.selectBatchIds(dishIds).stream()
                .collect(Collectors.toMap(Dish::getId, Function.identity()));
        return items.stream().map(i -> {
            Dish d = dishMap.get(i.getDishId());
            return new CartItemVO(i.getId(), i.getDishId(),
                    d != null ? d.getName() : "菜品已删除",
                    d != null ? d.getPrice() : null,
                    d != null ? d.getImageUrl() : null,
                    i.getQuantity(), i.getSpecInfo(),
                    d != null && d.getStatus() == 1,
                    d != null ? d.getStock() : 0);
        }).toList();
    }

    /**
     * 加入购物车：同会员+同菜品+同规格则数量累加（依赖 uk_user_dish_spec 唯一键兜底），
     * 否则新增一行。
     */
    @Transactional
    public void add(Long userId, AddItemReq req) {
        checkDish(req.dishId());
        String spec = normalize(req.specInfo());
        // 注意：spec 为 null 时必须用 isNull 查询，.eq(null) 会生成 = null 永远匹配不到
        LambdaQueryWrapper<CartItem> qw = new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getDishId, req.dishId());
        if (spec == null) {
            qw.isNull(CartItem::getSpecInfo);
        } else {
            qw.eq(CartItem::getSpecInfo, spec);
        }
        CartItem existing = cartMapper.selectOne(qw);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + req.quantity());
            cartMapper.updateById(existing);
        } else {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setDishId(req.dishId());
            item.setQuantity(req.quantity());
            item.setSpecInfo(spec);
            cartMapper.insert(item);
        }
    }

    @Transactional
    public void update(Long userId, Long itemId, UpdateItemReq req) {
        CartItem item = ownItem(userId, itemId);
        if (req.quantity() != null) {
            if (req.quantity() <= 0) {
                cartMapper.deleteById(itemId);
                return;
            }
            item.setQuantity(req.quantity());
        }
        if (req.specInfo() != null) {
            item.setSpecInfo(normalize(req.specInfo()));
        }
        cartMapper.updateById(item);
    }

    public void remove(Long userId, Long itemId) {
        ownItem(userId, itemId);
        cartMapper.deleteById(itemId);
    }

    public void clear(Long userId) {
        cartMapper.delete(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
    }

    private CartItem ownItem(Long userId, Long itemId) {
        CartItem item = cartMapper.selectById(itemId);
        if (item == null || !item.getUserId().equals(userId)) {
            throw BizException.notFound("购物车项不存在");
        }
        return item;
    }

    private void checkDish(Long dishId) {
        Dish d = dishMapper.selectById(dishId);
        if (d == null || d.getStatus() != 1) {
            throw new BizException("菜品不存在或已下架");
        }
    }

    private String normalize(String spec) {
        return spec == null || spec.isBlank() ? null : spec;
    }

    /** 下单成功后清空购物车（OrderService 调用） */
    public void clearInternal(Long userId) {
        clear(userId);
    }
}
