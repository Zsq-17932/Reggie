package com.itheima.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.reggie.entity.Setmeal;
import org.apache.ibatis.annotations.Mapper;

/**
 * 套餐 Mapper（删除分类时用于校验是否被关联）
 */
@Mapper
public interface SetmealMapper extends BaseMapper<Setmeal> {
}
