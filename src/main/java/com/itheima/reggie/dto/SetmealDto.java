package com.itheima.reggie.dto;

import com.itheima.reggie.entity.Setmeal;
import com.itheima.reggie.entity.SetmealDish;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 套餐数据传输对象
 */
@Data
public class SetmealDto extends Setmeal {

    /** 套餐包含的菜品列表 */
    private List<SetmealDish> setmealDishes = new ArrayList<>();

    /** 分类名称（列表展示用，不入库） */
    private String categoryName;
}
