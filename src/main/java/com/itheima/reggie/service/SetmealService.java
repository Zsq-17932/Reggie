package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.dto.SetmealDto;
import com.itheima.reggie.entity.Setmeal;

import java.util.List;

/**
 * 套餐 Service 接口
 */
public interface SetmealService extends IService<Setmeal> {

    /**
     * 新增套餐，同时保存套餐与菜品的关联关系
     */
    void saveWithDish(SetmealDto setmealDto);

    /**
     * 分页查询套餐（带分类名称）
     */
    Page<SetmealDto> page(int page, int pageSize, String name);

    /**
     * 根据 id 查询套餐及其关联的菜品
     */
    SetmealDto getByIdWithDish(Long id);

    /**
     * 修改套餐，同时更新关联菜品（先删后加）
     */
    void updateWithDish(SetmealDto setmealDto);

    /**
     * 批量删除套餐（启售中的不允许删除）
     */
    void removeWithDish(List<Long> ids);
}
