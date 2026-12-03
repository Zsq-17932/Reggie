package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.entity.Category;

/**
 * 分类 Service 接口
 */
public interface CategoryService extends IService<Category> {

    /**
     * 分页查询分类
     */
    Page<Category> page(int page, int pageSize);

    /**
     * 根据 id 删除分类（删除前校验是否被菜品或套餐关联）
     */
    void remove(Long id);
}
