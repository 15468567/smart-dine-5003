package com.smartdine.modules.menu;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartdine.common.Result;
import com.smartdine.entity.Dish;
import com.smartdine.entity.DishCategory;
import com.smartdine.modules.menu.dto.MenuDtos.DishVO;
import com.smartdine.modules.menu.mapper.CategoryMapper;
import com.smartdine.modules.menu.mapper.DishMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "菜单浏览（顾客端）")
@RestController
@RequestMapping("/api")
public class MenuController {

    private final CategoryMapper categoryMapper;
    private final DishMapper dishMapper;

    public MenuController(CategoryMapper categoryMapper, DishMapper dishMapper) {
        this.categoryMapper = categoryMapper;
        this.dishMapper = dishMapper;
    }

    @Operation(summary = "分类列表（缓存10分钟）")
    @Cacheable(cacheNames = "categories", key = "'all'")
    @GetMapping("/categories")
    public Result<List<DishCategory>> categories() {
        return Result.ok(categoryMapper.selectList(
                new LambdaQueryWrapper<DishCategory>()
                        .eq(DishCategory::getStatus, 1)
                        .orderByAsc(DishCategory::getSortOrder)));
    }

    @Operation(summary = "菜品分页查询")
    @GetMapping("/dishes")
    public Result<Page<DishVO>> dishes(@RequestParam(required = false) Integer categoryId,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(defaultValue = "1") long page,
                                       @RequestParam(defaultValue = "10") long size) {
        LambdaQueryWrapper<Dish> qw = new LambdaQueryWrapper<Dish>()
                .eq(Dish::getStatus, 1)
                .and(categoryId != null, w -> w.eq(Dish::getCategoryId, categoryId))
                .and(keyword != null && !keyword.isBlank(),
                        w -> w.like(Dish::getName, keyword))
                .orderByDesc(Dish::getUpdatedAt);
        Page<Dish> p = dishMapper.selectPage(new Page<>(page, size), qw);
        Page<DishVO> vo = new Page<>(p.getCurrent(), p.getSize(), p.getTotal());
        vo.setRecords(p.getRecords().stream().map(DishVO::of).toList());
        return Result.ok(vo);
    }

    @Operation(summary = "菜品详情")
    @GetMapping("/dishes/{id}")
    public Result<DishVO> dish(@PathVariable Long id) {
        Dish d = dishMapper.selectById(id);
        return Result.ok(d == null ? null : DishVO.of(d));
    }
}
