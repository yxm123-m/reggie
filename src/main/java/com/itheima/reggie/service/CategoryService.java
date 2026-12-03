package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.entity.Category;

/**
 * 分类 Service 接口（课件 文件10-9）
 */
public interface CategoryService extends IService<Category> {

    /**
     * 根据 id 删除分类，删除前校验该分类下是否已关联菜品或套餐
     */
    void remove(Long id);
}
