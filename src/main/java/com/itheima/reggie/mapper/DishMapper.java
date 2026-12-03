package com.itheima.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.reggie.entity.Dish;
import org.apache.ibatis.annotations.Mapper;

/**
 * 菜品 Mapper（删除分类时用于校验是否被关联）
 */
@Mapper
public interface DishMapper extends BaseMapper<Dish> {
}
