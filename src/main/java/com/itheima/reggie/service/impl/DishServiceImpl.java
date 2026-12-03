package com.itheima.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.reggie.common.CustomException;
import com.itheima.reggie.dto.DishDto;
import com.itheima.reggie.entity.Category;
import com.itheima.reggie.entity.Dish;
import com.itheima.reggie.entity.DishFlavor;
import com.itheima.reggie.mapper.DishMapper;
import com.itheima.reggie.service.CategoryService;
import com.itheima.reggie.service.DishFlavorService;
import com.itheima.reggie.service.DishService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜品 Service 实现类
 */
@Slf4j
@Service
public class DishServiceImpl extends ServiceImpl<DishMapper, Dish> implements DishService {

    @Autowired
    private DishFlavorService dishFlavorService;

    @Autowired
    private CategoryService categoryService;

    /**
     * 新增菜品，同时保存口味
     * 页面提交的口味只有 name 和 value，没有 dishId，
     * 所以要先保存菜品拿到自增后的 id，再回填 dishId。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveWithFlavor(DishDto dishDto) {
        // 0. 商品码为空时自动生成一个 6 位码（数据库该字段 NOT NULL）
        if (!StringUtils.hasText(dishDto.getCode())) {
            dishDto.setCode(String.format("%06d", new java.util.Random().nextInt(1000000)));
        }

        // 1. 保存菜品基本信息
        this.save(dishDto);
        Long dishId = dishDto.getId();

        // 2. 保存菜品口味
        List<DishFlavor> flavors = dishDto.getFlavors();
        if (flavors != null && !flavors.isEmpty()) {
            flavors.forEach(flavor -> flavor.setDishId(dishId));
            dishFlavorService.saveBatch(flavors);
        }
    }

    /**
     * 分页查询：菜品里只有 categoryId，页面要显示分类名称，所以封装成 DishDto
     */
    @Override
    public Page<DishDto> page(int page, int pageSize, String name) {
        // 1. 构造分页条件
        Page<Dish> pageInfo = new Page<>(page, pageSize);
        Page<DishDto> dishDtoPage = new Page<>();

        LambdaQueryWrapper<Dish> queryWrapper = new LambdaQueryWrapper<>();
        // 名称模糊查询（有值才拼条件）
        queryWrapper.like(StringUtils.hasText(name), Dish::getName, name);
        queryWrapper.orderByDesc(Dish::getUpdateTime);

        this.page(pageInfo, queryWrapper);

        // 2. 把分页对象除了 records 之外的属性拷贝过去
        BeanUtils.copyProperties(pageInfo, dishDtoPage, "records");

        // 3. records 需要额外填充分类名称
        List<DishDto> records = pageInfo.getRecords().stream().map(item -> {
            DishDto dishDto = new DishDto();
            BeanUtils.copyProperties(item, dishDto);
            Category category = categoryService.getById(item.getCategoryId());
            if (category != null) {
                dishDto.setCategoryName(category.getName());
            }
            return dishDto;
        }).collect(Collectors.toList());

        dishDtoPage.setRecords(records);
        return dishDtoPage;
    }

    /**
     * 根据 id 查询菜品信息和对应的口味
     */
    @Override
    public DishDto getByIdWithFlavor(Long id) {
        Dish dish = this.getById(id);
        DishDto dishDto = new DishDto();
        BeanUtils.copyProperties(dish, dishDto);

        LambdaQueryWrapper<DishFlavor> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DishFlavor::getDishId, id);
        dishDto.setFlavors(dishFlavorService.list(queryWrapper));

        return dishDto;
    }

    /**
     * 更新菜品 + 口味
     * 口味可能是修改、新增或删除，统一原则：先删除该菜品所有口味，再重新添加。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWithFlavor(DishDto dishDto) {
        // 1. 更新菜品基本信息
        this.updateById(dishDto);

        // 2. 清理当前菜品对应的口味数据
        LambdaQueryWrapper<DishFlavor> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DishFlavor::getDishId, dishDto.getId());
        dishFlavorService.remove(queryWrapper);

        // 3. 添加提交过来的口味数据
        List<DishFlavor> flavors = dishDto.getFlavors();
        if (flavors != null && !flavors.isEmpty()) {
            flavors.forEach(flavor -> flavor.setDishId(dishDto.getId()));
            dishFlavorService.saveBatch(flavors);
        }
    }

    /**
     * 批量删除菜品（同时删除口味），启售中的菜品不允许删除
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByIds(List<Long> ids) {
        // 1. 查询这些菜品中是否还有起售中的
        LambdaQueryWrapper<Dish> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(Dish::getId, ids);
        queryWrapper.eq(Dish::getStatus, 1);
        Long count = this.count(queryWrapper);
        if (count > 0) {
            throw new CustomException("菜品正在售卖中，不能删除");
        }

        // 2. 删除菜品
        this.removeByIds(ids);

        // 3. 删除菜品关联的口味
        LambdaQueryWrapper<DishFlavor> flavorWrapper = new LambdaQueryWrapper<>();
        flavorWrapper.in(DishFlavor::getDishId, ids);
        dishFlavorService.remove(flavorWrapper);
    }

    /**
     * 根据分类查询菜品列表，并带上口味
     * 用户端菜品展示：点菜品要能弹出「口味」选择，所以必须返回口味数据
     */
    @Override
    public List<DishDto> listWithFlavor(Long categoryId, Integer status) {
        LambdaQueryWrapper<Dish> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(categoryId != null, Dish::getCategoryId, categoryId);
        queryWrapper.eq(status != null, Dish::getStatus, status);
        queryWrapper.orderByAsc(Dish::getSort).orderByDesc(Dish::getUpdateTime);

        List<Dish> dishes = this.list(queryWrapper);

        return dishes.stream().map(dish -> {
            DishDto dishDto = new DishDto();
            BeanUtils.copyProperties(dish, dishDto);

            LambdaQueryWrapper<DishFlavor> flavorWrapper = new LambdaQueryWrapper<>();
            flavorWrapper.eq(DishFlavor::getDishId, dish.getId());
            dishDto.setFlavors(dishFlavorService.list(flavorWrapper));

            return dishDto;
        }).collect(Collectors.toList());
    }
}
