package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itheima.reggie.common.R;
import com.itheima.reggie.dto.DishDto;
import com.itheima.reggie.entity.Dish;
import com.itheima.reggie.service.DishService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 菜品管理
 */
@Slf4j
@RestController
@RequestMapping("/dish")
public class DishController {

    @Autowired
    private DishService dishService;

    /**
     * 新增菜品（同时保存口味）
     */
    @PostMapping
    public R<String> save(@RequestBody DishDto dishDto) {
        log.info("新增菜品：{}，口味：{}", dishDto.getName(), dishDto.getFlavors());
        dishService.saveWithFlavor(dishDto);
        return R.success("新增菜品成功");
    }

    /**
     * 菜品信息分页查询（带分类名称，可按名称模糊搜索）
     */
    @GetMapping("/page")
    public R<Page<DishDto>> page(@RequestParam(defaultValue = "1") int page,
                                 @RequestParam(defaultValue = "10") int pageSize,
                                 @RequestParam(required = false) String name) {
        return R.success(dishService.page(page, pageSize, name));
    }

    /**
     * 根据 id 查询菜品信息（回显用，包含口味）
     */
    @GetMapping("/{id}")
    public R<DishDto> getById(@PathVariable Long id) {
        return R.success(dishService.getByIdWithFlavor(id));
    }

    /**
     * 修改菜品（同时修改口味）
     */
    @PutMapping
    public R<String> update(@RequestBody DishDto dishDto) {
        log.info("修改菜品：{}", dishDto);
        dishService.updateWithFlavor(dishDto);
        return R.success("菜品修改成功");
    }

    /**
     * 修改菜品售卖状态（批量启售/停售、单个启售/停售都走这里）
     */
    @PostMapping("/status/{status}")
    public R<String> status(@PathVariable Integer status, @RequestParam List<Long> ids) {
        log.info("修改菜品售卖状态，status：{}，ids：{}", status, ids);
        List<Dish> dishes = ids.stream().map(id -> {
            Dish dish = new Dish();
            dish.setId(id);
            dish.setStatus(status);
            return dish;
        }).collect(java.util.stream.Collectors.toList());
        dishService.updateBatchById(dishes);
        return R.success("菜品状态修改成功");
    }

    /**
     * 删除菜品（支持批量，启售中的不允许删除）
     */
    @DeleteMapping
    public R<String> delete(@RequestParam List<Long> ids) {
        log.info("删除菜品，ids：{}", ids);
        dishService.deleteByIds(ids);
        return R.success("菜品删除成功");
    }

    /**
     * 根据分类 id 查询菜品列表（带口味）
     * 管理端「新增套餐」选菜品、用户端菜品展示都用这个接口
     */
    @GetMapping("/list")
    public R<List<DishDto>> list(@RequestParam(required = false) Long categoryId,
                                 @RequestParam(required = false) Integer status) {
        return R.success(dishService.listWithFlavor(categoryId, status));
    }
}
