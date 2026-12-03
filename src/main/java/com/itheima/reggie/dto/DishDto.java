package com.itheima.reggie.dto;

import com.itheima.reggie.entity.Dish;
import com.itheima.reggie.entity.DishFlavor;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜品数据传输对象
 * <p>
 * Dish 实体只能封装菜品自身字段，页面提交的口味（flavors）和
 * 列表展示需要的分类名称（categoryName）用实体装不下，所以扩展出这个类。
 */
@Data
public class DishDto extends Dish {

    /** 菜品对应的口味列表 */
    private List<DishFlavor> flavors = new ArrayList<>();

    /** 分类名称（列表展示用，不入库） */
    private String categoryName;

    /** 份数（套餐里用到，这里先留着） */
    private Integer copies;
}
