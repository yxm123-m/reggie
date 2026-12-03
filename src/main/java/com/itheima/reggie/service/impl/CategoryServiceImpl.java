package com.itheima.reggie.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.reggie.entity.Category;
import com.itheima.reggie.mapper.CategoryMapper;
import com.itheima.reggie.service.CategoryService;
import org.springframework.stereotype.Service;

/**
 * 分类 Service 实现类（课件 文件10-10）
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public void remove(Long id) {
        // 说明：该分类下是否关联菜品/套餐的校验依赖 dish、setmeal 表，
        // 完成 10.3.3 菜品管理后在此补上关联校验即可（关联则抛 CustomException）。
        removeById(id);
    }
}
