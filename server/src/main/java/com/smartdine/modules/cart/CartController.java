package com.smartdine.modules.cart;

import com.smartdine.common.Result;
import com.smartdine.modules.cart.dto.CartDtos.AddItemReq;
import com.smartdine.modules.cart.dto.CartDtos.CartItemVO;
import com.smartdine.modules.cart.dto.CartDtos.UpdateItemReq;
import com.smartdine.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "购物车")
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @Operation(summary = "我的购物车")
    @GetMapping
    public Result<List<CartItemVO>> list() {
        return Result.ok(cartService.list(UserContext.requireMemberId()));
    }

    @Operation(summary = "加入购物车")
    @PostMapping("/items")
    public Result<Void> add(@Valid @RequestBody AddItemReq req) {
        cartService.add(UserContext.requireMemberId(), req);
        return Result.ok();
    }

    @Operation(summary = "修改购物车项")
    @PutMapping("/items/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody UpdateItemReq req) {
        cartService.update(UserContext.requireMemberId(), id, req);
        return Result.ok();
    }

    @Operation(summary = "删除购物车项")
    @DeleteMapping("/items/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        cartService.remove(UserContext.requireMemberId(), id);
        return Result.ok();
    }

    @Operation(summary = "清空购物车")
    @DeleteMapping
    public Result<Void> clear() {
        cartService.clear(UserContext.requireMemberId());
        return Result.ok();
    }
}
