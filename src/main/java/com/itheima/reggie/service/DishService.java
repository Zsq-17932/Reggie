package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.dto.DishDto;
import com.itheima.reggie.entity.Dish;

import java.util.List;

/**
 * 菜品 Service 接口
 */
public interface DishService extends IService<Dish> {

    /**
     * 新增菜品，同时保存对应的口味数据
     */
    void saveWithFlavor(DishDto dishDto);

    /**
     * 分页查询菜品（带分类名称）
     */
    Page<DishDto> page(int page, int pageSize, String name);

    /**
     * 根据 id 查询菜品及其口味
     */
    DishDto getByIdWithFlavor(Long id);

    /**
     * 更新菜品，同时更新口味（先删后加）
     */
    void updateWithFlavor(DishDto dishDto);

    /**
     * 批量删除菜品（启售中的不允许删除）
     */
    void deleteByIds(List<Long> ids);

    /**
     * 根据分类查询菜品列表，并带上口味（用户端菜品展示用）
     */
    List<DishDto> listWithFlavor(Long categoryId, Integer status);
}
