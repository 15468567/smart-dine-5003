package com.smartdine.modules.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartdine.common.Result;
import com.smartdine.entity.Dish;
import com.smartdine.entity.DishCategory;
import com.smartdine.modules.admin.dto.AdminDtos.*;
import com.smartdine.modules.member.mapper.MemberMapper;
import com.smartdine.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "管理端")
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final MemberMapper memberMapper;

    public AdminController(AdminService adminService, MemberMapper memberMapper) {
        this.adminService = adminService;
        this.memberMapper = memberMapper;
    }

    // ---------------- 认证 ----------------

    @Operation(summary = "管理员登录")
    @PostMapping("/auth/login")
    public Result<LoginResp> login(@Valid @RequestBody AdminLoginReq req) {
        return Result.ok(adminService.login(req));
    }

    // ---------------- 菜品/分类 ----------------

    @Operation(summary = "新增/更新菜品")
    @PostMapping("/dishes")
    public Result<Dish> saveDish(@Valid @RequestBody DishSaveReq req) {
        UserContext.requireAdminId();
        return Result.ok(adminService.saveDish(req));
    }

    @Operation(summary = "菜品上架/下架")
    @PutMapping("/dishes/{id}/status")
    public Result<Void> dishStatus(@PathVariable Long id, @RequestParam Integer status) {
        UserContext.requireAdminId();
        adminService.updateDishStatus(id, status);
        return Result.ok();
    }

    @Operation(summary = "调整菜品库存")
    @PutMapping("/dishes/{id}/stock")
    public Result<Void> dishStock(@PathVariable Long id, @RequestParam Integer stock) {
        UserContext.requireAdminId();
        adminService.updateDishStock(id, stock);
        return Result.ok();
    }

    @Operation(summary = "新增/更新分类")
    @PostMapping("/categories")
    public Result<DishCategory> saveCategory(@Valid @RequestBody CategorySaveReq req) {
        UserContext.requireAdminId();
        return Result.ok(adminService.saveCategory(req));
    }

    // ---------------- 订单 ----------------

    @Operation(summary = "订单列表（后台）")
    @GetMapping("/orders")
    public Result<Page<AdminOrderVO>> orders(@RequestParam(required = false) Integer status,
                                             @RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "20") long size) {
        UserContext.requireAdminId();
        return Result.ok(adminService.orderPage(status, page, size));
    }

    @Operation(summary = "更新订单状态（1->2 制作, 2->3 完成）")
    @PutMapping("/orders/{id}/status")
    public Result<Void> orderStatus(@PathVariable Long id,
                                    @Valid @RequestBody StatusUpdateReq req) {
        Long adminId = UserContext.requireAdminId();
        adminService.updateOrderStatus(id, req.status(), adminId);
        return Result.ok();
    }

    // ---------------- 统计 ----------------

    @Operation(summary = "经营概览")
    @GetMapping("/stats/summary")
    public Result<SummaryVO> summary() {
        UserContext.requireAdminId();
        SummaryVO s = adminService.summary();
        return Result.ok(new SummaryVO(s.todaySales(), s.totalOrders(), s.pendingOrders(),
                memberMapper.selectCount(null)));
    }

    @Operation(summary = "销售额趋势（按天）")
    @GetMapping("/stats/sales")
    public Result<List<SalesPointVO>> sales(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        UserContext.requireAdminId();
        return Result.ok(adminService.salesStats(from.toString(), to.toString()));
    }

    @Operation(summary = "热销菜品排行")
    @GetMapping("/stats/top-dishes")
    public Result<List<TopDishVO>> topDishes(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "10") int limit) {
        UserContext.requireAdminId();
        return Result.ok(adminService.topDishes(from.toString(), to.toString(),
                Math.min(limit, 50)));
    }
}
